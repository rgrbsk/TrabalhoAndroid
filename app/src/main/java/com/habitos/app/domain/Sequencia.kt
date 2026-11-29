package com.habitos.app.domain

import java.time.LocalDate

/**
 * Sequências de dias consecutivos cumpridos.
 *
 * "Consecutivo" leva em conta só os dias em que o hábito vale: um hábito de
 * segunda/quarta/sexta não perde a sequência por causa do fim de semana.
 *
 * [atual] conta para trás a partir do último dia agendado (se ele ainda não foi
 * marcado, a sequência vale até o anterior — ela só se quebra quando o dia passa).
 * [melhor] é a maior sequência já alcançada.
 */
data class Sequencias(
    val atual: Int,
    val melhor: Int,
    val total: Int,
)

object Sequencia {

    fun calcular(
        datas: Collection<LocalDate>,
        hoje: LocalDate = LocalDate.now(),
        agendado: (LocalDate) -> Boolean = { true },
    ): Sequencias {
        val conjunto = datas.toSortedSet()
        if (conjunto.isEmpty()) return Sequencias(atual = 0, melhor = 0, total = 0)

        var referencia = agendadoAte(hoje, agendado)
        if (referencia != null && !conjunto.contains(referencia)) {
            referencia = agendadoAte(referencia.minusDays(1), agendado)
        }

        var atual = 0
        var dia = referencia
        while (dia != null && conjunto.contains(dia)) {
            atual++
            dia = agendadoAte(dia.minusDays(1), agendado)
        }

        var melhor = 0
        var corrente = 0
        var anterior: LocalDate? = null
        for (data in conjunto) {
            val esperado = agendadoAte(data.minusDays(1), agendado)
            corrente = if (anterior != null && esperado == anterior) corrente + 1 else 1
            if (corrente > melhor) melhor = corrente
            anterior = data
        }

        return Sequencias(atual = atual, melhor = melhor, total = conjunto.size)
    }

    /** O dia agendado mais recente até [data] (inclusive), ou null se não houver na semana. */
    private fun agendadoAte(data: LocalDate, agendado: (LocalDate) -> Boolean): LocalDate? {
        var dia = data
        repeat(7) {
            if (agendado(dia)) return dia
            dia = dia.minusDays(1)
        }
        return null
    }
}
