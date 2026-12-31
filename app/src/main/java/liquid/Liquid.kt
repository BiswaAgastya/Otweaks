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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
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
    float2 q = mid + d * (1.0 - 0.10 * g + 0.34 * g * e * e * e);
    half4 c = content.eval(q);
    float top = e * e * e * clamp(-d.y / r, 0.0, 1.0);
    float low = e * e * e * clamp(d.y / r, 0.0, 1.0);
    return c + half4(g * (0.04 + 0.12 * e * e * e * e + 0.22 * top + 0.12 * low));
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
    Color.White.copy((0.55f * g).coerceIn(0f, 1f)), Color.White.copy((0.08f * g).coerceIn(0f, 1f)), Color.White.copy((0.35f * g).coerceIn(0f, 1f)))), CircleShape)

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
    var touch by remember { mutableStateOf<Float?>(null) }
    val select by rememberUpdatedState(onSelect)
    val target = touch ?: selected.toFloat()
    val pos by animateFloatAsState(target, spring(0.72f, 220f))
    val moving = abs(pos - target) > 0.04f
    val g by animateFloatAsState(if (touch != null || moving) 1f else 0f, spring(0.55f, 350f))
    val stretch = abs(pos - target).coerceAtMost(1f)
    BoxWithConstraints(Modifier.fillMaxWidth().height(96.dp).pointerInput(labels.size) {
        fun at(x: Float): Float {
            val item = (size.width - 40.dp.toPx()) / labels.size
            return ((x - 20.dp.toPx()) / item - 0.5f).coerceIn(0f, labels.size - 1f)
        }
        awaitEachGesture {
            val down = awaitFirstDown()
            var last = at(down.position.x)
            touch = last
            while (true) {
                val c = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                if (!c.pressed) { select(last.roundToInt()); break }
                last = at(c.position.x)
                touch = last
                c.consume()
            }
            touch = null
        }
    }) {
        val item = (maxWidth - 40.dp) / labels.size
        val grow = g.coerceAtLeast(0f)
        val w = item + 26.dp * grow + 24.dp * stretch
        val h = (56.dp + 22.dp * grow - 6.dp * stretch)
        val left = 20.dp + item * pos - (w - item) / 2
        Box(Modifier.fillMaxSize().glass(g) {
            Rect(Offset(left.toPx(), 48.dp.toPx() - h.toPx() / 2), Size(w.toPx(), h.toPx()))
        }) {
            Box(Modifier.align(Alignment.Center).fillMaxWidth()
                .padding(horizontal = 16.dp - 4.dp * grow).height(64.dp + 3.dp * grow)
                .background(lerp(Color(0xF0161618), Color(0xF02C2C2F), grow.coerceAtMost(1f)), CircleShape)
                .rim(0.45f))
            Box(Modifier.align(Alignment.CenterStart).offset(x = left).size(w, h)
                .background(Color.White.copy(0.1f * (1f - grow).coerceIn(0f, 1f)), CircleShape))
            Row(Modifier.align(Alignment.Center).fillMaxWidth().height(64.dp).padding(horizontal = 20.dp)) {
                labels.forEachIndexed { i, label ->
                    val tint = if (i == pos.roundToInt()) Color(0xFFFF9F0A) else Color.White
                    Column(Modifier.weight(1f).fillMaxHeight()
                        .semantics(mergeDescendants = true) { onClick { select(i); true } },
                        Arrangement.Center, Alignment.CenterHorizontally) {
                        Icon(icons[i], label, Modifier.size(28.dp), tint = tint)
                        Text(label, color = tint, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
        }
        val shine = g.coerceIn(0f, 1f)
        Box(Modifier.align(Alignment.CenterStart).offset(x = left).size(w, h).rim(shine * 1.5f)) {
            Box(Modifier.fillMaxSize().padding(5.dp).rim(shine * 0.45f))
        }
    }
}
