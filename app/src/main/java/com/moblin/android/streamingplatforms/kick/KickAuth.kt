package com.moblin.android.streamingplatforms.kick

import android.annotation.SuppressLint
import android.net.Uri
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.moblin.android.various.Keychain
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val kickDomain = "kick.com"
private const val loginUrl = "https://kick.com/?auth=sign-in"
private const val sessionTokenCookieName = "session_token"

private val cookieBannerScrollScript = """
    if (location.hostname === 'kick.com' || location.hostname.endsWith('.kick.com')) {
        for (const type of ['touchmove', 'wheel']) {
            window.addEventListener(type, event => {
                if (event.target.closest?.('#onetrust-consent-sdk')) {
                    event.stopPropagation();
                }
            }, true);
        }
    }
""".trimIndent()

@Composable
fun KickLoginView(
    presenting: Boolean,
    onPresentingChange: (Boolean) -> Unit,
    onAccessToken: (String) -> Unit,
) {
    val currentPresenting by rememberUpdatedState(presenting)
    val currentOnAccessToken by rememberUpdatedState(onAccessToken)
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = { onPresentingChange(false) }) {
                Text(text = "Close")
            }
        }
        KickWebView(
            onAccessToken = onAccessToken@{
                if (!currentPresenting) {
                    return@onAccessToken
                }
                currentOnAccessToken(it)
                onPresentingChange(false)
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun KickWebView(onAccessToken: (String) -> Unit, modifier: Modifier = Modifier) {
    val coordinator = remember { KickWebViewCoordinator(onAccessToken) }
    var webView: WebView? by remember { mutableStateOf(null) }
    DisposableEffect(Unit) {
        onDispose {
            coordinator.stop()
            webView?.stopLoading()
        }
    }
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = true
                CookieManager.getInstance().removeAllCookies(null)
                if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                    WebViewCompat.addDocumentStartJavaScript(
                        this,
                        cookieBannerScrollScript,
                        setOf("https://$kickDomain", "https://*.$kickDomain"),
                    )
                }
                webViewClient = WebViewClient()
                loadUrl(loginUrl)
                coordinator.startCookiePolling(this)
            }.also { webView = it }
        },
    )
}

class KickWebViewCoordinator(onAccessToken: (String) -> Unit) {
    private var onAccessToken: ((String) -> Unit)? = onAccessToken
    private val scope = CoroutineScope(Dispatchers.Main)
    private var timerJob: Job? = null

    fun stop() {
        onAccessToken = null
        timerJob?.cancel()
        timerJob = null
    }

    fun startCookiePolling(webView: WebView) {
        if (timerJob?.isActive == true) {
            return
        }
        timerJob = scope.launch {
            while (isActive) {
                delay(1000)
                handleCookies()
            }
        }
    }

    private fun handleCookies() {
        val onAccessToken = onAccessToken ?: return
        val value = CookieManager.getInstance().getCookie("https://$kickDomain")
            ?.split(";")
            ?.map { it.trim() }
            ?.firstOrNull { it.startsWith("$sessionTokenCookieName=") }
            ?.substringAfter('=')
        if (value.isNullOrEmpty()) {
            return
        }
        stop()
        onAccessToken(Uri.decode(value))
    }
}

fun storeKickAccessTokenInKeychain(streamId: UUID, accessToken: String) {
    createKeychain(streamId.toString()).store(value = accessToken)
}

fun loadKickAccessTokenFromKeychain(streamId: UUID): String? {
    return createKeychain(streamId.toString()).load()
}

fun removeKickAccessTokenInKeychain(streamId: UUID) {
    createKeychain(streamId.toString()).remove()
}

fun removeUnusedKickAccessTokensInKeychain(usedStreamIds: List<UUID>) {
    val usedStreamIds = usedStreamIds.map { it.toString() }.toSet()
    for (streamId in Keychain.loadStreamIds(server = kickDomain)) {
        if (!usedStreamIds.contains(streamId)) {
            createKeychain(streamId).remove()
        }
    }
}

private fun createKeychain(streamId: String): Keychain {
    return Keychain(streamId = streamId, server = kickDomain, logPrefix = "kick: auth")
}
