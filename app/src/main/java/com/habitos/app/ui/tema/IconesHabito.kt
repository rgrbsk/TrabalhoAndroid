package com.habitos.app.ui.tema

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SmokeFree
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * O banco guarda a [chave], nunca o desenho: assim o ícone pode mudar de
 * biblioteca sem migrar dados, e uma chave desconhecida cai no padrão.
 */
data class IconeHabito(
    val chave: String,
    val rotulo: String,
    val vetor: ImageVector,
)

object IconesHabito {

    const val PADRAO = "check"

    val todos: List<IconeHabito> = listOf(
        IconeHabito("agua", "Água", Icons.Default.WaterDrop),
        IconeHabito("leitura", "Leitura", Icons.AutoMirrored.Filled.MenuBook),
        IconeHabito("treino", "Treino", Icons.Default.FitnessCenter),
        IconeHabito("corrida", "Corrida", Icons.Default.DirectionsRun),
        IconeHabito("bicicleta", "Bicicleta", Icons.Default.DirectionsBike),
        IconeHabito("meditacao", "Meditação", Icons.Default.SelfImprovement),
        IconeHabito("alimentacao", "Alimentação", Icons.Default.Restaurant),
        IconeHabito("sono", "Sono", Icons.Default.Bedtime),
        IconeHabito("remedio", "Remédio", Icons.Default.Medication),
        IconeHabito("estudo", "Estudo", Icons.Default.School),
        IconeHabito("escrita", "Escrita", Icons.Default.Edit),
        IconeHabito("musica", "Música", Icons.Default.MusicNote),
        IconeHabito("arte", "Arte", Icons.Default.Brush),
        IconeHabito("semFumo", "Sem fumo", Icons.Default.SmokeFree),
        IconeHabito("financas", "Finanças", Icons.Default.Savings),
        IconeHabito(PADRAO, "Geral", Icons.Default.CheckCircle),
    )

    private val porChave: Map<String, IconeHabito> = todos.associateBy { it.chave }

    fun de(chave: String): IconeHabito = porChave[chave] ?: porChave.getValue(PADRAO)

    fun vetorDe(chave: String): ImageVector = de(chave).vetor
}
