package br.edu.unasp.listaviva.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.unasp.listaviva.BuildConfig
import br.edu.unasp.listaviva.R

/**
 * Duração da fase de "carregamento" (barra enchendo, logo parado) e da fase de
 * "revelação" (logo cresce quando a barra termina). Expostas (não private)
 * porque o NavHost usa a soma das duas para saber quanto tempo, no mínimo,
 * a Splash precisa ficar visível antes de navegar — assim as duas telas nunca
 * saem de sincronia (ver ListaVivaNavHost.MIN_SPLASH_MILLIS).
 */
const val SPLASH_LOADING_MILLIS = 3000
const val SPLASH_REVEAL_MILLIS = 550

private const val LOGO_INITIAL_SCALE = 0.72f

/**
 * Splash inicial (primeira tela do app de fato, ainda antes do Login — a
 * telinha rápida com o ícone que o próprio Android mostra por uma fração de
 * segundo ao abrir o app é do sistema operacional, não desta função).
 *
 * Sequência da animação, pedida para imitar um carregamento de verdade:
 *  1) Logo aparece já no tamanho menor (72%) e uma barra enche da esquerda
 *     para a direita ao longo de SPLASH_LOADING_MILLIS (≈3s).
 *  2) Quando a barra termina, ela desaparece e o logo "cresce" até o tamanho
 *     normal com um leve efeito de mola (EaseOutBack), como se tivesse
 *     acabado de carregar.
 *
 * Quem decide para onde navegar depois disso é o SplashViewModel (RF04).
 */
@Composable
fun SplashScreen() {
    val loading = remember { Animatable(0f) } // 0→1 ao longo de SPLASH_LOADING_MILLIS: enche a barra
    val reveal = remember { Animatable(0f) }  // 0→1 ao longo de SPLASH_REVEAL_MILLIS: "nasce" o logo

    LaunchedEffect(Unit) {
        loading.animateTo(1f, animationSpec = tween(SPLASH_LOADING_MILLIS, easing = LinearEasing))
        reveal.animateTo(1f, animationSpec = tween(SPLASH_REVEAL_MILLIS, easing = EaseOutBack))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_listaviva),
            contentDescription = null,
            modifier = Modifier
                .size(220.dp)
                .graphicsLayer {
                    // EaseOutBack pode passar de 1f por um instante (o "estouro" da mola);
                    // é exatamente esse leve excesso que dá a sensação de "pop" ao crescer.
                    val scale = LOGO_INITIAL_SCALE + (1f - LOGO_INITIAL_SCALE) * reveal.value
                    scaleX = scale
                    scaleY = scale
                }
        )

        Spacer(Modifier.height(36.dp))

        // Barra de carregamento própria (sem depender da API de progresso do
        // Material3, que muda de assinatura entre versões) — some com um fade
        // assim que a fase de carregamento termina e o logo começa a crescer.
        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(MaterialTheme.colorScheme.outline)
                .graphicsLayer { alpha = (1f - reveal.value).coerceIn(0f, 1f) }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(loading.value.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }

        Spacer(Modifier.height(28.dp))

        Text(
            text = "Versão ${BuildConfig.VERSION_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            // Genérico de propósito: o app é um trabalho acadêmico, sem registro
            // de marca ou empresa por trás — ver Diário de IA para o contexto.
            text = "© 2026 ListaViva. Todos os direitos reservados.",
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 11.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}