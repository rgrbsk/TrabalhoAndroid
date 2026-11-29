package com.habitos.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.habitos.app.data.repository.Perfil
import com.habitos.app.ui.tema.IconesHabito

@Composable
fun Avatar(
    perfil: Perfil,
    modifier: Modifier = Modifier,
    tamanho: Dp = 40.dp,
) {
    val cor = Color(perfil.avatarCor)
    Box(
        modifier = modifier
            .size(tamanho)
            .background(cor.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = IconesHabito.vetorDe(perfil.avatarIcone),
            contentDescription = "Avatar de ${perfil.nomeExibido}",
            tint = cor,
            modifier = Modifier.size(tamanho * 0.55f),
        )
    }
}
