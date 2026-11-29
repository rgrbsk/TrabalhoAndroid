package com.habitos.app.ui

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.habitos.app.notificacoes.Notificacoes
import com.habitos.app.ui.estatisticas.EstatisticasTela
import com.habitos.app.ui.habito.DetalheHabitoTela
import com.habitos.app.ui.habito.FormHabitoTela
import com.habitos.app.ui.hoje.HojeTela
import com.habitos.app.ui.perfil.PerfilTela
import com.habitos.app.ui.tema.TemaHabitos

private data class Aba(val rota: String, val titulo: String, val icone: ImageVector)

private val ABAS = listOf(
    Aba("hoje", "Hoje", Icons.Default.CheckCircle),
    Aba("estatisticas", "Estatísticas", Icons.Default.BarChart),
    Aba("perfil", "Perfil", Icons.Default.Person),
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val pedirPermissao = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { /* O usuário decide; o diagnóstico na tela Hoje cobre a recusa. */ }

        setContent {
            TemaHabitos {
                val vm: HabitosViewModel = viewModel(factory = HabitosViewModel.Factory)
                val contexto = LocalContext.current
                val avisos = remember { SnackbarHostState() }
                val aviso by vm.aviso.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !Notificacoes.temPermissao(contexto)
                    ) {
                        pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    vm.reagendarLembretes()
                }

                // Voltar dos Ajustes do sistema precisa reavaliar o que está bloqueado.
                LifecycleResumeEffect(Unit) {
                    vm.conferirLembretes()
                    onPauseOrDispose { }
                }

                LaunchedEffect(aviso) {
                    aviso?.let {
                        avisos.showSnackbar(it)
                        vm.avisoLido()
                    }
                }

                val navegacao = rememberNavController()
                val pilha by navegacao.currentBackStackEntryAsState()
                val rotaAtual = pilha?.destination?.route

                Scaffold(
                    snackbarHost = { SnackbarHost(avisos) },
                    bottomBar = {
                        if (ABAS.any { it.rota == rotaAtual }) {
                            BarraDeAbas(navegacao = navegacao, rotaAtual = rotaAtual)
                        }
                    },
                ) { espaco ->
                    NavHost(
                        navController = navegacao,
                        startDestination = "hoje",
                        modifier = Modifier.padding(bottom = espaco.calculateBottomPadding()),
                    ) {
                        composable("hoje") {
                            HojeTela(
                                vm = vm,
                                aoNovo = { navegacao.navigate("form") },
                                aoAbrir = { id -> navegacao.navigate("detalhe/$id") },
                                aoPerfil = { navegacao.navigate("perfil") { launchSingleTop = true } },
                            )
                        }
                        composable("estatisticas") {
                            EstatisticasTela(vm = vm)
                        }
                        composable("perfil") {
                            PerfilTela(vm = vm)
                        }
                        composable("form") {
                            FormHabitoTela(
                                vm = vm,
                                habitoId = null,
                                aoVoltar = { navegacao.popBackStack() },
                            )
                        }
                        composable("form/{id}") { entrada ->
                            val id = entrada.arguments?.getString("id")?.toLongOrNull()
                            FormHabitoTela(
                                vm = vm,
                                habitoId = id,
                                aoVoltar = { navegacao.popBackStack() },
                            )
                        }
                        composable("detalhe/{id}") { entrada ->
                            val id = entrada.arguments?.getString("id")?.toLongOrNull() ?: 0L
                            DetalheHabitoTela(
                                vm = vm,
                                habitoId = id,
                                aoEditar = { navegacao.navigate("form/$id") },
                                aoVoltar = { navegacao.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraDeAbas(navegacao: NavHostController, rotaAtual: String?) {
    NavigationBar {
        ABAS.forEach { aba ->
            NavigationBarItem(
                selected = rotaAtual == aba.rota,
                onClick = {
                    if (rotaAtual != aba.rota) {
                        navegacao.navigate(aba.rota) {
                            popUpTo("hoje") { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                icon = { Icon(aba.icone, contentDescription = aba.titulo) },
                label = { Text(aba.titulo) },
            )
        }
    }
}
