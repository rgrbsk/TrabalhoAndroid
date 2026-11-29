package com.habitos.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class XpTest {

    @Test
    fun `sem historico fica no nivel 1`() {
        val nivel = Xp.nivelDe(0)
        assertEquals(1, nivel.nivel)
        assertEquals(0, nivel.xpNoNivel)
        assertEquals(100, nivel.xpDoNivel)
    }

    @Test
    fun `100 xp sobe para o nivel 2`() {
        val nivel = Xp.nivelDe(100)
        assertEquals(2, nivel.nivel)
        assertEquals(0, nivel.xpNoNivel)
        assertEquals(150, nivel.xpDoNivel)
    }

    @Test
    fun `a curva acumula o custo de cada nivel`() {
        // 100 (1→2) + 150 (2→3) = 250 para chegar ao nível 3.
        assertEquals(3, Xp.nivelDe(250).nivel)
        assertEquals(2, Xp.nivelDe(249).nivel)
    }

    @Test
    fun `o progresso fica entre zero e um`() {
        val nivel = Xp.nivelDe(175)
        assertTrue(nivel.progresso in 0f..1f)
        assertEquals(75, nivel.xpNoNivel)
        assertEquals(75, nivel.faltam)
    }

    @Test
    fun `semana mantida vale bonus`() {
        // 10 dias cumpridos = 100 XP; melhor sequência de 14 dias = 2 bônus.
        assertEquals(100 + 50, Xp.deHabito(diasCumpridos = 10, melhorSequencia = 14))
    }

    @Test
    fun `sequencia menor que uma semana nao da bonus`() {
        assertEquals(60, Xp.deHabito(diasCumpridos = 6, melhorSequencia = 6))
    }

    @Test
    fun `o titulo acompanha o nivel`() {
        assertEquals("Iniciante", Xp.tituloDe(1))
        assertEquals("Constante", Xp.tituloDe(6))
        assertEquals("Lendário", Xp.tituloDe(99))
    }
}
