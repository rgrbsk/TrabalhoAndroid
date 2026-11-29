package com.habitos.app.ui.habito

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.habitos.app.data.local.entity.Recaida
import com.habitos.app.domain.Abstinencia
import com.habitos.app.ui.HabitosViewModel
import com.habitos.app.ui.ItemHabito
import com.habitos.app.ui.tema.IconesHabito
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val PT = Locale.forLanguageTag("pt-BR")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalheHabitoTela(
    vm: HabitosViewModel,
    habitoId: Long,
    aoEditar: () -> Unit,
    aoVoltar: () -> Unit,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val item = estado.itens.firstOrNull { it.habito.id == habitoId }

    // O hábito pode ter sido excluído na tela de edição.
    LaunchedEffect(estado.carregando, item) {
        if (!estado.carregando && item == null) aoVoltar()
    }

    if (item == null) {
        Box(Modifier.fillMaxSize())
        return
    }

    val cor = Color(item.habito.cor)
    var mes by remember { mutableStateOf(YearMonth.now()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = IconesHabito.vetorDe(item.habito.icone),
                            contentDescription = null,
                            tint = cor,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(item.habito.nome)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    IconButton(onClick = aoEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                },
            )
        },
    ) { espaco ->
        Column(
            modifier = Modifier
                .padding(espaco)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (item.ehAbstinencia) {
                CorpoAbstinencia(
                    item = item,
                    cor = cor,
                    aoDesfazer = { recaida -> vm.desfazerRecaida(recaida, item.habito) },
                )
                return@Column
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Indicador("Sequência atual", "${item.sequencias.atual}", "dias", cor, Modifier.weight(1f))
                Indicador("Melhor sequência", "${item.sequencias.melhor}", "dias", cor, Modifier.weight(1f))
                Indicador("Total", "${item.sequencias.total}", "dias", cor, Modifier.weight(1f))
            }

            Text(
                text = buildString {
                    append(item.habito.diasFormatados)
                    if (item.habito.lembreteAtivo) {
                        append(" · lembrete às ${item.habito.horarioFormatado}")
                    }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { mes = mes.minusMonths(1) }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = "Mês anterior")
                        }
                        Text(
                            text = mes.format(FORMATO_MES).replaceFirstChar { it.uppercase() },
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        IconButton(
                            onClick = { mes = mes.plusMonths(1) },
                            enabled = mes < YearMonth.now(),
                        ) {
                            Icon(Icons.Default.ChevronRight, contentDescription = "Mês seguinte")
                        }
                    }

                    Spacer(Modifier.size(4.dp))
                    Calendario(
                        mes = mes,
                        item = item,
                        cor = cor,
                        aoAlternar = { dia -> vm.alternar(item.habito.id, dia) },
                    )
                }
            }

            Text(
                text = "Toque em um dia para marcar ou desmarcar. Dias futuros não podem ser " +
                    "marcados, e os dias em que o hábito não vale ficam apagados.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ColumnScope.CorpoAbstinencia(
    item: ItemHabito,
    cor: Color,
    aoDesfazer: (Recaida) -> Unit,
) {
    val resumo = item.resumo ?: return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(cor.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(18.dp),
    ) {
        Text(
            text = "sem recair há",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = Abstinencia.longo(resumo.duracaoAtual),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            color = cor,
        )
        item.economia?.let { economia ->
            Spacer(Modifier.size(4.dp))
            Text(
                text = "${moedaBr(economia)} que você deixou de gastar",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Indicador(
            titulo = "Recorde",
            valor = "${resumo.melhor.toDays()}",
            unidade = "dias",
            cor = cor,
            modifier = Modifier.weight(1f),
        )
        Indicador(
            titulo = "Tempo limpo",
            valor = "${resumo.totalLimpo.toDays()}",
            unidade = "dias",
            cor = cor,
            modifier = Modifier.weight(1f),
        )
        Indicador(
            titulo = "Recaídas",
            valor = "${resumo.quantidadeRecaidas}",
            unidade = if (resumo.quantidadeRecaidas == 1) "vez" else "vezes",
            cor = cor,
            modifier = Modifier.weight(1f),
        )
    }

    if (resumo.recorde && resumo.quantidadeRecaidas > 0) {
        Text(
            text = "Você está no seu melhor período até agora.",
            style = MaterialTheme.typography.bodyMedium,
            color = cor,
            fontWeight = FontWeight.Medium,
        )
    }

    Text(
        text = "Começou em ${dataFormatada(item.habito.inicioEfetivo)}.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (item.recaidas.isNotEmpty()) {
        Text(
            text = "Recaídas",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        item.recaidas.forEach { recaida ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = dataFormatada(recaida.em),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "o período anterior durou " +
                            Abstinencia.longo(Duration.ofMillis(recaida.duracaoMs)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = { aoDesfazer(recaida) }) { Text("Desfazer") }
            }
        }
        Text(
            text = "Desfazer apaga a recaída e devolve o tempo à contagem — útil se " +
                "você tocou no botão sem querer.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val FORMATO_DATA_HORA: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm", PT)

private fun dataFormatada(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(FORMATO_DATA_HORA)

private fun moedaBr(valor: Double): String =
    NumberFormat.getCurrencyInstance(PT).format(valor)

@Composable
private fun Indicador(
    titulo: String,
    valor: String,
    unidade: String,
    cor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(cor.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.size(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(text = valor, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(3.dp))
            Text(
                text = unidade,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 3.dp),
            )
        }
    }
}

@Composable
private fun Calendario(
    mes: YearMonth,
    item: ItemHabito,
    cor: Color,
    aoAlternar: (LocalDate) -> Unit,
) {
    val hoje = LocalDate.now()
    val primeiro = mes.atDay(1)
    // Semana começando no domingo, como é usual no Brasil.
    val vazios = primeiro.dayOfWeek.value % 7
    val dias = buildList<LocalDate?> {
        repeat(vazios) { add(null) }
        (1..mes.lengthOfMonth()).forEach { add(mes.atDay(it)) }
    }

    Column {
        Row(Modifier.fillMaxWidth()) {
            listOf(
                DayOfWeek.SUNDAY,
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY,
            ).forEach { dia ->
                Text(
                    text = dia.getDisplayName(TextStyle.NARROW, PT).uppercase(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.size(4.dp))

        dias.chunked(7).forEach { semana ->
            Row(Modifier.fillMaxWidth()) {
                semana.forEach { dia ->
                    Box(
                        modifier = Modifier.weight(1f).aspectRatio(1f).padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (dia != null) {
                            DiaCalendario(dia, item, cor, hoje, aoAlternar)
                        }
                    }
                }
                repeat(7 - semana.size) { Box(Modifier.weight(1f).aspectRatio(1f)) }
            }
        }
    }
}

@Composable
private fun DiaCalendario(
    dia: LocalDate,
    item: ItemHabito,
    cor: Color,
    hoje: LocalDate,
    aoAlternar: (LocalDate) -> Unit,
) {
    val feito = item.cumpridoEm(dia)
    val futuro = dia.isAfter(hoje)
    val previsto = item.agendadoEm(dia)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                color = when {
                    feito -> cor
                    futuro || !previsto -> Color.Transparent
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                shape = CircleShape,
            )
            .clickable(enabled = !futuro) { aoAlternar(dia) },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "${dia.dayOfMonth}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (dia == hoje) FontWeight.Bold else FontWeight.Normal,
            color = when {
                feito -> Color.White
                futuro || !previsto ->
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

private val FORMATO_MES: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PT)
