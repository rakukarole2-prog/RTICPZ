package com.rticpz.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.VideoView
import java.util.Locale

/** RTICPZ media-selection build. Selection and local preview work; server publishing is not implemented. */
class MainActivity : Activity() {
    private lateinit var content: LinearLayout
    private var selectedUri: Uri? = null
    private var selectedType: String = ""
    private var selectedName: String = ""
    private var selectedSize: Long? = null
    private var boomCount = 0
    private var mediaPlayer: MediaPlayer? = null
    private var activeVideo: VideoView? = null
    private var preparedVideoPlayer: MediaPlayer? = null
    private var videoPlaybackSpeed: Float = 1.0f
    private var lastMessage: String = ""
    private var pendingMediaScreen: String = "video"
    private var isHomeScreen = true
    private var pendingTrimStartMs: Long = 0L
    private var pendingTrimEndMs: Long = 0L
    private var isExportingVideo: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(15, 15, 15)
        window.navigationBarColor = Color.rgb(15, 15, 15)
        videoPlaybackSpeed = getSharedPreferences("rticpz_settings", MODE_PRIVATE)
            .getFloat("playback_speed", 1.0f).coerceIn(0.5f, 2.0f)
        buildShell()
        showHome()
    }

    override fun onPause() {
        // Never leave local media playing after the app loses the foreground.
        try {
            if (activeVideo?.isPlaying == true) activeVideo?.pause()
        } catch (_: Exception) { }
        try {
            if (mediaPlayer?.isPlaying == true) mediaPlayer?.pause()
        } catch (_: Exception) { }
        super.onPause()
    }

    override fun onDestroy() {
        releaseAudio()
        activeVideo?.stopPlayback()
        activeVideo = null
        preparedVideoPlayer = null
        super.onDestroy()
    }

    @Deprecated("Use Android predictive back navigation in a future navigation-component build")
    override fun onBackPressed() {
        if (!isHomeScreen) showHome() else super.onBackPressed()
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(18, 18, 18))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 8, 16, 8)
            setBackgroundColor(Color.BLACK)
            contentDescription = "RTICPZ brand header"
        }
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.rticpz_logo)
            contentDescription = "RTICPZ logo"
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        header.addView(logo, LinearLayout.LayoutParams(dp(54), dp(54)))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 0, 0, 0)
        }
        brand.addView(TextView(this).apply {
            text = "RTICPZ"
            textSize = 21f
            setTextColor(Color.WHITE)
            setTypeface(null, android.graphics.Typeface.BOLD_ITALIC)
        })
        brand.addView(TextView(this).apply {
            text = "Create • Watch • Connect"
            textSize = 11f
            setTextColor(Color.LTGRAY)
        })
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        root.addView(header, LinearLayout.LayoutParams(-1, -2))

        // Horizontal Home discovery categories, matching the reference layout.
        val categoryScroll = android.widget.HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setBackgroundColor(Color.BLACK)
        }
        val categories = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(5), dp(10), dp(7))
        }
        fun category(label: String, action: () -> Unit) {
            val chip = TextView(this).apply {
                text = label
                textSize = 15f
                setTextColor(Color.WHITE)
                gravity = Gravity.CENTER
                setPadding(dp(15), dp(9), dp(15), dp(9))
                isClickable = true
                isFocusable = true
                setBackgroundResource(android.R.drawable.list_selector_background)
                contentDescription = "$label category"
                setOnClickListener { action() }
            }
            categories.addView(chip, LinearLayout.LayoutParams(-2, -2).apply {
                rightMargin = dp(5)
            })
        }
        category("Home") { showHome() }
        category("Subs") { showCategoryNotice("Subscriptions", "Connected creators and their latest posts will appear after real account/feed connection.") }
        category("Music") { showMusic() }
        category("Live") { showCategoryNotice("Live", "Live streaming will appear here only after live-server and safety controls are ready.") }
        category("Podcasts") { showCategoryNotice("Podcasts", "Podcasts will appear here when real podcast publishing and playback are connected.") }
        category("More") { showMore() }
        categoryScroll.addView(categories)
        root.addView(categoryScroll, LinearLayout.LayoutParams(-1, -2))

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 24)
        }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val nav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(2, 5, 2, 5)
            setBackgroundColor(Color.BLACK)
        }
        nav.addView(navButton("⌂\\nHome") { showHome() }, weightParams())
        nav.addView(navButton("▷\\nShorts") { showShorts() }, weightParams())
        nav.addView(navButton("+\\nCreate") { showCreate() }, weightParams())
        nav.addView(navButton("●\\nProfile") { showProfile() }, weightParams())
        root.addView(nav)
        setContentView(root)
    }

    private fun showMusic() {
        clearContent()
        heading("Music & Audio")
        note("Local audio selection, playback and edit-mix setup.")
        actionButton("Upload Audio Draft") { showAudioUpload() }
        actionButton("Choose Background Music") { showVideoEditor() }
        actionButton("Audio Copyright & Rights") { showAudioRights() }
        actionButton("Back to Home") { showHome() }
        note("No demo songs, fake search or online music catalogue is included. Public music catalogues and licensed tracks require server and rights management.")
    }

    private fun showAudioUpload() {
        clearContent()
        heading("Audio Upload")
        val prefs=getSharedPreferences("rticpz_audio_upload",MODE_PRIVATE)
        val saved=prefs.getString("audio_uri",null)
        if (selectedUri != null && !selectedType.startsWith("audio/")) {
            selectedUri = null; selectedType = ""; selectedName = ""; selectedSize = null
        }
        if(selectedUri==null && !saved.isNullOrBlank()) try {
            selectedUri=Uri.parse(saved)
            selectedType=contentResolver.getType(selectedUri!!) ?: "audio/*"
            selectedName=prefs.getString("audio_name","Saved audio") ?: "Saved audio"
            selectedSize=querySize(selectedUri!!)
        } catch (_:Exception) { selectedUri=null }
        note("Choose audio from your phone and preview it locally. This screen saves a single audio draft record; it does not publish online.")
        actionButton("Choose audio file") { chooseMedia("audio/*") }
        if(selectedUri!=null && selectedType.startsWith("audio/")) showSelectedFile(content)
        else note("No audio selected.")
        val title=android.widget.EditText(this).apply {
            hint="Audio title"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            setText(prefs.getString("audio_title","")); setPadding(12,10,12,10); setBackgroundColor(Color.rgb(45,45,45))
            content.addView(this,LinearLayout.LayoutParams(-1,-2))
        }
        val creator=android.widget.EditText(this).apply {
            hint="Artist / Creator"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            setText(prefs.getString("audio_creator","")); setPadding(12,10,12,10); setBackgroundColor(Color.rgb(45,45,45))
            content.addView(this,LinearLayout.LayoutParams(-1,-2))
        }
        val description=android.widget.EditText(this).apply {
            hint="Description"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            setText(prefs.getString("audio_description","")); minLines=3; setPadding(12,10,12,10); setBackgroundColor(Color.rgb(45,45,45))
            content.addView(this,LinearLayout.LayoutParams(-1,-2))
        }
        val rights=android.widget.CheckBox(this).apply {
            text="I confirm I own this audio or have permission to share it"
            setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE)
            isChecked=prefs.getBoolean("audio_rights_confirmed",false); content.addView(this)
        }
        actionButton("Save audio draft") {
            if(selectedUri==null || !selectedType.startsWith("audio/")) { showMessage("Choose an audio file first."); return@actionButton }
            if(title.text.toString().trim().isBlank() || creator.text.toString().trim().isBlank()) { showMessage("Enter audio title and creator/artist."); return@actionButton }
            if(!rights.isChecked) { showMessage("Confirm audio rights before saving the draft."); return@actionButton }
            prefs.edit().putString("audio_uri",selectedUri.toString()).putString("audio_name",selectedName)
                .putString("audio_mime",selectedType).putLong("audio_size_bytes",selectedSize ?: -1L)
                .putLong("audio_saved_at",System.currentTimeMillis())
                .putString("audio_title",title.text.toString().trim()).putString("audio_creator",creator.text.toString().trim())
                .putString("audio_description",description.text.toString().trim()).putBoolean("audio_rights_confirmed",true)
                .putString("audio_draft_status","Saved locally").apply()
            android.widget.Toast.makeText(this,"Audio draft saved on this device. Not uploaded.",android.widget.Toast.LENGTH_SHORT).show()
        }
        actionButton("Upload this audio to my private cloud") { openPrivateCloudUpload() }
        actionButton("View Drafts") { showDrafts() }
        actionButton("Back to Music") { showMusic() }
    }

    private fun showAudioRights() {
        clearContent()
        heading("Audio Details & Copyright")
        note(if (selectedUri != null && selectedType.startsWith("audio/")) {
            "Selected file: $selectedName"
        } else {
            "No audio file selected. Choose an audio file from Music > Audio Upload."
        })
        note("Required details for a future upload: audio title, creator/artist, description, language and category.")
        note("Copyright check: upload only audio you created, own, or are licensed/authorized to distribute.")
        note("Do not upload commercial songs, samples or recordings without the required rights. A rights declaration, reporting, takedown and appeal process must be connected before public publishing.")
        actionButton("Choose audio file") { showAudioUpload() }
        actionButton("Back to Music") { showMusic() }
    }

    private fun showPolicy(title: String) {
        clearContent()
        heading(title)
        val text = when (title) {
            "Privacy Policy" -> listOf(
                "RTICPZ should collect only information needed to provide and protect the service.",
                "Do not publish passwords, OTPs, identity documents, precise location, school details or private contact information.",
                "Profile visibility and media visibility must be enforced by the server, not only by a switch on this device.",
                "Users must be able to request account data export and deletion through a verified account process.",
                "This in-app summary is a draft notice. A complete jurisdiction-specific privacy notice and retention schedule are required before public launch."
            )
            "Terms & Conditions" -> listOf(
                "Use RTICPZ lawfully and provide accurate account and content information.",
                "You may upload only content you created, own or are authorized to distribute.",
                "Do not upload unlawful, harmful, deceptive, infringing or privacy-violating content.",
                "RTICPZ may review reports and apply proportionate actions under published rules, with an appeal route.",
                "This is a draft summary, not final legal terms. Obtain legal review before public launch."
            )
            "Copyright Policy" -> listOf(
                "Upload only movies, videos, photos and audio that you own or have permission to distribute.",
                "A movie being available elsewhere does not give permission to copy or redistribute it.",
                "Rights declarations and supporting license evidence must be reviewed before public movie distribution.",
                "Rights holders need a complaint route; uploaders need a counter-notice and appeal route.",
                "Offline downloads must be enabled only when the applicable license explicitly permits them."
            )
            "Community Guidelines" -> listOf(
                "Treat people respectfully. Do not harass, threaten, exploit or impersonate others.",
                "Do not share private information or images of people without appropriate permission.",
                "Do not post dangerous challenges, exploitative material or content that puts young people at risk.",
                "Use report and block tools for safety concerns. Serious reports require trained human review.",
                "The final guidelines and moderation process must be reviewed before public uploads are opened."
            )
            else -> listOf(
                "Use report and block controls when content or an account appears unsafe.",
                "RTICPZ must provide clear reporting categories, review status, reasoned decisions and an appeal route.",
                "Live streaming, public live chat, gifts and payouts remain disabled until moderation and age safeguards are independently tested.",
                "Protect account credentials. RTICPZ staff must never ask you to share a password or OTP."
            )
        }
        text.forEachIndexed { index, item -> note("${index + 1}. $item") }
        note("Important: this is an in-app draft information page. It does not replace final legal documents or server-enforced controls.")
        actionButton("Back to More") { showMore() }
    }

    private fun showMore() {
        clearContent()
        heading("More")
        note("RTICPZ — local creator tools plus private Supabase upload test. Public feed and publishing are not live in this build.")
        actionButton("Create Video / Save Draft") { showCreate() }
        actionButton("Upload Photo") { showPhotoUpload() }
        actionButton("Upload Audio") { showAudioUpload() }
        actionButton("Video Editor — edit setup") { showVideoEditor() }
        actionButton("Login / Account & Cloud") { startActivity(Intent(this, CloudDataActivity::class.java)) }
        actionButton("Creator Desk") { showDashboard() }
        actionButton("My Profile") { showProfile() }
        actionButton("Video Drafts") { showDrafts() }
        actionButton("Watch History") { showWatchHistory() }
        actionButton("Settings") { showSettings() }
        actionButton("Privacy Policy") { showPolicy("Privacy Policy") }
        actionButton("Terms & Conditions") { showPolicy("Terms & Conditions") }
        actionButton("Copyright Policy") { showPolicy("Copyright Policy") }
        actionButton("Community Guidelines") { showPolicy("Community Guidelines") }
        actionButton("Safety Center") { showPolicy("Safety Center") }
        note("Online feed, public publishing, subscriptions, search, comments, reports, live, podcasts, ads and creator payouts require the server phase and are not presented as working features here.")
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, -2, 1f)

    private fun navButton(label: String, action: () -> Unit) = touchItem(label, null, action, compact = true)

    private fun clearContent() {
        isHomeScreen = false
        activeVideo?.stopPlayback()
        activeVideo = null
        preparedVideoPlayer = null
        videoPlaybackSpeed = 1.0f
        releaseAudio()
        content.removeAllViews()
    }

    private fun heading(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 23f
            setTextColor(Color.WHITE)
            setPadding(0, 8, 0, 12)
        })
    }

    private fun note(value: String) {
        content.addView(TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 5, 0, 10)
        })
    }

    private fun actionButton(label: String, action: () -> Unit) {
        content.addView(touchItem(label, null, action), LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 2 })
    }

    private fun touchItem(label: String, subtitle: String? = null, action: () -> Unit, compact: Boolean = false): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            isFocusable = true
            contentDescription = label
            setBackgroundResource(android.R.drawable.list_selector_background)
            setPadding(if (compact) 8 else 14, if (compact) 9 else 14, 12, if (compact) 9 else 14)
            minimumHeight = ((if (compact) 48 else 58) * resources.displayMetrics.density).toInt()
        }
        val title = TextView(this).apply {
            text = label
            textSize = if (compact) 12f else 16f
            setTextColor(Color.WHITE)
        }
        val textColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        textColumn.addView(title)
        if (!subtitle.isNullOrBlank()) textColumn.addView(TextView(this).apply {
            text = subtitle
            textSize = 12f
            setTextColor(Color.LTGRAY)
        })
        row.addView(textColumn, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(this).apply {
            text = "›"
            textSize = if (compact) 20f else 26f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(28, -2))
        row.setOnClickListener { action() }
        return row
    }

    // Touch-first navigation row: use for entering screens, not for ON/OFF settings.
    private fun settingsRow(label: String, subtitle: String? = null, action: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            isClickable = true
            isFocusable = true
            setBackgroundResource(android.R.drawable.list_selector_background)
            setPadding(14, 12, 12, 12)
            minimumHeight = (56 * resources.displayMetrics.density).toInt()
        }
        val textColumn = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        textColumn.addView(TextView(this).apply {
            text = label
            textSize = 16f
            setTextColor(Color.WHITE)
        })
        if (!subtitle.isNullOrBlank()) textColumn.addView(TextView(this).apply {
            text = subtitle
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 3, 0, 0)
        })
        row.addView(textColumn, LinearLayout.LayoutParams(0, -2, 1f))
        row.addView(TextView(this).apply {
            text = "›"
            textSize = 28f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(36, -2))
        row.setOnClickListener { action() }
        content.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 2 })
        content.addView(android.view.View(this).apply {
            setBackgroundColor(Color.rgb(48, 48, 48))
        }, LinearLayout.LayoutParams(-1, 1))
    }

    private fun openPrivateCloudUpload() {
        val uri = selectedUri
        if (uri == null) {
            android.widget.Toast.makeText(this, "Choose a video, photo or audio file first.", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        val mime = selectedType.ifBlank { contentResolver.getType(uri) ?: "application/octet-stream" }
        if (!(mime.startsWith("video/") || mime.startsWith("image/") || mime.startsWith("audio/"))) {
            showMessage("Only video, photo and audio files can be sent to the private cloud.")
            return
        }
        val intent = Intent(this, CloudDataActivity::class.java).apply {
            setDataAndType(uri, mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(intent)
    }

    private fun showHome() {
        clearContent()
        isHomeScreen = true

        // YouTube-inspired two-column creator feed layout, branded for RTICPZ.
        val feedGrid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(12))
        }
        fun feedTile(title: String): LinearLayout {
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundColor(Color.rgb(20, 20, 20))
                isClickable = true
                isFocusable = true
                setOnClickListener { showCategoryNotice("RTICPZ Feed", "This space will show real published creator posts. No sample video or placeholder media is being passed off as real content.") }
            }
            val media = FrameLayout(this).apply {
                setBackgroundColor(Color.rgb(32, 32, 32))
            }
            val play = TextView(this).apply {
                text = "▷"
                textSize = 34f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
            }
            media.addView(play, FrameLayout.LayoutParams(-1, -1))
            tile.addView(media, LinearLayout.LayoutParams(-1, dp(150)))
            tile.addView(TextView(this).apply {
                text = title
                textSize = 13f
                setTextColor(Color.WHITE)
                setPadding(dp(8), dp(8), dp(8), dp(10))
                gravity = Gravity.CENTER_VERTICAL
            })
            return tile
        }
        fun feedRow(left: String, right: String) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            row.addView(feedTile(left), LinearLayout.LayoutParams(0, -2, 1f).apply {
                rightMargin = dp(3)
            })
            row.addView(feedTile(right), LinearLayout.LayoutParams(0, -2, 1f).apply {
                leftMargin = dp(3)
            })
            feedGrid.addView(row, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(7)
            })
        }
        feedRow("No public video yet", "No public video yet")
        feedRow("No public photo yet", "No public photo yet")
        content.addView(feedGrid, LinearLayout.LayoutParams(-1, -2))
        note("RTICPZ creator posts will appear here after they are genuinely published to the live feed. These tiles are empty layout spaces, not demo content.")
        actionButton("Create Video") { showCreate() }
        actionButton("Upload Photo") { showPhotoUpload() }
        actionButton("Upload Audio") { showAudioUpload() }
    }

    private fun showShorts() {
        clearContent()
        heading("RTICPZ Shorts")
        note("Short vertical videos from RTICPZ creators will appear here when the real server feed is connected. No sample or demo videos are displayed.")
        val empty = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(48), dp(18), dp(48))
            setBackgroundColor(Color.BLACK)
        }
        empty.addView(TextView(this).apply {
            text = "▷"
            textSize = 52f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        empty.addView(TextView(this).apply {
            text = "Shorts feed is waiting for real creator posts"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        })
        content.addView(empty, LinearLayout.LayoutParams(-1, -1))
    }

    private fun showCategoryNotice(title: String, message: String) {
        clearContent()
        heading(title)
        note(message)
        actionButton("Back to Home") { showHome() }
    }

    private fun showWatchHistory() {
        clearContent()
        heading("Local Watch History")
        val history = getSharedPreferences("rticpz_watch_history", MODE_PRIVATE)
        val items = (history.getString("items", "") ?: "").split("\n").filter { it.isNotBlank() }
        if (items.isEmpty()) {
            note("No videos have been played in this app yet.")
        } else {
            items.forEachIndexed { index, item -> dashboardRow("${index + 1}. Recently played", item) }
            actionButton("Clear watch history") {
                android.app.AlertDialog.Builder(this)
                    .setTitle("Clear local watch history?")
                    .setMessage("This removes the playback list stored on this phone.")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Clear") { _, _ -> history.edit().clear().apply(); showWatchHistory() }
                    .show()
            }
        }
        note("This list is stored only on this phone. It is not synced to an online RTICPZ account.")
        actionButton("Back to More") { showMore() }
    }

    private fun showDashboard() {
        clearContent()
        heading("Creator Desk")
        note("Your local creator workspace")
        actionButton("Create Video") { showCreate() }
        actionButton("Upload Photo") { showPhotoUpload() }
        actionButton("Upload Audio") { showAudioUpload() }
        actionButton("Edit Video") { showVideoEditor() }
        actionButton("My Profile") { showProfile() }
        actionButton("Drafts") { showDrafts() }
        actionButton("Open Cloud Creator Analytics") { startActivity(Intent(this, CloudDataActivity::class.java).putExtra("show_creator_analytics", true)) }
        note("Views, retention, subscribers, BOOM/BOOMER totals, tasks, gifts, revenue and analytics are not shown as demo figures. They will be connected to verified server data in the next phase.")
        actionButton("Back to More") { showMore() }
    }

    private fun dashboardRow(label: String, value: String) {
        content.addView(TextView(this).apply {
            text = "$label\n$value"
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(12, 12, 12, 12)
            setBackgroundColor(Color.rgb(38, 38, 38))
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
    }

    private fun showProfile() {
        clearContent()
        heading("My Profile")
        val prefs = getSharedPreferences("rticpz_profile", MODE_PRIVATE)
        dashboardRow("Display name", prefs.getString("name", "").orEmpty().ifBlank { "Not set" })
        dashboardRow("Username", prefs.getString("username", "").orEmpty().let { if (it.isBlank()) "Not set" else "@$it" })
        dashboardRow("Bio", prefs.getString("bio", "").orEmpty().ifBlank { "Not set" })
        dashboardRow("Local profile visibility preference", prefs.getString("visibility", "Public") ?: "Public")
        dashboardRow("Creator profile preference", if (prefs.getBoolean("creator_profile", false)) "Enabled" else "Off")
        dashboardRow("Creator links", prefs.getString("creator_links", "").orEmpty().ifBlank { "Not added" })
        note("This is your device profile view. Online visibility is not enforced by local preferences. Sync your profile after logging into RTICPZ Cloud.")
        actionButton("Connect account and sync profile") {
            startActivity(Intent(this, CloudDataActivity::class.java).putExtra("sync_profile_after_login", true))
        }
        actionButton("Full Profile Setup — Photo, Cover & Content") {
            startActivity(Intent(this, ProfileHubActivity::class.java))
        }
        actionButton("My private cloud uploads") {
            startActivity(Intent(this, CloudDataActivity::class.java).putExtra("show_cloud_media", true))
        }
        actionButton("Back to More") { showMore() }
    }

    private fun showSettingsSection(section: String) {
        clearContent()
        heading("$section Settings")
        when (section) {
            "My profile" -> {
                startActivity(Intent(this, ProfileHubActivity::class.java))
                return
            }
            "Video Editor" -> {
                note("Editor controls and audio-mix levels are managed in the Video Editor screen only, to avoid duplicate settings.")
                note("The editor currently saves an edit plan locally; it does not render or export a finished video.")
                actionButton("Open Video Editor") { showVideoEditor() }
            }
            "Upload" -> {
                val prefs=getSharedPreferences("rticpz_video_upload",MODE_PRIVATE)
                val options=listOf("Private","Unlisted","Public")
                val visibility=android.widget.Spinner(this).apply {
                    adapter=android.widget.ArrayAdapter(this@MainActivity,android.R.layout.simple_spinner_dropdown_item,options)
                    setSelection(options.indexOf(prefs.getString("visibility","Private")).coerceAtLeast(0))
                }
                content.addView(visibility,LinearLayout.LayoutParams(-1,-2))
                val comments=android.widget.CheckBox(this).apply { text="Allow comments by default in drafts"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE); isChecked=prefs.getBoolean("comments",true) }
                content.addView(comments)
                val sharing=android.widget.CheckBox(this).apply { text="Allow sharing by default in drafts"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE); isChecked=prefs.getBoolean("sharing",true) }
                content.addView(sharing)
                actionButton("Save upload defaults") {
                    prefs.edit().putString("visibility",visibility.selectedItem.toString()).putBoolean("comments",comments.isChecked).putBoolean("sharing",sharing.isChecked).apply()
                    android.widget.Toast.makeText(this,"Upload defaults saved on this device.",android.widget.Toast.LENGTH_SHORT).show()
                }
                actionButton("Open Video Upload") { showCreate() }
            }
            "Photo Upload" -> {
                note("Photo title, description, category, draft visibility, rights declaration and AI label are managed on the Photo Upload screen.")
                actionButton("Open Photo Upload") { showPhotoUpload() }
            }
            "Music & Audio" -> {
                note("Audio mix levels are managed in Video Editor Preferences, so the controls are not duplicated here.")
                actionButton("Open Video Editor Preferences") { showSettingsSection("Video Editor") }
                actionButton("Open Audio Upload") { showAudioUpload() }
            }
            "Drafts" -> {
                val prefs=getSharedPreferences("rticpz_video_upload",MODE_PRIVATE)
                val confirm=android.widget.CheckBox(this).apply { text="Confirm before deleting video draft"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE); isChecked=prefs.getBoolean("confirm_draft_delete",true) }
                content.addView(confirm)
                actionButton("Save draft preference") { prefs.edit().putBoolean("confirm_draft_delete",confirm.isChecked).apply(); showMessage("Draft preference saved locally.") }
                actionButton("Open Drafts") { showDrafts() }
            }
            else -> {
                note("No active local setting is associated with this feature in this install. Server-only settings are not shown as fake controls.")
            }
        }
        actionButton("Back to Settings") { showSettings() }
    }

    private fun showCanonicalProfileSettings() {
        clearContent()
        heading("Profile Settings")
        note("These settings and profile details use the same on-device profile record as the Profile screen.")
        val prefs = getSharedPreferences("rticpz_profile", MODE_PRIVATE)
        fun field(label: String, key: String, multi: Boolean = false): android.widget.EditText {
            note(label)
            return android.widget.EditText(this).apply {
                hint = label
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                setPadding(12, 9, 12, 9)
                setBackgroundColor(Color.rgb(45, 45, 45))
                setText(prefs.getString(key, "").orEmpty())
                if (multi) minLines = 3 else isSingleLine = true
                content.addView(this, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
            }
        }
        val name = field("Display name", "name")
        val username = field("Username", "username")
        val bio = field("Bio / Description", "bio", true)
        val links = field("Creator links", "creator_links", true)
        fun check(label: String, key: String, default: Boolean) =
            android.widget.CheckBox(this).apply {
                text = label
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
                isChecked = prefs.getBoolean(key, default)
                content.addView(this, LinearLayout.LayoutParams(-1, -2))
            }
        val creator = check("Creator profile", "creator_profile", false)
        val badge = check("Show creator badge", "creator_badge_visible", true)
        val discovery = check("Allow profile discovery", "profile_discoverable", true)
        note("Profile visibility")
        val visibility = android.widget.Spinner(this)
        val choices = listOf("Public", "Private")
        visibility.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, choices)
        visibility.setSelection(if (prefs.getString("visibility", "Public") == "Private") 1 else 0)
        content.addView(visibility, LinearLayout.LayoutParams(-1, -2))
        actionButton("Save profile settings") {
            val cleanName = name.text.toString().trim()
            val cleanUsername = username.text.toString().trim().removePrefix("@")
            if (cleanName.isBlank() || cleanUsername.isBlank()) {
                showMessage("Please enter both display name and username.")
            } else if (!cleanUsername.matches(Regex("[A-Za-z0-9._]{3,30}"))) {
                showMessage("Username must be 3–30 characters and use only letters, numbers, dots or underscores.")
            } else {
                prefs.edit()
                    .putString("name", cleanName)
                    .putString("username", cleanUsername)
                    .putString("bio", bio.text.toString().trim())
                    .putString("creator_links", links.text.toString().trim())
                    .putBoolean("creator_profile", creator.isChecked)
                    .putBoolean("creator_badge_visible", badge.isChecked)
                    .putBoolean("profile_discoverable", discovery.isChecked)
                    .putString("visibility", visibility.selectedItem.toString())
                    .apply()
                android.widget.Toast.makeText(this, "Profile settings saved on this device.", android.widget.Toast.LENGTH_SHORT).show()
                showProfile()
            }
        }
        actionButton("Reset profile preferences") {
            android.app.AlertDialog.Builder(this)
                .setTitle("Reset profile preferences?")
                .setMessage("This clears profile details and visibility preferences stored on this phone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset") { _, _ ->
                    prefs.edit().clear().apply()
                    showProfile()
                }.show()
        }
        actionButton("Back to Profile") { showProfile() }
        note("Public/private visibility and discovery settings are only stored locally. They do not enforce online privacy until server-side account controls are connected.")
    }

    private fun showPhotoUpload() {
        clearContent()
        heading("RTICPZ Photo Upload")
        note("Choose a photo, add title and details, preview it, then save a local draft. Online publishing is not available in this build.")
        val prefs = getSharedPreferences("rticpz_photo_upload", MODE_PRIVATE)
        val savedPhoto = prefs.getString("photo_uri", null)
        if (selectedUri != null && !selectedType.startsWith("image/")) {
            selectedUri = null; selectedType = ""; selectedName = ""; selectedSize = null
        }
        if (selectedUri == null && !savedPhoto.isNullOrBlank()) try {
            selectedUri = Uri.parse(savedPhoto)
            selectedType = contentResolver.getType(selectedUri!!) ?: "image/*"
            selectedName = prefs.getString("photo_name", "Saved photo") ?: "Saved photo"
            selectedSize = querySize(selectedUri!!)
        } catch (_: Exception) { selectedUri = null }
        actionButton("Choose photo") { chooseMedia("image/*") }
        if (selectedUri != null && selectedType.startsWith("image/")) showSelectedFile(content)
        else note("No photo selected yet.")
        fun field(label: String, key: String, hint: String, multi: Boolean = false): android.widget.EditText {
            note(label)
            return android.widget.EditText(this).apply {
                this.hint = hint
                setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
                setPadding(12, 10, 12, 10); setBackgroundColor(Color.rgb(45,45,45))
                setText(prefs.getString(key, ""))
                if (multi) minLines = 3 else isSingleLine = true
                content.addView(this, LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=8 })
            }
        }
        val title = field("Photo title", "photo_title", "Enter photo title")
        val description = field("Description", "photo_description", "Describe this photo", true)
        val categoryOptions = listOf("Select category","Education","Art","Nature","Travel","Food","Local","Other")
        val category = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, categoryOptions)
            setSelection(categoryOptions.indexOf(prefs.getString("photo_category","Select category")).coerceAtLeast(0))
            content.addView(this, LinearLayout.LayoutParams(-1,-2))
        }
        val visibilityOptions = listOf("Private","Unlisted","Public")
        val visibility = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, visibilityOptions)
            setSelection(visibilityOptions.indexOf(prefs.getString("photo_visibility","Private")).coerceAtLeast(0))
            content.addView(this, LinearLayout.LayoutParams(-1,-2))
        }
        val rights = android.widget.CheckBox(this).apply { text="I confirm I own this photo or have permission to share it"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE) }
        val ai = android.widget.CheckBox(this).apply { text="Label this image as AI-generated or AI-altered"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE) }
        content.addView(rights); content.addView(ai)
        actionButton("Save photo draft") {
            if (selectedUri == null || !selectedType.startsWith("image/")) { showMessage("Choose a photo first."); return@actionButton }
            if (title.text.toString().trim().isBlank()) { showMessage("Enter a photo title."); return@actionButton }
            if (!rights.isChecked) { showMessage("Confirm photo rights before saving the draft."); return@actionButton }
            prefs.edit().putString("photo_title",title.text.toString()).putString("photo_description",description.text.toString())
                .putString("photo_category",category.selectedItem.toString()).putString("photo_visibility",visibility.selectedItem.toString())
                .putBoolean("photo_rights_confirmed",rights.isChecked).putBoolean("photo_ai_label",ai.isChecked)
                .putString("photo_uri",selectedUri?.toString() ?: "").putString("photo_name",selectedName)
                .putString("photo_mime",selectedType).putLong("photo_size_bytes",selectedSize ?: -1L)
                .putLong("photo_saved_at",System.currentTimeMillis())
                .putString("photo_draft_status","Saved locally").apply()
            android.widget.Toast.makeText(this, "Photo draft saved on this device.", android.widget.Toast.LENGTH_SHORT).show()
        }
        actionButton("Upload this photo to my private cloud") { openPrivateCloudUpload() }
        actionButton("View Drafts") { showDrafts() }
        actionButton("Back to More") { showMore() }
    }





    private fun showCreate() {
        clearContent()
        heading("Video Create & Local Draft")
        note("Choose a video, enter details and save a local draft. You can transfer the selected file to your private Supabase cloud after login; public posting and feed publishing are not enabled yet.")
        note("Publish only videos or films you created, own, or have permission to distribute. Movie streaming and offline downloads will require rights checks and server support.")
        val prefs = getSharedPreferences("rticpz_video_upload", MODE_PRIVATE)
        if (selectedUri != null && !selectedType.startsWith("video/")) { selectedUri = null; selectedType = ""; selectedName = ""; selectedSize = null }
        if (selectedUri == null) {
            val savedVideo = prefs.getString("video_uri", null)
            if (!savedVideo.isNullOrBlank()) {
                try {
                    val restored = Uri.parse(savedVideo)
                    selectedUri = restored
                    selectedType = contentResolver.getType(restored) ?: "video/*"
                    selectedName = prefs.getString("video_name", "Saved video") ?: "Saved video"
                    selectedSize = querySize(restored)
                } catch (_: Exception) { selectedUri = null }
            }
        }
        fun field(label: String, key: String, hint: String, multiline: Boolean = false): android.widget.EditText {
            note(label)
            return android.widget.EditText(this).apply {
                this.hint = hint
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                textSize = 15f
                if (multiline) { minLines = 3; gravity = Gravity.TOP }
                setPadding(12, 10, 12, 10)
                setBackgroundColor(Color.rgb(45, 45, 45))
                setText(prefs.getString(key, ""))
                content.addView(this, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
            }
        }
        fun spinner(label: String, key: String, options: List<String>): android.widget.Spinner {
            note(label)
            val view = android.widget.Spinner(this)
            view.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
            val saved = prefs.getString(key, options.first()) ?: options.first()
            view.setSelection(options.indexOf(saved).coerceAtLeast(0))
            content.addView(view, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
            return view
        }
        fun toggle(label: String, key: String, defaultValue: Boolean): android.widget.CheckBox {
            val view = android.widget.CheckBox(this).apply {
                text = label
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
                isChecked = prefs.getBoolean(key, defaultValue)
                setPadding(2, 4, 2, 4)
            }
            content.addView(view, LinearLayout.LayoutParams(-1, -2))
            return view
        }

        actionButton("1. Choose video") { chooseMedia("video/*") }
        if (selectedUri != null && selectedType.startsWith("video/")) showSelectedFile(content)
        else note("No video selected yet.")

        val title = field("2. Title", "title", "Enter video title")
        val description = field("3. Description", "description", "Describe your video...", true)
        actionButton("4. Change thumbnail") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            try { startActivityForResult(intent, REQUEST_THUMBNAIL) }
            catch (_: Exception) { showMessage("Could not open image picker.") }
        }
        val thumbText = TextView(this).apply {
            text = prefs.getString("thumbnail_uri", null)?.let { "Thumbnail selected on this device" } ?: "No custom thumbnail selected"
            setTextColor(Color.LTGRAY); textSize = 13f
        }
        content.addView(thumbText)

        val category = spinner("5. Category", "category", listOf("Select category", "Movies", "Entertainment", "Education", "Music", "Gaming", "News", "Lifestyle", "Comedy", "Sports", "Local", "Other"))
        val tags = field("6. Tags", "tags", "Add tags separated by commas")
        val language = spinner("7. Video language", "language", listOf("Select language", "Hindi", "English", "Urdu", "Marathi", "Nimadi", "Other"))
        val captions = field("8. Captions / Subtitles", "captions", "Paste captions or subtitle text here...", true)
        actionButton("Choose subtitle file (.srt/.vtt)") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            try { startActivityForResult(intent, REQUEST_SUBTITLE) }
            catch (_: Exception) { showMessage("Could not open subtitle picker.") }
        }
        val subtitlePath = prefs.getString("subtitle_uri", null)
        if (!subtitlePath.isNullOrBlank()) note("Subtitle file selected on this device.")

        val visibility = spinner("9. Visibility", "visibility", listOf("Public", "Private", "Unlisted"))
        val comments = toggle("10. Allow comments", "comments", true)
        val remix = toggle("11. Allow remix", "remix", false)
        val sharing = toggle("Allow sharing", "sharing", true)
        note("12. Audience and age suitability — choose honestly for every video. This is a content classification, not a way to target individual children.")
        val audience = spinner("Audience classification", "audience", listOf("General audience", "Made for children", "Not made for children"))
        val viewerGroup = spinner("Recommended viewer age group", "viewer_group", listOf("All ages", "Children — only for child-appropriate content", "Teens 13+", "Older teens 16+", "Adults 18+ only"))
        val age = spinner("Minimum viewer age restriction", "age", listOf("All ages", "13+", "16+", "18+ — block viewers under 18"))
        note("RTICPZ should recommend child-appropriate posts only in age-appropriate spaces. Content marked 16+ or 18+ must be excluded from children's accounts. Actual age checks and feed enforcement require the secure server; these local choices do not route or restrict viewers yet.")
        val copyright = toggle("13. I confirm I have rights to use this video and its audio", "copyright_confirm", false)
        val aiLabel = toggle("Add AI-generated / AI-altered content label", "ai_label", false)

        note("14. Draft visibility and safety choices")
        note("Visibility, comments, remix and sharing are saved as local draft preferences only. They do not control an online post until the server is connected.")
        note("Local draft status: file selection and draft details only. This screen does not transfer or publish files online.")

        settingsRow("Upload & publishing settings") { showSettingsSection("Upload") }
        actionButton("Open Video Editor") { showVideoEditor() }

        actionButton("Upload this video to my private cloud") { openPrivateCloudUpload() }
        actionButton("Save video draft") {
            if (selectedUri == null || !selectedType.startsWith("video/")) { showMessage("Choose a video file first."); return@actionButton }
            if (title.text.toString().trim().isBlank()) { showMessage("Enter a video title."); return@actionButton }
            if (!copyright.isChecked) { showMessage("Confirm video and audio rights before saving the draft."); return@actionButton }
            prefs.edit()
                .putString("title", title.text.toString())
                .putString("description", description.text.toString())
                .putString("tags", tags.text.toString())
                .putString("captions", captions.text.toString())
                .putString("category", category.selectedItem.toString())
                .putString("language", language.selectedItem.toString())
                .putString("visibility", visibility.selectedItem.toString())
                .putBoolean("comments", comments.isChecked)
                .putBoolean("remix", remix.isChecked)
                .putBoolean("sharing", sharing.isChecked)
                .putString("audience", audience.selectedItem.toString())
                .putString("viewer_group", viewerGroup.selectedItem.toString())
                .putString("age", age.selectedItem.toString())
                .putBoolean("copyright_confirm", copyright.isChecked)
                .putBoolean("ai_label", aiLabel.isChecked)
                .putString("video_uri", selectedUri?.toString() ?: "")
                .putString("video_name", selectedName)
                .putString("video_mime", selectedType)
                .putLong("video_size_bytes", selectedSize ?: -1L)
                .putLong("video_saved_at", System.currentTimeMillis())
                .putString("draft_status", "Saved locally")
                .apply()
            android.widget.Toast.makeText(this, "Video draft saved on this device.", android.widget.Toast.LENGTH_SHORT).show()
        }

        
        actionButton("View saved drafts") { showDrafts() }
    }






    private fun showVideoEditor() {
        clearContent()
        heading("RTICPZ Video Editor")
        note("This version can preview a source video and save an edit plan on this phone. It cannot render or export an edited video yet.")
        val prefs = getSharedPreferences("rticpz_video_editor", MODE_PRIVATE)
        val uploadPrefs = getSharedPreferences("rticpz_video_upload", MODE_PRIVATE)
        if (selectedUri != null && !selectedType.startsWith("video/")) {
            selectedUri = null; selectedType = ""; selectedName = ""; selectedSize = null
        }
        if (selectedUri == null) {
            val stored = uploadPrefs.getString("video_uri", null)
            if (!stored.isNullOrBlank()) try {
                selectedUri = Uri.parse(stored)
                selectedType = contentResolver.getType(selectedUri!!) ?: "video/*"
                selectedName = uploadPrefs.getString("video_name", "Saved video") ?: "Saved video"
                selectedSize = querySize(selectedUri!!)
            } catch (_: Exception) { selectedUri = null }
        }
        actionButton("Choose source video") {
            chooseMedia("video/*")
            pendingMediaScreen = "editor"
        }
        if (selectedUri != null && selectedType.startsWith("video/")) showSelectedFile(content)
        else note("No source video selected yet.")
        actionButton("Preview source video") {
            if (selectedUri != null && selectedType.startsWith("video/")) showVideoPreview(content, selectedUri!!)
            else showMessage("Choose a video first.")
        }
        note("Trim export copies supported MP4 audio/video tracks without re-encoding. It starts video at the previous keyframe, so a short lead-in may remain. Crop, overlays, effects and music mixing are not rendered yet.")
        fun field(label: String, key: String, hint: String): android.widget.EditText {
            note(label)
            return android.widget.EditText(this).apply {
                this.hint = hint
                setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
                setPadding(12,10,12,10); setBackgroundColor(Color.rgb(45,45,45))
                setText(prefs.getString(key,""))
                content.addView(this,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=8 })
            }
        }
        fun spinner(label: String,key: String,options: List<String>): android.widget.Spinner {
            note(label)
            val view=android.widget.Spinner(this)
            view.adapter=android.widget.ArrayAdapter(this,android.R.layout.simple_spinner_dropdown_item,options)
            view.setSelection(options.indexOf(prefs.getString(key,options.first())).coerceAtLeast(0))
            content.addView(view,LinearLayout.LayoutParams(-1,-2).apply { bottomMargin=8 })
            return view
        }
        val overlay=field("Text overlay","overlay_text","Text to add")
        val emoji=field("Emoji overlay","emoji_overlay","Emoji")
        val trimStart=field("Trim start (seconds)","trim_start","0")
        val trimEnd=field("Trim end (seconds)","trim_end","End time")
        val crop=spinner("Crop ratio","crop_ratio",listOf("Original","9:16 Portrait","16:9 Landscape","1:1 Square","4:5 Portrait"))
        val speed=spinner("Playback speed preference","editor_speed",listOf("0.5x","0.75x","1x","1.25x","1.5x","2x"))
        dashboardRow("Background music",prefs.getString("music_name","").orEmpty().ifBlank { "Not selected" })
        actionButton("Choose background audio") {
            val pick=Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE); type="audio/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            try { startActivityForResult(pick,REQUEST_EDITOR_MUSIC) }
            catch (_:Exception) { showMessage("Could not open audio picker.") }
        }
        val musicVolume=android.widget.SeekBar(this).apply { max=100; progress=prefs.getInt("music_volume",70) }
        note("Background music volume: ${musicVolume.progress}%")
        content.addView(musicVolume,LinearLayout.LayoutParams(-1,-2))
        val originalVolume=android.widget.SeekBar(this).apply { max=100; progress=prefs.getInt("original_volume",100) }
        note("Original video volume: ${originalVolume.progress}%")
        content.addView(originalVolume,LinearLayout.LayoutParams(-1,-2))
        fun readTrimRange(): Pair<Long, Long>? {
            val start = trimStart.text.toString().toDoubleOrNull()
            val end = trimEnd.text.toString().toDoubleOrNull()
            if (start == null || end == null || start < 0.0 || end <= start ||
                start > 86_400.0 || end > 86_400.0) {
                showMessage("Enter a valid trim range. Start must be 0 or more, end must be later, and both must be within 24 hours.")
                return null
            }
            return (start * 1000.0).toLong() to (end * 1000.0).toLong()
        }
        actionButton("Save edit plan") {
            if (selectedUri == null || !selectedType.startsWith("video/")) {
                showMessage("Choose a source video before saving the edit plan.")
                return@actionButton
            }
            val range = readTrimRange() ?: return@actionButton
            prefs.edit().putString("overlay_text",overlay.text.toString()).putString("emoji_overlay",emoji.text.toString())
                .putString("trim_start",trimStart.text.toString()).putString("trim_end",trimEnd.text.toString())
                .putString("crop_ratio",crop.selectedItem.toString()).putString("editor_speed",speed.selectedItem.toString())
                .putInt("music_volume",musicVolume.progress).putInt("original_volume",originalVolume.progress)
                .putString("source_video_uri",selectedUri?.toString().orEmpty())
                .putLong("trim_start_ms",range.first).putLong("trim_end_ms",range.second)
                .putString("editor_draft_status","Edit plan saved locally — export not started").apply()
            android.widget.Toast.makeText(this,"Edit plan saved locally.",android.widget.Toast.LENGTH_SHORT).show()
        }
        actionButton("Export trimmed MP4") {
            if (isExportingVideo) {
                showMessage("An export is already running.")
                return@actionButton
            }
            val source = selectedUri
            if (source == null || !selectedType.startsWith("video/")) {
                showMessage("Choose a source video before exporting.")
                return@actionButton
            }
            val range = readTrimRange() ?: return@actionButton
            pendingTrimStartMs = range.first
            pendingTrimEndMs = range.second
            val create = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "video/mp4"
                putExtra(Intent.EXTRA_TITLE, "RTICPZ_edited_video.mp4")
                addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }
            try { startActivityForResult(create, REQUEST_EXPORT_VIDEO) }
            catch (_: Exception) { showMessage("Could not open the save location picker.") }
        }
        settingsRow("Editor preferences") { showSettingsSection("Video Editor") }
        actionButton("Back to Video Upload") { showCreate() }
    }

    private fun showDrafts() {
        clearContent()
        heading("Local Drafts")
        note("This screen lists the latest locally saved draft record for each media type. It is not a cloud draft library.")
        val video = getSharedPreferences("rticpz_video_upload", MODE_PRIVATE)
        val photo = getSharedPreferences("rticpz_photo_upload", MODE_PRIVATE)
        val audio = getSharedPreferences("rticpz_audio_upload", MODE_PRIVATE)
        var count = 0
        val videoTitle = video.getString("title", null)
        if (videoTitle != null || !video.getString("video_uri", "").isNullOrBlank()) {
            count++
            dashboardRow("Video draft", videoTitle.orEmpty().ifBlank { "(Untitled)" })
            dashboardRow("File", video.getString("video_name", "Unknown file").orEmpty())
            dashboardRow("Type", video.getString("video_mime", "Unknown").orEmpty())
            val videoSize = video.getLong("video_size_bytes", -1L)
            if (videoSize >= 0) dashboardRow("Size", formatBytes(videoSize))
            dashboardRow("Status", video.getString("draft_status", "Saved locally").orEmpty())
            actionButton("Edit video draft") { selectedUri = null; selectedType = ""; selectedName = ""; showCreate() }
            actionButton("Delete video draft") { confirmDraftDelete("video", video) }
        }
        val photoTitle = photo.getString("photo_title", null)
        if (photoTitle != null || !photo.getString("photo_uri", "").isNullOrBlank()) {
            count++
            dashboardRow("Photo draft", photoTitle.orEmpty().ifBlank { "(Untitled)" })
            dashboardRow("File", photo.getString("photo_name", "Unknown file").orEmpty())
            dashboardRow("Type", photo.getString("photo_mime", "Unknown").orEmpty())
            val photoSize = photo.getLong("photo_size_bytes", -1L)
            if (photoSize >= 0) dashboardRow("Size", formatBytes(photoSize))
            dashboardRow("Status", photo.getString("photo_draft_status", "Saved locally").orEmpty())
            actionButton("Edit photo draft") { selectedUri = null; selectedType = ""; selectedName = ""; showPhotoUpload() }
            actionButton("Delete photo draft") { confirmDraftDelete("photo", photo) }
        }
        val audioTitle = audio.getString("audio_title", null)
        if (audioTitle != null || !audio.getString("audio_uri", "").isNullOrBlank()) {
            count++
            dashboardRow("Audio draft", audioTitle.orEmpty().ifBlank { "(Untitled)" })
            dashboardRow("Artist / Creator", audio.getString("audio_creator", "").orEmpty())
            dashboardRow("File", audio.getString("audio_name", "Unknown file").orEmpty())
            dashboardRow("Type", audio.getString("audio_mime", "Unknown").orEmpty())
            val audioSize = audio.getLong("audio_size_bytes", -1L)
            if (audioSize >= 0) dashboardRow("Size", formatBytes(audioSize))
            dashboardRow("Status", audio.getString("audio_draft_status", "Saved locally").orEmpty())
            actionButton("Edit audio draft") { selectedUri = null; selectedType = ""; selectedName = ""; showAudioUpload() }
            actionButton("Delete audio draft") { confirmDraftDelete("audio", audio) }
        }
        if (count == 0) note("No video, photo or audio drafts saved on this device yet.")
        actionButton("Create video draft") { showCreate() }
        actionButton("Create photo draft") { showPhotoUpload() }
        actionButton("Create audio draft") { showAudioUpload() }
        actionButton("Back to More") { showMore() }
    }

    private fun releaseDraftUriPermission(prefs: android.content.SharedPreferences, key: String) {
        val raw = prefs.getString(key, null) ?: return
        try {
            contentResolver.releasePersistableUriPermission(
                Uri.parse(raw), Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: Exception) { }
    }

    private fun confirmDraftDelete(type: String, prefs: android.content.SharedPreferences) {
        val clear = {
            val uriKey = when (type) {
                "video" -> "video_uri"
                "photo" -> "photo_uri"
                else -> "audio_uri"
            }
            releaseDraftUriPermission(prefs, uriKey)
            prefs.edit().clear().apply()
            selectedUri = null; selectedType = ""; selectedName = ""; selectedSize = null
            showDrafts()
        }
        android.app.AlertDialog.Builder(this)
            .setTitle("Delete $type draft?")
            .setMessage("This removes the saved $type draft details from this phone only.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Delete") { _, _ -> clear() }
            .show()
    }

    private fun showSettings() {
        clearContent()
        heading("RTICPZ Settings")
        note("Settings for active local features only. Server-only controls will be added when account and media services are ready.")
        actionButton("Open full device Settings") { startActivity(Intent(this, SettingsActivity::class.java)) }
        settingsRow("Profile & Creator Profile") { startActivity(Intent(this, ProfileHubActivity::class.java)) }
        settingsRow("Video Upload Draft Defaults") { showSettingsSection("Upload") }
        settingsRow("Video Editor Preferences") { showSettingsSection("Video Editor") }
        settingsRow("Draft Management") { showSettingsSection("Drafts") }
        settingsRow("Privacy Policy") { showPolicy("Privacy Policy") }
        settingsRow("Terms & Conditions") { showPolicy("Terms & Conditions") }
        settingsRow("Copyright Policy") { showPolicy("Copyright Policy") }
        settingsRow("Community Guidelines") { showPolicy("Community Guidelines") }
        settingsRow("Safety Center") { showPolicy("Safety Center") }
        actionButton("About RTICPZ") {
            clearContent()
            heading("About RTICPZ")
            note("RTICPZ 0.9.0 — offline install build.")
            note("Local profile, media selection, playback preview and drafts are available. Online account, publishing, feed and monetization require server setup.")
            actionButton("Back to Settings") { showSettings() }
        }
        actionButton("Back to More") { showMore() }
    }

    private fun chooseMedia(mime: String) {
        pendingMediaScreen = when {
            mime.startsWith("image/") -> "photo"
            mime.startsWith("audio/") -> "audio"
            else -> "video"
        }
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mime
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try {
            startActivityForResult(intent, REQUEST_MEDIA)
        } catch (e: ActivityNotFoundException) {
            showMessage("No file picker app was found. Open the Files or Gallery app and try again.")
        } catch (e: Exception) {
            showMessage("Could not open the file picker: ${e.localizedMessage ?: "Please try again"}")
        }
    }

    @Deprecated("Compatible with the current simple Activity project")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_EXPORT_VIDEO) {
            if (resultCode != RESULT_OK || data?.data == null) {
                showMessage("Video export was cancelled. The source file is unchanged.")
                return
            }
            val destination = data.data!!
            val source = selectedUri
            if (source == null || !selectedType.startsWith("video/")) {
                showMessage("The source video is no longer selected. Choose it again and retry export.")
                return
            }
            if (isExportingVideo) return
            isExportingVideo = true
            android.widget.Toast.makeText(this, "Preparing MP4 export…", android.widget.Toast.LENGTH_SHORT).show()
            Thread {
                val temporary = File(cacheDir, "rticpz_export_${System.currentTimeMillis()}.mp4")
                try {
                    val samples = VideoTrimExporter.export(
                        this, source, pendingTrimStartMs, pendingTrimEndMs, temporary
                    )
                    contentResolver.openOutputStream(destination, "w")?.use { output ->
                        FileInputStream(temporary).use { input -> input.copyTo(output) }
                    } ?: throw IllegalStateException("Could not open the selected save location.")
                    runOnUiThread {
                        android.widget.Toast.makeText(
                            this, "MP4 export saved successfully ($samples samples).", android.widget.Toast.LENGTH_LONG
                        ).show()
                        getSharedPreferences("rticpz_video_editor", MODE_PRIVATE).edit()
                            .putString("editor_draft_status", "Trimmed MP4 exported")
                            .putString("last_export_uri", destination.toString())
                            .apply()
                    }
                } catch (error: Exception) {
                    runOnUiThread {
                        android.widget.Toast.makeText(
                            this, "Export failed: ${error.localizedMessage ?: "Unsupported video format or range"}",
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                    }
                } finally {
                    temporary.delete()
                    isExportingVideo = false
                }
            }.start()
            return
        }
        if (requestCode == REQUEST_EDITOR_MUSIC) {
            if (resultCode == RESULT_OK && data?.data != null) {
                val uri = data.data!!
                try {
                    val flags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                    if (flags != 0) contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                val name = queryDisplayName(uri) ?: "Selected audio"
                getSharedPreferences("rticpz_video_editor", MODE_PRIVATE).edit()
                    .putString("music_uri", uri.toString()).putString("music_name", name).apply()
                showVideoEditor()
            }
            return
        }
        if (requestCode == REQUEST_SUBTITLE) {
            if (resultCode == RESULT_OK && data?.data != null) {
                val uri = data.data!!
                try {
                    val flags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                    if (flags != 0) contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                getSharedPreferences("rticpz_video_upload", MODE_PRIVATE).edit()
                    .putString("subtitle_uri", uri.toString()).apply()
                showCreate()
            }
            return
        }
        if (requestCode == REQUEST_THUMBNAIL) {
            if (resultCode == RESULT_OK && data?.data != null) {
                val uri = data.data!!
                try {
                    val flags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                    if (flags != 0) contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                getSharedPreferences("rticpz_video_upload", MODE_PRIVATE).edit()
                    .putString("thumbnail_uri", uri.toString()).apply()
                showCreate()
            }
            return
        }
        if (requestCode != REQUEST_MEDIA) return
        if (resultCode != RESULT_OK) {
            showMessage("No file was selected. Tap the photo/video button again to choose one.")
            return
        }
        val resultData = data
        val uri = resultData?.data
        if (uri == null || resultData == null) {
            showMessage("Could not read the file from this device. Please choose another file.")
            return
        }

        // Some document providers do not offer persistable permission. Do not let that
        // optional permission failure discard a valid selection for this screen session.
        val grantedFlags = (resultData.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (grantedFlags != 0) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {
                // Temporary read access from the picker is still usable in this session.
            }
        }

        try {
            val mime = (contentResolver.getType(uri)
                ?: resultData.type
                ?: "application/octet-stream").lowercase(Locale.ROOT)
            val expectedPrefix = when (pendingMediaScreen) {
                "photo" -> "image/"
                "audio", "podcast" -> "audio/"
                else -> "video/"
            }
            if (!mime.startsWith(expectedPrefix)) {
                val expectedLabel = when (pendingMediaScreen) {
                    "photo" -> "an image"
                    "audio", "podcast" -> "an audio file"
                    else -> "a video"
                }
                showMessage("Please choose $expectedLabel. The selected file is $mime.")
                return
            }
            selectedUri = uri
            selectedType = mime
            selectedName = queryDisplayName(uri) ?: "Selected media file"
            selectedSize = querySize(uri)
            lastMessage = when {
                selectedType.startsWith("image/") -> "Photo selected successfully."
                selectedType.startsWith("video/") -> "Video selected successfully. This is a local preview, not an online upload."
                selectedType.startsWith("audio/") -> "Audio selected successfully."
                else -> "File selected, but its format was not recognized."
            }
            when (pendingMediaScreen) {
                "photo" -> showPhotoUpload()
                "audio" -> showAudioUpload()
                "podcast" -> showAudioUpload()
                "music", "editor" -> showVideoEditor()
                else -> showCreate()
            }
        } catch (e: Exception) {
            selectedUri = null
            showMessage("There was a problem reading the file: ${e.localizedMessage ?: "Try another file"}")
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        } catch (_: Exception) { null }
    }

    private fun querySize(uri: Uri): Long? {
        return try {
            contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
            }
        } catch (_: Exception) { null }
    }

    private fun showSelectedFile(parent: LinearLayout) {
        val uri = selectedUri ?: return
        parent.addView(TextView(this).apply {
            text = "Selected file"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 6)
        })
        val sizeText = selectedSize?.let { formatBytes(it) } ?: "Size unavailable"
        parent.addView(TextView(this).apply {
            text = "$selectedName\nType: $selectedType\nSize: $sizeText\nStatus: Selected on this device"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(10, 10, 10, 10)
            setBackgroundColor(Color.rgb(38, 38, 38))
        })
        when {
            selectedType.startsWith("image/") -> {
                val image = ImageView(this).apply {
                    setImageURI(uri)
                    adjustViewBounds = true
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    setBackgroundColor(Color.BLACK)
                }
                parent.addView(image, LinearLayout.LayoutParams(-1, 300))
            }
            selectedType.startsWith("video/") -> showVideoPreview(parent, uri)
            selectedType.startsWith("audio/") -> showAudioPreview(parent, uri)
            else -> note("Preview is not available for this file in the app.")
        }
        actionButton("Choose another file") { chooseMedia(selectedType.substringBefore('/') + "/*") }
        note("The selected file is held on this device. Online publishing is not available in this install.")
    }


    private fun showVideoPreview(parent: LinearLayout, uri: Uri) {
        note("Video preview: tap Play below. The first load may take a moment.")
        val video = VideoView(this)
        activeVideo = video
        video.setBackgroundColor(Color.BLACK)
        parent.addView(video, LinearLayout.LayoutParams(-1, 230))
        video.setOnPreparedListener { player ->
            player.isLooping = false
            preparedVideoPlayer = player
            applyVideoPlaybackSpeed(videoPlaybackSpeed)
            lastMessage = "Video is ready. Tap Play to watch."
        }
        video.setOnErrorListener { _, what, extra ->
            showMessage("The selected video could not be played on this device. Try another video or MP4 file. (Error $what/$extra)")
            true
        }
        video.setOnCompletionListener {
            lastMessage = "Video playback completed."
        }
        try {
            video.setVideoURI(uri)
        } catch (_: Exception) {
            note("Could not start the video preview. Try another video.")
        }
        actionButton("Play video") {
            try {
                if (video.isPlaying) video.pause() else {
                    val history = getSharedPreferences("rticpz_watch_history", MODE_PRIVATE)
                    val item = selectedName.ifBlank { uri.lastPathSegment ?: "Video" }
                    val old = history.getString("items", "") ?: ""
                    history.edit().putString("last", item)
                        .putString("items", (listOf(item) + old.split("\n").filter { it.isNotBlank() }).distinct().take(30).joinToString("\n")).apply()
                    video.start()
                }
            } catch (_: Exception) {
                showMessage("Could not play the video. Try another file.")
            }
        }
        actionButton("Pause video") { video.pause() }
        actionButton("Full Screen") {
            val decor = window.decorView
            val full = (decor.systemUiVisibility and android.view.View.SYSTEM_UI_FLAG_FULLSCREEN) == 0
            decor.systemUiVisibility = if (full)
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            else android.view.View.SYSTEM_UI_FLAG_VISIBLE
        }
        note("Playback uses the selected local file’s available quality. Stream-quality and data-saver controls need online media variants, so inactive quality choices are not shown.")
        val captionText = getSharedPreferences("rticpz_video_upload", MODE_PRIVATE).getString("captions", "").orEmpty()
        val captionsDefault = getSharedPreferences("rticpz_settings", MODE_PRIVATE)
            .getBoolean("captions_default", false)
        val captions = android.widget.CheckBox(this).apply {
            text = "Show captions"
            setTextColor(Color.WHITE)
            isChecked = captionText.isNotBlank() && captionsDefault
        }
        content.addView(captions)
        val captionView = TextView(this).apply { setTextColor(Color.WHITE); text = if (captions.isChecked) captionText else ""; setPadding(8, 8, 8, 8) }
        content.addView(captionView)
        captions.setOnCheckedChangeListener { _, checked -> captionView.text = if (checked) captionText else "" }
        note("Playback speed")
        val speedRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
            val label = when (speed) {
                0.5f -> "0.5x"
                0.75f -> "0.75x"
                1.0f -> "1x"
                1.25f -> "1.25x"
                1.5f -> "1.5x"
                else -> "2x"
            }
            speedRow.addView(TextView(this).apply {
                text = label
                textSize = 14f
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                isClickable = true
                isFocusable = true
                setPadding(8, 14, 8, 14)
                setBackgroundResource(android.R.drawable.list_selector_background)
                contentDescription = "Playback speed $label"
                setOnClickListener {
                    videoPlaybackSpeed = speed
                    getSharedPreferences("rticpz_settings", MODE_PRIVATE).edit()
                        .putFloat("playback_speed", speed).apply()
                    applyVideoPlaybackSpeed(speed)
                    android.widget.Toast.makeText(this@MainActivity, "Playback speed: $label", android.widget.Toast.LENGTH_SHORT).show()
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        content.addView(speedRow, LinearLayout.LayoutParams(-1, -2))
    }

    private fun applyVideoPlaybackSpeed(speed: Float) {
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            try {
                val player = preparedVideoPlayer ?: return
                player.playbackParams = player.playbackParams.setSpeed(speed)
            } catch (_: Exception) {
                lastMessage = "This device could not change the video playback speed."
            }
        }
    }

    private fun showAudioPreview(parent: LinearLayout, uri: Uri) {
        note("Audio selected. Tap Play below to listen.")
        actionButton("Play audio") {
            releaseAudio()
            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(this@MainActivity, uri)
                    setOnPreparedListener { it.start() }
                    setOnCompletionListener { releaseAudio() }
                    setOnErrorListener { _, _, _ ->
                        releaseAudio()
                        showMessage("Could not play the audio. Try another audio file.")
                        true
                    }
                    prepareAsync()
                }
                note("Loading audio…")
            } catch (_: Exception) {
                releaseAudio()
                showMessage("Could not start audio. Try another file.")
            }
        }
        actionButton("Pause audio") {
            try { mediaPlayer?.pause() } catch (_: Exception) { }
        }
    }

    private fun releaseAudio() {
        try { mediaPlayer?.release() } catch (_: Exception) { }
        mediaPlayer = null
    }

    private fun formatBytes(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format(Locale.getDefault(), "%.1f KB", bytes / 1024.0)
        else -> String.format(Locale.getDefault(), "%.1f MB", bytes / (1024.0 * 1024.0))
    }

    private fun showMessage(message: String) {
        lastMessage = message
        clearContent()
        heading("RTICPZ — Information")
        note(message)
        actionButton("Back to selected file") { showCreate() }
        actionButton("Go to Home") { showHome() }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    companion object {
        private const val REQUEST_MEDIA = 100
        private const val REQUEST_THUMBNAIL = 101
        private const val REQUEST_SUBTITLE = 102
        private const val REQUEST_EDITOR_MUSIC = 103
        private const val REQUEST_EXPORT_VIDEO = 104
    }
}
