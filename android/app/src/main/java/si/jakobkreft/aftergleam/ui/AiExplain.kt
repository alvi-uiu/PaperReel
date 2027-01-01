package si.jakobkreft.aftergleam.ui

import android.content.Intent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import android.net.Uri
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.net.URLEncoder

/** What is offered over a selection in the PDF. */
@Composable
fun SelectionActions(
    marked: Boolean,
    onExplain: () -> Unit,
    onHighlight: () -> Unit,
    onRemove: () -> Unit,
    onCopy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier, shape = RoundedCornerShape(28.dp), shadowElevation = 6.dp) {
        Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onExplain) { Text("Explain") }
            TextButton(onClick = if (marked) onRemove else onHighlight) {
                Text(if (marked) "Remove mark" else "Highlight")
            }
            TextButton(onClick = onCopy) { Text("Copy") }
        }
    }
}

private fun explainUrl(text: String, title: String): String {
    val prompt = "I am reading the research paper \"$title\". Explain this passage from it in " +
        "simple English, in a few short sentences, and define any hard terms: \"${text.take(1500)}\""
    return "https://www.google.com/search?udm=50&hl=en&q=" + URLEncoder.encode(prompt, "UTF-8")
}

/** Google AI Mode in a small window that floats over the paper. */
@Composable
fun AiPanel(text: String, title: String, onClose: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val url = explainUrl(text, title)
    BackHandler { onClose() }
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow)) }
    Surface(
        modifier
            .padding(start = 24.dp, end = 24.dp, bottom = 32.dp)
            .fillMaxWidth()
            .fillMaxHeight(0.65f)
            .graphicsLayer {
                scaleX = 0.8f + 0.2f * pop.value
                scaleY = 0.8f + 0.2f * pop.value
                alpha = pop.value.coerceIn(0f, 1f)
            },
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 16.dp,
    ) {
        Column {
            Row(
                Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Google AI Mode", style = MaterialTheme.typography.labelLarge)
                Row {
                    TextButton(onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                    }) { Text("Browser") }
                    TextButton(onClick = onClose) { Text("Close") }
                }
            }
            key(url) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            webViewClient = object : WebViewClient() {
                                // Google's own pages stay in the panel; a source link opens outside.
                                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                                    if (request.url.host.orEmpty().endsWith("google.com")) return false
                                    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, request.url)) }
                                    return true
                                }
                            }
                            loadUrl(url)
                        }
                    },
                    onRelease = { it.destroy() },
                    modifier = Modifier.fillMaxWidth().weight(1f),
                )
            }
        }
    }
}
