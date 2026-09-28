package br.edu.unasp.listaviva.data.auth

import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import org.junit.Assert.assertEquals
import org.junit.Test

/** Unitário puro: usa só as classes de exceção do SDK do Firebase, sem chamar rede. */
class AuthErrorMapperTest {

    @Test
    fun `senha errada mapeia para invalid_credentials`() {
        val e = FirebaseAuthInvalidCredentialsException("code", "msg")
        assertEquals("invalid_credentials", e.toAuthReason())
    }

    @Test
    fun `email ja usado mapeia para email_already_in_use`() {
        val e = FirebaseAuthUserCollisionException("code", "msg")
        assertEquals("email_already_in_use", e.toAuthReason())
    }

    @Test
    fun `senha fraca mapeia para weak_password`() {
        val e = FirebaseAuthWeakPasswordException("code", "msg", "reason")
        assertEquals("weak_password", e.toAuthReason())
    }

    @Test
    fun `excecao desconhecida mapeia para unknown, nunca quebra`() {
        assertEquals("unknown", Exception("qualquer coisa").toAuthReason())
    }
}
