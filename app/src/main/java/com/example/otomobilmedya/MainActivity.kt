package com.example.otomobilmedya

import android.content.ComponentName
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

class MainActivity : AppCompatActivity() {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val statusText = TextView(this).apply {
            text = "Otomobil Medya Hazır.\nAndroid Auto bağlandığında Google Haritalar ile yan yana çalışır."
            textSize = 16f
            setPadding(48, 64, 48, 32)
        }

        val toggleBtn = Button(this).apply {
            text = "Oynat / Duraklat"
            setOnClickListener {
                mediaController?.let { ctrl ->
                    if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
                }
            }
        }

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            addView(statusText)
            addView(toggleBtn)
        }
        setContentView(layout)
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
