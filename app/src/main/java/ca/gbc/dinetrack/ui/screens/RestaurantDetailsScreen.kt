package ca.gbc.dinetrack.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ca.gbc.dinetrack.model.Restaurant
import ca.gbc.dinetrack.ui.components.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RestaurantDetailsScreen(
    restaurant: Restaurant,
    onBack: () -> Unit,
    onMap: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    fun launch(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No compatible application installed.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "Unable to open the requested application.", Toast.LENGTH_LONG).show()
        }
    }

    val shareText = buildString {
        appendLine(restaurant.name)
        if (restaurant.address.isNotBlank()) appendLine(restaurant.address)
        if (restaurant.phone.isNotBlank()) appendLine("Phone: ${restaurant.phone}")
        if (restaurant.description.isNotBlank()) appendLine(restaurant.description)
        if (restaurant.tags.isNotEmpty()) appendLine("Tags: ${restaurant.tags.joinToString(", ")}")
        append("Rated ${restaurant.rating}/5 on DineTrack.")
    }

    ScreenLayout("Restaurant Details", onBack) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SectionLabel("SAVED TO YOUR JOURNAL")
            Text(restaurant.name, style = MaterialTheme.typography.headlineLarge)
            RatingStars(restaurant.rating)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                restaurant.tags.forEach { TagChip(it) }
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionLabel("ADDRESS")
                    Text(restaurant.address.ifBlank { "No address added" })
                    HorizontalDivider()
                    SectionLabel("PHONE")
                    Text(restaurant.phone.ifBlank { "No phone added" })
                    if (restaurant.phone.isNotBlank()) {
                        TextButton(onClick = {
                            launch(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", restaurant.phone, null)))
                        }) { Text("Call this restaurant") }
                    }
                }
            }
            SectionLabel("ABOUT THIS PLACE")
            Text(restaurant.description.ifBlank { "No description added yet." })
            Button(
                onClick = onMap,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text("Map & Directions") }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Edit")
                }
                OutlinedButton(
                    onClick = {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "DineTrack: ${restaurant.name}")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        launch(Intent.createChooser(sendIntent, "Share restaurant"))
                    },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Share") }
            }
            OutlinedButton(
                onClick = {
                    val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                        putExtra(Intent.EXTRA_SUBJECT, "DineTrack: ${restaurant.name}")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    launch(emailIntent)
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text("Share via email") }
            SectionLabel("SOCIAL SHARING")
            Text(
                "Share a Google Maps location link to this restaurant.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val placeUrl = "https://www.google.com/maps/search/?api=1&query=" +
                Uri.encode(restaurant.address.ifBlank { restaurant.name })
            val facebookUrl = "https://www.facebook.com/sharer/sharer.php?u=" +
                Uri.encode(placeUrl)
            val xText = "Check out ${restaurant.name} — rated ${restaurant.rating}/5 on DineTrack!"
            val twitterUrl = "https://x.com/intent/tweet?text=" +
                Uri.encode(xText) + "&url=" + Uri.encode(placeUrl)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { launch(Intent(Intent.ACTION_VIEW, Uri.parse(facebookUrl))) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Facebook") }
                OutlinedButton(
                    onClick = { launch(Intent(Intent.ACTION_VIEW, Uri.parse(twitterUrl))) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("X / Twitter") }
            }
            TextButton(
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Delete Restaurant") }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete restaurant?") },
            text = { Text("Remove ${restaurant.name} from your saved restaurants?") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}
