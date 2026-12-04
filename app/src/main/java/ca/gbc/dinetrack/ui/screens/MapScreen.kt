package ca.gbc.dinetrack.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.unit.dp
import ca.gbc.dinetrack.model.Restaurant
import ca.gbc.dinetrack.ui.components.*

@Composable
fun MapScreen(restaurant: Restaurant, onBack: () -> Unit) {
    val context = LocalContext.current
    val destination = restaurant.address.ifBlank { restaurant.name }
    val encoded = Uri.encode(destination)
    val mapUrl = "https://www.openstreetmap.org/search?query=$encoded"
    val externalMapUrl = "https://www.google.com/maps/search/?api=1&query=$encoded"
    val directionsUrl = "https://www.google.com/maps/dir/?api=1&destination=$encoded&travelmode=driving"

    fun openUrl(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No browser or map app available.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "Could not open map.", Toast.LENGTH_LONG).show()
        }
    }

    ScreenLayout("Map & Directions", onBack) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionLabel("EXPLORE THE NEIGHBOURHOOD")
            Text(restaurant.name, style = MaterialTheme.typography.headlineMedium)
            Text(restaurant.address.ifBlank { "Search using the restaurant name." })
            Card(Modifier.fillMaxWidth().height(310.dp)) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            webViewClient = WebViewClient()
                            loadUrl(mapUrl)
                        }
                    },
                    update = { webView ->
                        if (webView.url != mapUrl && webView.url?.contains("openstreetmap.org") != true) {
                            webView.loadUrl(mapUrl)
                        }
                    }
                )
            }
            Text(
                "Interactive map powered by OpenStreetMap. Internet connection required.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = { openUrl(externalMapUrl) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Open Map App") }
            Button(
                onClick = { openUrl(directionsUrl) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text("Get Directions") }
            Text(
                "Directions open in your device's map app or browser, which can use your current location as the starting point.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
