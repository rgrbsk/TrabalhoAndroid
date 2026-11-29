package com.habitos.app.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.habitos.app.HabitosApp
import com.habitos.app.data.local.entity.Habito
import com.habitos.app.data.local.entity.Recaida
import com.habitos.app.data.repository.HabitoRepositorio
import com.habitos.app.data.repository.Perfil
import com.habitos.app.domain.Abstinencia
import com.habitos.app.domain.NivelXp
import com.habitos.app.domain.ResumoAbstinencia
import com.habitos.app.domain.Sequencia
import com.habitos.app.domain.Sequencias
import com.habitos.app.domain.Xp
import com.habitos.app.notificacoes.Canais
import com.habitos.app.notificacoes.Diagnostico
import com.habitos.app.notificacoes.EstadoDosLembretes
import com.habitos.app.notificacoes.Lembretes
import com.habitos.app.notificacoes.Notificacoes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ItemHabito(
    val habito: Habito,
    val datas: Set<LocalDate>,
    val sequencias: Sequencias,
    val resumo: ResumoAbstinencia? = null,
    val recaidas: List<Recaida> = emptyList(),
) {
    val ehAbstinencia: Boolean get() = habito.ehAbstinencia

    fun cumpridoEm(data: LocalDate): Boolean = datas.contains(data)

    fun agendadoEm(data: LocalDate): Boolean = habito.agendadoEm(data)

    /** XP que este hábito já rendeu. */
    val xp: Int
        get() = if (ehAbstinencia) {
            val r = resumo ?: return 0
            Xp.deAbstinencia(r.totalLimpo.toDays(), r.melhor.toDays())
        } else {
            Xp.deHabito(sequencias.total, sequencias.melhor)
        }

    /** Dias em que o hábito valia dentro da janela, a partir da criação. */
    fun diasPrevistos(dias: Int, hoje: LocalDate): List<LocalDate> {
        val inicio = maxOf(hoje.minusDays((dias - 1).toLong()), habito.criadoEmData)
        if (inicio.isAfter(hoje)) return emptyList()
        return generateSequence(inicio) { if (it < hoje) it.plusDays(1) else null }
            .filter { agendadoEm(it) }
            .toList()
    }

    /** Fração de dias cumpridos na janela (0f..1f); null quando não houve dia previsto. */
    fun taxa(dias: Int, hoje: LocalDate): Float? {
        val previstos = diasPrevistos(dias, hoje)
        if (previstos.isEmpty()) return null
        return previstos.count { cumpridoEm(it) }.toFloat() / previstos.size
    }

    val economia: Double?
        get() = resumo?.let { Abstinencia.economia(habito.custoPorDia, it.duracaoAtual) }
}

data class EstadoHabitos(
    val carregando: Boolean = true,
    val itens: List<ItemHabito> = emptyList(),
    val perfil: Perfil = Perfil(),
) {
    val hoje: LocalDate = LocalDate.now()

    /** Hábitos do dia; os de abstinência valem sempre. */
    val doDia: List<ItemHabito>
        get() = itens.filter { it.ehAbstinencia || it.agendadoEm(hoje) }

    val foraDoDia: Int get() = itens.size - doDia.size

    private val marcaveis: List<ItemHabito>
        get() = doDia.filterNot { it.ehAbstinencia }

    val totalMarcavelHoje: Int get() = marcaveis.size

    val cumpridosHoje: Int get() = marcaveis.count { it.cumpridoEm(hoje) }

    val temLembrete: Boolean get() = itens.any { it.habito.lembreteAtivo }

    val xpTotal: Int get() = itens.sumOf { it.xp }

    val nivel: NivelXp get() = Xp.nivelDe(xpTotal)

    // --- Recordes ---

    val melhorSequencia: Int
        get() = itens.filterNot { it.ehAbstinencia }.maxOfOrNull { it.sequencias.melhor } ?: 0

    val diasCumpridos: Int
        get() = itens.filterNot { it.ehAbstinencia }.sumOf { it.sequencias.total }

    val melhorAbstinencia: ItemHabito?
        get() = itens.filter { it.ehAbstinencia }.maxByOrNull { it.resumo?.melhor ?: java.time.Duration.ZERO }

    /** Dias em que tudo o que estava previsto foi cumprido. */
    val diasPerfeitos: Int
        get() {
            val comuns = itens.filterNot { it.ehAbstinencia }
            if (comuns.isEmpty()) return 0
            val inicio = comuns.minOf { it.habito.criadoEmData }
            var dia = maxOf(inicio, hoje.minusDays(365))
            var total = 0
            while (!dia.isAfter(hoje)) {
                val previstos = comuns.filter { it.agendadoEm(dia) && !it.habito.criadoEmData.isAfter(dia) }
                if (previstos.isNotEmpty() && previstos.all { it.cumpridoEm(dia) }) total++
                dia = dia.plusDays(1)
            }
            return total
        }
}

class HabitosViewModel(private val app: HabitosApp) : ViewModel() {

    private val repositorio: HabitoRepositorio = app.repositorio

    /** O relógio da contagem de abstinência; um minuto é resolução de sobra. */
    private val pulso = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(60_000)
        }
    }

    val estado: StateFlow<EstadoHabitos> = combine(
        repositorio.observarHabitos(),
        repositorio.observarTodosRegistros(),
        repositorio.observarRecaidas(),
        app.perfis.perfil,
        pulso,
    ) { habitos, registros, recaidas, perfil, agora ->
        val datasPorHabito = registros.groupBy { it.habitoId }
        val recaidasPorHabito = recaidas.groupBy { it.habitoId }

        val itens = habitos.map { habito ->
            val datas = datasPorHabito[habito.id]
                .orEmpty()
                .map { HabitoRepositorio.paraData(it.data) }
                .toSet()
            val minhasRecaidas = recaidasPorHabito[habito.id].orEmpty()

            ItemHabito(
                habito = habito,
                datas = datas,
                sequencias = Sequencia.calcular(datas) { habito.agendadoEm(it) },
                resumo = if (habito.ehAbstinencia) {
                    Abstinencia.resumir(
                        inicioMs = habito.inicioEfetivo,
                        agoraMs = agora,
                        duracoesAnterioresMs = minhasRecaidas.map { it.duracaoMs },
                    )
                } else {
                    null
                },
                recaidas = minhasRecaidas,
            )
        }
        EstadoHabitos(carregando = false, itens = itens, perfil = perfil)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EstadoHabitos(),
    )

    private val _lembretes = MutableStateFlow(Diagnostico.ler(app))
    val lembretes: StateFlow<EstadoDosLembretes> = _lembretes.asStateFlow()

    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    fun conferirLembretes() {
        _lembretes.value = Diagnostico.ler(app)
    }

    fun resolver(problema: EstadoDosLembretes.Problema) = Diagnostico.resolver(app, problema)

    fun avisoLido() {
        _aviso.value = null
    }

    fun item(id: Long): ItemHabito? = estado.value.itens.firstOrNull { it.habito.id == id }

    fun alternar(habitoId: Long, data: LocalDate = LocalDate.now()) {
        viewModelScope.launch {
            repositorio.alternar(habitoId, data)
            if (data == LocalDate.now()) Notificacoes.cancelar(app, habitoId)
        }
    }

    fun registrarRecaida(habito: Habito) {
        viewModelScope.launch {
            repositorio.registrarRecaida(habito)
            _aviso.value = "Contagem reiniciada. O recorde anterior foi guardado."
        }
    }

    fun desfazerRecaida(recaida: Recaida, habito: Habito) {
        viewModelScope.launch { repositorio.desfazerRecaida(recaida, habito) }
    }

    fun salvar(habito: Habito) {
        viewModelScope.launch {
            val id = repositorio.salvar(habito)
            Lembretes.agendar(app, habito.copy(id = id))
            conferirLembretes()
        }
    }

    fun excluir(habito: Habito) {
        viewModelScope.launch {
            Lembretes.cancelar(app, habito.id)
            Canais.apagarCanaisDe(app, habito.id)
            repositorio.excluir(habito)
        }
    }

    fun salvarPerfil(perfil: Perfil) {
        viewModelScope.launch { app.perfis.salvar(perfil) }
    }

    /** Mostra o lembrete agora, exatamente com a configuração da tela. */
    fun testarLembrete(habito: Habito) {
        val mostrou = Notificacoes.mostrarLembrete(
            context = app,
            habito = habito,
            texto = "Teste do lembrete — é assim que ele vai chegar.",
        )
        _aviso.value = if (mostrou) {
            "Lembrete de teste enviado."
        } else {
            "As notificações estão bloqueadas para o app."
        }
        conferirLembretes()
    }

    fun reagendarLembretes() {
        viewModelScope.launch { Lembretes.reagendarTodos(app, repositorio) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val aplicacao = this[APLICACAO] as HabitosApp
                HabitosViewModel(aplicacao)
            }
        }

        private val APLICACAO: CreationExtras.Key<Application> =
            ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY
    }
}
