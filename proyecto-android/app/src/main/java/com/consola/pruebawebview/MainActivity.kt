package com.consola.pruebawebview

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import androidx.webkit.WebViewFeature
import com.norman.webviewup.lib.UpgradeCallback
import com.norman.webviewup.lib.WebViewUpgrade
import com.norman.webviewup.lib.source.UpgradePackageSource

class MainActivity : Activity() {

    private lateinit var raiz: LinearLayout
    private lateinit var informe: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        informe = TextView(this).apply {
            setTextColor(Color.WHITE)
            textSize = 18f
        }
        raiz = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 30, 40, 30)
            setBackgroundColor(Color.BLACK)
            addView(informe)
        }
        setContentView(raiz)
        anotar("Cargando el WebView de Google...")

        // Tiene que ocurrir antes de crear ningún WebView en la app
        WebViewUpgrade.addUpgradeCallback(object : UpgradeCallback {
            override fun onUpgradeProcess(percent: Float) {}

            override fun onUpgradeComplete() {
                anotar("Cambio aplicado")
                mostrarWeb()
            }

            override fun onUpgradeError(throwable: Throwable) {
                anotar("FALLO: $throwable\nCausa: ${throwable.cause}")
            }
        })
        WebViewUpgrade.upgrade(UpgradePackageSource(this, "com.google.android.webview"))
    }

    private fun mostrarWeb() {
        try {
            val web = WebView(this)
            web.settings.javaScriptEnabled = true
            web.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    view.evaluateJavascript("navigator.userAgent") { anotar("Motor: $it") }
                }

                override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                    anotar("FALLO: el proceso que dibuja la página se ha cerrado")
                    raiz.removeView(view)
                    view.destroy()
                    return true
                }
            }
            raiz.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
            anotar("Perfiles separados (MULTI_PROFILE): " +
                WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE))
            web.loadDataWithBaseURL(
                "https://prueba.local/",
                "<body style='font-size:32px'><p id=t>Sin JavaScript</p>" +
                    "<script>t.textContent='La página se dibuja y JavaScript funciona'</script></body>",
                "text/html", "utf-8", null
            )
        } catch (e: Throwable) {
            anotar("FALLO al crear el WebView: $e\nCausa: ${e.cause}")
        }
    }

    private fun anotar(texto: String) {
        informe.append(texto + "\n")
    }
}
