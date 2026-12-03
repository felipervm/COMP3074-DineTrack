package ca.gbc.dinetrack.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import ca.gbc.dinetrack.model.Restaurant
import ca.gbc.dinetrack.ui.components.ScreenLayout
import ca.gbc.dinetrack.ui.components.SectionLabel

@Composable
fun MapScreen(restaurant: Restaurant, onBack: () -> Unit) {
    val context = LocalContext.current
    val destination = restaurant.address.ifBlank { restaurant.name }.trim()
    val encodedDestination = Uri.encode(destination)
    val mapUrl = "https://www.openstreetmap.org/search?query=$encodedDestination"
    val googleMapUrl = "https://www.google.com/maps/search/?api=1&query=$encodedDestination"
    // If origin is omitted, Google Maps uses the device's current location when available.
    val directionsUrl = "https://www.google.com/maps/dir/?api=1&destination=$encodedDestination&dir_action=navigate"
    var webError by remember(destination) { mutableStateOf(false) }

    fun openExternal(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Install a map app or browser to open this link.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "Unable to open the map application.", Toast.LENGTH_LONG).show()
        }
    }

    ScreenLayout("Map & Directions", onBack) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionLabel("YOUR SAVED DESTINATION")
            Text(restaurant.name, style = MaterialTheme.typography.titleLarge)
            Text(
                restaurant.address.ifBlank { "Address not provided — searching by restaurant name." },
                style = MaterialTheme.typography.bodyMedium
            )
            Card(Modifier.fillMaxWidth().weight(1f)) {
                if (webError) {
                    Column(
                        Modifier.fillMaxSize().padding(20.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("The interactive map could not be loaded.", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("Check your internet connection, or use Open in Google Maps below.")
                    }
                } else {
                    key(mapUrl) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { androidContext ->
                                WebView(androidContext).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    webViewClient = object : WebViewClient() {
                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?
                                        ) {
                                            if (request?.isForMainFrame == true) webError = true
                                        }
                                    }
                                    loadUrl(mapUrl)
                                }
                            },
                            onRelease = { webView ->
                                webView.stopLoading()
                                webView.destroy()
                            }
                        )
                    }
                }
            }
            Button(
                onClick = { openExternal(directionsUrl) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text("Get Directions from My Location") }
            OutlinedButton(
                onClick = { openExternal(googleMapUrl) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Open in Google Maps") }
            Text(
                "Interactive map requires an internet connection. Directions use Google Maps and the device's current location when available.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
