package ca.gbc.dinetrack.ui.screens

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
    var shareOptions by rememberSaveable { mutableStateOf(false) }
    val destination = restaurant.address.ifBlank { restaurant.name }
    val mapsUrl = "https://www.google.com/maps/search/?api=1&query=" +
        Uri.encode(destination)
    val shareText = buildString {
        append(restaurant.name)
        append("\nRating: ${restaurant.rating}/5 on DineTrack")
        if (restaurant.address.isNotBlank()) append("\nAddress: ${restaurant.address}")
        if (restaurant.phone.isNotBlank()) append("\nPhone: ${restaurant.phone}")
        if (restaurant.description.isNotBlank()) append("\n${restaurant.description}")
        append("\nMap: $mapsUrl")
    }

    fun launch(intent: Intent) {
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No compatible app installed.", Toast.LENGTH_LONG).show()
        } catch (_: SecurityException) {
            Toast.makeText(context, "Unable to open the selected app.", Toast.LENGTH_LONG).show()
        }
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
            ) { restaurant.tags.forEach { TagChip(it) } }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionLabel("ADDRESS")
                    Text(restaurant.address.ifBlank { "No address added" })
                    HorizontalDivider()
                    SectionLabel("PHONE NUMBERS")
                    Text(restaurant.phone.ifBlank { "No phone added" })
                    if (restaurant.phone.isNotBlank()) {
                        TextButton(onClick = {
                            launch(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(restaurant.phone.lineSequence().first()))))
                        }) { Text("Call restaurant") }
                    }
                }
            }
            SectionLabel("ABOUT THIS PLACE")
            Text(restaurant.description.ifBlank { "No description added yet." })
            Button(onClick = onMap, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text("Map & Directions")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                    Text("Edit")
                }
                OutlinedButton(
                    onClick = { shareOptions = true },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Share") }
            }
            TextButton(
                onClick = { confirmDelete = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Delete Restaurant") }
        }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { confirmDelete = false },
        title = { Text("Delete restaurant?") },
        text = { Text("Remove ${restaurant.name} from your saved restaurants?") },
        confirmButton = {
            TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete") }
        },
        dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
    )
    if (shareOptions) AlertDialog(
        onDismissRequest = { shareOptions = false },
        title = { Text("Share restaurant") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Choose where to share ${restaurant.name}:")
                TextButton(onClick = {
                    shareOptions = false
                    // ACTION_SENDTO restricts the chooser to real email clients.
                    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                        putExtra(Intent.EXTRA_SUBJECT, "Restaurant recommendation: ${restaurant.name}")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    launch(intent)
                }) { Text("Email") }
                TextButton(onClick = {
                    shareOptions = false
                    // Facebook does not accept a prefilled post message from other apps.
                    // Copy the restaurant details so the person can paste them in the editor.
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("DineTrack restaurant", shareText))
                    Toast.makeText(context, "Restaurant copied. Paste it into your Facebook post.", Toast.LENGTH_LONG).show()
                    // The mobile web sharer can display a post page without an editable field.
                    // Use Facebook's native Android share handler when it is installed.
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        setPackage("com.facebook.katana")
                        putExtra(Intent.EXTRA_TEXT, mapsUrl)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "Install the Facebook app to share this restaurant.", Toast.LENGTH_LONG).show()
                        launch(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.facebook.katana")))
                    } catch (_: SecurityException) {
                        Toast.makeText(context, "Unable to open Facebook.", Toast.LENGTH_LONG).show()
                    }
                }) { Text("Facebook app (copy & open)") }
                Text("In Facebook, paste the copied details into the post box.", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = {
                    shareOptions = false
                    val text = "${restaurant.name} — ${restaurant.rating}/5 on DineTrack. " +
                        restaurant.address
                    val url = "https://twitter.com/intent/tweet?text=" +
                        Uri.encode(text) + "&url=" + Uri.encode(mapsUrl)
                    launch(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }) { Text("Twitter / X") }
                TextButton(onClick = {
                    shareOptions = false
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, restaurant.name)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    launch(Intent.createChooser(intent, "Share restaurant"))
                }) { Text("Other apps") }
            }
        },
        confirmButton = { TextButton(onClick = { shareOptions = false }) { Text("Close") } }
    )
}
