package com.habitos.app

import android.app.Application
import com.habitos.app.data.local.AppDatabase
import com.habitos.app.data.repository.HabitoRepositorio
import com.habitos.app.data.repository.PerfilRepositorio

/**
 * Ponto único de criação do banco e do repositório (service locator simples,
 * suficiente para um app offline deste tamanho; se crescer, troque por Hilt).
 *
 * Os canais de notificação não são criados aqui: cada hábito tem o seu, criado
 * sob demanda em [com.habitos.app.notificacoes.Canais].
 */
class HabitosApp : Application() {

    val banco: AppDatabase by lazy { AppDatabase.criar(this) }

    val repositorio: HabitoRepositorio by lazy {
        HabitoRepositorio(banco.habitoDao(), banco.registroDao(), banco.recaidaDao())
    }

    val perfis: PerfilRepositorio by lazy { PerfilRepositorio(this) }
}
