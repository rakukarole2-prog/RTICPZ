package com.rticpz.app

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.*

/**
 * RTICPZ device-side preferences.
 * Values are saved persistently. Account security, remote privacy enforcement,
 * push delivery and cloud controls are deliberately not represented as active
 * until the RTICPZ service is connected.
 */
class SettingsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("rticpz_settings", MODE_PRIVATE) }
    private lateinit var root: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(15, 15, 15)
        window.navigationBarColor = Color.rgb(15, 15, 15)
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 24)
            setBackgroundColor(Color.rgb(18, 18, 18))
        }
        scroll.addView(root)
        setContentView(scroll)
        render()
    }

    private fun render() {
        root.removeAllViews()
        title("RTICPZ Settings")
        note("Device settings are saved on this phone and remain after closing the app.")

        section("App preferences")
        spinnerSetting("App language", "language", listOf("English", "Hindi"), "English")
        spinnerSetting("Appearance", "appearance", listOf("Dark", "Light", "Use device setting"), "Dark")
        switchSetting("Reduce motion", "reduce_motion", false, "Accessibility preference saved locally.")
        spinnerSetting("Text size", "text_size", listOf("Small", "Standard", "Large", "Extra large"), "Standard")
        switchSetting("High contrast preference", "high_contrast", false, "Preference saved; full UI-wide accessibility styling is part of app QA.")

        section("Playback")
        spinnerSetting("Default playback speed", "playback_speed_label", listOf("0.5x", "0.75x", "1x", "1.25x", "1.5x", "2x"), "1x") { value ->
            val speed = value.removeSuffix("x").toFloatOrNull() ?: 1f
            prefs.edit().putFloat("playback_speed", speed).apply()
        }
        switchSetting("Captions on by default", "captions_default", false, "Applies to local media previews that have caption text.")
        switchSetting("Autoplay next local preview", "autoplay_local", false, "Local draft previews only; online autoplay will need feed services.")
        spinnerSetting("Playback quality preference", "quality_preference", listOf("Device original quality", "Prefer lower quality when online", "Ask each time"), "Device original quality")

        section("Data & downloads")
        switchSetting("Data saver preference", "data_saver", false, "Saved for future online media delivery; local files are not compressed.")
        spinnerSetting("Download preference", "download_preference", listOf("Ask before saving", "Wi-Fi only preference", "Allow device network"), "Ask before saving")
        switchSetting("Keep local draft media references", "keep_draft_refs", true, "Draft records stay on this phone until you delete them.")
        touchItem("Clear watch history") {
            AlertDialog.Builder(this).setTitle("Clear watch history?")
                .setMessage("This permanently clears the watch history stored on this phone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear") { _, _ ->
                    getSharedPreferences("rticpz_watch_history", MODE_PRIVATE).edit().clear().apply()
                    toast("Local watch history cleared.")
                }.show()
        }
        touchItem("Delete all local drafts") {
            AlertDialog.Builder(this).setTitle("Delete local drafts?")
                .setMessage("This removes saved video, photo and audio draft details from this phone. It does not delete any online content.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete") { _, _ ->
                    val draftStores = listOf(
                        "rticpz_video_upload" to "video_uri",
                        "rticpz_photo_upload" to "photo_uri",
                        "rticpz_audio_upload" to "audio_uri"
                    )
                    draftStores.forEach { (storeName, uriKey) ->
                        val store = getSharedPreferences(storeName, MODE_PRIVATE)
                        val savedUri = store.getString(uriKey, null)
                        if (!savedUri.isNullOrBlank()) {
                            try {
                                contentResolver.releasePersistableUriPermission(
                                    android.net.Uri.parse(savedUri),
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                                )
                            } catch (_: Exception) { }
                        }
                        store.edit().clear().apply()
                    }
                    toast("Local drafts cleared.")
                }.show()
        }

        section("Content & comments")
        spinnerSetting("Default draft visibility", "default_visibility", listOf("Private draft", "Public after server publishing", "Unlisted after server publishing"), "Private draft")
        switchSetting("Comments allowed preference", "comments_allowed", true, "Stored as a draft preference. Online comment enforcement requires the server.")
        switchSetting("Allow remix preference", "remix_allowed", false, "Stored locally for future publishing controls.")
        switchSetting("AI-generated / altered content label reminder", "ai_label_reminder", true, "Reminder preference saved on this device.")
        switchSetting("Copyright confirmation reminder", "copyright_reminder", true, "Reminder preference saved on this device.")

        section("Notifications")
        switchSetting("Creator activity notification preference", "notify_creator_activity", true, "Preference saved. Actual push notifications require account and server setup.")
        switchSetting("Replies and comments notification preference", "notify_replies", true, "Preference saved. Actual push notifications require account and server setup.")
        switchSetting("Safety and account alert preference", "notify_safety", true, "Preference saved. Actual account alerts require secure account services.")

        section("Privacy, security & account")
        note("Profile visibility and media access are not protected by a device-only switch. The server must enforce privacy and permissions.")
        touchItem("Open local profile settings") { startActivity(Intent(this, ProfileHubActivity::class.java)) }
        note("Account recovery, login session refresh and secure sign-out are available in the connected account screen. Account deletion and verified data export remain disabled until their server-side workflows and verification are implemented.")
        touchItem("Open Login, Account & Cloud") { startActivity(Intent(this, CloudDataActivity::class.java)) }

        section("About")
        note("RTICPZ app-side preferences • Offline/local build")
        touchItem("Reset device settings") {
            AlertDialog.Builder(this).setTitle("Reset settings?")
                .setMessage("All RTICPZ device preferences will return to their defaults.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset") { _, _ -> prefs.edit().clear().apply(); render(); toast("Settings reset.") }
                .show()
        }
        touchItem("Back to RTICPZ") { finish() }
    }

    private fun spinnerSetting(label: String, key: String, options: List<String>, default: String, onSave: ((String) -> Unit)? = null) {
        note(label)
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
        spinner.setSelection(options.indexOf(prefs.getString(key, default) ?: default).coerceAtLeast(0))
        root.addView(spinner, params())
        spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val value = options[position]
                prefs.edit().putString(key, value).apply()
                onSave?.invoke(value)
            }
        }
    }

    private fun switchSetting(label: String, key: String, default: Boolean, help: String) {
        val toggle = Switch(this).apply {
            text = label
            textSize = 15f
            setTextColor(Color.WHITE)
            buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            isChecked = prefs.getBoolean(key, default)
            setPadding(0, 7, 0, 7)
        }
        root.addView(toggle, params())
        toggle.setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
        note(help)
    }

    private fun section(value: String) {
        root.addView(TextView(this).apply {
            text = value
            textSize = 18f
            setTextColor(Color.rgb(255, 190, 70))
            setPadding(0, 18, 0, 7)
        })
    }

    private fun title(value: String) {
        root.addView(TextView(this).apply {
            text = value; textSize = 24f; setTextColor(Color.WHITE)
            gravity = Gravity.CENTER; setPadding(0, 8, 0, 14)
        })
    }

    private fun note(value: String) {
        root.addView(TextView(this).apply {
            text = value; textSize = 13f; setTextColor(Color.LTGRAY)
            setPadding(0, 6, 0, 6)
        })
    }

    private fun touchItem(value: String, action: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            isFocusable = true
            contentDescription = value
            setBackgroundResource(android.R.drawable.list_selector_background)
            setPadding(14, 14, 12, 14)
            minimumHeight = (58 * resources.displayMetrics.density).toInt()
        }
        row.addView(TextView(this).apply {
            text = value
            textSize = 16f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(this).apply {
            text = "›"
            textSize = 26f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(28, -2))
        row.setOnClickListener { action() }
        root.addView(row, params())
    }

    private fun params() = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 7 }
    private fun toast(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()
}
