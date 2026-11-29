package com.habitos.app.notificacoes.receiver

import android.content.Context
import android.content.Intent
import com.habitos.app.notificacoes.Lembretes

/**
 * Os alarmes são perdidos ao reiniciar o aparelho, ao atualizar o app e ao
 * mudar a hora do sistema. Aqui todos os lembretes são reagendados.
 */
class BootReceiver : ReceiverComRepositorio() {

    override suspend fun tratar(context: Context, intent: Intent) {
        Lembretes.reagendarTodos(context, repositorio(context))
    }
}
