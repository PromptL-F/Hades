package com.ludwin.lumen.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Degradado aurora para fondos: violeta → rosa → naranja. */
val AuroraBrush: Brush
    get() = Brush.linearGradient(
        listOf(
            GlowViolet.copy(alpha = 0.55f),
            GlowPink.copy(alpha = 0.40f),
            GlowOrange.copy(alpha = 0.30f)
        )
    )

/** Borde iridiscente del cristal. */
val GlassBorderBrush: Brush
    get() = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = 0.55f),
            GlowBlue.copy(alpha = 0.35f),
            GlowPink.copy(alpha = 0.35f),
            Color.White.copy(alpha = 0.20f)
        )
    )

/**
 * Cristal con una forma cualquiera: relleno blanco translúcido y borde iridiscente de 1 dp.
 * Compose no tiene desenfoque de fondo (backdrop blur) nativo; esto simula el cristal con
 * transparencia y degradado, y funciona desde API 24.
 */
fun Modifier.glass(shape: Shape): Modifier = this
    .clip(shape)
    .background(
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.08f))
        ),
        shape
    )
    .border(BorderStroke(1.dp, GlassBorderBrush), shape)

/** Cristal con las cuatro esquinas redondeadas. */
fun Modifier.glass(corner: Dp = 24.dp): Modifier = glass(RoundedCornerShape(corner))

/** Contenedor de cristal listo para usar. */
@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.glass(corner)) { content() }
}
