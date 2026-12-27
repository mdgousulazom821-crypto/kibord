package com.codepotro.borno.feature.ime.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.roundToInt

enum class FlickDir(val dx: Int, val dy: Int) { CENTER(0, 0), UP(0, -1), RIGHT(1, 0), DOWN(0, 1), LEFT(-1, 0) }

/** label = shown on the card, input = what is typed into the phonetic engine. */
data class FlickItem(val label: String, val input: String)

private fun f(label: String, input: String) = FlickItem(label, input)

private fun cards(
    up: FlickItem? = null, right: FlickItem? = null,
    down: FlickItem? = null, left: FlickItem? = null
): Map<FlickDir, FlickItem> = buildMap {
    up?.let { put(FlickDir.UP, it) }
    right?.let { put(FlickDir.RIGHT, it) }
    down?.let { put(FlickDir.DOWN, it) }
    left?.let { put(FlickDir.LEFT, it) }
}

/** Borno/Avro phonetic mapping. Edit here to change the cards. */
val phoneticFlickCards: Map<String, Map<FlickDir, FlickItem>> = mapOf(
    "q" to cards(down = f("১", "1")),
    "w" to cards(down = f("২", "2")),
    "e" to cards(down = f("৩", "3")),
    "r" to cards(up = f("ড়", "R"), down = f("৪", "4"), left = f("ঢ়", "Rh")),
    "t" to cards(f("ট", "T"), f("থ", "th"), f("৫", "5"), f("ঠ", "Th")),
    "y" to cards(down = f("৬", "6")),
    "u" to cards(up = f("ঊ ূ", "U"), down = f("৭", "7")),
    "i" to cards(up = f("ঈ ী", "I"), down = f("৮", "8")),
    "o" to cards(up = f("ও ো", "O"), down = f("৯", "9")),
    "p" to cards(right = f("ফ", "ph"), down = f("০", "0")),
    "d" to cards(f("ড", "D"), f("ধ", "dh"), f("ৎ", "t``"), f("ঢ", "Dh")),
    "n" to cards(f("ণ", "N"), f("ঙ", "Ng"), f("ং", "ng"), f("ঞ", "NG")),
    "s" to cards(right = f("শ", "sh"), left = f("ষ", "Sh")),
    "k" to cards(right = f("খ", "kh")),
    "g" to cards(right = f("ঘ", "gh")),
    "c" to cards(right = f("ছ", "ch")),
    "j" to cards(right = f("ঝ", "jh")),
    "b" to cards(right = f("ভ", "bh"))
)

fun flickDirection(dx: Float, dy: Float, deadZone: Float): FlickDir = when {
    maxOf(abs(dx), abs(dy)) < deadZone -> FlickDir.CENTER
    abs(dx) > abs(dy) -> if (dx > 0) FlickDir.RIGHT else FlickDir.LEFT
    else -> if (dy > 0) FlickDir.DOWN else FlickDir.UP
}

@Composable
fun FlickCardOverlay(
    items: Map<FlickDir, FlickItem>,
    centerLabel: String,
    selected: FlickDir,
    keyCoords: LayoutCoordinates?,
    background: Color,
    foreground: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val scale = remember { Animatable(0.7f) }
    LaunchedEffect(Unit) { scale.animateTo(1f, tween(90)) }
    val size = 46.dp
    val step = 48.dp

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .offset {
                // keep the whole cross inside the keyboard window
                val c = keyCoords?.takeIf { it.isAttached } ?: return@offset IntOffset.Zero
                val half = (step + size / 2).toPx()
                val pos = c.positionInRoot()
                val root = c.findRootCoordinates().size
                val cx = pos.x + c.size.width / 2f
                val cy = pos.y + c.size.height / 2f
                val x = cx.coerceIn(half, maxOf(half, root.width - half)) - cx
                val y = cy.coerceIn(half, maxOf(half, root.height - half)) - cy
                IntOffset(x.roundToInt(), y.roundToInt())
            }
            .requiredSize(step * 2 + size)
            .graphicsLayer { scaleX = scale.value; scaleY = scale.value }
    ) {
        FlickDir.entries.forEach { dir ->
            val label = if (dir == FlickDir.CENTER) centerLabel else items[dir]?.label ?: return@forEach
            val active = dir == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(step * dir.dx, step * dir.dy)
                    .requiredSize(size)
                    .shadow(4.dp, RoundedCornerShape(10.dp))
                    .background(if (active) accent else background, RoundedCornerShape(10.dp))
            ) {
                BasicText(label, style = TextStyle(color = if (active) background else foreground, fontSize = 21.sp))
            }
        }
    }
}
