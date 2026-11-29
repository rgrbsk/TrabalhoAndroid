package com.habitos.app.notificacoes.receiver

import android.content.Context
import android.content.Intent
import com.habitos.app.notificacoes.Notificacoes
import java.time.LocalDate

/** Ação "Já cumpri" da notificação: marca o hábito no dia de hoje. */
class ConcluirHabitoReceiver : ReceiverComRepositorio() {

    override suspend fun tratar(context: Context, intent: Intent) {
        val habitoId = intent.getLongExtra(Notificacoes.EXTRA_HABITO_ID, -1L)
        if (habitoId <= 0L) return

        repositorio(context).marcar(habitoId, LocalDate.now())
        Notificacoes.cancelar(context, habitoId)
    }
}
