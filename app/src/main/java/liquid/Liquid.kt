package liquid

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlin.math.*

fun Modifier.lens(g: Float) = graphicsLayer(scaleX = 1f + 0.3f * g, scaleY = 1f + 0.45f * g)
    .background(Color.White.copy(0.12f * g), CircleShape)
    .border(1.5.dp, Brush.sweepGradient(listOf(Color.Cyan, Color.Blue, Color.Magenta,
        Color.Red, Color.Yellow, Color.Cyan).map { it.copy(0.7f * g) }), CircleShape)

@Composable
fun LiquidSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    thumbContent: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    colors: Any? = null
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    var moving by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf(checked) }
    LaunchedEffect(checked) {
        if (last != checked) { last = checked; moving = true; delay(250) }
        moving = false
    }
    val g by animateFloatAsState(if (pressed || moving) 1f else 0f)
    val x by animateDpAsState(if (checked) 23.dp else 2.dp, spring(0.7f, 300f))
    val track by animateColorAsState(if (checked) Color(0xFF30D158) else Color(0xFF39393D))
    Box(modifier.size(64.dp, 28.dp).alpha(if (enabled) 1f else 0.4f)
        .toggleable(checked, source, null, enabled) { onCheckedChange?.invoke(it) }) {
        Box(Modifier.matchParentSize().background(track, CircleShape))
        Box(Modifier.align(Alignment.CenterStart).offset(x = x).size(39.dp, 24.dp)
            .lens(g).background(Color.White.copy(1f - 0.85f * g), CircleShape))
    }
}

@Composable
fun LiquidTabBar(labels: List<String>, icons: List<ImageVector>,
                 selected: Int, onSelect: (Int) -> Unit) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val select by rememberUpdatedState(onSelect)
    val pos by animateFloatAsState(drag ?: selected.toFloat(), spring(0.75f, 300f))
    val g by animateFloatAsState(if (drag != null || abs(pos - selected) > 0.05f) 1f else 0f)
    BoxWithConstraints(Modifier.padding(16.dp).fillMaxWidth().height(64.dp)
        .background(Color(0xF0161618), CircleShape)
        .border(1.dp, Color.White.copy(0.18f), CircleShape)
        .padding(4.dp)
        .pointerInput(labels.size) {
            fun at(x: Float) = (x / size.width * labels.size - 0.5f)
                .coerceIn(0f, labels.size - 1f)
            detectHorizontalDragGestures(
                onDragEnd = { drag?.let { select(it.roundToInt()) }; drag = null },
                onDragCancel = { drag = null }
            ) { change, _ -> drag = at(change.position.x) }
        }) {
        val w = maxWidth / labels.size
        Row(Modifier.fillMaxSize()) {
            labels.forEachIndexed { i, label ->
                val tint = if (i == pos.roundToInt()) Color(0xFFFF9F0A) else Color.White
                Column(Modifier.weight(1f).fillMaxHeight().clickable { select(i) },
                    Arrangement.Center, Alignment.CenterHorizontally) {
                    Icon(icons[i], label, tint = tint)
                    Text(label, color = tint, fontSize = 11.sp, maxLines = 1)
                }
            }
        }
        Box(Modifier.offset(x = w * pos).width(w).fillMaxHeight()
            .lens(g).background(Color.White.copy(0.1f * (1f - g)), CircleShape))
    }
}
