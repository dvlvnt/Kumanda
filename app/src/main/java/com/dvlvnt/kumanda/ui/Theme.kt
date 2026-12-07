package com.dvlvnt.kumanda.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.rememberUpdatedState
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dvlvnt.kumanda.R

/** Eski bir Alman radyosundan esinlenen palet: beton gri gövde, beyaz tuşlar, turuncu OK. */
object K {
    val Body = Color(0xFFE4E5E0)
    val Panel = Color(0xFFF2F2EE)
    val Key = Color(0xFFFBFBF9)
    val KeyEdge = Color(0xFFC9CBC4)
    val Dark = Color(0xFF25262A)
    val DarkEdge = Color(0xFF0E0F11)
    val Pad = Color(0xFF2E3034)
    val Ink = Color(0xFF1C1D1F)
    val Soft = Color(0xFF6C6F69)
    val Orange = Color(0xFFF26A1B)
    val OrangeEdge = Color(0xFFB84A0C)
    val Green = Color(0xFF3FA66B)
    val Red = Color(0xFFD9453B)
}

val Manrope = FontFamily(
    Font(R.font.manrope_500, FontWeight.Medium),
    Font(R.font.manrope_600, FontWeight.SemiBold),
    Font(R.font.manrope_700, FontWeight.Bold),
    Font(R.font.manrope_800, FontWeight.ExtraBold),
)

object T {
    val title = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, lineHeight = 32.sp, color = K.Ink, letterSpacing = (-0.5).sp)
    val h = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 22.sp, color = K.Ink)
    val body = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp, color = K.Ink)
    val bodyB = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp, color = K.Ink)
    val small = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 17.sp, color = K.Soft)
    val key = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 14.sp, color = K.Soft)
}

@Composable
fun KTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(
        primary = K.Orange, onPrimary = Color.White, background = K.Body, surface = K.Panel, onSurface = K.Ink,
        surfaceContainerLow = K.Panel, surfaceContainer = K.Panel, surfaceContainerHigh = K.Panel, outline = K.KeyEdge,
    ),
    typography = Typography(bodyLarge = T.body, bodyMedium = T.body, labelLarge = T.bodyB),
    content = content,
)

enum class Tone { LIGHT, DARK, ORANGE, GREEN, RED }

/**
 * Fiziksel tuş: altında ince bir kenar, basınca içine iner, telefon hafifçe titrer.
 */
@Composable
fun KeyCap(
    modifier: Modifier = Modifier,
    tone: Tone = Tone.LIGHT,
    shape: Shape = RoundedCornerShape(18.dp),
    desc: String? = null,
    repeat: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val push by animateFloatAsState(if (pressed) 1f else 0f, spring(dampingRatio = 0.6f, stiffness = 1400f), label = "k")
    val haptic = LocalHapticFeedback.current
    val (face, edge) = when (tone) {
        Tone.LIGHT -> K.Key to K.KeyEdge
        Tone.DARK -> K.Dark to K.DarkEdge
        Tone.ORANGE -> K.Orange to K.OrangeEdge
        Tone.GREEN -> K.Green to Color(0xFF2A7A4D)
        Tone.RED -> K.Red to Color(0xFF9E2D25)
    }
    val depth = 4.dp
    Box(
        modifier
            .drawBehind {
                val r = when (shape) { CircleShape -> size.minDimension / 2; else -> 18.dp.toPx() }
                drawRoundRect(Color.Black.copy(alpha = 0.10f), topLeft = Offset(0f, depth.toPx() + 3.dp.toPx()), size = size, cornerRadius = CornerRadius(r))
                drawRoundRect(edge, topLeft = Offset(0f, depth.toPx()), size = size, cornerRadius = CornerRadius(r))
            }
            .graphicsLayer { translationY = push * depth.toPx() }
            .clip(shape)
            .background(face)
            .then(
                if (repeat) Modifier.holdRepeat(src) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() }
                    .semantics { role = Role.Button; onClick(desc) { onClick(); true } }
                else Modifier.clickable(src, null, role = Role.Button, onClickLabel = desc) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick()
                }
            ),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
fun IconKey(
    icon: ImageVector,
    desc: String,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.LIGHT,
    label: String? = null,
    shape: Shape = RoundedCornerShape(18.dp),
    repeat: Boolean = false,
    onClick: () -> Unit,
) {
    KeyCap(modifier, tone, shape, desc, repeat = repeat, onClick = onClick) {
        val tint = when (tone) { Tone.LIGHT -> K.Ink; else -> Color.White }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, desc, tint = tint, modifier = Modifier.size(24.dp))
            if (label != null) {
                Spacer(Modifier.height(2.dp))
                Text(label, style = T.key.copy(color = if (tone == Tone.LIGHT) K.Soft else Color.White.copy(alpha = 0.8f)))
            }
        }
    }
}

@Composable
fun Dot(color: Color, size: Dp = 8.dp) = Box(Modifier.size(size).clip(CircleShape).background(color))

/**
 * Basılı tutunca tekrar eder: dokununca bir kez, [first] ms sonra her [every] ms'de bir daha.
 * Parmak kalkınca ya da kayınca durur.
 */
@Composable
fun Modifier.holdRepeat(src: MutableInteractionSource? = null, first: Long = 400, every: Long = 110, onTick: () -> Unit): Modifier {
    val tick by rememberUpdatedState(onTick)
    return pointerInput(first, every) {
        coroutineScope {
            val scope = this
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                val press = PressInteraction.Press(down.position)
                src?.let { s -> scope.launch { s.emit(press) } }
                tick()
                val job = scope.launch { delay(first); while (true) { tick(); delay(every) } }
                waitForUpOrCancellation()
                job.cancel()
                src?.let { s -> scope.launch { s.emit(PressInteraction.Release(press)) } }
            }
        }
    }
}
