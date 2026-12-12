package com.example.otomobilmedya

import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

/**
 * Android Auto ekranında Google Haritalar ile yan yana (bölünmüş ekran)
 * çalışan MediaLibraryService sınıfı.
 */
class AutoMediaService : MediaLibraryService() {

    private var mediaLibrarySession: MediaLibrarySession? = null
    private lateinit var player: ExoPlayer

    companion object {
        private const val ROOT_ID = "root"
        private const val RADIO_FOLDER_ID = "folder_radio"
        private const val MUSIC_FOLDER_ID = "folder_music"
    }

    private val radioItems by lazy {
        listOf(
            buildPlayableItem(
                id = "radio_1",
                title = "Joy Türk",
                artist = "Canlı Yayın",
                // Kendi geçerli radyo akış URL'nizi buraya ekleyin (MP3/AAC/HLS)
                uri = "https://playerservices.streamtheworld.com/api/livestream-redirect/JOY_TURK_SC"
            ),
            buildPlayableItem(
                id = "radio_2",
                title = "Süper FM",
                artist = "Canlı Yayın",
                uri = "https://playerservices.streamtheworld.com/api/livestream-redirect/SUPER_FM_SC"
            )
        )
    }

    private val musicItems by lazy {
        listOf(
            buildPlayableItem(
                id = "music_1",
                title = "Gece Sürüşü (Synthwave)",
                artist = "Yol Çalma Listesi",
                uri = "https://example.com/music/gece-surusu.mp3"
            ),
            buildPlayableItem(
                id = "music_2",
                title = "Ankara Sabahı (Lo-Fi)",
                artist = "Yol Çalma Listesi",
                uri = "https://example.com/music/ankara-sabahi.mp3"
            )
        )
    }

    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        mediaLibrarySession = MediaLibrarySession.Builder(this, player, LibraryCallback())
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? {
        return mediaLibrarySession
    }

    override fun onDestroy() {
        mediaLibrarySession?.run {
            player.release()
            release()
            mediaLibrarySession = null
        }
        super.onDestroy()
    }

    private fun buildFolderItem(id: String, title: String): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setIsBrowsable(true)
            .setIsPlayable(false)
            .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_MIXED)
            .build()
        return MediaItem.Builder()
            .setMediaId(id)
            .setMediaMetadata(metadata)
            .build()
    }

    private fun buildPlayableItem(id: String, title: String, artist: String, uri: String): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setIsBrowsable(false)
            .setIsPlayable(true)
            .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
            .build()
        return MediaItem.Builder()
            .setMediaId(id)
            .setUri(Uri.parse(uri))
            .setMediaMetadata(metadata)
            .build()
    }

    private inner class LibraryCallback : MediaLibrarySession.Callback {
        override fun onGetLibraryRoot(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<MediaItem>> {
            val root = buildFolderItem(ROOT_ID, "Otomobil Medya")
            return Futures.immediateFuture(LibraryResult.ofItem(root, params))
        }

        override fun onGetChildren(
            session: MediaLibrarySession,
            browser: MediaSession.ControllerInfo,
            parentId: String,
            page: Int,
            pageSize: Int,
            params: LibraryParams?
        ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
            val children = when (parentId) {
                ROOT_ID -> listOf(
                    buildFolderItem(RADIO_FOLDER_ID, "Canlı Radyo"),
                    buildFolderItem(MUSIC_FOLDER_ID, "Müzik Listesi")
                )
                RADIO_FOLDER_ID -> radioItems
                MUSIC_FOLDER_ID -> musicItems
                else -> emptyList()
            }
            return Futures.immediateFuture(LibraryResult.ofItemList(children, params))
        }

        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: MutableList<MediaItem>
        ): ListenableFuture<MutableList<MediaItem>> {
            val allItems = (radioItems + musicItems).associateBy { it.mediaId }
            val resolved = mediaItems.map { item -> allItems[item.mediaId] ?: item }.toMutableList()
            return Futures.immediateFuture(resolved)
        }
    }
}
