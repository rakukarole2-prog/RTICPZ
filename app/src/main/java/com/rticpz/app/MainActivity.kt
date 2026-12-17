package com.rticpz.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(30, 30, 30, 30)
        layout.setBackgroundColor(Color.BLACK)

        val title = TextView(this)
        title.text = "RTICPZ"
        title.textSize = 36f
        title.setTextColor(Color.WHITE)
        title.gravity = Gravity.CENTER

        val subtitle = TextView(this)
        subtitle.text = "आपकी अपनी वीडियो दुनिया"
        subtitle.setTextColor(Color.LTGRAY)
        subtitle.textSize = 18f
        subtitle.gravity = Gravity.CENTER

        status = TextView(this)
        status.text = "अपनी फोटो या वीडियो चुनें"
        status.setTextColor(Color.WHITE)
        status.gravity = Gravity.CENTER

        val photo = Button(this)
        photo.text = "फोटो चुनें"
        photo.setOnClickListener {
            chooseMedia("image/*")
        }

        val video = Button(this)
        video.text = "वीडियो चुनें"
        video.setOnClickListener {
            chooseMedia("video/*")
        }

        val boom = Button(this)
        boom.text = "BOOM"
        boom.setOnClickListener {
            status.text = "BOOM!"
        }

        layout.addView(title)
        layout.addView(subtitle)
        layout.addView(photo)
        layout.addView(video)
        layout.addView(status)
        layout.addView(boom)

        setContentView(layout)
    }

    private fun chooseMedia(type: String) {
        val intent = Intent(Intent.ACTION_GET_CONTENT)
        intent.type = type
        startActivityForResult(intent, 100)
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            status.text = "फाइल चुन ली गई है"
        }
    }
}
