package com.blackzamal.preamp
import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.blackzamal.preamp.data.AudioRepository
import com.blackzamal.preamp.data.AudioTrack
import com.blackzamal.preamp.playback.PlaybackService
import com.blackzamal.preamp.ui.theme.PreAmpTheme
import com.google.common.util.concurrent.ListenableFuture

private val bg = Color(0xFF090A0D)
private val panel = Color(0xFF17191F)
private val orange = Color(0xFFFF7A1A)
private val muted = Color(0xFF9A9DA7)

class MainActivity : ComponentActivity() {
    private var tracks by mutableStateOf<List<AudioTrack>>(emptyList())
    private var allowed by mutableStateOf(false)
    private var playing by mutableStateOf(false)
    private var title by mutableStateOf("Choose a song")
    private var artist by mutableStateOf("Your library is ready")
    private var controller: MediaController? = null
    private var future: ListenableFuture<MediaController>? = null

    private fun permission() = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    private val request = registerForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it; if (it) scan() }
    private fun scan() { tracks = AudioRepository(this).scan() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        allowed = ContextCompat.checkSelfPermission(this, permission()) == PackageManager.PERMISSION_GRANTED
        if (allowed) scan()
        future = MediaController.Builder(this, SessionToken(this, ComponentName(this, PlaybackService::class.java))).buildAsync()
        future?.addListener({
            try {
                controller = future?.get()
                controller?.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
                    override fun onMediaMetadataChanged(metadata: androidx.media3.common.MediaMetadata) {
                        title = metadata.title?.toString() ?: "Unknown title"
                        artist = metadata.artist?.toString() ?: "Unknown artist"
                    }
                })
            } catch (_: Exception) { }
        }, ContextCompat.getMainExecutor(this))

        setContent {
            PreAmpTheme {
                var searchQuery by remember { mutableStateOf("") }
                var showEqDialog by remember { mutableStateOf(false) }
                var eqEnabled by remember { mutableStateOf(true) }
                val eqBands = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f) }
                var bass by remember { mutableFloatStateOf(0f) }
                fun sendEffect(action: String, key: String, value: Int) {
                    sendBroadcast(Intent(action).setPackage(packageName).putExtra(key, value))
                }
                val filteredTracks = remember(tracks, searchQuery) {
                    if (searchQuery.isBlank()) tracks else tracks.filter {
                        it.title.contains(searchQuery, ignoreCase = true) ||
                        it.artist.contains(searchQuery, ignoreCase = true) ||
                        it.album.contains(searchQuery, ignoreCase = true)
                    }
                }
                Column(Modifier.fillMaxSize().background(bg).statusBarsPadding().navigationBarsPadding().padding(18.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("PREAMP", color = orange, fontSize = 26.sp, fontWeight = FontWeight.Black)
                            Text("Feel every detail.", color = muted, fontSize = 12.sp)
                        }
                        Text("0.3.0", color = muted)
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 10.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("YOUR LIBRARY", color = muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { if (allowed) scan() }) { Text("RESCAN", color = orange) }
                            TextButton(onClick = { showEqDialog = true }) { Text("EQUALIZER", color = orange) }
                        }
                    }
                    if (!allowed) {
                        Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Text("Let PreAmp find your music", color = Color.White)
                            Button(onClick = { request.launch(permission()) }, colors = ButtonDefaults.buttonColors(containerColor = orange)) {
                                Text("Grant audio access", color = Color.Black)
                            }
                        }
                    } else if (tracks.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No music found on this device.", color = muted)
                        }
                    } else {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Search songs, artists, albums…", color = muted) },
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = orange,
                                unfocusedBorderColor = panel,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = orange
                            )
                        )
                        Text("${filteredTracks.size} of ${tracks.size} tracks", color = muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 10.dp))
                        if (filteredTracks.isEmpty()) {
                            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text("No matching music found.", color = muted)
                            }
                        } else {
                            LazyColumn(Modifier.weight(1f)) {
                                items(filteredTracks, key = { it.id }) { track ->
                                    Row(
                                        Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                            .background(panel, RoundedCornerShape(12.dp))
                                            .clickable {
                                                controller?.let { c ->
                                                    val startIndex = tracks.indexOfFirst { it.id == track.id }
                                                    c.setMediaItems(tracks.map { it.mediaItem() }, startIndex, 0L)
                                                    c.prepare()
                                                    c.play()
                                                    title = track.title
                                                    artist = track.artist
                                                    playing = true
                                                }
                                            }.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("♪", color = orange, fontSize = 24.sp)
                                        Column(Modifier.padding(start = 12.dp)) {
                                            Text(track.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                                            Text("${track.artist} • ${track.album}", color = muted, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).padding(14.dp)) {
                        Text("NOW PLAYING", color = orange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(title, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                        Text(artist, color = muted, fontSize = 12.sp)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { controller?.seekToPreviousMediaItem() }) { Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White) }
                            FilledIconButton(
                                onClick = { controller?.let { if (it.isPlaying) it.pause() else it.play() } },
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = orange)
                            ) {
                                Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = "Play or pause", tint = Color.Black)
                            }
                            IconButton(onClick = { controller?.seekToNextMediaItem() }) { Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White) }
                        }
                    }
                }
                if (showEqDialog) {
                    Dialog(onDismissRequest = { showEqDialog = false }) {
                        Surface(shape = RoundedCornerShape(22.dp), color = panel) {
                            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("AUDIO EQUALIZER", color = Color.White, fontWeight = FontWeight.Bold)
                                    Switch(checked = eqEnabled, onCheckedChange = {
                                        eqEnabled = it
                                        sendBroadcast(Intent(PlaybackService.ACTION_EQ_ENABLED).setPackage(packageName).putExtra(PlaybackService.EXTRA_ENABLED, it))
                                    })
                                }
                                Text("5-band tone control", color = muted, fontSize = 12.sp)
                                val labels = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
                                labels.forEachIndexed { index, label ->
                                    Column(Modifier.padding(top = 12.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(label, color = Color.White, fontSize = 12.sp)
                                            Text("${eqBands[index].toInt()} dB", color = orange, fontSize = 12.sp)
                                        }
                                        Slider(
                                            value = eqBands[index],
                                            onValueChange = { value ->
                                                eqBands[index] = value
                                                sendEffect(PlaybackService.ACTION_EQ_BAND, PlaybackService.EXTRA_BAND, index)
                                                sendBroadcast(Intent(PlaybackService.ACTION_EQ_BAND).setPackage(packageName)
                                                    .putExtra(PlaybackService.EXTRA_BAND, index)
                                                    .putExtra(PlaybackService.EXTRA_LEVEL, (value * 100).toInt()))
                                            },
                                            valueRange = -12f..12f,
                                            enabled = eqEnabled,
                                            colors = SliderDefaults.colors(thumbColor = orange, activeTrackColor = orange)
                                        )
                                    }
                                }
                                Text("BASS BOOST  ${bass.toInt()}%", color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                                Slider(value = bass, onValueChange = {
                                    bass = it
                                    sendBroadcast(Intent(PlaybackService.ACTION_BASS).setPackage(packageName)
                                        .putExtra(PlaybackService.EXTRA_STRENGTH, (it * 10).toInt()))
                                }, valueRange = 0f..100f, colors = SliderDefaults.colors(thumbColor = orange, activeTrackColor = orange))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TextButton(onClick = {
                                        for (i in 0..4) {
                                            eqBands[i] = 0f
                                            sendBroadcast(Intent(PlaybackService.ACTION_EQ_BAND).setPackage(packageName)
                                                .putExtra(PlaybackService.EXTRA_BAND, i).putExtra(PlaybackService.EXTRA_LEVEL, 0))
                                        }
                                        bass = 0f
                                        sendBroadcast(Intent(PlaybackService.ACTION_BASS).setPackage(packageName).putExtra(PlaybackService.EXTRA_STRENGTH, 0))
                                    }) { Text("RESET", color = muted) }
                                    TextButton(onClick = { showEqDialog = false }) { Text("DONE", color = orange) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        future?.let { MediaController.releaseFuture(it) }
        controller = null
        super.onDestroy()
    }
}