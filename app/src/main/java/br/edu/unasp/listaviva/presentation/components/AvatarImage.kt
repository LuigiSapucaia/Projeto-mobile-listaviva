package br.edu.unasp.listaviva.presentation.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Avatar circular do perfil: mostra a foto escolhida pela pessoa (um arquivo
 * local, copiado para o armazenamento do app — ver ProfileEditScreen) ou,
 * na ausência de uma, um ícone de pessoa genérico sobre a cor do usuário.
 *
 * Decodifica o arquivo direto com BitmapFactory (sem Coil) porque é sempre
 * um arquivo local pequeno já salvo pelo próprio app — não precisa de cache
 * nem de carregamento assíncrono de verdade.
 */
@Composable
fun AvatarImage(
    photoPath: String?,
    size: Dp = 72.dp,
    modifier: Modifier = Modifier
) {
    val bitmap: ImageBitmap? = remember(photoPath) {
        photoPath?.let {
            runCatching { BitmapFactory.decodeFile(it)?.asImageBitmap() }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Foto de perfil",
                modifier = Modifier.size(size).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = "Sem foto de perfil",
                modifier = Modifier.size(size * 0.55f),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
