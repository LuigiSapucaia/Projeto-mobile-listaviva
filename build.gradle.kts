// ------------------------------------------------------------------
// CONFIGURAÇÃO DE ROOT — build.gradle.kts (nível do projeto)
// Só declara os plugins (apply false); quem aplica de fato é o
// build.gradle.kts do módulo app.
// ------------------------------------------------------------------
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.services) apply false
}
