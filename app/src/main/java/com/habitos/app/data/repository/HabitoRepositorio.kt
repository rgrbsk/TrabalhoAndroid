package com.habitos.app.data.repository

import com.habitos.app.data.local.HabitoDao
import com.habitos.app.data.local.RecaidaDao
import com.habitos.app.data.local.RegistroDao
import com.habitos.app.data.local.entity.Habito
import com.habitos.app.data.local.entity.Recaida
import com.habitos.app.data.local.entity.Registro
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Única porta de entrada para os dados. A interface nunca fala com os DAOs. */
class HabitoRepositorio(
    private val habitoDao: HabitoDao,
    private val registroDao: RegistroDao,
    private val recaidaDao: RecaidaDao,
) {

    fun observarHabitos(): Flow<List<Habito>> = habitoDao.observarAtivos()

    fun observarHabito(id: Long): Flow<Habito?> = habitoDao.observarPorId(id)

    fun observarRegistrosDoDia(data: LocalDate): Flow<List<Registro>> =
        registroDao.observarPorData(data.format(FORMATO))

    fun observarDatas(habitoId: Long): Flow<List<String>> = registroDao.observarDatas(habitoId)

    fun observarTodosRegistros(): Flow<List<Registro>> = registroDao.observarTodos()

    suspend fun habito(id: Long): Habito? = habitoDao.porId(id)

    suspend fun habitosComLembrete(): List<Habito> = habitoDao.comLembrete()

    suspend fun salvar(habito: Habito): Long =
        if (habito.id == 0L) {
            habitoDao.inserir(habito)
        } else {
            habitoDao.atualizar(habito)
            habito.id
        }

    suspend fun excluir(habito: Habito) = habitoDao.excluir(habito)

    suspend fun cumpriu(habitoId: Long, data: LocalDate): Boolean =
        registroDao.existe(habitoId, data.format(FORMATO)) > 0

    suspend fun marcar(habitoId: Long, data: LocalDate) =
        registroDao.inserir(Registro(habitoId = habitoId, data = data.format(FORMATO)))

    suspend fun desmarcar(habitoId: Long, data: LocalDate) =
        registroDao.apagar(habitoId, data.format(FORMATO))

    suspend fun alternar(habitoId: Long, data: LocalDate) {
        if (cumpriu(habitoId, data)) desmarcar(habitoId, data) else marcar(habitoId, data)
    }

    fun observarRecaidas(): Flow<List<Recaida>> = recaidaDao.observarTodas()

    /**
     * Encerra o período de abstinência: grava quanto durou e recomeça a contagem.
     * A duração fica gravada para o recorde não depender de recalcular nada.
     */
    suspend fun registrarRecaida(habito: Habito, agora: Long = System.currentTimeMillis()) {
        recaidaDao.inserir(
            Recaida(
                habitoId = habito.id,
                em = agora,
                duracaoMs = (agora - habito.inicioEfetivo).coerceAtLeast(0),
            ),
        )
        habitoDao.atualizar(habito.copy(inicioEm = agora))
    }

    suspend fun desfazerRecaida(recaida: Recaida, habito: Habito) {
        recaidaDao.excluir(recaida)
        habitoDao.atualizar(habito.copy(inicioEm = recaida.em - recaida.duracaoMs))
    }

    companion object {
        val FORMATO: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

        fun paraData(texto: String): LocalDate = LocalDate.parse(texto, FORMATO)
    }
}
