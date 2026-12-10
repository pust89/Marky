package com.pustovit.marky

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.pustovit.marky.deeplink.IncomingDeepLink

class MainActivity : ComponentActivity() {
    private var incomingDeepLink by mutableStateOf<IncomingDeepLink?>(null)
    private var nextDeepLinkId = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val raw = intent.dataString
        intent.data = null
        if (raw != null) {
            incomingDeepLink = IncomingDeepLink(id = nextDeepLinkId++, raw = raw)
        }
        setContent {
            App(incomingDeepLink = incomingDeepLink)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val raw = intent.dataString
        intent.data = null
        if (raw != null) {
            incomingDeepLink = IncomingDeepLink(id = nextDeepLinkId++, raw = raw)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    AppPreview()
}
