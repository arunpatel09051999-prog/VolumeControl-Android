package com.patel.volumecontrol

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var audio: AudioManager
    private val streams = listOf(
        Triple("Media", AudioManager.STREAM_MUSIC, "Music, videos and games"),
        Triple("Ringtone", AudioManager.STREAM_RING, "Incoming call volume"),
        Triple("Alarm", AudioManager.STREAM_ALARM, "Alarm volume")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(0xFFF7F8FC.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Volume Control"
            textSize = 28f
            setTextColor(0xFF172033.toInt())
        })
        root.addView(TextView(this).apply {
            text = "Control your sound without the physical buttons."
            textSize = 14f
            setTextColor(0xFF596579.toInt())
            setPadding(0, 8, 0, 24)
        })

        streams.forEach { (label, stream, description) ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 16, 18, 16)
                setBackgroundColor(0xFFFFFFFF.toInt())
            }
            card.addView(TextView(this).apply {
                text = label
                textSize = 19f
                setTextColor(0xFF172033.toInt())
            })
            card.addView(TextView(this).apply {
                text = description
                textSize = 12f
                setTextColor(0xFF687386.toInt())
            })
            val value = TextView(this).apply {
                textSize = 14f
                setTextColor(0xFF334155.toInt())
                setPadding(0, 12, 0, 0)
            }
            val slider = SeekBar(this).apply {
                max = audio.getStreamMaxVolume(stream)
                progress = audio.getStreamVolume(stream)
            }
            fun refresh() {
                slider.progress = audio.getStreamVolume(stream)
                value.text = "${audio.getStreamVolume(stream)} / ${audio.getStreamMaxVolume(stream)}"
            }
            slider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) audio.setStreamVolume(stream, progress, 0)
                    value.text = "${audio.getStreamVolume(stream)} / ${audio.getStreamMaxVolume(stream)}"
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
            refresh()
            card.addView(slider)
            card.addView(value)

            val controls = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, 12, 0, 0)
            }
            val down = Button(this).apply { text = "−"; textSize = 20f }
            val up = Button(this).apply { text = "+"; textSize = 20f }
            val mute = Button(this).apply { text = "Mute" }
            down.setOnClickListener {
                audio.adjustStreamVolume(stream, AudioManager.ADJUST_LOWER, 0)
                refresh()
            }
            up.setOnClickListener {
                audio.adjustStreamVolume(stream, AudioManager.ADJUST_RAISE, 0)
                refresh()
            }
            mute.setOnClickListener {
                val prefs = getPreferences(Context.MODE_PRIVATE)
                val key = "last_$stream"
                val current = audio.getStreamVolume(stream)
                if (current > 0) {
                    prefs.edit().putInt(key, current).apply()
                    audio.setStreamVolume(stream, 0, 0)
                    mute.text = "Unmute"
                } else {
                    val previous = prefs.getInt(key, maxOf(1, audio.getStreamMaxVolume(stream) / 2))
                    audio.setStreamVolume(stream, previous.coerceIn(1, audio.getStreamMaxVolume(stream)), 0)
                    mute.text = "Mute"
                }
                refresh()
            }
            controls.addView(down, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            controls.addView(up, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            controls.addView(mute, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.2f))
            card.addView(controls)
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            params.bottomMargin = 16
            root.addView(card, params)
        }
        root.addView(TextView(this).apply {
            text = "Android may restrict some ringtone changes. This app provides software controls; it cannot repair the physical button."
            textSize = 12f
            setTextColor(0xFF687386.toInt())
            setPadding(4, 4, 4, 8)
        })
        setContentView(root)
    }
}
