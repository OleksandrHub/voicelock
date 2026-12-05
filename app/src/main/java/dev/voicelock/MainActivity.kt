package dev.voicelock

import android.Manifest
import android.app.Activity
import android.media.AudioManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {

    // #region UI
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)

        val audioManager = getSystemService(AudioManager::class.java)
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_VOICE_CALL)

        val label = TextView(this).apply { textSize = 20f }
        val seekBar = SeekBar(this).apply {
            this.max = max
            progress = Prefs.level(this@MainActivity).coerceIn(0, max)
        }
        val toggle = Button(this)

        fun refresh() {
            label.text = "Voice call volume: ${seekBar.progress} / $max"
            toggle.text = if (Prefs.enabled(this)) "Stop" else "Start"
        }

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, value: Int, fromUser: Boolean) {
                Prefs.setLevel(this@MainActivity, value)
                refresh()
            }

            override fun onStartTrackingTouch(bar: SeekBar) = Unit
            override fun onStopTrackingTouch(bar: SeekBar) = Unit
        })

        toggle.setOnClickListener {
            val next = !Prefs.enabled(this)
            Prefs.setEnabled(this, next)
            if (next) VolumeLockService.start(this) else VolumeLockService.stop(this)
            refresh()
        }

        setContentView(
            LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(64, 64, 64, 64)
                addView(label)
                addView(seekBar)
                addView(toggle)
            }
        )
        refresh()
    }
    // #endregion
}
