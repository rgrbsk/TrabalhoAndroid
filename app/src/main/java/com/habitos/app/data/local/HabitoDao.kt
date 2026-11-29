package com.habitos.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.habitos.app.data.local.entity.Habito
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitoDao {

    @Query("SELECT * FROM habito WHERE arquivado = 0 ORDER BY criadoEm")
    fun observarAtivos(): Flow<List<Habito>>

    @Query("SELECT * FROM habito WHERE id = :id")
    fun observarPorId(id: Long): Flow<Habito?>

    @Query("SELECT * FROM habito WHERE id = :id")
    suspend fun porId(id: Long): Habito?

    @Query("SELECT * FROM habito WHERE arquivado = 0 AND lembreteAtivo = 1")
    suspend fun comLembrete(): List<Habito>

    @Insert
    suspend fun inserir(habito: Habito): Long

    @Update
    suspend fun atualizar(habito: Habito)

    @Delete
    suspend fun excluir(habito: Habito)
}
