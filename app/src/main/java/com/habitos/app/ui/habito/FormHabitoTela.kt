package com.habitos.app.ui.habito

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.habitos.app.data.local.entity.Habito
import com.habitos.app.data.local.entity.TipoHabito
import com.habitos.app.ui.HabitosViewModel
import com.habitos.app.ui.tema.CoresHabito
import com.habitos.app.ui.tema.IconesHabito
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ADIAR_OPCOES = listOf(5, 10, 15, 30, 60)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormHabitoTela(
    vm: HabitosViewModel,
    habitoId: Long?,
    aoVoltar: () -> Unit,
) {
    val estado by vm.estado.collectAsStateWithLifecycle()
    val existente = habitoId?.let { id -> estado.itens.firstOrNull { it.habito.id == id }?.habito }
    val contexto = LocalContext.current

    var nome by remember { mutableStateOf("") }
    var icone by remember { mutableStateOf(IconesHabito.PADRAO) }
    var cor by remember { mutableStateOf(CoresHabito.first()) }
    var tipo by remember { mutableStateOf(TipoHabito.HABITO) }
    var inicioEm by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var custo by remember { mutableStateOf("") }
    var dias by remember { mutableStateOf(Habito.TODOS_OS_DIAS) }
    var lembrete by remember { mutableStateOf(false) }
    var hora by remember { mutableStateOf(8) }
    var minuto by remember { mutableStateOf(0) }
    var persistente by remember { mutableStateOf(false) }
    var vibrar by remember { mutableStateOf(true) }
    var somUri by remember { mutableStateOf<String?>(null) }
    var adiar by remember { mutableStateOf(10) }

    var carregado by remember { mutableStateOf(habitoId == null) }
    var mostrarHorario by remember { mutableStateOf(false) }
    var mostrarData by remember { mutableStateOf(false) }
    var confirmarExclusao by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existente?.id) {
        val h = existente
        if (h != null && !carregado) {
            nome = h.nome
            icone = h.icone
            cor = h.cor
            dias = if (h.diasSemana == 0) Habito.TODOS_OS_DIAS else h.diasSemana
            tipo = h.tipo
            inicioEm = h.inicioEfetivo
            custo = h.custoPorDia?.toString().orEmpty()
            lembrete = h.lembreteAtivo
            hora = h.lembreteHora
            minuto = h.lembreteMinuto
            persistente = h.persistente
            vibrar = h.vibrar
            somUri = h.somUri
            adiar = h.adiarMinutos
            carregado = true
        }
    }

    fun montar() = Habito(
        id = existente?.id ?: 0L,
        nome = nome.trim().ifBlank { "Hábito" },
        icone = icone,
        cor = cor,
        diasSemana = if (tipo == TipoHabito.ABSTINENCIA) Habito.TODOS_OS_DIAS else dias,
        tipo = tipo,
        inicioEm = inicioEm,
        custoPorDia = custo.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 },
        lembreteAtivo = lembrete,
        lembreteHora = hora,
        lembreteMinuto = minuto,
        persistente = persistente,
        somUri = somUri,
        vibrar = vibrar,
        adiarMinutos = adiar,
        criadoEm = existente?.criadoEm ?: System.currentTimeMillis(),
    )

    val seletorDeSom = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val dados = resultado.data
            val escolhido = dados?.let {
                IntentCompat.getParcelableExtra(
                    it,
                    RingtoneManager.EXTRA_RINGTONE_PICKED_URI,
                    Uri::class.java,
                )
            }
            // Nenhum URI = o usuário escolheu "Silencioso".
            somUri = escolhido?.toString() ?: Habito.SILENCIO
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (habitoId == null) "Novo hábito" else "Editar hábito") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (existente != null) {
                        IconButton(onClick = { confirmarExclusao = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir")
                        }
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
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (existente == null) {
                Column {
                    Rotulo("O que você quer acompanhar")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = tipo == TipoHabito.HABITO,
                            onClick = { tipo = TipoHabito.HABITO },
                            label = { Text("Fazer todo dia") },
                        )
                        FilterChip(
                            selected = tipo == TipoHabito.ABSTINENCIA,
                            onClick = { tipo = TipoHabito.ABSTINENCIA },
                            label = { Text("Ficar sem") },
                        )
                    }
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = if (tipo == TipoHabito.ABSTINENCIA) {
                            "Conta o tempo desde que você parou — fumar, beber, apostar. " +
                                "Em vez de marcar o dia, você só registra se recair."
                        } else {
                            "Marcado dia a dia, com sequência de dias seguidos."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = nome,
                onValueChange = { nome = it; erro = null },
                label = { Text("Nome do hábito") },
                placeholder = { Text("Beber 2 litros de água") },
                singleLine = true,
                isError = erro != null,
                supportingText = erro?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )

            Column {
                Rotulo("Ícone")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconesHabito.todos.forEach { opcao ->
                        val escolhido = opcao.chave == icone
                        Box(
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .size(44.dp)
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
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            Column {
                Rotulo("Cor")
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CoresHabito.forEach { opcao ->
                        val escolhida = opcao == cor
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(opcao), CircleShape)
                                .then(
                                    if (escolhida) {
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

            if (tipo == TipoHabito.HABITO) Column {
                Rotulo("Dias da semana")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Habito.DIAS_ORDENADOS.forEach { dia ->
                        val mascara = Habito.mascara(dia)
                        val marcado = (dias and mascara) != 0
                        FilterChip(
                            selected = marcado,
                            onClick = {
                                val novo = dias xor mascara
                                // Nunca deixar o hábito sem nenhum dia.
                                if (novo != 0) dias = novo
                            },
                            label = { Text(Habito.sigla(dia)) },
                        )
                    }
                }
                Spacer(Modifier.size(6.dp))
                Text(
                    text = if (dias == Habito.TODOS_OS_DIAS) {
                        "Todo dia. A sequência conta dia a dia."
                    } else {
                        "A sequência pula os dias em que o hábito não vale."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (tipo == TipoHabito.ABSTINENCIA) {
                Column {
                    Rotulo("Desde quando")
                    OutlinedButton(onClick = { mostrarData = true }) {
                        Text(dataFormatada(inicioEm))
                    }
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = "A contagem corre a partir daí. Ajuste se você já tinha parado " +
                            "antes de instalar o app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedTextField(
                    value = custo,
                    onValueChange = { novo ->
                        custo = novo.filter { it.isDigit() || it == ',' || it == '.' }
                    },
                    label = { Text("Quanto gastava por dia") },
                    placeholder = { Text("15,00") },
                    prefix = { Text("R$ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = { Text("Opcional. Se informar, o app mostra o quanto você já economizou.") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            HorizontalDivider()

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Linha(
                    titulo = "Lembrete",
                    descricao = "Notificação no horário escolhido, nos dias do hábito.",
                ) {
                    Switch(checked = lembrete, onCheckedChange = { lembrete = it })
                }

                if (lembrete) {
                    OutlinedButton(onClick = { mostrarHorario = true }) {
                        Text("Horário: %02d:%02d".format(hora, minuto))
                    }

                    OutlinedButton(
                        onClick = {
                            val atual = somUri
                                ?.takeIf { it != Habito.SILENCIO }
                                ?.let { Uri.parse(it) }
                            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                                .putExtra(
                                    RingtoneManager.EXTRA_RINGTONE_TYPE,
                                    RingtoneManager.TYPE_NOTIFICATION,
                                )
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Som do lembrete")
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, atual)
                            seletorDeSom.launch(intent)
                        },
                    ) {
                        Text("Som: ${nomeDoSom(contexto, somUri)}")
                    }

                    Linha(
                        titulo = "Vibrar",
                        descricao = "Vibra junto com o som.",
                    ) {
                        Switch(checked = vibrar, onCheckedChange = { vibrar = it })
                    }

                    Linha(
                        titulo = "Notificação persistente",
                        descricao = "Fica fixa na barra até você marcar o hábito.",
                    ) {
                        Switch(checked = persistente, onCheckedChange = { persistente = it })
                    }

                    Column {
                        Rotulo("Botão \"Adiar\" da notificação")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ADIAR_OPCOES.forEach { minutos ->
                                FilterChip(
                                    selected = adiar == minutos,
                                    onClick = { adiar = minutos },
                                    label = { Text("$minutos min") },
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { vm.testarLembrete(montar()) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Testar lembrete agora")
                    }

                    Text(
                        text = "O teste usa exatamente esta configuração. Se nada aparecer, " +
                            "o aviso na tela Hoje mostra o que o sistema está bloqueando.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Button(
                onClick = {
                    if (nome.isBlank()) {
                        erro = "Informe o nome do hábito."
                    } else {
                        vm.salvar(montar())
                        aoVoltar()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Salvar")
            }
        }
    }

    if (mostrarHorario) {
        val seletor = rememberTimePickerState(
            initialHour = hora,
            initialMinute = minuto,
            is24Hour = true,
        )
        AlertDialog(
            onDismissRequest = { mostrarHorario = false },
            title = { Text("Horário do lembrete") },
            text = { TimePicker(state = seletor) },
            confirmButton = {
                TextButton(onClick = {
                    hora = seletor.hour
                    minuto = seletor.minute
                    mostrarHorario = false
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarHorario = false }) { Text("Cancelar") }
            },
        )
    }

    if (mostrarData) {
        val estadoData = rememberDatePickerState(initialSelectedDateMillis = inicioEm)
        DatePickerDialog(
            onDismissRequest = { mostrarData = false },
            confirmButton = {
                TextButton(onClick = {
                    // O DatePicker devolve meia-noite em UTC; o horário fica o de agora.
                    estadoData.selectedDateMillis?.let { millis ->
                        val dia = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        inicioEm = dia.atTime(LocalTime.now())
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
                            .toEpochMilli()
                    }
                    mostrarData = false
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarData = false }) { Text("Cancelar") }
            },
        ) {
            DatePicker(state = estadoData)
        }
    }

    if (confirmarExclusao && existente != null) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir hábito") },
            text = { Text("O histórico de \"${existente.nome}\" também será apagado.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.excluir(existente)
                    confirmarExclusao = false
                    aoVoltar()
                }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun Linha(
    titulo: String,
    descricao: String,
    controle: @Composable () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall)
            Text(
                text = descricao,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        controle()
    }
}

@Composable
private fun Rotulo(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

private val FORMATO_DATA: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm", Locale.forLanguageTag("pt-BR"))

private fun dataFormatada(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(FORMATO_DATA)

private fun nomeDoSom(contexto: android.content.Context, uri: String?): String = when (uri) {
    null -> "padrão do sistema"
    Habito.SILENCIO -> "silencioso"
    else -> runCatching {
        RingtoneManager.getRingtone(contexto, Uri.parse(uri))?.getTitle(contexto)
    }.getOrNull() ?: "personalizado"
}
