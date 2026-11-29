package com.habitos.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration

class AbstinenciaTest {

    private val dia = Duration.ofDays(1).toMillis()
    private val agora = 1_000L * dia

    @Test
    fun `sem recaidas o recorde e o periodo atual`() {
        val r = Abstinencia.resumir(
            inicioMs = agora - 5 * dia,
            agoraMs = agora,
            duracoesAnterioresMs = emptyList(),
        )

        assertEquals(5, r.diasAtuais)
        assertEquals(5, r.melhor.toDays())
        assertEquals(5, r.totalLimpo.toDays())
        assertEquals(0, r.quantidadeRecaidas)
    }

    @Test
    fun `o recorde vem do melhor periodo ja fechado`() {
        val r = Abstinencia.resumir(
            inicioMs = agora - 3 * dia,
            agoraMs = agora,
            duracoesAnterioresMs = listOf(12 * dia, 7 * dia),
        )

        assertEquals(3, r.diasAtuais)
        assertEquals(12, r.melhor.toDays())
        assertEquals(22, r.totalLimpo.toDays())
        assertEquals(2, r.quantidadeRecaidas)
        assertFalse(r.recorde)
    }

    @Test
    fun `superar o melhor periodo marca recorde`() {
        val r = Abstinencia.resumir(
            inicioMs = agora - 20 * dia,
            agoraMs = agora,
            duracoesAnterioresMs = listOf(12 * dia),
        )

        assertTrue(r.recorde)
    }

    @Test
    fun `data de inicio no futuro nao gera duracao negativa`() {
        val r = Abstinencia.resumir(
            inicioMs = agora + 2 * dia,
            agoraMs = agora,
            duracoesAnterioresMs = emptyList(),
        )

        assertEquals(Duration.ZERO, r.duracaoAtual)
    }

    @Test
    fun `economia acompanha o tempo decorrido`() {
        val economia = Abstinencia.economia(custoPorDia = 15.0, duracao = Duration.ofDays(4))
        assertEquals(60.0, economia!!, 0.01)
    }

    @Test
    fun `sem custo informado nao ha economia`() {
        assertEquals(null, Abstinencia.economia(custoPorDia = null, duracao = Duration.ofDays(4)))
        assertEquals(null, Abstinencia.economia(custoPorDia = 0.0, duracao = Duration.ofDays(4)))
    }

    @Test
    fun `o formato curto muda conforme a escala`() {
        assertEquals("3 d 2 h", Abstinencia.curto(Duration.ofDays(3).plusHours(2)))
        assertEquals("2 h 30 min", Abstinencia.curto(Duration.ofMinutes(150)))
        assertEquals("45 min", Abstinencia.curto(Duration.ofMinutes(45)))
    }
}
