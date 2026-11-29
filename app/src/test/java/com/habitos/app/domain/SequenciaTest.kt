package com.habitos.app.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

class SequenciaTest {

    private val hoje = LocalDate.of(2026, 11, 14)

    /** Uma segunda-feira de verdade, qualquer que seja o calendário. */
    private val segunda: LocalDate =
        hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    private val segQuaSex: (LocalDate) -> Boolean = {
        it.dayOfWeek in setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
    }

    @Test
    fun `sem registros nao ha sequencia`() {
        val r = Sequencia.calcular(emptyList(), hoje)
        assertEquals(0, r.atual)
        assertEquals(0, r.melhor)
        assertEquals(0, r.total)
    }

    @Test
    fun `conta os dias seguidos terminando hoje`() {
        val datas = listOf(hoje, hoje.minusDays(1), hoje.minusDays(2))
        assertEquals(3, Sequencia.calcular(datas, hoje).atual)
    }

    @Test
    fun `hoje ainda nao marcado mantem a sequencia de ontem`() {
        val datas = listOf(hoje.minusDays(1), hoje.minusDays(2))
        assertEquals(2, Sequencia.calcular(datas, hoje).atual)
    }

    @Test
    fun `dia perdido quebra a sequencia atual`() {
        val datas = listOf(hoje.minusDays(3), hoje.minusDays(4), hoje.minusDays(5))
        val r = Sequencia.calcular(datas, hoje)
        assertEquals(0, r.atual)
        assertEquals(3, r.melhor)
    }

    @Test
    fun `melhor sequencia considera o maior trecho`() {
        val datas = listOf(
            hoje.minusDays(10), hoje.minusDays(9), hoje.minusDays(8), hoje.minusDays(7),
            hoje.minusDays(2), hoje.minusDays(1), hoje,
        )
        val r = Sequencia.calcular(datas, hoje)
        assertEquals(3, r.atual)
        assertEquals(4, r.melhor)
        assertEquals(7, r.total)
    }

    @Test
    fun `fim de semana nao quebra habito de seg qua sex`() {
        val sextaAnterior = segunda.minusDays(3)
        val quarta = segunda.plusDays(2)
        val datas = listOf(sextaAnterior, segunda, quarta)

        val r = Sequencia.calcular(datas, quarta, segQuaSex)

        assertEquals(3, r.atual)
        assertEquals(3, r.melhor)
    }

    @Test
    fun `faltar num dia agendado quebra a sequencia`() {
        val sexta = segunda.plusDays(4)

        val r = Sequencia.calcular(listOf(segunda), sexta, segQuaSex)

        assertEquals(0, r.atual)
        assertEquals(1, r.melhor)
    }

    @Test
    fun `dia agendado de hoje ainda nao marcado mantem a sequencia`() {
        val quarta = segunda.plusDays(2)

        val r = Sequencia.calcular(listOf(segunda), quarta, segQuaSex)

        assertEquals(1, r.atual)
    }

    @Test
    fun `dia nao agendado nao interrompe a contagem`() {
        val terca = segunda.plusDays(1)

        val r = Sequencia.calcular(listOf(segunda), terca, segQuaSex)

        assertEquals(1, r.atual)
    }

    @Test
    fun `datas repetidas nao sao contadas duas vezes`() {
        val datas = listOf(hoje, hoje, hoje.minusDays(1))
        val r = Sequencia.calcular(datas, hoje)
        assertEquals(2, r.atual)
        assertEquals(2, r.total)
    }
}
