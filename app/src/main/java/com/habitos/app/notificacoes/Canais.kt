package com.habitos.app.notificacoes

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import com.habitos.app.data.local.entity.Habito

/**
 * O Android guarda som e vibração **no canal**, e um canal já criado nunca muda
 * de configuração — mexer nele depois é ignorado pelo sistema. Por isso cada
 * hábito tem o seu canal, cujo id carrega a assinatura da configuração: ao
 * trocar o som, nasce um canal novo e o antigo é apagado.
 */
object Canais {

    private const val PREFIXO = "habito_"

    fun idDoCanal(context: Context, habito: Habito): String {
        val gerenciador = context.getSystemService(NotificationManager::class.java)
        val id = "$PREFIXO${habito.id}_${habito.assinaturaDoCanal}"

        gerenciador.notificationChannels
            .filter { it.id.startsWith("$PREFIXO${habito.id}_") && it.id != id }
            .forEach { gerenciador.deleteNotificationChannel(it.id) }

        if (gerenciador.getNotificationChannel(id) == null) {
            gerenciador.createNotificationChannel(criar(id, habito))
        }
        return id
    }

    fun apagarCanaisDe(context: Context, habitoId: Long) {
        val gerenciador = context.getSystemService(NotificationManager::class.java)
        gerenciador.notificationChannels
            .filter { it.id.startsWith("$PREFIXO${habitoId}_") }
            .forEach { gerenciador.deleteNotificationChannel(it.id) }
    }

    private fun criar(id: String, habito: Habito): NotificationChannel {
        val canal = NotificationChannel(
            id,
            "Lembrete: ${habito.nome}",
            NotificationManager.IMPORTANCE_HIGH,
        )
        canal.description = "Lembrete diário do hábito \"${habito.nome}\"."
        canal.enableVibration(habito.vibrar)
        canal.setSound(somDe(habito), ATRIBUTOS)
        return canal
    }

    private fun somDe(habito: Habito): Uri? = when (habito.somUri) {
        Habito.SILENCIO -> null
        null -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        else -> Uri.parse(habito.somUri)
    }

    private val ATRIBUTOS: AudioAttributes = AudioAttributes.Builder()
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
        .build()
}
