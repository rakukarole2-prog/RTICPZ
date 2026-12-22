package com.rticpz.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.widget.Button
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(15, 15, 15)
        window.navigationBarColor = Color.rgb(15, 15, 15)
        buildShell()
        showHome()
    }

    override fun onDestroy() {
        releaseAudio()
        activeVideo?.stopPlayback()
        activeVideo = null
        super.onDestroy()
    }

    private fun buildShell() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(18, 18, 18))
        }
        val header = TextView(this).apply {
            text = "RTICPZ"
            textSize = 21f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 18, 12, 18)
            setBackgroundColor(Color.BLACK)
        }
        root.addView(header, LinearLayout.LayoutParams(-1, -2))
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
        nav.addView(navButton("Home") { showHome() }, weightParams())
        nav.addView(navButton("Subs") { showSubs() }, weightParams())
        nav.addView(navButton("Music") { showMusic() }, weightParams())
        nav.addView(navButton("Live") { showLive() }, weightParams())
        nav.addView(navButton("Podcasts") { showPodcasts() }, weightParams())
        nav.addView(navButton("More") { showMore() }, weightParams())
        root.addView(nav)
        setContentView(root)
    }

    private fun showSubs() {
        clearContent()
        heading("Subs")
        note("Explore creators and their public content. Online creator subscriptions will work after account and server setup.")
        actionButton("Find creators") { showSearch() }
        actionButton("My profile") { showProfile() }
    }

    private fun showMusic() {
        clearContent()
        heading("Music & Audio")
        note("Music and audio tools. Local file selection works; online catalogues and publishing need the server.")
        actionButton("Audio Upload") { showAudioUpload() }
        actionButton("Music Library") { showPlannedFeature("Music Library", "Browse rights-cleared music and audio. A licensed catalogue and media server are required.") }
        actionButton("Sound Search") { showPlannedFeature("Sound Search", "Search the RTICPZ sound catalogue by title, creator or category. The searchable catalogue is not connected yet.") }
        actionButton("Playlists") { showPlannedFeature("Playlists", "Create and organize video and music playlists. Persistent playlist storage and playback are still required.") }
        actionButton("Audio Details & Copyright") { showAudioRights() }
    }

    private fun showAudioUpload() {
        clearContent()
        heading("Audio Upload")
        note("Choose an audio file to inspect and preview on this device. Online publishing is not active yet.")
        actionButton("Choose audio file") { chooseMedia("audio/*") }
        if (selectedUri != null && selectedType.startsWith("audio/")) {
            showSelectedFile(content)
            actionButton("Audio Details & Copyright") { showAudioRights() }
        } else {
            note("No audio file selected yet.")
        }
        note("Before publishing, make sure you own the audio or have permission to use it.")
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

    private fun showLive() {
        clearContent()
        heading("Live")
        note("Live broadcasts and live chat are planned for RTICPZ.")
        note("Live streaming needs a streaming service, secure accounts and moderation tools before it can go live.")
        settingsRow("Live settings") { showSettingsSection("Live") }
    }

    private fun showPodcasts() {
        clearContent()
        heading("Podcasts")
        note("Podcast listening and publishing area. Local audio selection works; online publishing needs the server.")
        actionButton("Podcast Upload") { showPodcastUpload() }
        settingsRow("Podcast settings") { showSettingsSection("Podcast Episodes") }
        actionButton("Podcast Episodes") { showPlannedFeature("Podcast Episodes", "Organize podcast episodes by show, episode number, title and release date. Server-backed episode publishing is not connected yet.") }
    }

    private fun showPodcastUpload() {
        clearContent()
        heading("Podcast Upload")
        note("Select a podcast audio file on this device. Publishing and episode hosting are not active yet.")
        actionButton("Choose podcast audio") { chooseMedia("audio/*") }
        if (selectedUri != null && selectedType.startsWith("audio/")) showSelectedFile(content)
        else note("No podcast audio selected yet.")
        note("Podcast title, episode title, description, creator details and copyright/permission confirmation will be required before publishing.")
        actionButton("Audio Details & Copyright") { showAudioRights() }
        actionButton("Podcast Episodes") { showPlannedFeature("Podcast Episodes", "Organize podcast episodes by show, episode number, title and release date. Server-backed episode publishing is not connected yet.") }
    }

    private fun showOwnerControlRoom() {
        clearContent()
        heading("Owner Control Room")
        note("Owner administration workspace — setup preview only. This starter build has no verified sign-in or server-side owner role yet. Do not use this screen to make real moderation, advertising or monetization decisions.")
        note("The sections below are interface placeholders. Each requires secure backend permissions, recorded decisions and audit history before launch.")
        actionButton("User Management") { showPlannedFeature("User Management", "Review user accounts, account status and safety actions. Requires verified admin roles and server-backed user records.") }
        actionButton("Creator Approval") { showPlannedFeature("Creator Approval", "Review creator applications and approve or reject them with a recorded reason. Requires an application queue and server workflow.") }
        actionButton("Advertiser Approval") { showPlannedFeature("Advertiser Approval", "Review advertiser identity, business details and ad suitability before approval. Requires verification and an approval queue.") }
        actionButton("Ad Campaign Management") { showPlannedFeature("Ad Campaign Management", "Review, schedule, pause and monitor campaigns with targeting, disclosure and frequency controls. Ad delivery is not connected.") }
        actionButton("Content Reports") { showPlannedFeature("Content Reports", "Review reported posts, profiles and comments, record decisions and escalate serious safety issues. Online moderation queue is not connected.") }
        actionButton("Copyright Complaints") { showPlannedFeature("Copyright Complaints", "Review rights complaints, supporting information, takedown decisions and counter-notices. A complete copyright workflow is required.") }
        actionButton("Appeals") { showPlannedFeature("Appeals", "Review appeals against moderation or account decisions and record an impartial outcome. Server-backed case history is required.") }
        actionButton("Fraud Detection") { showPlannedFeature("Fraud Detection", "Review suspicious activity signals and refer cases for human review. Automated detection is not active and must not make unreviewed punitive decisions.") }
        actionButton("Monetization Approval") { showPlannedFeature("Monetization Approval", "Review creator eligibility and policy requirements before monetization. Payments and payouts are not active.") }
        actionButton("Admin Activity Logs") { showPlannedFeature("Admin Activity Logs", "View a tamper-resistant record of administrative actions, timestamps and decision reasons. Secure server-side audit logging is required.") }
        actionButton("Back to More") { showMore() }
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
        note("More RTICPZ features")
        actionButton("Search") { showSearch() }
        actionButton("Movie Library") { showPlannedFeature("Movie Library", "Browse full-length films and movie collections. Only films owned by the uploader or licensed/authorized for distribution may be published. Online catalogue, playback and downloads require the RTICPZ media server and rights checks.") }
        actionButton("Photo Upload") { showPhotoUpload() }
        actionButton("Create post") { showCreate() }
        actionButton("Creator Desk") { showDashboard() }
        actionButton("My Profile") { showProfile() }
        actionButton("Notifications") { showNotifications() }
        actionButton("Drafts") { showDrafts() }
        actionButton("Saved Posts") { showSavedPosts() }
        actionButton("Recommendations") { showRecommendations() }
        actionButton("Report History") { showReportHistory() }
        actionButton("Owner Control Room (Setup Preview)") { showOwnerControlRoom() }
        actionButton("SoundBox") { showPlannedFeature("SoundBox", "Audio discovery, saved sounds and licensed creator audio.") }
        actionButton("Creator Lounge") { showPlannedFeature("Creator Lounge", "Creator learning, announcements and community resources.") }
        actionButton("FanCircle") { showPlannedFeature("FanCircle", "A place for creators to connect with their supporters.") }
        actionButton("LiveZone") { showPlannedFeature("LiveZone", "Live broadcasts with safety and moderation controls.") }
        actionButton("Watch History") { showWatchHistory() }
        actionButton("Continue Watching") { showContinueWatching() }
        actionButton("Playlists") { showPlannedFeature("Playlists", "Create and organize personal video and music playlists. Persistent playlist storage is still required.") }
        actionButton("Categories") { showPlannedFeature("Categories", "Browse content by topics such as education, entertainment, music and local creators. Live catalogues need the server.") }
        actionButton("Search History") { showPlannedFeature("Search History", "Review and clear recent searches. Search logging and privacy controls are not connected yet.") }
        actionButton("Recently Viewed Creators") { showPlannedFeature("Recently Viewed Creators", "Quickly revisit creator profiles you have opened. Profile history is not connected yet.") }
        actionButton("Blocked Accounts") { showPlannedFeature("Blocked Accounts", "Review and manage blocked accounts. Server-side blocking and enforcement are required.") }
        actionButton("Quiet Mode") { showPlannedFeature("Quiet Mode", "Set a quiet period for notifications. Scheduled notification delivery is not connected yet.") }
        actionButton("Caption Appearance") { showPlannedFeature("Caption Appearance", "Choose caption size, contrast and background for easier reading. Video caption rendering is not connected yet.") }
        actionButton("Accessibility") { showPlannedFeature("Accessibility", "Accessibility options for readable text, screen readers and reduced motion. Full accessibility testing is still required.") }
        actionButton("Private Playlist Controls") { showPlannedFeature("Private Playlist Controls", "Choose whether a playlist is private or public before sharing. Account-level privacy enforcement requires the server.") }
        actionButton("Playlist Sorting") { showPlannedFeature("Playlist Sorting", "Arrange playlist items by title, date added or custom order. Persistent playlist data is required.") }
        actionButton("Shuffle Playback") { showPlannedFeature("Shuffle Playback", "Play items in a randomized order when playlist playback is implemented.") }
        actionButton("Repeat Playback") { showPlannedFeature("Repeat Playback", "Repeat the current item or the full playlist when playlist playback is implemented.") }
        actionButton("Playback Quality") { showPlannedFeature("Playback Quality", "Choose Auto or an available video quality. Adaptive streaming and quality variants require media-server support.") }
        actionButton("Subtitle Language") { showPlannedFeature("Subtitle Language", "Select from subtitle tracks supplied with a video. Subtitle track support is not connected yet.") }
        actionButton("Clear Watch History") { showPlannedFeature("Clear Watch History", "Review and clear viewing history stored on this device. History storage and deletion controls must be implemented before use.") }
        actionButton("Search Suggestions") { showPlannedFeature("Search Suggestions", "See helpful topic suggestions while searching. Suggestions will use privacy-respecting server search.") }
        actionButton("Account Session Review") { showPlannedFeature("Account Session Review", "Review signed-in devices and end sessions you do not recognize. Secure account sessions are not implemented yet.") }
        actionButton("Download and Storage Manager") { showPlannedFeature("Download and Storage Manager", "Review app media storage and manage offline items after a secure download feature is implemented.") }
        actionButton("Settings") { showSettings() }
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, -2, 1f)

    private fun navButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        textSize = 12f
        isAllCaps = false
        setOnClickListener { action() }
    }

    private fun clearContent() {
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
        content.addView(Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 7 })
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

    private fun showHome() {
        clearContent()
        heading("Home")
        note("Your video community • Madhya Pradesh")
        actionButton("＋ Create post") { showCreate() }

        if (selectedUri != null) {
            note("Selected media")
            showSelectedFile(content)
        }

        note("Home feed")
        feedPost(
            "RTICPZ Team",
            "Welcome to RTICPZ! Video, photo and audio sharing features are being prepared.",
            "Introduction • Sample"
        )
        feedPost(
            "Madhya Pradesh Creator",
            "Share your latest creations and connect with the community. This is a demo post.",
            "Creator update • Sample"
        )
        note("This feed is a demo. A server and database are required to load real posts from other users.")
    }

    private fun feedPost(author: String, message: String, tag: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(14, 12, 14, 12)
            setBackgroundColor(Color.rgb(38, 38, 38))
        }
        card.addView(TextView(this).apply { text = author; textSize = 16f; setTextColor(Color.WHITE) })
        card.addView(TextView(this).apply { text = tag; textSize = 11f; setTextColor(Color.LTGRAY); setPadding(0, 3, 0, 7) })
        card.addView(TextView(this).apply { text = message; textSize = 14f; setTextColor(Color.WHITE); setPadding(0, 4, 0, 10) })

        val prefs = getSharedPreferences("rticpz_post_actions", MODE_PRIVATE)
        val key = (author + "|" + message).hashCode().toString()
        fun count(name: String) = prefs.getInt(name + "_" + key, 0)
        fun setCount(name: String, value: Int) = prefs.edit().putInt(name + "_" + key, value.coerceAtLeast(0)).apply()
        fun active(name: String) = prefs.getBoolean(name + "_active_" + key, false)
        fun setActive(name: String, value: Boolean) = prefs.edit().putBoolean(name + "_active_" + key, value).apply()

        // Each action is a separate RTICPZ interaction. State/counters persist locally on this phone.
        val socialRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val like = Button(this).apply {
            isAllCaps = false
            text = (if (active("like")) "Liked ✓ " else "Like ") + count("like")
            setOnClickListener {
                val next = !active("like")
                setActive("like", next)
                setCount("like", count("like") + if (next) 1 else -1)
                text = (if (next) "Liked ✓ " else "Like ") + count("like")
            }
        }
        val connect = Button(this).apply {
            isAllCaps = false
            text = if (active("connect")) "Connected ✓" else "Connect"
            setOnClickListener {
                val next = !active("connect")
                if (!next) {
                    android.app.AlertDialog.Builder(this@MainActivity)
                        .setTitle("Disconnect?")
                        .setMessage("Do you want to disconnect from $author?")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Disconnect") { _, _ ->
                            setActive("connect", false)
                            text = "Connect"
                        }.show()
                } else {
                    setActive("connect", true)
                    text = "Connected ✓"
                }
            }
        }
        socialRow.addView(like, LinearLayout.LayoutParams(0, -2, 1f))
        socialRow.addView(connect, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(socialRow)

        val reactions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val boom = Button(this).apply {
            isAllCaps = false
            text = (if (active("boom")) "✓ BOOM " else "⚡ BOOM ") + count("boom")
            setOnClickListener {
                val next = !active("boom")
                setActive("boom", next)
                setCount("boom", count("boom") + if (next) 1 else -1)
                text = (if (next) "✓ BOOM " else "⚡ BOOM ") + count("boom")
                val oldTint = backgroundTintList
                backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(35, 150, 75))
                performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                try {
                    val tone = android.media.ToneGenerator(android.media.AudioManager.STREAM_NOTIFICATION, 65)
                    tone.startTone(android.media.ToneGenerator.TONE_PROP_ACK, 110)
                    android.os.Handler(mainLooper).postDelayed({ tone.release() }, 180)
                } catch (_: Exception) { }
                android.os.Handler(mainLooper).postDelayed({ backgroundTintList = oldTint }, 260)
            }
        }
        val boomer = Button(this).apply {
            isAllCaps = false
            text = (if (active("boomer")) "✓ BOOMER " else "✨ BOOMER ") + count("boomer")
            setOnClickListener {
                val next = !active("boomer")
                setActive("boomer", next)
                setCount("boomer", count("boomer") + if (next) 1 else -1)
                text = (if (next) "✓ BOOMER " else "✨ BOOMER ") + count("boomer")
                val oldTint = backgroundTintList
                backgroundTintList = android.content.res.ColorStateList.valueOf(Color.rgb(150, 115, 25))
                android.os.Handler(mainLooper).postDelayed({ backgroundTintList = oldTint }, 260)
            }
        }
        reactions.addView(boom, LinearLayout.LayoutParams(0, -2, 1f))
        reactions.addView(boomer, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(reactions)

        val extra = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val share = Button(this).apply {
            text = "Share"; isAllCaps = false
            setOnClickListener { shareText("$author: $message") }
        }
        val saved = Button(this).apply {
            isAllCaps = false
            val current = prefs.getStringSet("saved_posts", emptySet())?.toMutableSet() ?: mutableSetOf()
            val item = author + "|" + message
            text = if (current.contains(item)) "Saved ✓" else "☆ Save"
            setOnClickListener {
                val items = prefs.getStringSet("saved_posts", emptySet())?.toMutableSet() ?: mutableSetOf()
                if (items.contains(item)) { items.remove(item); text = "☆ Save" }
                else { items.add(item); text = "Saved ✓" }
                prefs.edit().putStringSet("saved_posts", items).apply()
            }
        }
        extra.addView(share, LinearLayout.LayoutParams(0, -2, 1f))
        extra.addView(saved, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(extra)

        val commentsKey = author.hashCode().toString()
        val comments = getSharedPreferences("rticpz_comments", MODE_PRIVATE)
        val commentCount = (comments.getString("comments_" + commentsKey, "") ?: "")
            .lineSequence().count { it.isNotBlank() }
        actionButtonForCard(card, "Comment ($commentCount)") { showComments(author) }

        val safetyRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val copy = Button(this).apply {
            text = "Copy"; isAllCaps = false
            setOnClickListener {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("RTICPZ post", "$author: $message"))
                android.widget.Toast.makeText(this@MainActivity, "Post text copied.", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
        val report = Button(this).apply {
            text = "Report"; isAllCaps = false
            setOnClickListener { reportPost(author, message) }
        }
        safetyRow.addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
        safetyRow.addView(report, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(safetyRow)
        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 })
    }

    private fun actionButtonForCard(parent: LinearLayout, label: String, action: () -> Unit) {
        parent.addView(Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(-1, -2))
    }

    private fun showSearch() {
        clearContent()
        heading("Search")
        note("Search creators or topics. Search is currently a local demo.")
        val field = android.widget.EditText(this).apply {
            hint = "Enter a name or topic"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(true)
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(45, 45, 45))
        }
        content.addView(field, LinearLayout.LayoutParams(-1, -2))
        actionButton("Search") {
            val q = field.text.toString().trim()
            showMessage(if (q.isBlank()) "Enter a name or topic to search." else "No online results are available for “$q” yet. Server search will be added later.")
        }
        note("Popular topics")
        listOf("Madhya Pradesh", "Entertainment", "Education", "Music", "Creators").forEach {
            actionButton(it) { showMessage("Online posts for $it are not available yet.") }
        }
    }

    private fun showComments(author: String) {
        clearContent()
        heading("Comment")
        val prefs = getSharedPreferences("rticpz_comments", MODE_PRIVATE)
        val key = author.hashCode().toString()
        note("Post: " + author)
        val existing = prefs.getString("comments_" + key, "") ?: ""
        if (existing.isBlank()) note("No local comments saved yet.") else note(existing)
        val field = android.widget.EditText(this).apply {
            hint = "Write your comment"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            setPadding(12, 10, 12, 10); setBackgroundColor(Color.rgb(45, 45, 45))
        }
        content.addView(field, LinearLayout.LayoutParams(-1, -2))
        actionButton("Save comment") {
            val value = field.text.toString().trim()
            if (value.isBlank()) showMessage("Write a comment first.")
            else {
                val updated = listOf(existing, value).filter { it.isNotBlank() }.joinToString("\n")
                prefs.edit().putString("comments_" + key, updated).apply()
                android.widget.Toast.makeText(this, "Comment saved on this device", android.widget.Toast.LENGTH_SHORT).show()
                showComments(author)
            }
        }
        actionButton("Reply to latest comment") {
            if (existing.isBlank()) showMessage("Add a comment before replying.")
            else {
                val reply = android.widget.EditText(this).apply { hint = "Write a reply"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE) }
                android.app.AlertDialog.Builder(this).setTitle("Reply").setView(reply)
                    .setNegativeButton("Cancel", null).setPositiveButton("Save") { _, _ ->
                        val value = reply.text.toString().trim()
                        if (value.isNotBlank()) {
                            val old = prefs.getString("replies_" + key, "") ?: ""
                            prefs.edit().putString("replies_" + key, listOf(old, value).filter { it.isNotBlank() }.joinToString("\n")).apply()
                            showComments(author)
                        }
                    }.show()
            }
        }
        val replies = prefs.getString("replies_" + key, "") ?: ""
        if (replies.isNotBlank()) note("Replies:\n" + replies)
        actionButton("Back to Home") { showHome() }
        note("Comments and replies are stored only on this device, not posted online.")
    }


    private fun showWatchHistory() {
        clearContent(); heading("Watch History")
        val prefs = getSharedPreferences("rticpz_watch_history", MODE_PRIVATE)
        val items = prefs.getString("items", "") ?: ""
        if (items.isBlank()) note("No watch history saved yet.")
        else items.split("\n").filter { it.isNotBlank() }.forEach { dashboardRow("Watched", it) }
        actionButton("Clear Watch History") { prefs.edit().clear().apply(); showWatchHistory() }
        note("Local demo history only. Online account sync is not connected.")
    }

    private fun showContinueWatching() {
        clearContent(); heading("Continue Watching")
        val prefs = getSharedPreferences("rticpz_watch_history", MODE_PRIVATE)
        val last = prefs.getString("last", null)
        if (last.isNullOrBlank()) note("No video to continue yet.") else dashboardRow("Last video", last)
        note("Resume position tracking will be completed with the playback history engine.")
    }

    private fun showRecommendations() {
        clearContent(); heading("Recommended for You")
        note("Starter recommendations based on RTICPZ topics. Personalized ranking needs server-side viewing signals.")
        listOf("Madhya Pradesh Creators", "Comedy", "Music", "Education", "Local Stories", "QuickClips").forEach { topic ->
            actionButton(topic) { showMessage("More $topic videos will appear when the RTICPZ content feed is connected.") }
        }
    }

    private fun showSavedPosts() {
        clearContent()
        heading("Saved Posts")
        val prefs = getSharedPreferences("rticpz_post_actions", MODE_PRIVATE)
        val saved = prefs.getStringSet("saved_posts", emptySet())?.toList() ?: emptyList()
        if (saved.isEmpty()) note("No posts saved yet.")
        saved.forEach { item ->
            val parts = item.split("|", limit = 2)
            dashboardRow(parts.firstOrNull() ?: "Post", parts.getOrNull(1) ?: "")
        }
        if (saved.isNotEmpty()) {
            actionButton("Delete all saved posts") {
                android.app.AlertDialog.Builder(this).setTitle("Delete saved posts?")
                    .setMessage("All posts saved on this device will be deleted.").setNegativeButton("Cancel", null)
                    .setPositiveButton("Delete") { _, _ -> prefs.edit().remove("saved_posts").apply(); showSavedPosts() }.show()
            }
        }
        actionButton("Home") { showHome() }
    }

    private fun reportPost(author: String, message: String) {
        val reasons = arrayOf("Spam", "Harassment", "Misinformation", "Inappropriate content", "Other")
        android.app.AlertDialog.Builder(this).setTitle("Report post").setItems(reasons) { _, which ->
            val prefs = getSharedPreferences("rticpz_reports", MODE_PRIVATE)
            val old = prefs.getString("reports", "") ?: ""
            val entry = author + " | " + reasons[which] + " | " + message
            prefs.edit().putString("reports", listOf(old, entry).filter { it.isNotBlank() }.joinToString("\n")).apply()
            showMessage("Report saved on this device. It has not been sent to moderators online.")
        }.setNegativeButton("Cancel", null).show()
    }

    private fun showReportHistory() {
        clearContent(); heading("Report History")
        val prefs = getSharedPreferences("rticpz_reports", MODE_PRIVATE)
        val reports = prefs.getString("reports", "") ?: ""
        if (reports.isBlank()) note("No reports submitted yet.") else reports.split("\n").forEach { dashboardRow("Submitted report", it) }
        note("These reports are stored only on this device. The online moderation server is not connected yet.")
        actionButton("Clear report history") { prefs.edit().clear().apply(); showReportHistory() }
        actionButton("Home") { showHome() }
    }

    private fun shareText(value: String) {
        try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, value)
            }
            startActivity(Intent.createChooser(send, "Share with RTICPZ"))
        } catch (_: Exception) {
            showMessage("Could not open sharing options.")
        }
    }

    private fun showDashboard() {
        clearContent()
        heading("Creator Desk")
        note("Your creator overview. Live analytics, task verification and rewards activate after the secure server is connected.")

        // One card per distinct metric/area. Existing Total Views and Creator Studio entry are reused, not duplicated.
        dashboardRow("Total Views", "Server analytics required")
        dashboardRow("Watch Time", "Server playback tracking required")
        dashboardRow("Audience Retention", "Retention timeline requires server playback events")
        dashboardRow("Viewer Drop-off", "Viewer exit points require server playback events")
        dashboardRow("BOOM / BOOMER Analytics", "BOOM: local session count $boomCount • BOOMER: server metrics required")
        dashboardRow("Creator Tasks", "Task list and verified progress require server rules")
        dashboardRow("Eligibility", "Not evaluated — creator eligibility rules are not connected")
        dashboardRow("Rewards", "Locked until task verification and reward rules are active")
        dashboardRow("Monetization Status", "Not active — no verified ad or payout system is connected")

        actionButton("Create a new post") { showCreate() }
        settingsRow("Creator Desk settings") { showSettingsSection("Creator Desk") }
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
        heading("Profile")
        val prefs = getSharedPreferences("rticpz_profile", MODE_PRIVATE)
        dashboardRow("Name", prefs.getString("name", "RTICPZ User") ?: "RTICPZ User")
        dashboardRow("User ID", "Local test profile")
        dashboardRow("Username", "@" + (prefs.getString("username", "") ?: "").ifBlank { "not set" })
        dashboardRow("Bio", prefs.getString("bio", "Add your information") ?: "Add your information")
        dashboardRow("Profile visibility", prefs.getString("visibility", "Public") ?: "Public")
        dashboardRow("Creator profile", if (prefs.getBoolean("creator_profile", false)) "Enabled" else "Off")
        dashboardRow("Creator links", prefs.getString("creator_links", "").orEmpty().ifBlank { "Not added" })
        settingsRow("Profile settings", "Edit your profile details and visibility") { showSettingsSection("My profile") }
        settingsRow("Notifications", "Manage notification preferences") { showNotifications() }
    }

    private fun showEditProfile() {
        // Keep one profile editor and one storage location to prevent split profile values.
        showSettingsSection("My profile")
    }

    private fun showNotifications() {
        clearContent()
        heading("Notifications")
        note("There are no online notifications yet. Notification services and permissions will be added later.")
        settingsRow("Notification settings") { showSettingsSection("Notification Controls") }
    }

    private fun showSettingsSection(section: String) {
        clearContent()
        heading("$section — Feature Settings")
        note("These settings are saved on this phone only. Online enforcement requires the RTICPZ backend.")
        if (section == "My profile") {
            showCanonicalProfileSettings()
            return
        }
        val prefs = getSharedPreferences("rticpz_feature_settings", MODE_PRIVATE)
        val groups = mapOf(
            "Account Settings" to listOf("Review account details", "Change verified email (backend required)", "Change verified phone (backend required)", "Account type information", "Account deactivation and deletion route (backend required)", "Export account data (backend required)"),
            "Privacy Settings" to listOf("Hide sensitive media previews", "Allow profile search", "Allow post sharing", "Show online activity", "Limit activity visibility", "Review blocked and muted accounts"),
            "Security & Login" to listOf("Login alert preference", "Confirm sensitive actions", "Remember this device", "Review active sessions (backend required)", "Sign out other devices (backend required)", "Two-step verification (backend required)"),
            "Notification Controls" to listOf("Comment notifications", "Reply notifications", "BOOM notifications", "BOOMER notifications", "Subscription updates", "Creator updates", "Security alerts", "Quiet hours", "Sound and vibration"),
            "Language Settings" to listOf("Interface language: English default", "Prefer Hindi content", "Prefer captions", "Content language preference", "Reset language preference"),
            "Data Saver" to listOf("Reduce video data", "Load previews on Wi-Fi only", "Lower quality on mobile data", "Pause autoplay on mobile data", "Warn before large media use"),
            "Playback Settings" to listOf("Autoplay videos", "Remember playback position", "Show captions by default", "Data saver quality", "Default playback speed", "Continue watching", "Full-screen preference"),
            "Download Settings" to listOf("Wi-Fi-only downloads", "Confirm before deleting", "Storage reminders", "Preferred download quality", "Download location", "Expired download cleanup (service required)"),
            "Comment Controls" to listOf("Allow comments by default", "Reply notifications", "Filter comments with links", "Hold suspicious comments", "Blocked words preference", "Pin comments (backend required)", "Report/delete controls (backend required)", "Default comment permission per upload", "Hold potentially inappropriate comments", "Hold comments with links", "Blocked words management", "Approved users list (backend required)", "Hide user from channel (backend required)", "Sort comments by newest or relevance", "Show or hide like counts preference", "Creator reply notification preference", "Report escalation status (backend required)"),
            "Accessibility" to listOf("Reduce animations", "Larger text", "High contrast", "Captions by default", "Screen-reader labels", "Larger touch targets"),
            "Account Recovery & Deletion" to listOf("Verified-contact alerts (backend required)", "Re-authenticate account changes", "Export account data (backend required)", "Account deletion workflow (backend required)", "Review recovery methods (backend required)"),
            "Upload" to listOf("Default visibility", "Allow comments by default", "Allow sharing by default", "Default audience", "Default upload quality", "Wi-Fi-only upload preference", "Schedule time zone", "AI-content label reminder", "Copyright declaration reminder", "Default video language", "Caption certification preference", "Allow embedding preference", "Notify audience on publish", "Add to playlist preference", "Recording date field visibility", "Coarse location disclosure preference (never precise by default)", "Branded-content disclosure reminder", "Altered or AI-generated content disclosure", "Audience suitability confirmation", "Age-appropriate visibility defaults", "Photo audience classification", "Photo recommended viewer age group", "Photo minimum age restriction", "Photo child-safety review reminder", "Do not recommend age-restricted photos to child accounts", "Photo comment and sharing permissions"),
            "Thumbnail" to listOf("Choose video frame", "Use custom thumbnail", "Crop preview", "Replace thumbnail", "Remove thumbnail"),
            "Captions" to listOf("Caption language", "Show captions by default", "Select caption file", "Review caption text", "Auto-caption (service required)", "Caption visibility", "Upload subtitle file", "Subtitle track language", "Translated subtitle tracks", "Translated title and description", "Caption timing editor (editor required)", "Caption style defaults", "Auto-generated captions status (service required)", "Caption correction review", "Default caption visibility"),
            "Drafts" to listOf("Sort drafts by newest", "Remember last edit", "Confirm before deleting", "Show draft storage", "Resume unfinished draft", "Auto-save preference", "Draft retention reminder", "Confirm draft deletion", "Sort drafts", "Resume last draft"),
            "Publishing" to listOf("Confirm before publishing", "Notify audience by default", "Default post visibility", "Schedule publishing", "Confirm schedule changes", "Post-publish sharing reminder", "Publish now or schedule", "Premiere-style release preference", "Private until scheduled release", "Publish checklist confirmation", "Notify audience toggle", "Embedding permission", "License selection", "Playlist assignment", "Post-publish edit reminder"),
            "Video Editor" to listOf("Remember editor settings", "Keep original audio by default", "Music rights reminder", "Default export resolution", "Default frame rate", "Default aspect ratio", "Confirm source replacement"),
            "Music & Audio" to listOf("Remember audio volume", "Show attribution details", "Authorized sounds only", "Background music volume", "Original audio mix", "Remember selected track", "Audio rights reminder"),
            "Stickers & Text Effects" to listOf("Remember sticker placement", "Remember text style", "Default text duration", "Preview effects", "Reset effects for new edit"),
            "Voice-over" to listOf("Microphone permission reminder", "Input level preference", "Preview before applying", "Keep original audio mix", "Confirm recording replacement"),
            "Trim & Crop" to listOf("Remember crop ratio", "Default aspect ratio", "Confirm trim changes", "Keep original source", "Show edit preview"),
            "Video Player" to listOf("Default playback quality", "Playback speed", "Autoplay next", "Remember playback position", "Captions default", "Full-screen preference", "Show player controls", "Default quality on Wi-Fi", "Default quality on mobile data", "Auto quality preference", "Subtitle track selection", "Caption size and contrast", "Playback speed options", "Autoplay next preference", "Remember player position", "Data saver playback", "Player control visibility"),
            "Watch History" to listOf("Save watch history", "Pause history", "Clear history reminder", "Remove history item", "Continue-watching preference", "Pause watch history", "Clear all watch history confirmation", "Remove individual item", "Search within watch history", "History retention preference", "Use history for recommendations preference"),
            "Playlists" to listOf("Default playlists to private", "Remember playlist order", "Confirm item removal", "Allow playlist sharing", "Sort order", "Shuffle", "Repeat"),
            "Search" to listOf("Save searches on this device", "Search suggestions", "Clear search history", "Safe-search preference", "Search language", "Hide selected terms", "Search history privacy", "Safe search", "Language filter", "Hide search topics"),
            "BOOM & BOOMER" to listOf("Allow BOOM reactions", "Allow BOOMER reactions", "Reaction sound", "Reaction animation", "Show reaction totals", "Abuse rate limits (backend required)"),
            "Share & Save" to listOf("Allow sharing", "Allow remixing", "Keep saved items private", "Confirm external sharing", "Download permission notice"),
            "Subs & Audience" to listOf("Keep subscriptions private", "Subscription notifications", "Audience interaction preference", "Creator post alerts", "Block/report (backend required)"),
            "Reports & Blocks" to listOf("Default report category", "Report status (backend required)", "Blocked accounts (backend required)", "Muted accounts (backend required)", "Appeal guidance"),
            "Creator Desk" to listOf("Creator update notifications", "Analytics summaries", "Analytics date range", "Creator task alerts", "Policy reminders", "Audience insight privacy", "Analytics export (service required)"),
            "Creator Profile" to listOf("Profile layout", "Featured content", "Creator sections", "Public profile preview", "Link visibility", "Channel name and handle", "Channel description", "Profile image and banner", "Featured video selection", "Homepage section visibility", "External link review", "Public channel preview", "Creator contact visibility privacy"),
            "Podcast Episodes" to listOf("New episode alerts", "Remember podcast position", "Audio data saver", "Episode sort order", "Autoplay next episode", "Episode download preference", "Episode title and description defaults", "Episode artwork", "Episode language", "Episode visibility", "Release schedule", "Transcript/caption availability", "Comment controls", "Episode rights declaration"),
            "Live" to listOf("Live creator alerts", "Safety reminder before broadcast", "Live audience (backend required)", "Moderator controls (backend required)", "Stream quality", "Chat unavailable until moderation is ready", "Pre-live privacy check", "Audience eligibility restrictions", "Moderator safety checklist", "Chat controls locked until moderation", "Live replay visibility preference", "End stream confirmation", "Report live broadcast route (backend required)"),
            "Ads and payments" to listOf("Personalized ad preference", "Ad transparency information", "Campaign review alerts", "Ad suitability preference", "Payment status (backend required)", "Payouts locked pending checks", "Ad category suitability", "Ad personalization controls", "Ad frequency preference", "Ad disclosure visibility", "Campaign approval status (backend required)", "Advertiser payment status (backend required)", "Creator earnings statement (backend required)", "Payout access restricted pending safeguards"),
            "Advertiser Campaign" to listOf("Campaign dates", "Budget limit reminder", "Approved creative only", "Coarse-area targeting", "Audience suitability review", "Frequency cap", "Pause/cancel campaign (backend required)"),
            "Home Feed" to listOf("Refresh feed", "Feed sorting preference", "Hide seen posts", "Hide not-interested topics", "Autoplay preference", "Sensitive-content limits", "Language filters", "Reset feed preferences"),
            "Recommendations" to listOf("Personalization preference", "Topic interests", "Exclude topics", "Reset recommendations", "Explain recommendation preference", "Sensitive-content limits", "Age-appropriate recommendations locked on"),
            "Categories" to listOf("Preferred categories", "Excluded categories", "Sort categories", "Content language filter", "Hide category", "Reset category preferences"),
            "Movie Library" to listOf("Movie title and synopsis", "Poster/thumbnail selection", "Genre and language filters", "Release year and duration", "Rights-holder and license details", "Territory and availability dates", "Age classification", "Subtitle and audio-track options", "Resume playback preference", "Report movie rights issue (backend required)"),
            "Creator Discovery" to listOf("Preferred creator topics", "Hide creator suggestions", "Recently viewed privacy", "Profile preview preference", "Recommendation frequency"),
            "Video Details" to listOf("Show description by default", "Expand details preference", "Show creator information", "Show content labels", "Show upload date"),
            "Video Queue" to listOf("Remember queue", "Autoplay next item", "Remove played items", "Shuffle queue", "Clear queue confirmation"),
            "Audio Player" to listOf("Audio playback speed", "Repeat audio", "Remember audio position", "Audio quality preference", "Playback history preference", "Background playback where supported"),
            "Music Library" to listOf("Licensed catalogue filter", "Language filter", "Genre filter", "Favorites preference", "Audio preview quality", "Show usage terms and attribution", "Search authorized tracks", "Track license and permitted uses", "Attribution requirement display", "Commercial-use eligibility label", "Track duration filter", "Mood and genre filters", "Save favorite tracks", "Report incorrect rights metadata"),
            "Sound Search" to listOf("Search authorized sounds only", "Search language", "Recent sound searches", "Clear sound searches", "Filter by duration and genre"),
            "Music Playlists" to listOf("Playlist privacy", "Sort and reorder tracks", "Add/remove confirmation", "Shuffle playback", "Repeat playback", "Delete playlist confirmation"),
            "Audio Details" to listOf("Require audio title", "Artist/creator details", "Description preference", "Language and category", "Artwork preference", "Visibility preference"),
            "Audio Rights" to listOf("Rights declaration reminder", "License details visibility", "Report unauthorized audio", "Appeal status (backend required)", "Takedown status (backend required)"),
            "Podcast Show" to listOf("Show artwork", "Show description", "Category and language", "Episode numbering", "Release schedule", "Show visibility", "Comment preference"),
            "Podcast Player" to listOf("Playback speed", "Skip interval preference", "Remember episode position", "Autoplay next episode", "Sleep timer preference", "Audio quality"),
            "Live Safety" to listOf("Broadcast safety checklist", "Audience access (backend required)", "Moderator assignment (backend required)", "Chat safety controls (backend required)", "Report live stream (backend required)", "End broadcast confirmation"),
            "Moderation Queue" to listOf("Queue filters", "Priority sorting", "Assignment preference", "Escalation reminders", "Decision reason required", "Evidence access logging", "Moderator action audit (backend required)"),
            "Appeals" to listOf("Appeal category", "Appeal status (backend required)", "Evidence submission rules", "Response notifications", "Re-review request (backend required)", "Appeal reason categories", "Appeal evidence checklist", "Independent reviewer requirement", "Appeal status notification", "Decision explanation", "Further review route"),
            "Copyright Complaints" to listOf("Complaint type", "Rights ownership declaration", "Evidence checklist", "Takedown status (backend required)", "Counter-notice/appeal route (backend required)", "Rights-holder declaration", "Content URL/reference field", "Counter-notice workflow", "Complaint status notifications", "Repeat-infringer review"),
            "Fraud Detection" to listOf("Risk alert preferences", "Suspicious activity queue (backend required)", "Manual review requirement", "Evidence retention policy", "Escalation rules (backend required)", "Suspicious activity alerts", "Duplicate account review", "Abnormal engagement review", "Payment risk review", "Manual review before penalties", "Evidence retention rules", "Audit trail"),
            "Monetization Approval" to listOf("Eligibility checklist", "Policy status alerts", "Task progress visibility", "Revenue report period (backend required)", "Payout controls locked pending legal and age checks", "Eligibility criteria display", "Policy compliance status", "Task completion status", "Revenue share disclosure", "Payout verification status", "Tax and legal checks", "Appeal eligibility"),
            "Ad Review" to listOf("Ad disclosure required", "Creative suitability checklist", "Restricted category review", "Targeting privacy review", "Campaign approval status (backend required)", "Pause campaign (backend required)"),
            "Admin Roles" to listOf("Least-privilege roles", "Owner-only action confirmation", "Role assignment approval", "Role expiry review", "MFA required", "Access audit (backend required)", "Role permission matrix", "View-only role option", "Content-review role scope", "Ads-review role scope", "Creator-support role scope", "No shared passwords reminder", "Re-authentication for role changes", "Revoke role confirmation", "Admin activity log access policy"),
            "Help & Support" to listOf("Help language", "Support notification preference", "FAQ topic preference", "Report a technical issue", "Data included in diagnostics preference"),
            "Storage & Cache" to listOf("Show app storage usage", "Clear temporary cache confirmation", "Download storage limit", "Warn when storage is low", "Clear preview cache"),
            "App Appearance" to listOf("Theme preference", "Text size preference", "Reduce motion", "High contrast", "Default language remains English"),
            "Find creators" to listOf("Creator category filter", "Creator language filter", "Hide suggested creators", "Sort creator results", "Show verified status", "Recent creator search preference"),
            "My profile" to listOf("Display name", "Username and profile URL", "Bio / description", "Profile photo and cover image", "Profile visibility", "Creator badge visibility", "Profile discovery visibility", "Creator links visibility", "Public profile preview", "Confirm profile edits"),
            "Photo Upload" to listOf("Photo title and description", "Photo category and tags", "Default visibility", "Audience suitability", "Comments and sharing permissions", "AI-generated image disclosure", "Copyright and permission declaration", "Photo quality preference", "Confirm before publishing"),
            "Audio Upload" to listOf("Audio title required", "Artist name preference", "Audio description", "Audio category", "Audio language", "Cover artwork preference", "Audio visibility", "Rights declaration required", "Confirm before publishing audio"),
            "Live Settings" to listOf("Live title and description", "Live category", "Stream quality preference", "Audience access locked until backend safety", "Pre-live safety checklist", "Moderator assignment locked until backend", "Chat disabled until moderation service", "End-stream confirmation"),
            "User Management" to listOf("User lookup permissions", "Sensitive profile data hidden by default", "Account action confirmation", "Suspend action requires reason", "User appeal route", "Admin access audit required"),
            "Creator Approval" to listOf("Eligibility checklist", "Creator policy acknowledgement", "Age and guardian checks where required", "Identity verification handled securely by provider", "Approval reason required", "Re-review and appeal route"),
            "Advertiser Approval" to listOf("Advertiser eligibility checklist", "Business verification status", "Restricted category review", "Ad disclosure confirmation", "Approval reason required", "Appeal route"),
            "Ad Campaign Management" to listOf("Campaign status filter", "Budget and duration review", "Targeting privacy review", "Creative approval required", "Frequency cap preference", "Pause campaign confirmation", "Campaign audit history"),
            "Content Reports" to listOf("Report category filters", "Urgency sorting", "Duplicate report grouping", "Evidence access controls", "Decision reason required", "Reporter status notification", "Escalation route"),
            "Admin Activity Logs" to listOf("Audit log filters", "Date range preference", "Admin actor filter", "Sensitive event alerts", "Export access approval", "Append-only log policy"),
            "SoundBox" to listOf("SoundBox catalogue filter", "Authorized sound filter", "Sound preview preference", "Recently used sounds", "Attribution display", "Report audio route"),
            "Creator Lounge" to listOf("Creator community visibility", "Community post notifications", "Member privacy preference", "Report community content", "Moderation status"),
            "FanCircle" to listOf("Audience connection privacy", "Subscription visibility", "Creator update alerts", "Audience interaction permissions", "Block and report route"),
            "QuickClips" to listOf("Clip start/end preference", "Clip title", "Clip visibility", "Creator attribution required", "Allow clip sharing", "Confirm clip publishing"),
            "LiveZone" to listOf("Live discovery filters", "Live notification preference", "Safety label display", "Report live content", "Chat availability locked until moderation"),
            "Continue Watching" to listOf("Remember playback position", "Remove item from continue list", "Clear continue list", "Auto-resume preference", "Hide watched items"),
            "Recently Viewed Creators" to listOf("Save recent creator views", "Clear recent creators", "Remove individual creator", "Pause recent-view tracking"),
            "Blocked Accounts" to listOf("Review blocked accounts", "Unblock confirmation", "Block reason note (private)", "Block list privacy"),
            "Quiet Mode" to listOf("Quiet mode schedule", "Pause non-critical notifications", "Allow security alerts", "Allow selected creator alerts", "Automatic end time"),
            "Caption Appearance" to listOf("Caption text size", "Caption background", "Caption contrast", "Caption language preference", "Caption preview"),
            "Account Session Review" to listOf("Show current device session", "New login alert preference", "Session expiry preference", "Re-authentication required", "Remote sign-out (backend required)"),
            "Download and Storage Manager" to listOf("Storage usage summary", "Download quality", "Wi-Fi-only downloads", "Delete selected downloads", "Clear cache confirmation", "Storage limit warning"),
            "Search History" to listOf("Save search history", "Pause search history", "Remove individual search", "Clear all search history", "Search history retention"),
            "Report History" to listOf("Report status display (backend required)", "Report date filter", "Hide resolved reports", "Appeal available notice", "Report update notifications"),
            "Saved Posts" to listOf("Default saved collection privacy", "Organize saved posts", "Remove saved item confirmation", "Clear saved items confirmation"),
            "Notifications" to listOf("Notification categories", "Quiet hours", "Push notification preference", "In-app notification preference", "Security alerts always enabled"),
            "Video Manager" to listOf("Filter videos by status", "Sort by upload date", "Bulk select preference", "Edit video details", "Change visibility", "Schedule update", "Archive or delete confirmation", "Review processing status", "Filter by visibility", "Filter by restrictions or review status", "Sort by views and date", "Bulk edit confirmation", "Bulk visibility update", "Bulk playlist assignment", "Bulk delete confirmation", "Download own source file (where supported)", "Video-specific settings shortcut", "Video processing notification preference", "Thumbnail change confirmation", "Private video preview preference", "Content warning review reminder", "Schedule visibility summary", "Video archive confirmation", "Restore archived video preference", "Bulk action review summary", "Upload version history preference", "Confirm before replacing source media", "Thumbnail preview before saving", "Processing failure notification", "Visibility expiry reminder", "Archive retention reminder"),
            "Per-video Analytics" to listOf("Analytics date range", "Views and watch time metrics", "Audience retention preference", "Traffic source breakdown", "Viewer drop-off markers", "Compare video periods", "Export analytics when available", "Views trend", "Watch time trend", "Average view duration", "Average percentage viewed", "Audience retention curve (backend required)", "Traffic source report (backend required)", "Aggregate audience geography only", "New versus returning viewers (aggregate)", "Realtime activity (backend required)", "Compare date ranges", "Export report (backend required)", "Analytics metric explanation", "Retention comparison period", "Traffic source privacy threshold", "Hide low-sample audience breakdowns", "Export report format preference", "Analytics alert threshold", "Compare selected videos", "Analytics data refresh preference", "Compare audience retention by upload version", "Engaged viewing trend", "Returning viewer trend comparison", "Minimum sample-size warning", "Analytics report time zone", "Privacy threshold explanation"),
            "Channel Customization" to listOf("Channel layout", "Featured sections", "Featured video", "Profile banner and avatar", "Channel description", "Public preview", "Visibility of creator details"),
            "Creator Tasks" to listOf("Task availability alerts", "Task rules and eligibility", "Progress reminders", "Deadline reminders", "Completion evidence", "Review status", "Appeal path", "Task reminder frequency", "Task completion confirmation", "Task eligibility explanation", "Task deadline calendar reminder", "Task evidence privacy", "Task review explanation", "Task notification quiet hours", "Pause task reminders", "Completed task history visibility", "Task progress milestone alerts", "Eligibility rule change notification", "Incomplete task reminder", "Reward terms acknowledgement"),
            "Digital Gifts" to listOf("Gift display preference", "Gift animation preference", "Gift notifications", "Sender privacy preference", "Gift eligibility notice", "Spending safeguards and limits", "Gift history access (backend required)", "Gifting disabled until age/payment safeguards", "Gift feature availability notice", "Gift sender display preference", "Gift animation sound preference", "Gift receipt notification preference", "Gift spending confirmation requirement", "Gift history privacy preference", "Gift feature safety information", "Gift animation display preference", "Gift recipient identity privacy", "Daily gift limit information", "Report inappropriate gift activity", "Gift refund help information", "Gift receipt history visibility"),
            "Creator Promotions" to listOf("Promotion request status", "Promotion content selection", "Audience suitability review", "Promotion duration", "Promotion budget disclosure", "Approval notification", "Pause promotion request", "Promotion disclosure reminder", "Promotion content preview", "Promotion audience summary", "Promotion end-date reminder", "Promotion request confirmation", "Promotion status notification preference", "Promotion privacy review reminder", "Campaign budget threshold warning", "Promotion region targeting summary", "Creative ownership confirmation", "Ad disclosure preview before submission", "Promotion pause confirmation", "Campaign performance summary preference"),
            "Channel Membership" to listOf("Membership availability status", "Tier information display", "Member-only content visibility", "Renewal reminder preference", "Cancel membership route", "Member privacy", "Billing and refund help (provider required)", "Membership feature availability notice", "Membership benefit description visibility", "Member content label preference", "Membership reminder frequency", "Membership privacy explanation", "Membership cancellation information", "Membership tier comparison display", "Next renewal date reminder", "Membership benefit change notification", "Member-only post preview preference", "Membership billing help shortcut"),
            "Brand Sponsorships" to listOf("Sponsorship disclosure reminder", "Brand request review", "Creator suitability preferences", "Contract status (backend required)", "Deliverable reminders", "Payment status (provider required)", "Report misleading offer"),
            "Revenue Share" to listOf("Eligibility status", "Revenue calculation explanation", "Reporting period", "Estimated versus finalized earnings label", "Policy status alerts", "Tax documentation status (provider required)", "Payout controls locked until compliance checks"),
            "Creator Eligibility" to listOf("Eligibility checklist", "Policy training reminders", "Age and guardian safeguards", "Account standing status", "Appeal information", "Recheck schedule", "Eligibility progress", "Policy compliance status", "Age/guardian safeguards status", "Required review checklist", "Appeal status (backend required)", "Monetization availability notice", "Payout features remain locked pending required checks"),
            "Community Posts" to listOf("Post visibility", "Audience permissions", "Comment permissions", "Poll duration", "Attachment controls", "Schedule post", "Pin post preference", "Report community post", "Community post preview preference", "Poll result visibility preference", "Post attachment review reminder", "Community post schedule confirmation", "Community post edit confirmation", "Community post notification preference", "Community post audience summary", "Confirm poll vote submission", "Community post edit history visibility", "Hide poll results until voting ends", "Attachment alternative-text reminder", "Community comment review summary", "Confirm community post deletion"),
            "Video Chapters" to listOf("Enable chapter markers", "Chapter title format", "Validate timestamps", "Preview chapters", "Auto chapters preference (service required)", "Edit or remove chapter", "Manual chapter timestamps", "Chapter title validation", "First chapter starts at beginning", "Minimum chapter count validation", "Automatic chapter generation opt-in (service required)", "Preview chapter navigation"),
            "End Screens & Cards" to listOf("Enable end screen", "Choose linked content", "Display duration", "Safe link validation", "Preview placement", "Disable external links by default", "End-screen element selection", "Related video selection", "Playlist link selection", "Creator profile link", "Element start and end timing", "Card teaser text", "Card destination validation", "Preview before publish", "Disable unsupported external destinations"),
            "Clips & Highlights" to listOf("Allow clip creation", "Clip duration limit", "Creator attribution", "Clip visibility", "Allow sharing", "Review before publish", "Remove clip request (backend required)"),
            "Scheduled Content" to listOf("Default time zone", "Schedule confirmation", "Edit scheduled item (backend required)", "Cancel scheduled item (backend required)", "Notify audience preference", "Missed schedule alert"),
            "Content Library" to listOf("Filter by media type", "Sort by date", "Storage usage", "Archive preference", "Bulk action confirmation", "Rights status labels", "Delete permanently confirmation"),
            "Creator Copyright Center" to listOf("Rights declaration status (backend required)", "Copyright notice alerts", "Claim details view (backend required)", "Dispute guidance", "Appeal status (backend required)", "Repeat issue education", "Copyright check before publishing (service required)", "Claim notification preference", "Claimed segment details", "Mute or replace claimed audio (editor/service required)", "Dispute submission status (backend required)", "Counter-notice guidance", "Copyright education reminders", "Rights evidence access controls"),
            "Creator Policy Center" to listOf("Policy update notifications", "Policy learning reminders", "Account standing display", "Content restriction reasons", "Review request route (backend required)", "Safety guidance language"),
            "Creator Support" to listOf("Help topic preference", "Support ticket status (backend required)", "Reply notifications", "Attach diagnostic data preference", "Escalation request (backend required)", "Close ticket confirmation"),
            "Business Promotions" to listOf("Business profile details", "Promotion request status", "Coarse-area targeting preference", "Ad disclosure", "Budget transparency", "Creative approval", "Contact privacy controls"),
            "Local Business Directory" to listOf("Directory category filters", "Approximate area preference", "Hide precise location", "Business verification labels", "Report listing", "Search history privacy"),
            "Gift & Reward Safety" to listOf("Spending disabled by default", "Age eligibility checks", "Guardian approval where required", "Fraud review status", "Refund and dispute guidance", "Reward terms display", "Abuse reporting"),
            "Creator Revenue Reports" to listOf("Report date range", "Revenue source filters", "Estimated/finalized labels", "Download report when available", "Correction request route", "Tax summary provider status"),
            "Audience Insights" to listOf("Aggregate audience metrics only", "Minimum audience threshold", "Hide sensitive demographics", "Date range", "Content comparison", "Export controls"),
            "Content Scheduling Calendar" to listOf("Calendar view preference", "Time zone", "Draft visibility", "Schedule conflict warning", "Reschedule confirmation", "Reminder notifications"),
            "Creator Safety Center" to listOf("Safety alerts", "Comment risk filters", "Blocked phrase preferences", "Harassment report route", "Restrict interactions", "Emergency escalation guidance"),
            "Notification Digest" to listOf("Daily or weekly digest preference", "Digest categories", "Delivery quiet hours", "Security alerts excluded from mute", "Digest preview"),
            "Data & Privacy Center" to listOf("Download account data request", "Review data permissions", "Search history controls", "Personalization controls", "Retention information", "Deletion request status (backend required)"),
            "Connected Apps" to listOf("Connected app list (backend required)", "Permission review", "Revoke access confirmation", "Last access display", "Third-party data sharing notice"),
            "Family & Guardian Safety" to listOf("Age-appropriate defaults locked on", "Guardian settings information", "Sensitive feature restrictions", "Purchase and gifting restrictions", "Safety education reminders"),
            "Creator Verification" to listOf("Verification eligibility", "Application status", "Impersonation report route", "Badge display preference", "Recheck and appeal guidance"),
            "Content Translation" to listOf("Preferred translation language", "Show original alongside translation", "Auto-translation preference", "Report incorrect translation", "Caption translation preference"),
            "Media Quality & Export" to listOf("Default export resolution", "Frame rate preference", "Format preference", "File size estimate", "Device compatibility check", "Storage warning", "4K only when supported"),
            "Offline & Network" to listOf("Wi-Fi-only media actions", "Mobile data warning", "Low-data mode", "Download storage limit", "Network retry preference", "Pause/resume transfer"),
            "Owner Control Room" to listOf("Confirm admin actions", "Audit-log reminders", "Owner-only controls locked", "Role review (backend required)", "Decision reason required", "Admin MFA required"),
            "Admin Control Room" to listOf("Least-privilege roles", "Approval queue filters", "Escalation reminders", "Audit trail (backend required)", "Session expiry (backend required)", "Security alerts (backend required)")
        )
        val aliases = mapOf(
            "Account and profile" to "Account Settings",
            "Privacy and safety" to "Privacy Settings",
            "Notifications" to "Notification Controls",
            "Language" to "Language Settings",
            "Video playback" to "Playback Settings",
            "Gallery and media" to "Download Settings",
            "Podcast Upload" to "Podcast Episodes",
            "Creator Studio" to "Creator Desk",
            "Private Playlist Controls" to "Playlists",
            "Playlist Sorting" to "Playlists",
            "Shuffle Playback" to "Playlists",
            "Repeat Playback" to "Playlists",
            "Playback Quality" to "Video Player",
            "Subtitle Language" to "Captions",
            "Clear Watch History" to "Watch History",
            "Account Session Review" to "Security & Login",
            "Download and Storage Manager" to "Download Settings",
            "Audio Details & Copyright" to "Audio Details",
            "Open SoundBox" to "SoundBox",
            "Search Suggestions" to "Search"
        )
        val keySection = aliases[section] ?: section
        val controls = groups[keySection] ?: run {
            note("A dedicated settings panel is not configured for this feature yet. No placeholder controls have been added.")
            actionButton("Back to Settings") { showSettings() }
            return
        }
        heading("Inside settings: ${controls.size} controls")
        note("Choose the correct control for each setting. Changes are saved on this phone. Server-only actions stay locked until the later server phase.")

        fun optionsFor(label: String): List<String>? {
            val value = label.lowercase(Locale.ROOT)
            return when {
                "media type" in value -> listOf("All media", "Video", "Photo", "Audio", "Podcast", "Movie", "Clip")
                "reaction animation" in value -> listOf("Off", "Subtle", "Standard")
                "reaction sound" in value -> listOf("Off", "Low", "Normal")
                "default playlists to private" in value -> listOf("Private", "Unlisted", "Public")
                "quality" in value -> listOf("Auto", "Low — 360p", "Standard — 480p", "HD — 720p", "Full HD — 1080p", "Original / up to 4K when supported")
                "resolution" in value -> listOf("Auto", "360p", "480p", "720p", "1080p", "Original / 4K when supported")
                "frame rate" in value -> listOf("Auto", "24 fps", "25 fps", "30 fps", "50 fps", "60 fps")
                "speed" in value -> listOf("0.5x", "0.75x", "Normal — 1x", "1.25x", "1.5x", "1.75x", "2x")
                "aspect ratio" in value -> listOf("Auto", "16:9 landscape", "9:16 portrait", "1:1 square", "4:5 portrait")
                "language" in value -> listOf("English", "Device default", "Hindi", "Urdu", "Marathi", "Nimadi", "Other")
                "visibility" in value || "privacy" in value -> listOf("Private", "Unlisted", "Public", "Subscribers only where supported")
                "default audience" in value || "audience suitability" in value -> listOf("Not set — review before publishing", "Age-appropriate audience", "General audience", "Restricted audience")
                "audience" in value -> listOf("Age-appropriate audience", "General audience", "Restricted audience", "Not set — review before publishing")
                "category" in value || "genre" in value -> listOf("All", "Education", "Entertainment", "Music", "Gaming", "News", "Lifestyle", "Comedy", "Sports", "Movies", "Other")
                "date range" in value || "reporting period" in value -> listOf("Last 7 days", "Last 28 days", "Last 90 days", "This year", "Custom range")
                "sort" in value || "order" in value -> listOf("Recommended", "Newest first", "Oldest first", "Most viewed", "Recently updated", "A to Z")
                "theme" in value -> listOf("System default", "Dark", "Light")
                "format" in value -> listOf("MP4", "WebM", "Original format")
                "frequency" in value -> listOf("Low", "Normal", "High", "Off")
                "retention" in value -> listOf("30 days", "90 days", "180 days", "1 year", "Until I clear it")
                "duration" in value -> listOf("Any", "Under 1 minute", "1–5 minutes", "5–20 minutes", "Over 20 minutes")
                "skip interval" in value -> listOf("5 seconds", "10 seconds", "15 seconds", "30 seconds")
                "time zone" in value -> listOf("Use device time zone", "UTC", "Choose manually later")
                "age group" in value || "age classification" in value || "minimum age" in value -> listOf("Not set — review required", "General audience", "13+", "16+", "18+ where legally permitted")
                "text size" in value || "caption size" in value -> listOf("Small", "Medium", "Large", "Extra large")
                "storage limit" in value || "download limit" in value -> listOf("500 MB", "1 GB", "2 GB", "5 GB", "10 GB", "No local limit")
                "quiet hours" in value || "schedule" in value -> listOf("Off", "Device default", "Set a custom schedule")
                "mood" in value -> listOf("All moods", "Calm", "Happy", "Emotional", "Energetic", "Focus")
                else -> null
            }
        }

        fun isServerLocked(label: String): Boolean {
            val value = label.lowercase(Locale.ROOT)
            return "backend required" in value || "service required" in value ||
                "provider required" in value || "editor required" in value ||
                "locked until backend" in value || "until moderation" in value ||
                "locked pending" in value
        }

        fun isTextEntry(label: String): Boolean {
            val value = label.lowercase(Locale.ROOT)
            return listOf("blocked words", "topic interests", "exclude topics", "search terms",
                "channel description", "channel name and handle", "episode title and description",
                "campaign dates", "budget limit", "topic interests", "exclude topics",
                "movie title and synopsis", "rights-holder and license details", "territory and availability dates",
                "preferred creator topics", "bio", "private note", "custom text", "keywords",
                "reason note", "hide selected terms", "hide search topics").any { it in value }
        }

        fun isSafetyDefault(label: String): Boolean {
            val value = label.lowercase(Locale.ROOT)
            return listOf("security alerts", "safe search", "hide sensitive", "copyright",
                "rights declaration", "age-appropriate", "child-safety", "confirm before",
                "safety checklist", "mfa required", "private by default", "spending disabled",
                "payouts locked", "gifting disabled", "disable external links", "disable unsupported external",
                "creator attribution", "review before publish", "safe link validation", "card destination validation",
                "bulk action confirmation", "delete permanently confirmation", "schedule confirmation",
                "close ticket confirmation", "confirm item removal", "clear all watch history confirmation",
                "confirm external sharing", "confirm before deleting", "clear saved items confirmation", "ai-content", "ai-generated",
                "altered or ai", "audience suitability", "audience insight privacy",
                "approved creative only",
                "suspicious comments", "potentially inappropriate", "comments with links",
                "hold comments", "do not recommend age-restricted").any { it in value }
        }

        controls.forEachIndexed { index, label ->
            val key = (keySection + "_" + index).replace(" ", "_").replace("&", "and").lowercase(Locale.ROOT)
            if (label.equals("Reset language preference", ignoreCase = true) ||
                label.equals("Reset recommendations", ignoreCase = true) ||
                label.equals("Reset category preferences", ignoreCase = true) ||
                label.equals("Reset feed preferences", ignoreCase = true)) {
                actionButton(label) {
                    val edit = prefs.edit()
                    controls.indices.forEach { resetIndex ->
                        val resetKey = (keySection + "_" + resetIndex).replace(" ", "_").replace("&", "and").lowercase(Locale.ROOT)
                        edit.remove(resetKey)
                        edit.remove(resetKey + "_text")
                        edit.remove(resetKey + "_choice")
                        edit.remove(resetKey + "_level")
                    }
                    edit.apply()
                    showSettingsSection(section)
                }
            } else if (isServerLocked(label)) {
                val locked = TextView(this).apply {
                    text = "$label\nNot active in this APK yet — reserved for the later server phase."
                    textSize = 13f
                    setTextColor(Color.LTGRAY)
                    setPadding(10, 9, 10, 9)
                    setBackgroundColor(Color.rgb(42, 42, 42))
                }
                content.addView(locked, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 6 })
            } else if (isTextEntry(label)) {
                note(label)
                val input = android.widget.EditText(this).apply {
                    hint = "Enter value"
                    setHintTextColor(Color.GRAY)
                    setTextColor(Color.WHITE)
                    setPadding(12, 8, 12, 8)
                    setBackgroundColor(Color.rgb(45, 45, 45))
                    setText(prefs.getString(key + "_text", ""))
                    setSingleLine(false)
                    minLines = 1
                    addTextChangedListener(object : android.text.TextWatcher {
                        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                            prefs.edit().putString(key + "_text", s?.toString().orEmpty()).apply()
                        }
                        override fun afterTextChanged(s: android.text.Editable?) {}
                    })
                }
                content.addView(input, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
            } else if (label.lowercase(Locale.ROOT).contains("volume")) {
                note("$label — ${prefs.getInt(key + "_level", 70)}%")
                val slider = android.widget.SeekBar(this).apply {
                    max = 100
                    progress = prefs.getInt(key + "_level", 70)
                    setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(seekBar: android.widget.SeekBar?, progress: Int, fromUser: Boolean) {
                            if (fromUser) prefs.edit().putInt(key + "_level", progress).apply()
                        }
                        override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
                        override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
                    })
                }
                content.addView(slider, LinearLayout.LayoutParams(-1, -2))
            } else {
                val options = optionsFor(label)
                if (options != null) {
                    note(label)
                    val spinner = android.widget.Spinner(this)
                    spinner.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, options)
                    val saved = prefs.getString(key + "_choice", options.first()) ?: options.first()
                    spinner.setSelection(options.indexOf(saved).coerceAtLeast(0))
                    spinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                        override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
                        override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                            prefs.edit().putString(key + "_choice", options[position]).apply()
                        }
                    }
                    content.addView(spinner, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
                } else {
                    val toggle = android.widget.CheckBox(this).apply {
                        text = label
                        textSize = 14f
                        setTextColor(Color.WHITE)
                        buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
                        isChecked = prefs.getBoolean(key, isSafetyDefault(label))
                        setPadding(4, 7, 4, 7)
                        setOnCheckedChangeListener { _, checked -> prefs.edit().putBoolean(key, checked).apply() }
                    }
                    content.addView(toggle, LinearLayout.LayoutParams(-1, -2))
                }
            }
        }
        note("Local settings are saved on this phone. Dropdowns, text fields and sliders store their selected values. Items marked server/service required are reserved and are not active online actions.")
        actionButton("Save settings") { android.widget.Toast.makeText(this, "Feature settings saved on this device.", android.widget.Toast.LENGTH_SHORT).show() }
        actionButton("Reset this feature's settings") {
            android.app.AlertDialog.Builder(this).setTitle("Reset $section settings?")
                .setMessage("Only this feature's local preferences will be reset.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset") { _, _ ->
                    val edit = prefs.edit()
                    controls.indices.forEach { index ->
                        val key = (keySection + "_" + index).replace(" ", "_").replace("&", "and").lowercase(Locale.ROOT)
                        edit.remove(key)
                        edit.remove(key + "_text")
                        edit.remove(key + "_choice")
                        edit.remove(key + "_level")
                    }
                    edit.apply()
                    showSettingsSection(section)
                }.show()
        }
        val parentCategory = settingsCategories().entries.firstOrNull { section in it.value }?.key
        settingsRow(if (parentCategory == null) "Back to Settings" else "Back to $parentCategory") {
            if (parentCategory == null) showSettings() else showSettingsCategory(parentCategory)
        }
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
        heading("Photo Upload")
        note("Select a photo, add its details and save a local draft. Online publishing is not connected yet.")
        note("Upload only images you created, own, or have permission to share. Do not post private information or images of other people without appropriate permission.")
        actionButton("Choose photo") { chooseMedia("image/*") }
        if (selectedUri != null && selectedType.startsWith("image/")) showSelectedFile(content)
        else note("No photo selected yet.")
        val prefs = getSharedPreferences("rticpz_photo_upload", MODE_PRIVATE)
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
        val title = field("Photo title", "title", "Enter photo title")
        val description = field("Description", "description", "Describe this photo", true)
        val category = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Select category","Education","Art","Nature","Travel","Food","Local","Other"))
            content.addView(this, LinearLayout.LayoutParams(-1,-2))
        }
        val visibility = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Public","Private","Unlisted"))
            content.addView(this, LinearLayout.LayoutParams(-1,-2))
        }
        val rights = android.widget.CheckBox(this).apply { text="I confirm I own this photo or have permission to share it"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE) }
        val ai = android.widget.CheckBox(this).apply { text="Label this image as AI-generated or AI-altered"; setTextColor(Color.WHITE); buttonTintList=android.content.res.ColorStateList.valueOf(Color.WHITE) }
        content.addView(rights); content.addView(ai)
        settingsRow("Photo upload settings") { showSettingsSection("Photo Upload") }
        actionButton("Save photo draft") {
            prefs.edit().putString("title",title.text.toString()).putString("description",description.text.toString())
                .putString("category",category.selectedItem.toString()).putString("visibility",visibility.selectedItem.toString())
                .putBoolean("rights_confirmed",rights.isChecked).putBoolean("ai_label",ai.isChecked)
                .putString("photo_uri",selectedUri?.toString() ?: "").putString("draft_status","Saved locally").apply()
            showMessage("Photo draft saved on this device.")
        }
        actionButton("Start photo upload") {
            if (selectedUri == null || !selectedType.startsWith("image/")) showMessage("Please choose a photo first.")
            else if (title.text.isBlank()) showMessage("Please enter a photo title.")
            else showMessage("Photo details are ready, but the RTICPZ upload server is not connected. No photo has been uploaded.")
        }
        actionButton("Back to More") { showMore() }
    }

    private fun showCreate() {
        clearContent()
        heading("Video Upload & Publishing")
        note("Choose a video or a full-length movie, complete its details and save a draft. Select Movies as the category for a film. Online upload is not connected yet.")
        note("Publish only videos or films you created, own, or have permission to distribute. Movie streaming and offline downloads will require rights checks and server support.")
        val prefs = getSharedPreferences("rticpz_video_upload", MODE_PRIVATE)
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

        note("14. Schedule upload")
        val schedule = toggle("Schedule for later (server scheduling required)", "schedule_enabled", false)
        val scheduleDate = field("Schedule date (YYYY-MM-DD)", "schedule_date", "2026-12-31")
        val scheduleTime = field("Schedule time (24-hour HH:MM)", "schedule_time", "18:30")

        val quality = spinner("15. Preferred video quality", "quality", listOf("Auto", "Low Quality (360p)", "Standard Quality (480p)", "High Quality (720p/1080p)", "Original Quality (up to 4K if supported)"))
        note("Processing status: Not started — waiting for server connection.")
        val progress = android.widget.ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = 0
        }
        content.addView(progress, LinearLayout.LayoutParams(-1, -2))
        note("Upload progress: 0% (file is selected locally; no upload has started).")

        settingsRow("Upload & publishing settings") { showSettingsSection("Upload") }
        actionButton("Open Video Editor") { showVideoEditor() }

        actionButton("Save video draft") {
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
                .putBoolean("schedule_enabled", schedule.isChecked)
                .putString("schedule_date", scheduleDate.text.toString())
                .putString("schedule_time", scheduleTime.text.toString())
                .putString("quality", quality.selectedItem.toString())
                .putString("video_uri", selectedUri?.toString() ?: "")
                .putString("video_name", selectedName)
                .putString("draft_status", "Saved locally")
                .apply()
            android.widget.Toast.makeText(this, "Video draft saved on this device.", android.widget.Toast.LENGTH_SHORT).show()
        }
        actionButton("Start upload") {
            if (selectedUri == null || !selectedType.startsWith("video/")) {
                showMessage("Please choose a video first.")
            } else if (title.text.toString().isBlank()) {
                showMessage("Please enter a video title.")
            } else {
                showMessage("Your video details are ready, but the RTICPZ upload server is not connected. No file has been uploaded. Progress and processing will activate after backend integration.")
            }
        }
        actionButton("Retry upload") {
            showMessage("There is no failed upload to retry because the upload server is not connected yet.")
        }
        actionButton("View saved drafts") { showDrafts() }
    }


    private fun showVideoEditor() {
        clearContent()
        heading("RTICPZ Video Editor")
        note("Editor settings are saved locally with your draft. Final video rendering is not connected yet.")
        val prefs = getSharedPreferences("rticpz_video_editor", MODE_PRIVATE)

        fun editorField(label: String, key: String, hint: String): android.widget.EditText {
            note(label)
            return android.widget.EditText(this).apply {
                this.hint = hint
                setHintTextColor(Color.GRAY)
                setTextColor(Color.WHITE)
                setText(prefs.getString(key, ""))
                setPadding(12, 10, 12, 10)
                setBackgroundColor(Color.rgb(45, 45, 45))
                content.addView(this, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
            }
        }
        fun editorSpinner(label: String, key: String, values: List<String>): android.widget.Spinner {
            note(label)
            val view = android.widget.Spinner(this)
            view.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, values)
            view.setSelection(values.indexOf(prefs.getString(key, values.first())).coerceAtLeast(0))
            content.addView(view, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 8 })
            return view
        }
        fun editorSlider(label: String, key: String, default: Int): android.widget.SeekBar {
            note("$label: ${prefs.getInt(key, default)}%")
            val bar = android.widget.SeekBar(this).apply {
                max = 100
                progress = prefs.getInt(key, default)
            }
            content.addView(bar, LinearLayout.LayoutParams(-1, -2))
            bar.setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: android.widget.SeekBar?, value: Int, fromUser: Boolean) {
                    // Value is saved when Save Editor Draft is tapped.
                }
                override fun onStartTrackingTouch(seekBar: android.widget.SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: android.widget.SeekBar?) {}
            })
            return bar
        }

        note("1. Music and SoundBox")
        dashboardRow("Selected music", prefs.getString("music_name", "No music selected").orEmpty())
        actionButton("Choose music from this device") {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "audio/*"
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
            }
            try { startActivityForResult(pick, REQUEST_EDITOR_MUSIC) }
            catch (_: Exception) { showMessage("Could not open music picker.") }
        }
        actionButton("Open SoundBox") {
            showPlannedFeature("SoundBox", "A searchable licensed music and sound library will connect after the RTICPZ media server and music-rights catalogue are ready.")
        }

        note("2. Stickers and Emoji")
        val sticker = editorSpinner("Sticker pack", "sticker_pack", listOf("None", "Smileys", "Celebration", "Love", "Travel", "Funny"))
        val emoji = editorField("Emoji overlay", "emoji_overlay", "Enter emoji")

        note("3. Text and Effects")
        val overlayText = editorField("Text on video", "overlay_text", "Type text to place on video")
        val textStyle = editorSpinner("Text style", "text_style", listOf("Classic", "Bold", "Outline", "Neon"))
        val effect = editorSpinner("Video effect", "video_effect", listOf("None", "Fade", "Glow", "Vintage", "Black and White"))

        note("4. Filters")
        val filter = editorSpinner("Choose filter", "video_filter", listOf("Original", "Warm", "Cool", "Vintage", "Mono", "Bright"))

        note("5. Voice-over")
        dashboardRow("Voice-over", prefs.getString("voiceover_status", "Not recorded").orEmpty())
        note("Voice recording and mixing need the recording/processing engine; this control is a setup placeholder.")

        note("6. Video Trim")
        val trimStart = editorField("Start time (seconds)", "trim_start", "0")
        val trimEnd = editorField("End time (seconds)", "trim_end", "Video duration")
        note("7. Crop")
        val crop = editorSpinner("Crop ratio", "crop_ratio", listOf("Original", "9:16 Portrait", "16:9 Landscape", "1:1 Square", "4:5 Portrait"))

        note("8. Speed Control")
        val speed = editorSpinner("Clip speed", "editor_speed", listOf("0.25x", "0.5x", "0.75x", "1x", "1.25x", "1.5x", "2x"))

        note("9. Audio Volume")
        val musicVolume = editorSlider("Background music volume", "music_volume", 70)
        val originalVolume = editorSlider("Original video audio volume", "original_volume", 100)

        note("10. Preview and Save Draft")
        actionButton("Preview current video") {
            if (selectedUri != null && selectedType.startsWith("video/")) {
                showMessage("Local source-video preview is available. Trim, crop, stickers, filters and audio mix are settings only until video rendering is integrated.")
            } else {
                showMessage("Choose a video first, then preview it here.")
            }
        }
        actionButton("Save Editor Draft") {
            prefs.edit()
                .putString("sticker_pack", sticker.selectedItem.toString())
                .putString("emoji_overlay", emoji.text.toString())
                .putString("overlay_text", overlayText.text.toString())
                .putString("text_style", textStyle.selectedItem.toString())
                .putString("video_effect", effect.selectedItem.toString())
                .putString("video_filter", filter.selectedItem.toString())
                .putString("trim_start", trimStart.text.toString())
                .putString("trim_end", trimEnd.text.toString())
                .putString("crop_ratio", crop.selectedItem.toString())
                .putString("editor_speed", speed.selectedItem.toString())
                .putInt("music_volume", musicVolume.progress)
                .putInt("original_volume", originalVolume.progress)
                .putString("editor_draft_status", "Saved locally — not rendered")
                .apply()
            android.widget.Toast.makeText(this, "Editor settings saved on this device.", android.widget.Toast.LENGTH_SHORT).show()
        }
        settingsRow("Video editor settings") { showSettingsSection("Video Editor") }
        actionButton("Back to video upload") { showCreate() }
    }

    private fun showDrafts() {
        clearContent()
        heading("Video Drafts")
        val prefs = getSharedPreferences("rticpz_video_upload", MODE_PRIVATE)
        val title = prefs.getString("title", null)
        if (title == null) {
            note("No saved video draft yet.")
        } else {
            dashboardRow("Title", title.ifBlank { "(Untitled video)" })
            dashboardRow("Description", prefs.getString("description", "").orEmpty())
            dashboardRow("Visibility", prefs.getString("visibility", "Private").orEmpty())
            dashboardRow("Category", prefs.getString("category", "Not selected").orEmpty())
            dashboardRow("Draft status", prefs.getString("draft_status", "Saved locally").orEmpty())
            note("Draft details are stored on this phone. No video has been uploaded.")
            actionButton("Edit video draft") { showCreate() }
            actionButton("Delete video draft") {
                prefs.edit().clear().apply()
                selectedUri = null
                selectedType = ""
                selectedName = ""
                selectedSize = null
                showDrafts()
            }
        }
        actionButton("Create a video") { showCreate() }
    }

    private fun showPlannedFeature(title: String, description: String) {
        clearContent()
        heading(title)
        note(description)
        note("This section is reserved in the RTICPZ app. Online content and interactions are not active yet.")
        settingsRow("Feature settings", "Open settings for $title") { showSettingsSection(title) }
        actionButton("Back to More") { showMore() }
    }

    private fun settingsSectionCatalog(): List<String> = listOf(
        "Account Settings", "Privacy Settings", "Security & Login", "Notification Controls", "Language Settings", "Data Saver", "Playback Settings", "Download Settings", "Comment Controls", "Accessibility", "Account Recovery & Deletion", "Upload", "Thumbnail", "Captions", "Drafts", "Publishing", "Video Editor", "Music & Audio", "Stickers & Text Effects", "Voice-over", "Trim & Crop", "Video Player", "Watch History", "Playlists", "Search", "BOOM & BOOMER", "Share & Save", "Subs & Audience", "Reports & Blocks", "Creator Desk", "Creator Profile", "Podcast Episodes", "Live", "Ads and payments", "Advertiser Campaign", "Home Feed", "Recommendations", "Categories", "Creator Discovery", "Video Details", "Video Queue", "Audio Player", "Music Library", "Sound Search", "Music Playlists", "Audio Details", "Audio Rights", "Podcast Show", "Podcast Player", "Live Safety", "Moderation Queue", "Appeals", "Copyright Complaints", "Fraud Detection", "Monetization Approval", "Ad Review", "Admin Roles", "Help & Support", "Storage & Cache", "App Appearance", "Find creators", "My profile", "Audio Upload", "Live Settings", "User Management", "Creator Approval", "Advertiser Approval", "Ad Campaign Management", "Content Reports", "Admin Activity Logs", "SoundBox", "Creator Lounge", "FanCircle", "QuickClips", "LiveZone", "Continue Watching", "Recently Viewed Creators", "Blocked Accounts", "Quiet Mode", "Caption Appearance", "Account Session Review", "Download and Storage Manager", "Search History", "Report History", "Saved Posts", "Notifications", "Video Manager", "Per-video Analytics", "Channel Customization", "Creator Tasks", "Digital Gifts", "Creator Promotions", "Channel Membership", "Brand Sponsorships", "Revenue Share", "Creator Eligibility", "Community Posts", "Video Chapters", "End Screens & Cards", "Clips & Highlights", "Scheduled Content", "Content Library", "Creator Copyright Center", "Creator Policy Center", "Creator Support", "Business Promotions", "Local Business Directory", "Gift & Reward Safety", "Creator Revenue Reports", "Audience Insights", "Content Scheduling Calendar", "Creator Safety Center", "Notification Digest", "Data & Privacy Center", "Connected Apps", "Family & Guardian Safety", "Creator Verification", "Content Translation", "Media Quality & Export", "Offline & Network", "Owner Control Room", "Admin Control Room", "Movie Library", "Photo Upload"
    )

    private fun settingsCategories(): Map<String, List<String>> {
        val catalog = settingsSectionCatalog()
        val definitions = linkedMapOf(
            "Account & Profile" to setOf("Account Settings", "My profile", "Privacy Settings", "Security & Login", "Account Recovery & Deletion", "Data & Privacy Center", "Connected Apps", "Family & Guardian Safety", "Account Session Review", "Creator Profile", "Channel Customization", "Creator Verification"),
            "App & Experience" to setOf("Language Settings", "App Appearance", "Accessibility", "Help & Support", "Quiet Mode", "Notifications", "Notification Controls", "Notification Digest", "Storage & Cache"),
            "Video Creation & Upload" to setOf("Upload", "Photo Upload", "Video Manager", "Thumbnail", "Captions", "Drafts", "Publishing", "Scheduled Content", "Content Scheduling Calendar", "Video Editor", "Stickers & Text Effects", "Voice-over", "Trim & Crop", "Video Chapters", "End Screens & Cards", "Clips & Highlights", "Media Quality & Export", "Content Translation"),
            "Watching & Discovery" to setOf("Playback Settings", "Video Player", "Watch History", "Continue Watching", "Video Queue", "Video Details", "Recommendations", "Home Feed", "Categories", "Search", "Search History", "Find creators", "Creator Discovery", "Recently Viewed Creators", "Movie Library"),
            "Community & Audience" to setOf("Comment Controls", "BOOM & BOOMER", "Share & Save", "Subs & Audience", "Reports & Blocks", "Blocked Accounts", "Saved Posts", "Report History", "Community Posts", "FanCircle", "Creator Lounge", "QuickClips"),
            "Music, Audio & Podcasts" to setOf("Music & Audio", "Audio Upload", "Audio Player", "Music Library", "Sound Search", "Music Playlists", "Audio Details", "Audio Rights", "SoundBox", "Podcast Show", "Podcast Episodes", "Podcast Player"),
            "Creator Studio & Growth" to setOf("Creator Desk", "Per-video Analytics", "Creator Tasks", "Creator Eligibility", "Creator Support", "Creator Safety Center", "Creator Policy Center", "Creator Copyright Center", "Content Library", "Creator Promotions", "Digital Gifts", "Channel Membership", "Brand Sponsorships", "Revenue Share", "Creator Revenue Reports", "Audience Insights", "Gift & Reward Safety"),
            "Live" to setOf("Live", "Live Settings", "Live Safety", "LiveZone"),
            "Ads & Business" to setOf("Ads and payments", "Advertiser Campaign", "Advertiser Approval", "Ad Campaign Management", "Ad Review", "Business Promotions", "Local Business Directory", "Monetization Approval"),
            "Downloads & Network" to setOf("Data Saver", "Download Settings", "Download and Storage Manager", "Offline & Network"),
            "Admin & Trust" to setOf("User Management", "Creator Approval", "Content Reports", "Admin Activity Logs", "Moderation Queue", "Appeals", "Copyright Complaints", "Fraud Detection", "Admin Roles", "Owner Control Room", "Admin Control Room")
        )
        val used = definitions.values.flatten().toSet()
        val result = linkedMapOf<String, List<String>>()
        definitions.forEach { (name, keys) ->
            val found = catalog.filter { it in keys }
            if (found.isNotEmpty()) result[name] = found
        }
        val remaining = catalog.filterNot { it in used }
        if (remaining.isNotEmpty()) result["Other Features"] = remaining
        return result
    }

    private fun showSettingsCategory(category: String) {
        clearContent()
        heading(category)
        note("Touch a feature to open its own settings screen. Switches and small options stay inside that feature.")
        val sections = settingsCategories()[category].orEmpty()
        sections.forEach { section ->
            settingsRow(section) { showSettingsSection(section) }
        }
        settingsRow("Back to Settings") { showSettings() }
    }

    private fun showAllFeatureSettings() {
        showSettings()
    }

    private fun showSettings() {
        clearContent()
        heading("Settings")
        note("Choose a section, then a feature. ON/OFF controls appear only inside the screen for that feature.")
        settingsCategories().keys.forEach { category ->
            settingsRow(category, "${settingsCategories()[category]?.size ?: 0} feature sections") {
                showSettingsCategory(category)
            }
        }
        heading("Help & Policies")
        settingsRow("Privacy Policy") { showPolicy("Privacy Policy") }
        settingsRow("Terms & Conditions") { showPolicy("Terms & Conditions") }
        settingsRow("Copyright Policy") { showPolicy("Copyright Policy") }
        settingsRow("Community Guidelines") { showPolicy("Community Guidelines") }
        settingsRow("Safety Center") { showPolicy("Safety Center") }
        settingsRow("About RTICPZ") {
            showMessage("RTICPZ 0.8.0\\nFeature settings are being completed locally. Online services will be connected in a later phase.")
        }
    }

    private fun dividerNote(value: String) {
        note(value)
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
        if (requestCode == REQUEST_EDITOR_MUSIC) {
            if (resultCode == RESULT_OK && data?.data != null) {
                val uri = data.data!!
                try {
                    val flags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                    if (flags != 0) contentResolver.takePersistableUriPermission(uri, flags)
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
                    if (flags != 0) contentResolver.takePersistableUriPermission(uri, flags)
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
                    if (flags != 0) contentResolver.takePersistableUriPermission(uri, flags)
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
                contentResolver.takePersistableUriPermission(uri, grantedFlags)
            } catch (_: Exception) {
                // Temporary read access from the picker is still usable in this session.
            }
        }

        try {
            val mime = contentResolver.getType(uri)
                ?: resultData.type
                ?: "application/octet-stream"
            selectedUri = uri
            selectedType = mime.lowercase(Locale.ROOT)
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
            text = "$selectedName\nType: $selectedType\nSize: $sizeText\nStatus: Selected"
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
        actionButton("Check upload status") {
            showMessage("The file is selected on this device, but RTICPZ online server is not connected. It has not been uploaded or published.")
        }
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
        note("Playback quality")
        val quality = android.widget.Spinner(this).apply {
            adapter = android.widget.ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("Auto", "Source quality", "Data saver"))
        }
        content.addView(quality, LinearLayout.LayoutParams(-1, -2))
        note("Quality options are preferences only; alternate quality streams need server support.")
        val captionText = getSharedPreferences("rticpz_video_upload", MODE_PRIVATE).getString("captions", "").orEmpty()
        val captions = android.widget.CheckBox(this).apply { text = "Show captions"; setTextColor(Color.WHITE); isChecked = captionText.isNotBlank() }
        content.addView(captions)
        val captionView = TextView(this).apply { setTextColor(Color.WHITE); text = if (captions.isChecked) captionText else ""; setPadding(8, 8, 8, 8) }
        content.addView(captionView)
        captions.setOnCheckedChangeListener { _, checked -> captionView.text = if (checked) captionText else "" }
        note("Playback speed")
        val speedRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
            val label = when (speed) {
                0.5f -> "0.5x"
                1.0f -> "1x"
                1.5f -> "1.5x"
                else -> "2x"
            }
            speedRow.addView(Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener {
                    videoPlaybackSpeed = speed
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

    companion object {
        private const val REQUEST_MEDIA = 100
        private const val REQUEST_THUMBNAIL = 101
        private const val REQUEST_SUBTITLE = 102
        private const val REQUEST_EDITOR_MUSIC = 103
    }
}
