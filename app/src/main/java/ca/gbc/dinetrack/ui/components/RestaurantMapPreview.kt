package ca.gbc.dinetrack.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.sinh
import kotlin.math.tan

private const val ZOOM = 15
private const val TILE_SIZE = 256

@Composable
internal fun RestaurantMapPreview(address: String, restaurantName: String) {
    val context = LocalContext.current.applicationContext
    val preview by produceState<MapPreview>(MapPreview.Loading, address) {
        val location = withTimeoutOrNull(8_000L) { findAddress(context, address) }
        value = if (location == null) MapPreview.Unavailable else {
            withContext(Dispatchers.IO) { loadMap(context, location) }
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth().height(238.dp),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        when (val state = preview) {
            MapPreview.Loading -> Box(contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            MapPreview.Unavailable -> Box(contentAlignment = Alignment.Center) {
                Text(
                    "Map preview unavailable. Check the address or internet connection.",
                    modifier = Modifier.padding(24.dp),
                    textAlign = TextAlign.Center,
                )
            }
            is MapPreview.Ready -> Box {
                Canvas(Modifier.fillMaxSize()) {
                    val scale = size.width / (TILE_SIZE * 2f)
                    val tilePixels = TILE_SIZE * scale
                    val left = size.width / 2f - state.offsetX * scale
                    val top = size.height / 2f - state.offsetY * scale
                    state.tiles.forEach { tile ->
                        drawImage(
                            tile.bitmap.asImageBitmap(),
                            dstOffset = androidx.compose.ui.unit.IntOffset(
                                (left + tile.column * tilePixels).toInt(),
                                (top + tile.row * tilePixels).toInt(),
                            ),
                            dstSize = androidx.compose.ui.unit.IntSize(tilePixels.toInt() + 1, tilePixels.toInt() + 1),
                        )
                    }
                    drawCircle(androidx.compose.ui.graphics.Color.White, radius = 13.dp.toPx())
                    drawCircle(androidx.compose.ui.graphics.Color(0xFFB3432C), radius = 9.dp.toPx())
                }
                Text(
                    "© OpenStreetMap contributors",
                    modifier = Modifier.align(Alignment.BottomEnd).padding(5.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = androidx.compose.ui.graphics.Color.Black,
                )
            }
        }
    }
}

private sealed interface MapPreview {
    data object Loading : MapPreview
    data object Unavailable : MapPreview
    data class Ready(val tiles: List<MapTile>, val offsetX: Float, val offsetY: Float) : MapPreview
}

private data class MapTile(val column: Int, val row: Int, val bitmap: Bitmap)

private fun loadMap(context: Context, address: Address): MapPreview {
    val latitude = address.latitude.coerceIn(-85.0, 85.0)
    val longitude = address.longitude
    val world = 1 shl ZOOM
    val x = ((longitude + 180.0) / 360.0 * world).coerceIn(0.0, world - 1.0)
    val radians = Math.toRadians(latitude)
    val y = ((1.0 - ln(tan(radians) + 1.0 / kotlin.math.cos(radians)) / PI) / 2.0 * world)
        .coerceIn(0.0, world - 1.0)
    val firstX = floor(x).toInt() - 1
    val firstY = floor(y).toInt() - 1
    val tiles = buildList {
        for (row in 0..2) for (column in 0..2) {
            val tileX = firstX + column
            val tileY = firstY + row
            if (tileY in 0 until world) {
                val bitmap = loadTile(context, (tileX + world) % world, tileY) ?: return MapPreview.Unavailable
                add(MapTile(column, row, bitmap))
            }
        }
    }
    return MapPreview.Ready(
        tiles,
        ((x - firstX) * TILE_SIZE).toFloat(),
        ((y - firstY) * TILE_SIZE).toFloat(),
    )
}

private fun loadTile(context: Context, x: Int, y: Int): Bitmap? {
    val directory = File(context.cacheDir, "map-tiles").apply { mkdirs() }
    val cached = File(directory, "$ZOOM-$x-$y.png")
    if (cached.isFile && System.currentTimeMillis() - cached.lastModified() < 7L * 24 * 60 * 60 * 1000) {
        BitmapFactory.decodeFile(cached.path)?.let { return it }
    }
    return try {
        val connection = URL("https://tile.openstreetmap.org/$ZOOM/$x/$y.png").openConnection() as HttpURLConnection
        connection.setRequestProperty("User-Agent", "DineTrack/1.0 (+https://github.com/felipervm/COMP3074-DineTrack)")
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        try {
            if (connection.responseCode != 200) return null
            val bytes = connection.inputStream.use { it.readBytes() }
            val image = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            cached.writeBytes(bytes)
            image
        } finally {
            connection.disconnect()
        }
    } catch (_: IOException) {
        null
    }
}

private suspend fun findAddress(context: Context, address: String): Address? {
    if (!Geocoder.isPresent()) return null
    val geocoder = Geocoder(context)
    return try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocationName(address, 1, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        continuation.resume(addresses.firstOrNull())
                    }

                    override fun onError(errorMessage: String?) {
                        continuation.resume(null)
                    }
                })
            }
        } else {
            @Suppress("DEPRECATION")
            withContext(Dispatchers.IO) { geocoder.getFromLocationName(address, 1)?.firstOrNull() }
        }?.takeIf { it.hasLatitude() && it.hasLongitude() }
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
