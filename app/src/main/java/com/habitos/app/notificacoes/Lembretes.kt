package com.habitos.app.notificacoes

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.habitos.app.data.local.entity.Habito
import com.habitos.app.data.repository.HabitoRepositorio
import com.habitos.app.notificacoes.receiver.LembreteReceiver
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Agendamento dos lembretes diários com AlarmManager. */
object Lembretes {

    private const val TAG = "Lembretes"
    private const val ADIADO = 3_000_000

    fun agendar(context: Context, habito: Habito) {
        if (!habito.lembreteAtivo || habito.arquivado) {
            cancelar(context, habito.id)
            return
        }
        agendarPara(context, habito, proximoDisparo(habito))
    }

    /** Reagenda o lembrete para daqui a [minutos] (botão "Adiar"). */
    fun adiar(context: Context, habito: Habito, minutos: Int) {
        agendarPara(
            context = context,
            habito = habito,
            quando = LocalDateTime.now().plusMinutes(minutos.toLong()),
            codigo = ADIADO + habito.id.toInt(),
        )
    }

    fun cancelar(context: Context, habitoId: Long) {
        val gerenciador = context.getSystemService(AlarmManager::class.java) ?: return
        listOf(habitoId.toInt(), ADIADO + habitoId.toInt()).forEach { codigo ->
            val intent = PendingIntent.getBroadcast(
                context,
                codigo,
                Intent(context, LembreteReceiver::class.java),
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (intent != null) {
                gerenciador.cancel(intent)
                intent.cancel()
            }
        }
        Notificacoes.cancelar(context, habitoId)
    }

    suspend fun reagendarTodos(context: Context, repositorio: HabitoRepositorio) {
        repositorio.habitosComLembrete().forEach { agendar(context, it) }
    }

    fun podeAlarmeExato(context: Context): Boolean {
        val gerenciador = context.getSystemService(AlarmManager::class.java) ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            gerenciador.canScheduleExactAlarms()
        } else {
            true
        }
    }

    private fun agendarPara(
        context: Context,
        habito: Habito,
        quando: LocalDateTime,
        codigo: Int = habito.id.toInt(),
    ) {
        val gerenciador = context.getSystemService(AlarmManager::class.java) ?: return
        val milis = quando.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val intent = PendingIntent.getBroadcast(
            context,
            codigo,
            Intent(context, LembreteReceiver::class.java)
                .putExtra(Notificacoes.EXTRA_HABITO_ID, habito.id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        try {
            if (podeAlarmeExato(context)) {
                gerenciador.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, milis, intent)
            } else {
                // Sem permissão de alarme exato: o lembrete chega com alguma folga.
                gerenciador.setWindow(AlarmManager.RTC_WAKEUP, milis, 10 * 60 * 1000L, intent)
            }
            Log.i(TAG, "Lembrete de ${habito.nome} agendado para $quando")
        } catch (e: SecurityException) {
            Log.w(TAG, "Não foi possível agendar o lembrete de ${habito.nome}", e)
        }
    }

    /** O próximo horário do lembrete que cai num dia em que o hábito vale. */
    private fun proximoDisparo(
        habito: Habito,
        agora: LocalDateTime = LocalDateTime.now(),
    ): LocalDateTime {
        val horario = LocalTime.of(habito.lembreteHora, habito.lembreteMinuto)
        var dia = LocalDate.from(agora)
        if (!LocalDateTime.of(dia, horario).isAfter(agora)) dia = dia.plusDays(1)
        repeat(7) {
            if (habito.agendadoEm(dia)) return LocalDateTime.of(dia, horario)
            dia = dia.plusDays(1)
        }
        return LocalDateTime.of(dia, horario)
    }
}
