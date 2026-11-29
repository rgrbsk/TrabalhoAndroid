package com.habitos.app.ui.hoje

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.habitos.app.ui.HabitosViewModel
import com.habitos.app.ui.ItemHabito
import com.habitos.app.data.repository.Perfil
import com.habitos.app.domain.Abstinencia
import com.habitos.app.domain.NivelXp
import com.habitos.app.ui.componentes.Avatar
import com.habitos.app.ui.componentes.CartaoDiagnostico
import com.habitos.app.ui.tema.IconesHabito
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojeTela(
    vm: HabitosViewModel,
    aoNovo: () -> Unit,
    aoAbrir: (Long) -> Unit,
    aoPerfil: () -> Unit,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val lembretes by vm.lembretes.collectAsStateWithLifecycle()
    val hoje = LocalDate.now()
    val doDia = estado.doDia

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(saudacao(), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = hoje.format(FORMATO_LONGO).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = aoNovo) {
                Icon(Icons.Default.Add, contentDescription = "Novo hábito")
            }
        },
    ) { espaco ->
        Column(modifier = Modifier.padding(espaco).fillMaxSize()) {
            if (estado.temLembrete) {
                CartaoDiagnostico(
                    estado = lembretes,
                    aoResolver = vm::resolver,
                    modifier = Modifier.padding(16.dp, 8.dp),
                )
            }

            if (estado.itens.isNotEmpty()) {
                BarraXp(
                    perfil = estado.perfil,
                    nivel = estado.nivel,
                    aoAbrir = aoPerfil,
                )
            }

            if (estado.totalMarcavelHoje > 0) {
                Resumo(cumpridos = estado.cumpridosHoje, total = estado.totalMarcavelHoje)
            }

            if (!estado.carregando && doDia.isEmpty()) {
                EstadoVazio(temHabitos = estado.itens.isNotEmpty())
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 4.dp, 16.dp, 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(doDia, key = { it.habito.id }) { item ->
                        if (item.ehAbstinencia) {
                            CartaoAbstinencia(
                                item = item,
                                aoRecair = { vm.registrarRecaida(item.habito) },
                                aoAbrir = { aoAbrir(item.habito.id) },
                            )
                        } else {
                            CartaoHabito(
                                item = item,
                                hoje = hoje,
                                aoAlternar = { vm.alternar(item.habito.id, hoje) },
                                aoAbrir = { aoAbrir(item.habito.id) },
                            )
                        }
                    }

                    if (estado.foraDoDia > 0) {
                        item {
                            Text(
                                text = textoForaDoDia(estado.foraDoDia),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Resumo(cumpridos: Int, total: Int) {
    val progresso by animateFloatAsState(
        targetValue = if (total == 0) 0f else cumpridos.toFloat() / total,
        label = "progresso",
    )

    Column(Modifier.fillMaxWidth().padding(16.dp, 8.dp)) {
        Text(
            text = if (cumpridos == total) {
                "Tudo cumprido hoje"
            } else {
                "$cumpridos de $total hábitos cumpridos"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.size(6.dp))
        LinearProgressIndicator(
            progress = { progresso },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CartaoHabito(
    item: ItemHabito,
    hoje: LocalDate,
    aoAlternar: () -> Unit,
    aoAbrir: () -> Unit,
) {
    val cumprido = item.cumpridoEm(hoje)
    val cor = Color(item.habito.cor)
    val haptico = LocalHapticFeedback.current

    val fundoBotao by animateColorAsState(
        targetValue = if (cumprido) cor else cor.copy(alpha = 0.12f),
        label = "fundoBotao",
    )
    val escala by animateFloatAsState(
        targetValue = if (cumprido) 1f else 0.9f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "escala",
    )

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = aoAbrir),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(cor.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = IconesHabito.vetorDe(item.habito.icone),
                    contentDescription = null,
                    tint = cor,
                    modifier = Modifier.size(22.dp),
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = item.habito.nome,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (item.sequencias.atual > 0) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = cor,
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    Text(
                        text = textoSequencia(item.sequencias.atual),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (item.habito.lembreteAtivo) {
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Lembrete",
                            modifier = Modifier.size(13.dp).alpha(0.6f),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = item.habito.horarioFormatado,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.size(6.dp))
                UltimosDias(item = item, hoje = hoje, cor = cor)
            }

            Spacer(Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .scale(escala)
                    .background(fundoBotao, CircleShape)
                    .clickable {
                        haptico.performHapticFeedback(HapticFeedbackType.LongPress)
                        aoAlternar()
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = if (cumprido) "Desmarcar" else "Marcar como cumprido",
                    tint = if (cumprido) Color.White else cor,
                )
            }
        }
    }
}

@Composable
private fun UltimosDias(item: ItemHabito, hoje: LocalDate, cor: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        (6 downTo 0).forEach { atras ->
            val dia = hoje.minusDays(atras.toLong())
            val previsto = item.agendadoEm(dia)
            val feito = item.cumpridoEm(dia)
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .background(
                        color = when {
                            feito -> cor
                            previsto -> MaterialTheme.colorScheme.surfaceVariant
                            else -> Color.Transparent
                        },
                        shape = CircleShape,
                    ),
            )
        }
    }
}

@Composable
private fun EstadoVazio(temHabitos: Boolean) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp),
        ) {
            Icon(
                imageVector = if (temHabitos) Icons.Default.Weekend else Icons.Default.Checklist,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.size(12.dp))
            Text(
                text = if (temHabitos) "Nada para hoje" else "Nenhum hábito ainda",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(Modifier.size(6.dp))
            Text(
                text = if (temHabitos) {
                    "Nenhum dos seus hábitos vale neste dia da semana. Aproveite a folga."
                } else {
                    "Toque no + para criar o primeiro, como beber água, ler ou treinar."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BarraXp(perfil: Perfil, nivel: NivelXp, aoAbrir: () -> Unit) {
    val progresso by animateFloatAsState(targetValue = nivel.progresso, label = "xp")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = aoAbrir)
            .padding(16.dp, 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(perfil = perfil, tamanho = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Nível ${nivel.nivel} · ${nivel.titulo}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${nivel.xpNoNivel}/${nivel.xpDoNivel} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.size(4.dp))
            LinearProgressIndicator(
                progress = { progresso },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun CartaoAbstinencia(
    item: ItemHabito,
    aoRecair: () -> Unit,
    aoAbrir: () -> Unit,
) {
    val resumo = item.resumo ?: return
    val cor = Color(item.habito.cor)
    var confirmar by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = aoAbrir),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(44.dp).background(cor.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = IconesHabito.vetorDe(item.habito.icone),
                        contentDescription = null,
                        tint = cor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = item.habito.nome,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = "sem recair há",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.size(10.dp))

            Text(
                text = Abstinencia.curto(resumo.duracaoAtual),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = cor,
            )

            Spacer(Modifier.size(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(13.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (resumo.recorde) {
                        "Você está no seu recorde"
                    } else {
                        "Recorde: ${Abstinencia.curto(resumo.melhor)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                item.economia?.let { economia ->
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "· ${moeda(economia)} economizados",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.size(10.dp))

            OutlinedButton(onClick = { confirmar = true }) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text("Registrar recaída")
            }
        }
    }

    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Registrar recaída") },
            text = {
                Text(
                    "A contagem volta a zero, mas o período de " +
                        "${Abstinencia.curto(resumo.duracaoAtual)} fica guardado no histórico " +
                        "e continua valendo como recorde.",
                )
            },
            confirmButton = {
                TextButton(onClick = { aoRecair(); confirmar = false }) { Text("Registrar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = false }) { Text("Cancelar") }
            },
        )
    }
}

internal fun moeda(valor: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(valor)

internal fun textoSequencia(dias: Int): String = when (dias) {
    0 -> "Sem sequência"
    1 -> "1 dia seguido"
    else -> "$dias dias seguidos"
}

private fun textoForaDoDia(quantos: Int): String = if (quantos == 1) {
    "Mais 1 hábito que não vale hoje."
} else {
    "Mais $quantos hábitos que não valem hoje."
}

private fun saudacao(agora: LocalTime = LocalTime.now()): String = when (agora.hour) {
    in 0..4 -> "Boa madrugada"
    in 5..11 -> "Bom dia"
    in 12..17 -> "Boa tarde"
    else -> "Boa noite"
}

private val FORMATO_LONGO: DateTimeFormatter =
    DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", Locale.forLanguageTag("pt-BR"))
