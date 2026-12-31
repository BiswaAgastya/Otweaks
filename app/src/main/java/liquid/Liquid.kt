package liquid

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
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

private const val GLASS = """
uniform shader content;
uniform float2 mid;
uniform float2 ext;
uniform float g;
half4 main(float2 p) {
    float2 d = p - mid;
    float r = ext.y;
    float s = length(float2(max(abs(d.x) - (ext.x - r), 0.0), d.y)) - r;
    if (s > 0.0 || g < 0.01) return content.eval(p);
    float e = smoothstep(-r * 0.6, 0.0, s);
    float2 q = mid + d * (1.0 - 0.18 * g + 0.45 * g * e * e);
    float2 split = d / r * e * e * 4.0 * g;
    half4 c = content.eval(q);
    c.r = content.eval(q + split).r;
    c.b = content.eval(q - split).b;
    return c + half4(g * (0.05 + 0.2 * e * e * e * e * e * e));
}
"""

/** Bends whatever is drawn in this layer under the lens (Android 13 and up). */
@Composable
fun Modifier.glass(g: Float, lens: Density.() -> Rect): Modifier {
    if (Build.VERSION.SDK_INT < 33) return this
    val shader = remember { RuntimeShader(GLASS) }
    return graphicsLayer {
        val box = lens()
        shader.setFloatUniform("mid", box.center.x, box.center.y)
        shader.setFloatUniform("ext", box.width / 2, box.height / 2)
        shader.setFloatUniform("g", g.coerceIn(0f, 1f))
        renderEffect = RenderEffect.createRuntimeShaderEffect(shader, "content")
            .asComposeRenderEffect()
    }
}

fun Modifier.rim(g: Float) = border(1.dp, Brush.verticalGradient(listOf(
    Color.White.copy(0.55f * g), Color.White.copy(0.08f * g), Color.White.copy(0.35f * g))), CircleShape)

@Composable
fun LiquidSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    var moving by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf(checked) }
    LaunchedEffect(checked) {
        if (last != checked) { last = checked; moving = true; delay(280) }
        moving = false
    }
    val g by animateFloatAsState(if (pressed || moving) 1f else 0f)
    val x by animateDpAsState(if (checked) 23.dp else 2.dp, spring(0.7f, 250f))
    val track by animateColorAsState(if (checked) Color(0xFF30D158) else Color(0xFF39393D))
    val w = 39.dp + 17.dp * g
    val h = 24.dp + 14.dp * g
    val left = x - 8.5.dp * g
    Box(modifier.size(64.dp, 28.dp).toggleable(checked, source, null) { onCheckedChange(it) },
        contentAlignment = Alignment.Center) {
        Box(Modifier.requiredSize(88.dp, 48.dp).glass(g) {
            Rect(Offset((12.dp + left).toPx(), 24.dp.toPx() - h.toPx() / 2), Size(w.toPx(), h.toPx()))
        }) {
            Box(Modifier.align(Alignment.Center).size(64.dp, 28.dp).background(track, CircleShape))
            Box(Modifier.align(Alignment.CenterStart).offset(x = 12.dp + left).size(w, h)
                .background(Color.White.copy((1f - g).coerceIn(0f, 1f)), CircleShape))
        }
        Box(Modifier.align(Alignment.CenterStart).offset(x = left).requiredSize(w, h).rim(g))
    }
}

@Composable
fun LiquidTabBar(labels: List<String>, icons: List<ImageVector>,
                 selected: Int, onSelect: (Int) -> Unit) {
    var drag by remember { mutableStateOf<Float?>(null) }
    val select by rememberUpdatedState(onSelect)
    val pos by animateFloatAsState(drag ?: selected.toFloat(), spring(0.75f, 200f))
    val g by animateFloatAsState(if (drag != null || abs(pos - selected) > 0.05f) 1f else 0f)
    BoxWithConstraints(Modifier.padding(horizontal = 16.dp).fillMaxWidth().height(96.dp)
        .pointerInput(labels.size) {
            fun at(x: Float) = (x / size.width * labels.size - 0.5f)
                .coerceIn(0f, labels.size - 1f)
            detectHorizontalDragGestures(
                onDragEnd = { drag?.let { select(it.roundToInt()) }; drag = null },
                onDragCancel = { drag = null }
            ) { change, _ -> drag = at(change.position.x) }
        }) {
        val item = (maxWidth - 8.dp) / labels.size
        val w = item + 12.dp * g
        val h = 56.dp + 28.dp * g
        val left = 4.dp + item * pos - 6.dp * g
        Box(Modifier.fillMaxSize().glass(g) {
            Rect(Offset(left.toPx(), 48.dp.toPx() - h.toPx() / 2), Size(w.toPx(), h.toPx()))
        }) {
            Box(Modifier.align(Alignment.Center).fillMaxWidth().height(64.dp)
                .background(Color(0xF01C1C1F), CircleShape)
                .border(1.dp, Color.White.copy(0.16f), CircleShape))
            Box(Modifier.align(Alignment.CenterStart).offset(x = left).size(w, h)
                .background(Color.White.copy(0.1f * (1f - g).coerceIn(0f, 1f)), CircleShape))
            Row(Modifier.align(Alignment.Center).fillMaxWidth().height(64.dp).padding(horizontal = 4.dp)) {
                labels.forEachIndexed { i, label ->
                    val tint = if (i == pos.roundToInt()) Color(0xFFFF9F0A) else Color.White
                    Column(Modifier.weight(1f).fillMaxHeight().clickable(
                        remember { MutableInteractionSource() }, null) { select(i) },
                        Arrangement.Center, Alignment.CenterHorizontally) {
                        Icon(icons[i], label, tint = tint)
                        Text(label, color = tint, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
        }
        Box(Modifier.align(Alignment.CenterStart).offset(x = left).size(w, h).rim(g))
    }
}
