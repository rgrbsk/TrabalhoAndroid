package com.habitos.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.habitos.app.data.local.entity.Recaida
import kotlinx.coroutines.flow.Flow

@Dao
interface RecaidaDao {

    @Query("SELECT * FROM recaida ORDER BY em DESC")
    fun observarTodas(): Flow<List<Recaida>>

    @Query("SELECT * FROM recaida WHERE habitoId = :habitoId ORDER BY em DESC")
    fun observarDoHabito(habitoId: Long): Flow<List<Recaida>>

    @Insert
    suspend fun inserir(recaida: Recaida)

    @Delete
    suspend fun excluir(recaida: Recaida)
}
