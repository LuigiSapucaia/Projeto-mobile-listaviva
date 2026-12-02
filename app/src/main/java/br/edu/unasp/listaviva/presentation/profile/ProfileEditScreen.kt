package br.edu.unasp.listaviva.presentation.profile

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.presentation.components.AvatarImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** Reaproveita UpdateProfileUseCase (Fase 11) via o mesmo ProfileViewModel. */
@Composable
fun ProfileEditScreen(viewModel: ProfileViewModel, onSaved: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var photoPath by remember { mutableStateOf<String?>(null) }
    var nameInitialized by remember { mutableStateOf(false) }

    // Só preenche os campos UMA vez com o que já está salvo — depois disso o
    // usuário é quem manda no que aparece nos campos, mesmo que o Flow emita
    // de novo (ex.: assim que a própria foto termina de salvar).
    LaunchedEffect(uiState) {
        val user = (uiState as? ProfileUiState.Content)?.user ?: return@LaunchedEffect
        if (!nameInitialized) {
            name = user.displayName
            photoPath = user.photoUrl
            nameInitialized = true
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val uid = (uiState as? ProfileUiState.Content)?.user?.uid ?: return@rememberLauncherForActivityResult
        scope.launch {
            val savedPath = withContext(Dispatchers.IO) { persistPickedPhoto(context, uri, uid) }
            if (savedPath != null) {
                photoPath = savedPath
                viewModel.onPhotoSelected(savedPath)
            }
        }
    }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Editar perfil", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clickable {
                    pickPhotoLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
        ) {
            AvatarImage(photoPath = photoPath, size = 96.dp)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Trocar foto",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Toque na foto para trocar",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(32.dp))
        OutlinedTextField(name, { name = it }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = { viewModel.onSaveName(name); onSaved() },
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text("Salvar") }
    }
}

/**
 * Copia a foto escolhida pelo Photo Picker (a Uri só é garantida válida
 * durante essa chamada) para um arquivo próprio do app, em armazenamento
 * interno — assim ela continua acessível depois, em qualquer tela, sem
 * precisar guardar permissão de leitura sobre a Uri original.
 */
private fun persistPickedPhoto(context: Context, uri: Uri, uid: String): String? = runCatching {
    val dir = File(context.filesDir, "profile_photos").apply { mkdirs() }
    // Nome com timestamp (não só o uid): o caminho precisa MUDAR a cada troca de
    // foto, senão o AvatarImage (que faz remember(photoPath)) não percebe que o
    // conteúdo do arquivo no disco mudou e continua mostrando a imagem antiga.
    dir.listFiles { file -> file.name.startsWith("profile_${uid}_") }?.forEach { it.delete() }
    val outFile = File(dir, "profile_${uid}_${System.currentTimeMillis()}.jpg")
    context.contentResolver.openInputStream(uri)?.use { input ->
        outFile.outputStream().use { output -> input.copyTo(output) }
    }
    outFile.absolutePath
}.getOrNull()
