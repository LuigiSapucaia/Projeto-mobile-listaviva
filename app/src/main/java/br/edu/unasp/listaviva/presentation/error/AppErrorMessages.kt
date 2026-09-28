package br.edu.unasp.listaviva.presentation.error

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import br.edu.unasp.listaviva.R
import br.edu.unasp.listaviva.core.AppError

/**
 * Único ponto do app onde AppError vira texto em português (RNF12).
 * Uma tela nunca monta essa frase na mão.
 */
@Composable
fun AppError.toMessage(): String = when (this) {
    AppError.Network -> stringResource(R.string.error_network)
    AppError.Timeout -> stringResource(R.string.error_timeout)
    is AppError.Server -> stringResource(R.string.error_server)
    AppError.InvalidResponse -> stringResource(R.string.error_invalid_response)
    AppError.Database -> stringResource(R.string.error_database)
    is AppError.Auth -> when (reason) {
        "invalid_credentials" -> stringResource(R.string.error_auth_invalid_credentials)
        "email_already_in_use" -> stringResource(R.string.error_auth_email_in_use)
        "weak_password" -> stringResource(R.string.error_auth_weak_password)
        "user_not_found" -> stringResource(R.string.error_auth_user_not_found)
        else -> stringResource(R.string.error_auth_unknown)
    }
    is AppError.Validation -> when ("${field}_${reason}") {
        "name_invalid_length" -> stringResource(R.string.error_validation_name_length)
        "quantity_out_of_range" -> stringResource(R.string.error_validation_quantity)
        "name_duplicate" -> stringResource(R.string.error_validation_category_duplicate)
        else -> stringResource(R.string.error_validation_generic)
    }
    AppError.Unknown -> stringResource(R.string.error_unknown)
}
