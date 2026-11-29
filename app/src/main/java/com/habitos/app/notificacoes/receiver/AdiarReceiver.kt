package com.habitos.app.notificacoes.receiver

import android.content.Context
import android.content.Intent
import com.habitos.app.notificacoes.Lembretes
import com.habitos.app.notificacoes.Notificacoes

/** Ação "Adiar" da notificação: some agora e volta em alguns minutos. */
class AdiarReceiver : ReceiverComRepositorio() {

    override suspend fun tratar(context: Context, intent: Intent) {
        val habitoId = intent.getLongExtra(Notificacoes.EXTRA_HABITO_ID, -1L)
        val habito = repositorio(context).habito(habitoId) ?: return

        Notificacoes.cancelar(context, habito.id)
        Lembretes.adiar(context, habito, habito.adiarMinutos)
    }
}
