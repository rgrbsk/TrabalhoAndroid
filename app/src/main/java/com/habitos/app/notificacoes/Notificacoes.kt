package com.habitos.app.notificacoes

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.habitos.app.R
import com.habitos.app.data.local.entity.Habito
import com.habitos.app.notificacoes.receiver.AdiarReceiver
import com.habitos.app.notificacoes.receiver.ConcluirHabitoReceiver
import com.habitos.app.ui.MainActivity

object Notificacoes {

    /** Códigos de PendingIntent, separados por faixa para não colidirem. */
    private const val ABRIR = 0
    private const val CONCLUIR = 1_000_000
    private const val ADIAR = 2_000_000

    fun temPermissao(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    /**
     * Mostra o lembrete. Devolve false quando não foi possível (sem permissão),
     * para quem chamou poder avisar o usuário em vez de falhar em silêncio.
     */
    fun mostrarLembrete(context: Context, habito: Habito, texto: String? = null): Boolean {
        if (!temPermissao(context)) return false

        val canal = Canais.idDoCanal(context, habito)
        val codigo = habito.id.toInt()

        val notificacao = NotificationCompat.Builder(context, canal)
            .setSmallIcon(R.drawable.ic_notificacao)
            .setContentTitle(habito.nome)
            .setContentText(texto ?: "Hora de cumprir este hábito.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(!habito.persistente)
            .setOngoing(habito.persistente)
            .setContentIntent(abrirApp(context, codigo))
            .addAction(
                R.drawable.ic_notificacao,
                "Já cumpri",
                transmitir(context, CONCLUIR + codigo, ConcluirHabitoReceiver::class.java, habito.id),
            )
            .addAction(
                R.drawable.ic_notificacao,
                "Adiar ${habito.adiarMinutos} min",
                transmitir(context, ADIAR + codigo, AdiarReceiver::class.java, habito.id),
            )
            .build()

        NotificationManagerCompat.from(context).notify(codigo, notificacao)
        return true
    }

    fun cancelar(context: Context, habitoId: Long) {
        NotificationManagerCompat.from(context).cancel(habitoId.toInt())
    }

    private fun abrirApp(context: Context, codigo: Int): PendingIntent =
        PendingIntent.getActivity(
            context,
            ABRIR + codigo,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    private fun transmitir(
        context: Context,
        codigo: Int,
        destino: Class<*>,
        habitoId: Long,
    ): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            codigo,
            Intent(context, destino).putExtra(EXTRA_HABITO_ID, habitoId),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    const val EXTRA_HABITO_ID = "habitoId"
}
