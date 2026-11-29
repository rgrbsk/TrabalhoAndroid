package com.habitos.app.notificacoes.receiver

import android.content.Context
import android.content.Intent
import com.habitos.app.notificacoes.Lembretes
import com.habitos.app.notificacoes.Notificacoes
import java.time.LocalDate

/** Dispara a notificação do hábito e reagenda o lembrete do próximo dia válido. */
class LembreteReceiver : ReceiverComRepositorio() {

    override suspend fun tratar(context: Context, intent: Intent) {
        val habitoId = intent.getLongExtra(Notificacoes.EXTRA_HABITO_ID, -1L)
        val habito = repositorio(context).habito(habitoId) ?: return
        if (!habito.lembreteAtivo || habito.arquivado) return

        val hoje = LocalDate.now()
        val valeHoje = habito.agendadoEm(hoje)
        val jaCumpriu = repositorio(context).cumpriu(habito.id, hoje)

        if (valeHoje && !jaCumpriu) {
            Notificacoes.mostrarLembrete(context, habito)
        }

        // Reagenda sempre, mesmo quando não notificou: é o que mantém a corrente viva.
        Lembretes.agendar(context, habito)
    }
}
