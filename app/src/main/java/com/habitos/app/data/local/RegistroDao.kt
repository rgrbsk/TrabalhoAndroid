package com.habitos.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.habitos.app.data.local.entity.Registro
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDao {

    @Query("SELECT * FROM registro WHERE data = :data")
    fun observarPorData(data: String): Flow<List<Registro>>

    @Query("SELECT data FROM registro WHERE habitoId = :habitoId ORDER BY data")
    fun observarDatas(habitoId: Long): Flow<List<String>>

    @Query("SELECT habitoId, data, marcadoEm FROM registro")
    fun observarTodos(): Flow<List<Registro>>

    @Query("SELECT COUNT(*) FROM registro WHERE habitoId = :habitoId AND data = :data")
    suspend fun existe(habitoId: Long, data: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inserir(registro: Registro)

    @Query("DELETE FROM registro WHERE habitoId = :habitoId AND data = :data")
    suspend fun apagar(habitoId: Long, data: String)
}
