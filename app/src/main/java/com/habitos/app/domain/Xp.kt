package com.habitos.app.domain

/**
 * Nível alcançado e o quanto falta para o próximo.
 *
 * O XP é sempre **derivado** do histórico — nunca gravado. Assim ele não
 * dessincroniza quando o usuário desmarca um dia ou apaga um hábito.
 */
data class NivelXp(
    val nivel: Int,
    val titulo: String,
    val xpTotal: Int,
    val xpNoNivel: Int,
    val xpDoNivel: Int,
) {
    val progresso: Float get() = if (xpDoNivel <= 0) 1f else xpNoNivel.toFloat() / xpDoNivel

    val faltam: Int get() = (xpDoNivel - xpNoNivel).coerceAtLeast(0)
}

object Xp {

    /** Cada dia cumprido. */
    const val POR_DIA_CUMPRIDO = 10

    /** Bônus a cada 7 dias da melhor sequência: manter vale mais do que somar. */
    const val BONUS_POR_SEMANA = 25

    /** Cada dia completo longe do vício. */
    const val POR_DIA_LIMPO = 10

    private const val NIVEL_MAXIMO = 500

    fun deHabito(diasCumpridos: Int, melhorSequencia: Int): Int =
        diasCumpridos * POR_DIA_CUMPRIDO + (melhorSequencia / 7) * BONUS_POR_SEMANA

    fun deAbstinencia(diasLimpos: Long, melhorEmDias: Long): Int =
        (diasLimpos * POR_DIA_LIMPO).toInt() + (melhorEmDias / 7).toInt() * BONUS_POR_SEMANA

    /** O nível n → n+1 custa 100 + (n-1) * 50, então a curva abre devagar. */
    fun custoDoNivel(nivel: Int): Int = 100 + (nivel - 1) * 50

    fun nivelDe(xpTotal: Int): NivelXp {
        var nivel = 1
        var acumulado = 0
        while (nivel < NIVEL_MAXIMO) {
            val custo = custoDoNivel(nivel)
            if (xpTotal < acumulado + custo) break
            acumulado += custo
            nivel++
        }
        return NivelXp(
            nivel = nivel,
            titulo = tituloDe(nivel),
            xpTotal = xpTotal,
            xpNoNivel = xpTotal - acumulado,
            xpDoNivel = custoDoNivel(nivel),
        )
    }

    fun tituloDe(nivel: Int): String = when {
        nivel <= 2 -> "Iniciante"
        nivel <= 4 -> "Dedicado"
        nivel <= 7 -> "Constante"
        nivel <= 11 -> "Disciplinado"
        nivel <= 16 -> "Veterano"
        nivel <= 24 -> "Mestre"
        else -> "Lendário"
    }
}
