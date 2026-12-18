package org.eyesearch.eyebrowse.home.browser.page

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Message
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.io.ByteArrayInputStream

private data class HitTarget(
    val linkUrl: String? = null,
    val imageUrl: String? = null,
)

/**
 * The one place a page is drawn, with progress tracking, multi-window support, and long-press actions.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PageHost(
    webView: WebView,
    modifier: Modifier = Modifier,
    onTitle: (String) -> Unit = {},
    onUrl: (String) -> Unit = {},
    onProgress: (Int) -> Unit = {},
    onOpenNewTab: (String) -> Unit = {},
    onDownloadUrl: (String) -> Unit = {},
    blockedHosts: () -> Set<String> = { emptySet() },
    onLoadFailed: (String) -> Unit = {},
) {
    val context = LocalContext.current
    var hitTarget by remember { mutableStateOf<HitTarget?>(null) }

    hitTarget?.let { target ->
        ModalBottomSheet(onDismissRequest = { hitTarget = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                val headerUrl = target.linkUrl ?: target.imageUrl.orEmpty()
                Text(
                    text = headerUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
                HorizontalDivider()
                if (!target.linkUrl.isNullOrBlank()) {
                    SheetAction("Open in new tab") {
                        onOpenNewTab(target.linkUrl)
                        hitTarget = null
                    }
                    SheetAction("Copy link address") {
                        copyToClipboard(context, target.linkUrl)
                        hitTarget = null
                    }
                }
                if (!target.imageUrl.isNullOrBlank()) {
                    SheetAction("Open image in new tab") {
                        onOpenNewTab(target.imageUrl)
                        hitTarget = null
                    }
                    SheetAction("Download image") {
                        onDownloadUrl(target.imageUrl)
                        hitTarget = null
                    }
                    SheetAction("Copy image address") {
                        copyToClipboard(context, target.imageUrl)
                        hitTarget = null
                    }
                }
            }
        }
    }

    AndroidView(
        factory = {
            webView.webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?,
                ): WebResourceResponse? {
                    val host = request?.url?.host ?: return null
                    val blocked = blockedHosts()
                    if (blocked.isNotEmpty() && blocked.any { host == it || host.endsWith(".$it") }) {
                        return WebResourceResponse(
                            "text/plain",
                            "utf-8",
                            ByteArrayInputStream(ByteArray(0)),
                        )
                    }
                    return null
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: android.webkit.WebResourceError?,
                ) {
                    if (request?.isForMainFrame == true) {
                        onLoadFailed(request.url.toString())
                    }
                }

                override fun onPageFinished(wv: WebView?, url: String?) {
                    super.onPageFinished(wv, url)
                    onProgress(100)
                    onUrl(url.orEmpty())
                    onTitle(wv?.title.orEmpty())
                }
            }

            webView.webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    onProgress(newProgress)
                }

                override fun onReceivedTitle(view: WebView?, title: String?) {
                    if (!title.isNullOrBlank()) {
                        onTitle(title)
                    }
                }

                override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: Message?,
                ): Boolean {
                    val href = view?.hitTestResult?.extra
                    if (!href.isNullOrBlank()) {
                        onOpenNewTab(href)
                        return true
                    }
                    val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                    val tempWebView = WebView(context).apply {
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                wv: WebView?,
                                request: WebResourceRequest?,
                            ): Boolean {
                                val targetUrl = request?.url?.toString()
                                if (!targetUrl.isNullOrBlank()) {
                                    onOpenNewTab(targetUrl)
                                }
                                wv?.destroy()
                                return true
                            }
                        }
                    }
                    transport.webView = tempWebView
                    resultMsg.sendToTarget()
                    return true
                }
            }

            webView.setOnLongClickListener {
                val result = webView.hitTestResult
                when (result.type) {
                    WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
                        val url = result.extra
                        if (!url.isNullOrBlank()) {
                            hitTarget = HitTarget(linkUrl = url)
                            true
                        } else {
                            false
                        }
                    }
                    WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                        val msg = android.os.Handler(android.os.Looper.getMainLooper()).obtainMessage()
                        webView.requestFocusNodeHref(msg)
                        val link = msg.data?.getString("url")
                        val img = result.extra
                        if (!link.isNullOrBlank() || !img.isNullOrBlank()) {
                            hitTarget = HitTarget(linkUrl = link, imageUrl = img)
                            true
                        } else {
                            false
                        }
                    }
                    WebView.HitTestResult.IMAGE_TYPE -> {
                        val img = result.extra
                        if (!img.isNullOrBlank()) {
                            hitTarget = HitTarget(imageUrl = img)
                            true
                        } else {
                            false
                        }
                    }
                    else -> false
                }
            }

            webView
        },
        update = { view ->
            // Ensure current active WebView is displayed cleanly when switching tabs
            view.requestLayout()
        },
        modifier = modifier,
    )
}

@Composable
private fun SheetAction(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
    )
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText("URL", text))
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}
