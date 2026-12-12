package com.example.otomobilmedya

import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class MainActivity : AppCompatActivity() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val playlists = M3uParser.loadPlaylistsFromAssets(this)
        val totalStations = playlists.sumOf { it.stations.size }

        val statusText = TextView(this).apply {
            text = "Otomobil Medya Hazır.\n${playlists.size} M3U listesi, $totalStations radyo istasyonu yüklendi.\nAndroid Auto bağlandığında Google Haritalar ile yan yana çalışır."
            textSize = 15f
            setPadding(40, 48, 40, 24)
        }

        val toggleBtn = Button(this).apply {
            text = "Oynat / Duraklat"
            setOnClickListener {
                mediaController?.let { ctrl ->
                    if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
                }
            }
        }

        val listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 16, 32, 48)
        }

        for (playlist in playlists) {
            val header = TextView(this).apply {
                text = "\n${playlist.title} (${playlist.stations.size})"
                textSize = 16f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(8, 16, 8, 8)
            }
            listContainer.addView(header)

            for (station in playlist.stations) {
                val stationBtn = Button(this).apply {
                    text = station.title
                    isAllCaps = false
                    setOnClickListener {
                        mediaController?.let { ctrl ->
                            val item = MediaItem.Builder()
                                .setMediaId(station.id)
                                .setUri(Uri.parse(station.url))
                                .setMediaMetadata(
                                    MediaMetadata.Builder()
                                        .setTitle(station.title)
                                        .setArtist(station.group)
                                        .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
                                        .build()
                                )
                                .build()
                            ctrl.setMediaItem(item)
                            ctrl.prepare()
                            ctrl.play()
                            statusText.text = "Çalınıyor: ${station.title} (${station.group})"
                        }
                    }
                }
                listContainer.addView(stationBtn)
            }
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(statusText)
            addView(toggleBtn)
            addView(ScrollView(this@MainActivity).apply { addView(listContainer) })
        }
        setContentView(rootLayout)
    }

    override fun onStart() {
        super.onStart()
        val sessionToken = SessionToken(this, ComponentName(this, AutoMediaService::class.java))
        controllerFuture = MediaController.Builder(this, sessionToken).buildAsync()
        controllerFuture?.addListener({
            mediaController = controllerFuture?.get()
        }, MoreExecutors.directExecutor())
    }

    override fun onStop() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onStop()
    }
}

