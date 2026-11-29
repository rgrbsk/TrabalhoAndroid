package com.habitos.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.habitos.app.data.local.entity.Habito
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Quem é o usuário. Nome e avatar são escolha dele; nível e XP vêm do histórico. */
data class Perfil(
    val nome: String = "",
    val avatarIcone: String = Habito.ICONE_PADRAO,
    val avatarCor: Int = COR_PADRAO,
) {
    val nomeExibido: String get() = nome.ifBlank { "Você" }

    val iniciais: String
        get() = nomeExibido.trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }

    companion object {
        const val COR_PADRAO = 0xFFE6187A.toInt()
    }
}

private val Context.armazem by preferencesDataStore(name = "perfil")

/**
 * Perfil fica em DataStore, não no banco: é um punhado de preferências de uma
 * linha só, e não um conjunto de registros para consultar.
 */
class PerfilRepositorio(private val context: Context) {

    val perfil: Flow<Perfil> = context.armazem.data.map { prefs ->
        Perfil(
            nome = prefs[NOME].orEmpty(),
            avatarIcone = prefs[ICONE] ?: Habito.ICONE_PADRAO,
            avatarCor = prefs[COR] ?: Perfil.COR_PADRAO,
        )
    }

    suspend fun salvar(perfil: Perfil) {
        context.armazem.edit { prefs ->
            prefs[NOME] = perfil.nome
            prefs[ICONE] = perfil.avatarIcone
            prefs[COR] = perfil.avatarCor
        }
    }

    private companion object {
        val NOME = stringPreferencesKey("nome")
        val ICONE = stringPreferencesKey("avatarIcone")
        val COR = intPreferencesKey("avatarCor")
    }
}
