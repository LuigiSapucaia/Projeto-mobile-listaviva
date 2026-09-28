package br.edu.unasp.listaviva.presentation.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

/**
 * Helper de UI (Fase 2/14): usa o Credential Manager, que exige um
 * Context de Activity — por isso vive em presentation, não em domain
 * nem em data. Devolve só o idToken; quem faz a autenticação de fato é
 * o AuthViewModel/SignInWithGoogleUseCase.
 *
 * CONFIGURAÇÃO NECESSÁRIA (ver README.md):
 * troque SEU_WEB_CLIENT_ID_AQUI pelo "Web client ID" (tipo OAuth 2.0)
 * gerado pelo Firebase/Google Cloud Console para este projeto.
 */
object GoogleSignInHelper {

    private const val WEB_CLIENT_ID = "139621419748-j90dpo3uhl8h1ktmj072f1v0igpprc0c.apps.googleusercontent.com"

    suspend fun requestIdToken(context: Context): String? {
        val option = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(WEB_CLIENT_ID)
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        return try {
            val result = CredentialManager.create(context).getCredential(context, request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            googleIdTokenCredential.idToken
        } catch (e: GetCredentialException) {
            // Usuário cancelou o seletor de contas, ou nenhuma conta Google
            // disponível — não é um AppError de rede/servidor, é ausência
            // de escolha do usuário; a tela simplesmente não avança.
            null
        }
    }
}
