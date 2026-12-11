package com.pustovit.marky

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pustovit.marky.deeplink.submitMarkyDeeplink

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        deliver(intent)
        setContent {
            App()
        }
    }

    override fun onStart() {
        super.onStart()
        notifyPinForeground()
    }

    override fun onStop() {
        super.onStop()
        notifyPinBackground()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deliver(intent)
    }

    private fun deliver(intent: Intent) {
        val raw = intent.dataString
        intent.data = null
        if (raw != null) submitMarkyDeeplink(raw)
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    AppPreview()
}
