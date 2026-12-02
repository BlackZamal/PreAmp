package com.blackzamal.preamp.data
import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
class AudioRepository(private val context: Context) {
 fun scan(): List<AudioTrack> {
  val collection=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
  val projection=arrayOf(MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST,MediaStore.Audio.Media.ALBUM)
  val result=mutableListOf<AudioTrack>()
  context.contentResolver.query(collection,projection,"${MediaStore.Audio.Media.IS_MUSIC} != 0",null,"${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC")?.use { c ->
   val id=c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID); val title=c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE); val artist=c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST); val album=c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
   while(c.moveToNext()){ val n=c.getLong(id); result += AudioTrack(n,c.getString(title)?: "Unknown title",c.getString(artist)?.takeUnless{it=="<unknown>"}?: "Unknown artist",c.getString(album)?.takeUnless{it=="<unknown>"}?: "Unknown album",ContentUris.withAppendedId(collection,n)) }
  }
  return result
 }
}
