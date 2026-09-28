package br.edu.unasp.listaviva.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import br.edu.unasp.listaviva.presentation.error.toMessage

/** Mesma estrutura do Login (RF01/RN13/RN15), com o campo "Nome" a mais. */
@Composable
fun RegisterScreen(viewModel: AuthViewModel, onNavigateBack: () -> Unit) {
    val uiState by viewModel.uiState.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val isLoading = uiState is AuthUiState.Loading

    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Criar conta", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(name, { name = it }, label = { Text("Nome") }, modifier = Modifier.fillMaxWidth(), enabled = !isLoading)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(email, { email = it }, label = { Text("E-mail") }, modifier = Modifier.fillMaxWidth(), enabled = !isLoading)
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            password, { password = it }, label = { Text("Senha") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(), enabled = !isLoading
        )

        (uiState as? AuthUiState.Error)?.let {
            Spacer(Modifier.height(8.dp))
            Text(it.error.toMessage(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { viewModel.onRegister(name, email, password) },
            enabled = !isLoading, modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp)) else Text("Criar conta") }

        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onNavigateBack) { Text("Já tenho conta") }
    }
}
