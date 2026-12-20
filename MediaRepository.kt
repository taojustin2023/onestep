package com.onestep.panes.repo

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.onestep.panes.data.MediaEntry

/** Recent images/videos from MediaStore for the One Step "recent images" tab. */
class MediaRepository(private val context: Context) {

    fun recentImages(limit: Int = 60): List<MediaEntry> {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else MediaStore.Images.Media.EXTERNAL_CONTENT_URI

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED
        )
        val sort = "${MediaStore.Images.Media.DATE_ADDED} DESC"
        val out = mutableListOf<MediaEntry>()
        context.contentResolver.query(collection, projection, null, null, sort)?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val nameCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val dateCol = c.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            while (c.moveToNext() && out.size < limit) {
                val uri = Uri.withAppendedPath(collection, c.getLong(idCol).toString())
                out += MediaEntry(uri, c.getString(nameCol) ?: "", false, c.getLong(dateCol) * 1000)
            }
        }
        return out
    }

    fun recentVideos(limit: Int = 30): List<MediaEntry> {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.DATE_ADDED
        )
        val out = mutableListOf<MediaEntry>()
        context.contentResolver.query(
            collection, projection, null, null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { c ->
            val idCol = c.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val dateCol = c.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
            while (c.moveToNext() && out.size < limit) {
                val uri = Uri.withAppendedPath(collection, c.getLong(idCol).toString())
                out += MediaEntry(uri, c.getString(nameCol) ?: "", true, c.getLong(dateCol) * 1000)
            }
        }
        return out
    }
}
