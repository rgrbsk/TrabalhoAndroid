package com.habitos.app.notificacoes

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Quando um lembrete "não dispara", quase sempre o motivo está no sistema e não
 * no app: permissão negada, alarme exato bloqueado ou economia de bateria. Aqui
 * o app descobre o que está no caminho e leva o usuário direto ao ajuste certo.
 */
data class EstadoDosLembretes(
    val notificacoesPermitidas: Boolean,
    val alarmeExato: Boolean,
    val bateriaLivre: Boolean,
) {
    val tudoCerto: Boolean get() = notificacoesPermitidas && alarmeExato && bateriaLivre

    /** O problema mais grave primeiro: sem notificação nada aparece. */
    val problemas: List<Problema>
        get() = buildList {
            if (!notificacoesPermitidas) add(Problema.NOTIFICACOES)
            if (!alarmeExato) add(Problema.ALARME_EXATO)
            if (!bateriaLivre) add(Problema.BATERIA)
        }

    enum class Problema(val titulo: String, val explicacao: String, val acao: String) {
        NOTIFICACOES(
            titulo = "Notificações bloqueadas",
            explicacao = "Sem essa permissão nenhum lembrete aparece.",
            acao = "Permitir",
        ),
        ALARME_EXATO(
            titulo = "Alarme exato desligado",
            explicacao = "Os lembretes chegam com até 10 minutos de atraso.",
            acao = "Ajustar",
        ),
        BATERIA(
            titulo = "Economia de bateria ativa",
            explicacao = "O sistema pode adiar os lembretes por horas.",
            acao = "Liberar",
        ),
    }
}

object Diagnostico {

    fun ler(context: Context): EstadoDosLembretes = EstadoDosLembretes(
        notificacoesPermitidas = Notificacoes.temPermissao(context) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled(),
        alarmeExato = Lembretes.podeAlarmeExato(context),
        bateriaLivre = bateriaLivre(context),
    )

    fun resolver(context: Context, problema: EstadoDosLembretes.Problema) {
        val intent = when (problema) {
            EstadoDosLembretes.Problema.NOTIFICACOES ->
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

            EstadoDosLembretes.Problema.ALARME_EXATO ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Intent(
                        Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.fromParts("package", context.packageName, null),
                    )
                } else {
                    ajustesDoApp(context)
                }

            EstadoDosLembretes.Problema.BATERIA ->
                @Suppress("BatteryLife")
                Intent(
                    Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.fromParts("package", context.packageName, null),
                )
        }

        abrir(context, intent)
    }

    private fun bateriaLivre(context: Context): Boolean {
        val energia = context.getSystemService(PowerManager::class.java) ?: return true
        return energia.isIgnoringBatteryOptimizations(context.packageName)
    }

    private fun ajustesDoApp(context: Context): Intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )

    private fun abrir(context: Context, intent: Intent) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
            .onFailure { context.startActivity(ajustesDoApp(context).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
}
