package ca.gbc.dinetrack.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.location.Geocoder
import android.net.Uri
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Locale

@Composable
fun MapScreen(restaurant: Restaurant, onBack: () -> Unit) {
    val context = LocalContext.current
    val destination = restaurant.address.ifBlank { restaurant.name }.trim()
    val encodedDestination = Uri.encode(destination)
    val googleMapUrl = "https://www.google.com/maps/search/?api=1&query=$encodedDestination"
    val directionsUrl = "https://www.google.com/maps/dir/?api=1&destination=$encodedDestination&dir_action=navigate"

    var point by remember(destination) { mutableStateOf<GeoPoint?>(null) }
    var finishedGeocoding by remember(destination) { mutableStateOf(false) }

    LaunchedEffect(destination) {
        finishedGeocoding = false
        point = withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                val matches = Geocoder(context, Locale.getDefault())
                    .getFromLocationName(destination, 1)
                matches?.firstOrNull()?.let { GeoPoint(it.latitude, it.longitude) }
            } catch (_: Exception) {
                null
            }
        }
        finishedGeocoding = true
    }

    fun openExternal(url: String) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "A maps application or browser is required.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "Unable to open maps on this device.", Toast.LENGTH_LONG).show()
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
                val location = point
                if (location != null) {
                    key(destination) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { androidContext ->
                                Configuration.getInstance().userAgentValue = androidContext.packageName
                                MapView(androidContext).apply {
                                    setTileSource(TileSourceFactory.MAPNIK)
                                    setMultiTouchControls(true)
                                    controller.setZoom(16.0)
                                    controller.setCenter(location)
                                    overlays.add(Marker(this).apply {
                                        position = location
                                        title = restaurant.name
                                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    })
                                }
                            },
                            onRelease = { mapView ->
                                mapView.onDetach()
                            }
                        )
                    }
                } else {
                    Box(Modifier.fillMaxSize().padding(20.dp)) {
                        Column(verticalArrangement = Arrangement.Center) {
                            if (!finishedGeocoding) {
                                CircularProgressIndicator()
                                Spacer(Modifier.height(16.dp))
                                Text("Finding the restaurant location...")
                            } else {
                                Text("Location could not be resolved.", style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(8.dp))
                                Text("Check the saved address or open it in Google Maps.")
                            }
                        }
                    }
                }
            }
            Text(
                "Map data © OpenStreetMap contributors",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = { openExternal(directionsUrl) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text("Get Directions from My Location") }
            OutlinedButton(
                onClick = { openExternal(googleMapUrl) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Open in Google Maps") }
            Text(
                "The map requires internet access. Google Maps provides directions using your current location when available.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
