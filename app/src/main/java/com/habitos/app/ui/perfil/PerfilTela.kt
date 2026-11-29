package com.habitos.app.ui.perfil

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.habitos.app.data.repository.Perfil
import com.habitos.app.domain.Abstinencia
import com.habitos.app.ui.HabitosViewModel
import com.habitos.app.ui.componentes.Avatar
import com.habitos.app.ui.tema.CoresHabito
import com.habitos.app.ui.tema.IconesHabito
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val FORMATO_DATA: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.forLanguageTag("pt-BR"))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilTela(vm: HabitosViewModel) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val nivel = estado.nivel
    var editando by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil", fontWeight = FontWeight.SemiBold) },
                actions = {
                    IconButton(onClick = { editando = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar perfil")
                    }
                },
            )
        },
    ) { espaco ->
        LazyColumn(
            modifier = Modifier.padding(espaco),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(perfil = estado.perfil, tamanho = 64.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = estado.perfil.nomeExibido,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Nível ${nivel.nivel} · ${nivel.titulo}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                text = "${nivel.xpNoNivel} / ${nivel.xpDoNivel} XP",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "${nivel.xpTotal} XP no total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { nivel.progresso },
                            modifier = Modifier.fillMaxWidth().height(8.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Faltam ${nivel.faltam} XP para o nível ${nivel.nivel + 1}. " +
                                "Cada dia cumprido vale 10 XP, e manter uma semana inteira " +
                                "rende 25 de bônus.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Recordes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Recorde(
                        icone = Icons.Default.LocalFireDepartment,
                        valor = "${estado.melhorSequencia}",
                        titulo = "melhor sequência",
                        modifier = Modifier.weight(1f),
                    )
                    Recorde(
                        icone = Icons.Default.CalendarMonth,
                        valor = "${estado.diasCumpridos}",
                        titulo = "dias cumpridos",
                        modifier = Modifier.weight(1f),
                    )
                    Recorde(
                        icone = Icons.Default.EmojiEvents,
                        valor = "${estado.diasPerfeitos}",
                        titulo = "dias perfeitos",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            estado.melhorAbstinencia?.let { campeao ->
                val resumo = campeao.resumo
                if (resumo != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Mais tempo sem recair",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        text = "${Abstinencia.longo(resumo.melhor)} · " +
                                            campeao.habito.nome,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Histórico",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            val historico = estado.itens
                .flatMap { linha -> linha.recaidas.map { linha.habito.nome to it } }
                .sortedByDescending { it.second.em }

            if (historico.isEmpty()) {
                item {
                    Text(
                        text = "Nenhuma recaída registrada. O histórico aparece aqui quando " +
                            "você reinicia uma contagem.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(historico, key = { it.second.id }) { (nome, recaida) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(nome, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "durou ${Abstinencia.longo(
                                    java.time.Duration.ofMillis(recaida.duracaoMs),
                                )}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = Instant.ofEpochMilli(recaida.em)
                                .atZone(ZoneId.systemDefault())
                                .format(FORMATO_DATA),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (editando) {
        EditarPerfil(
            perfil = estado.perfil,
            aoSalvar = { vm.salvarPerfil(it); editando = false },
            aoCancelar = { editando = false },
        )
    }
}

@Composable
private fun Recorde(
    icone: ImageVector,
    valor: String,
    titulo: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Icon(
            imageVector = icone,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(valor, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        Text(
            text = titulo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditarPerfil(
    perfil: Perfil,
    aoSalvar: (Perfil) -> Unit,
    aoCancelar: () -> Unit,
) {
    var nome by remember { mutableStateOf(perfil.nome) }
    var icone by remember { mutableStateOf(perfil.avatarIcone) }
    var cor by remember { mutableIntStateOf(perfil.avatarCor) }

    AlertDialog(
        onDismissRequest = aoCancelar,
        title = { Text("Seu perfil") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Como quer ser chamado") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Avatar", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconesHabito.todos.forEach { opcao ->
                        val escolhido = opcao.chave == icone
                        Box(
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .size(40.dp)
                                .background(
                                    color = if (escolhido) {
                                        Color(cor).copy(alpha = 0.16f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .then(
                                    if (escolhido) {
                                        Modifier.border(2.dp, Color(cor), RoundedCornerShape(12.dp))
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { icone = opcao.chave },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = opcao.vetor,
                                contentDescription = opcao.rotulo,
                                tint = if (escolhido) {
                                    Color(cor)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Text("Cor", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CoresHabito.forEach { opcao ->
                        Box(
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .size(32.dp)
                                .background(Color(opcao), CircleShape)
                                .then(
                                    if (opcao == cor) {
                                        Modifier.border(
                                            3.dp,
                                            MaterialTheme.colorScheme.onSurface,
                                            CircleShape,
                                        )
                                    } else {
                                        Modifier
                                    },
                                )
                                .clickable { cor = opcao },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { aoSalvar(Perfil(nome.trim(), icone, cor)) },
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = aoCancelar) { Text("Cancelar") } },
    )
}
