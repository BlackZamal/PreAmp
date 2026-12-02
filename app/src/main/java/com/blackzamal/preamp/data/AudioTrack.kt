package com.blackzamal.preamp.data
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
data class AudioTrack(val id: Long, val title: String, val artist: String, val album: String, val uri: Uri) {
 fun mediaItem() = MediaItem.Builder().setMediaId(id.toString()).setUri(uri).setMediaMetadata(MediaMetadata.Builder().setTitle(title).setArtist(artist).setAlbumTitle(album).build()).build()
}
