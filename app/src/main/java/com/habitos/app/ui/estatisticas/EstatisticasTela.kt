package com.habitos.app.ui.estatisticas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.habitos.app.ui.HabitosViewModel
import com.habitos.app.ui.ItemHabito
import com.habitos.app.ui.tema.IconesHabito
import java.time.LocalDate

private const val SEMANAS = 12
private const val JANELA = 30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstatisticasTela(vm: HabitosViewModel) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val hoje = LocalDate.now()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Estatísticas", fontWeight = FontWeight.SemiBold) }) },
    ) { espaco ->
        if (!estado.carregando && estado.itens.isEmpty()) {
            Box(Modifier.padding(espaco).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "Crie um hábito para ver as estatísticas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier.padding(espaco),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Hábitos de abstinência não têm marcação diária: o lugar deles é
            // a contagem na tela Hoje e os recordes no Perfil.
            val comuns = estado.itens.filterNot { it.ehAbstinencia }

            item { Resumo(itens = comuns, hoje = hoje) }

            items(comuns, key = { it.habito.id }) { item ->
                CartaoEstatistica(item = item, hoje = hoje)
            }

            item {
                Text(
                    text = "Cada quadradinho é um dia das últimas $SEMANAS semanas. " +
                        "Os dias em que o hábito não vale ficam vazios.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Resumo(itens: List<ItemHabito>, hoje: LocalDate) {
    val melhor = itens.maxOfOrNull { it.sequencias.melhor } ?: 0
    val total = itens.sumOf { it.sequencias.total }
    val taxas = itens.mapNotNull { it.taxa(JANELA, hoje) }
    val media = if (taxas.isEmpty()) 0f else taxas.average().toFloat()

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Indicador("Hábitos", "${itens.size}", Modifier.weight(1f))
        Indicador("Melhor sequência", "$melhor", Modifier.weight(1f))
        Indicador("Dias cumpridos", "$total", Modifier.weight(1f))
        Indicador("Últimos $JANELA dias", "${(media * 100).toInt()}%", Modifier.weight(1f))
    }
}

@Composable
private fun Indicador(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
            .padding(10.dp),
    ) {
        Text(text = valor, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.size(2.dp))
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CartaoEstatistica(item: ItemHabito, hoje: LocalDate) {
    val cor = Color(item.habito.cor)
    val taxa = item.taxa(JANELA, hoje)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = IconesHabito.vetorDe(item.habito.icone),
                    contentDescription = null,
                    tint = cor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.habito.nome,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = item.habito.diasFormatados,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = taxa?.let { "${(it * 100).toInt()}%" } ?: "—",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = cor,
                )
            }

            Spacer(Modifier.height(10.dp))
            MapaDeCalor(item = item, cor = cor, hoje = hoje)

            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = cor,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${item.sequencias.atual} agora · melhor ${item.sequencias.melhor} · " +
                        "${item.sequencias.total} no total",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MapaDeCalor(item: ItemHabito, cor: Color, hoje: LocalDate) {
    // Última coluna termina no sábado da semana corrente, para as linhas baterem
    // com os dias da semana (domingo em cima).
    val fim = hoje.plusDays((6 - (hoje.dayOfWeek.value % 7)).toLong())
    val inicio = fim.minusWeeks((SEMANAS - 1).toLong()).minusDays(6)
    val vazio = MaterialTheme.colorScheme.surfaceVariant

    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(SEMANAS) { semana ->
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                repeat(7) { linha ->
                    val dia = inicio.plusWeeks(semana.toLong()).plusDays(linha.toLong())
                    val futuro = dia.isAfter(hoje)
                    val previsto = !futuro && item.agendadoEm(dia)
                    val feito = previsto && item.cumpridoEm(dia)
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .background(
                                color = when {
                                    feito -> cor
                                    previsto -> vazio
                                    else -> Color.Transparent
                                },
                                shape = RoundedCornerShape(3.dp),
                            ),
                    )
                }
            }
        }
    }
}
