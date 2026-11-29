package com.habitos.app.domain

import java.time.Duration

/**
 * Para quem está largando algo (fumo, bebida, aposta): em vez de marcar o dia,
 * o app conta o tempo desde a última recaída.
 */
data class ResumoAbstinencia(
    val duracaoAtual: Duration,
    val melhor: Duration,
    val totalLimpo: Duration,
    val quantidadeRecaidas: Int,
) {
    val diasAtuais: Long get() = duracaoAtual.toDays()

    val recorde: Boolean get() = quantidadeRecaidas > 0 && duracaoAtual >= melhor
}

object Abstinencia {

    fun resumir(
        inicioMs: Long,
        agoraMs: Long,
        duracoesAnterioresMs: List<Long>,
    ): ResumoAbstinencia {
        val atual = Duration.ofMillis((agoraMs - inicioMs).coerceAtLeast(0))
        val anteriores = duracoesAnterioresMs.map { Duration.ofMillis(it.coerceAtLeast(0)) }
        val melhor = (anteriores + atual).maxOrNull() ?: Duration.ZERO
        val total = anteriores.fold(atual) { soma, d -> soma.plus(d) }

        return ResumoAbstinencia(
            duracaoAtual = atual,
            melhor = melhor,
            totalLimpo = total,
            quantidadeRecaidas = duracoesAnterioresMs.size,
        )
    }

    /** "3 d 7 h", "7 h 20 min", "42 min". */
    fun curto(duracao: Duration): String {
        val dias = duracao.toDays()
        val horas = duracao.toHours() % 24
        val minutos = duracao.toMinutes() % 60
        return when {
            dias > 0 -> "$dias d $horas h"
            duracao.toHours() > 0 -> "$horas h $minutos min"
            else -> "$minutos min"
        }
    }

    /** "3 dias e 7 horas", para onde há espaço. */
    fun longo(duracao: Duration): String {
        val dias = duracao.toDays()
        val horas = duracao.toHours() % 24
        return when {
            dias > 1 -> "$dias dias e $horas h"
            dias == 1L -> "1 dia e $horas h"
            else -> curto(duracao)
        }
    }

    /** Quanto deixou de gastar, se o custo diário foi informado. */
    fun economia(custoPorDia: Double?, duracao: Duration): Double? {
        if (custoPorDia == null || custoPorDia <= 0.0) return null
        val dias = duracao.toMinutes() / (60.0 * 24.0)
        return custoPorDia * dias
    }
}
