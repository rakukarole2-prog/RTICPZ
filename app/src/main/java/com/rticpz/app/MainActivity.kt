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
        heading("Music")
        note("Music and audio discovery will appear here.")
        actionButton("Choose audio to preview") { chooseMedia("audio/*") }
        note("Online music library, playlists and creator uploads need the media server.")
    }

    private fun showLive() {
        clearContent()
        heading("Live")
        note("Live broadcasts and live chat are planned for RTICPZ.")
        note("Live streaming needs a streaming service, secure accounts and moderation tools before it can go live.")
    }

    private fun showPodcasts() {
        clearContent()
        heading("Podcasts")
        note("Discover and listen to podcasts on RTICPZ.")
        actionButton("Choose podcast audio") { chooseMedia("audio/*") }
        note("Podcast publishing, episodes and subscriptions will connect after the server is built.")
    }

    private fun showMore() {
        clearContent()
        heading("More")
        note("More RTICPZ features")
        actionButton("Search") { showSearch() }
        actionButton("Create post") { showCreate() }
        actionButton("Creator Studio") { showDashboard() }
        actionButton("My Profile") { showProfile() }
        actionButton("Notifications") { showNotifications() }
        actionButton("Drafts") { showDrafts() }
        actionButton("Saved Posts") { showSavedPosts() }
        actionButton("Report History") { showReportHistory() }
        actionButton("SoundBox") { showPlannedFeature("SoundBox", "Audio discovery, saved sounds and licensed creator audio.") }
        actionButton("Creator Lounge") { showPlannedFeature("Creator Lounge", "Creator learning, announcements and community resources.") }
        actionButton("FanCircle") { showPlannedFeature("FanCircle", "A place for creators to connect with their supporters.") }
        actionButton("QuickClips") { showPlannedFeature("QuickClips", "A dedicated space for short-form video posts.") }
        actionButton("LiveZone") { showPlannedFeature("LiveZone", "Live broadcasts with safety and moderation controls.") }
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

    private fun showHome() {
        clearContent()
        heading("Home")
        note("आपकी अपनी वीडियो दुनिया • मध्य प्रदेश")
        actionButton("＋ Create post") { showCreate() }

        if (selectedUri != null) {
            note("आपकी चुनी हुई मीडिया")
            showSelectedFile(content)
        }

        note("Home feed")
        feedPost(
            "RTICPZ टीम",
            "RTICPZ में आपका स्वागत है! यहाँ वीडियो, फोटो और ऑडियो साझा करने की सुविधाएँ तैयार की जा रही हैं।",
            "परिचय पोस्ट • नमूना"
        )
        feedPost(
            "मध्य प्रदेश क्रिएटर",
            "अपनी नई रचनाएँ साझा करें और समुदाय से जुड़ें। यह अभी डेमो पोस्ट है।",
            "क्रिएटर अपडेट • नमूना"
        )
        note("यह फीड अभी डेमो है। दूसरे यूजर की असली पोस्ट इंटरनेट से लाने के लिए सर्वर और डेटाबेस जोड़ना बाकी है।")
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
        val key = author.hashCode().toString()
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val boom = Button(this).apply {
            isAllCaps = false
            text = "⚡ BOOM " + prefs.getInt("boom_" + key, 0)
            setOnClickListener {
                val count = prefs.getInt("boom_" + key, 0) + 1
                prefs.edit().putInt("boom_" + key, count).apply()
                text = "⚡ BOOM " + count
            }
        }
        val boomer = Button(this).apply {
            isAllCaps = false
            text = "✨ BOOMER " + prefs.getInt("boomer_" + key, 0)
            setOnClickListener {
                val count = prefs.getInt("boomer_" + key, 0) + 1
                prefs.edit().putInt("boomer_" + key, count).apply()
                text = "✨ BOOMER " + count
            }
        }
        actions.addView(boom, LinearLayout.LayoutParams(0, -2, 1f))
        actions.addView(boomer, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(actions)

        val extra = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val share = Button(this).apply {
            text = "शेयर"
            isAllCaps = false
            setOnClickListener { shareText(message) }
        }
        val saved = Button(this).apply {
            isAllCaps = false
            val current = prefs.getStringSet("saved_posts", emptySet())?.toMutableSet() ?: mutableSetOf()
            text = if (current.contains(author + "|" + message)) "Saved ✓" else "☆ Save"
            setOnClickListener {
                val items = prefs.getStringSet("saved_posts", emptySet())?.toMutableSet() ?: mutableSetOf()
                val item = author + "|" + message
                if (items.contains(item)) { items.remove(item); text = "☆ Save" }
                else { items.add(item); text = "Saved ✓" }
                prefs.edit().putStringSet("saved_posts", items).apply()
            }
        }
        extra.addView(share, LinearLayout.LayoutParams(0, -2, 1f))
        extra.addView(saved, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(extra)

        val commentsRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val comment = Button(this).apply {
            text = "कमेंट"
            isAllCaps = false
            setOnClickListener { showComments(author) }
        }
        commentsRow.addView(comment, LinearLayout.LayoutParams(-1, -2))
        card.addView(commentsRow)
        val safetyRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val copy = Button(this).apply {
            text = "कॉपी"; isAllCaps = false
            setOnClickListener {
                val clipboard = getSystemService(CLIPBOARD_SERVICE) as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("RTICPZ post", message))
                showMessage("पोस्ट का टेक्स्ट कॉपी हो गया।")
            }
        }
        val report = Button(this).apply { text = "रिपोर्ट"; isAllCaps = false; setOnClickListener { reportPost(author, message) } }
        safetyRow.addView(copy, LinearLayout.LayoutParams(0, -2, 1f))
        safetyRow.addView(report, LinearLayout.LayoutParams(0, -2, 1f))
        card.addView(safetyRow)
        content.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 12 })
    }

    private fun showSearch() {
        clearContent()
        heading("खोजें")
        note("क्रिएटर या विषय खोजें। अभी खोज स्थानीय डेमो है।")
        val field = android.widget.EditText(this).apply {
            hint = "नाम या विषय लिखें"
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setSingleLine(true)
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(45, 45, 45))
        }
        content.addView(field, LinearLayout.LayoutParams(-1, -2))
        actionButton("खोजें") {
            val q = field.text.toString().trim()
            showMessage(if (q.isBlank()) "खोजने के लिए नाम या विषय लिखें।" else "“$q” के लिए अभी कोई ऑनलाइन परिणाम उपलब्ध नहीं है। सर्वर खोज सुविधा आगे जोड़ी जाएगी।")
        }
        note("लोकप्रिय विषय")
        listOf("मध्य प्रदेश", "मनोरंजन", "शिक्षा", "संगीत", "क्रिएटर").forEach {
            actionButton(it) { showMessage("$it की ऑनलाइन पोस्ट अभी उपलब्ध नहीं हैं।") }
        }
    }

    private fun showComments(author: String) {
        clearContent()
        heading("कमेंट")
        val prefs = getSharedPreferences("rticpz_comments", MODE_PRIVATE)
        val key = author.hashCode().toString()
        note("पोस्ट: " + author)
        val existing = prefs.getString("comments_" + key, "") ?: ""
        if (existing.isBlank()) note("अभी कोई लोकल कमेंट सेव नहीं है।") else note(existing)
        val field = android.widget.EditText(this).apply {
            hint = "अपना कमेंट लिखें"; setHintTextColor(Color.GRAY); setTextColor(Color.WHITE)
            setPadding(12, 10, 12, 10); setBackgroundColor(Color.rgb(45, 45, 45))
        }
        content.addView(field, LinearLayout.LayoutParams(-1, -2))
        actionButton("कमेंट सेव करें") {
            val value = field.text.toString().trim()
            if (value.isBlank()) showMessage("पहले कमेंट लिखें।")
            else {
                val updated = listOf(existing, value).filter { it.isNotBlank() }.joinToString("\n")
                prefs.edit().putString("comments_" + key, updated).apply()
                android.widget.Toast.makeText(this, "कमेंट इस फोन में सेव हुआ", android.widget.Toast.LENGTH_SHORT).show()
                showComments(author)
            }
        }
        actionButton("होम पर वापस जाएँ") { showHome() }
        note("कमेंट अभी केवल इस फोन में सेव होते हैं, ऑनलाइन पोस्ट नहीं होते।")
    }

    private fun showSavedPosts() {
        clearContent()
        heading("Saved Posts")
        val prefs = getSharedPreferences("rticpz_post_actions", MODE_PRIVATE)
        val saved = prefs.getStringSet("saved_posts", emptySet())?.toList() ?: emptyList()
        if (saved.isEmpty()) note("अभी कोई पोस्ट सेव नहीं है।")
        saved.forEach { item ->
            val parts = item.split("|", limit = 2)
            dashboardRow(parts.firstOrNull() ?: "पोस्ट", parts.getOrNull(1) ?: "")
        }
        if (saved.isNotEmpty()) {
            actionButton("सभी सेव पोस्ट हटाएँ") {
                android.app.AlertDialog.Builder(this).setTitle("सेव पोस्ट हटाएँ?")
                    .setMessage("इस फोन में सेव सभी पोस्ट हट जाएँगी।").setNegativeButton("रद्द", null)
                    .setPositiveButton("हटाएँ") { _, _ -> prefs.edit().remove("saved_posts").apply(); showSavedPosts() }.show()
            }
        }
        actionButton("होम") { showHome() }
    }

    private fun reportPost(author: String, message: String) {
        val reasons = arrayOf("स्पैम", "परेशान करने वाली सामग्री", "गलत जानकारी", "अनुचित सामग्री", "अन्य")
        android.app.AlertDialog.Builder(this).setTitle("पोस्ट रिपोर्ट करें").setItems(reasons) { _, which ->
            val prefs = getSharedPreferences("rticpz_reports", MODE_PRIVATE)
            val old = prefs.getString("reports", "") ?: ""
            val entry = author + " | " + reasons[which] + " | " + message
            prefs.edit().putString("reports", listOf(old, entry).filter { it.isNotBlank() }.joinToString("\n")).apply()
            showMessage("रिपोर्ट इस फोन में दर्ज हुई। यह अभी मॉडरेटर तक ऑनलाइन नहीं भेजी गई है।")
        }.setNegativeButton("रद्द", null).show()
    }

    private fun showReportHistory() {
        clearContent(); heading("Report History")
        val prefs = getSharedPreferences("rticpz_reports", MODE_PRIVATE)
        val reports = prefs.getString("reports", "") ?: ""
        if (reports.isBlank()) note("अभी कोई रिपोर्ट दर्ज नहीं है।") else reports.split("\n").forEach { dashboardRow("दर्ज रिपोर्ट", it) }
        note("ये रिपोर्ट केवल इस फोन में हैं; ऑनलाइन मॉडरेशन सर्वर अभी नहीं जुड़ा है।")
        actionButton("रिपोर्ट इतिहास साफ़ करें") { prefs.edit().clear().apply(); showReportHistory() }
        actionButton("होम") { showHome() }
    }

    private fun shareText(value: String) {
        try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, value)
            }
            startActivity(Intent.createChooser(send, "RTICPZ से साझा करें"))
        } catch (_: Exception) {
            showMessage("शेयर विकल्प नहीं खुल पाया।")
        }
    }

    private fun showDashboard() {
        clearContent()
        heading("क्रिएटर डैशबोर्ड")
        note("यह डेमो डैशबोर्ड है। नीचे वास्तविक सर्वर आँकड़े नहीं हैं।")
        dashboardRow("BOOM (इस ऐप सत्र में)", boomCount.toString())
        dashboardRow("अपलोड किए गए वीडियो", "अभी उपलब्ध नहीं")
        dashboardRow("कुल व्यूज", "सर्वर जुड़ने के बाद")
        dashboardRow("दर्शक विश्लेषण", "सर्वर जुड़ने के बाद")
        dashboardRow("कमाई की स्थिति", "अभी सक्रिय नहीं")
        actionButton("नई पोस्ट बनाएँ") { showCreate() }
        actionButton("डैशबोर्ड सेटिंग्स") { showSettingsSection("क्रिएटर स्टूडियो") }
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
        heading("प्रोफाइल")
        val prefs = getSharedPreferences("rticpz_profile", MODE_PRIVATE)
        dashboardRow("नाम", prefs.getString("name", "RTICPZ यूजर") ?: "RTICPZ यूजर")
        dashboardRow("यूजर आईडी", "लोकल टेस्ट प्रोफाइल")
        dashboardRow("बायो", prefs.getString("bio", "अपनी जानकारी जोड़ें") ?: "अपनी जानकारी जोड़ें")
        actionButton("प्रोफाइल संपादित करें") { showEditProfile() }
        actionButton("सेटिंग्स") { showSettings() }
        actionButton("नोटिफिकेशन") { showNotifications() }
    }

    private fun showEditProfile() {
        clearContent()
        heading("प्रोफाइल संपादित करें")
        val prefs = getSharedPreferences("rticpz_profile", MODE_PRIVATE)
        val name = android.widget.EditText(this).apply {
            hint = "आपका नाम"
            setText(prefs.getString("name", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setSingleLine(true)
        }
        val bio = android.widget.EditText(this).apply {
            hint = "अपने बारे में लिखें"
            setText(prefs.getString("bio", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            minLines = 3
        }
        content.addView(name, LinearLayout.LayoutParams(-1, -2))
        content.addView(bio, LinearLayout.LayoutParams(-1, -2))
        actionButton("प्रोफाइल सेव करें") {
            val cleanName = name.text.toString().trim()
            if (cleanName.isBlank()) {
                showMessage("कृपया अपना नाम लिखें।")
            } else {
                prefs.edit().putString("name", cleanName).putString("bio", bio.text.toString().trim()).apply()
                android.widget.Toast.makeText(this, "प्रोफाइल इस फोन में सेव हो गई", android.widget.Toast.LENGTH_SHORT).show()
                showProfile()
            }
        }
        actionButton("वापस") { showProfile() }
        note("यह जानकारी अभी केवल इसी फोन में सेव होती है।")
    }

    private fun showNotifications() {
        clearContent()
        heading("नोटिफिकेशन")
        note("अभी कोई ऑनलाइन नोटिफिकेशन नहीं है। नोटिफिकेशन सर्वर और अनुमति आगे जोड़ी जाएगी।")
        actionButton("सेटिंग्स") { showSettingsSection("नोटिफिकेशन") }
    }

    private fun showSettingsSection(section: String) {
        clearContent()
        heading(section)
        val details = when (section) {
            "गैलरी और मीडिया" -> "फोटो, वीडियो और ऑडियो फाइल चुनना उपलब्ध है। चयन के बाद लोकल प्रीव्यू दिखता है।"
            "वीडियो प्लेबैक" -> "लोकल वीडियो प्रीव्यू उपलब्ध है। प्लेबैक क्षमता फाइल के फॉर्मेट और मोबाइल पर निर्भर है।"
            "अपलोड" -> "ऑनलाइन अपलोड अभी सक्रिय नहीं है। सुरक्षित सर्वर, लॉगिन और स्टोरेज जोड़ना जरूरी है।"
            "खाता और प्रोफाइल" -> "लॉगिन, पासवर्ड रिकवरी और ऑनलाइन प्रोफाइल अभी लागू नहीं हैं।"
            "नोटिफिकेशन" -> "पुश नोटिफिकेशन अभी लागू नहीं हैं।"
            "प्राइवेसी और सुरक्षा" -> "ब्लॉक, रिपोर्ट, कमेंट नियंत्रण और अकाउंट सुरक्षा सर्वर के साथ लागू होंगे।"
            "क्रिएटर स्टूडियो" -> "व्यूज, रिटेंशन, BOOM, दर्शक विश्लेषण और कमाई के लिए डेटा सर्वर जरूरी है।"
            "विज्ञापन और भुगतान" -> "विज्ञापन अनुमोदन, कमाई बाँटना और भुगतान अभी लागू नहीं हैं।"
            "भाषा" -> "वर्तमान इंटरफेस हिंदी में है। अंग्रेज़ी भाषा विकल्प आगे जोड़ा जाएगा।"
            else -> "इस सुविधा की विस्तृत सेटिंग अगले विकास चरण में जोड़ी जाएगी।"
        }
        note(details)
        actionButton("वापस सेटिंग्स में") { showSettings() }
    }

    private fun showCreate() {
        clearContent()
        heading("Create post")
        note("Choose a photo, video or audio file. Add a caption and save it as a draft on this device.")
        val prefs = getSharedPreferences("rticpz_local_drafts", MODE_PRIVATE)
        val caption = android.widget.EditText(this).apply {
            hint = "Write a caption..."
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            minLines = 3
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(45, 45, 45))
            setText(prefs.getString("caption", ""))
        }
        content.addView(caption, LinearLayout.LayoutParams(-1, -2))
        val visibility = android.widget.Spinner(this)
        val visibilityOptions = listOf("Private", "Subs", "Public")
        visibility.adapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, visibilityOptions)
        val savedVisibility = prefs.getString("visibility", "Private") ?: "Private"
        visibility.setSelection(visibilityOptions.indexOf(savedVisibility).coerceAtLeast(0))
        content.addView(visibility, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8; bottomMargin = 8 })
        actionButton("Choose photo") { chooseMedia("image/*") }
        actionButton("Choose video") { chooseMedia("video/*") }
        actionButton("Choose audio") { chooseMedia("audio/*") }
        if (selectedUri != null) showSelectedFile(content)
        else note("No media selected.")
        actionButton("Save draft") {
            prefs.edit()
                .putString("caption", caption.text.toString())
                .putString("visibility", visibility.selectedItem?.toString() ?: "Private")
                .apply()
            android.widget.Toast.makeText(this, "Draft saved on this device", android.widget.Toast.LENGTH_SHORT).show()
        }
        actionButton("Publish status") {
            showMessage("Your media is selected locally. Online publishing will be enabled after secure account and server setup.")
        }
    }

    private fun showDrafts() {
        clearContent()
        heading("Drafts")
        val prefs = getSharedPreferences("rticpz_local_drafts", MODE_PRIVATE)
        val caption = prefs.getString("caption", null)
        val visibility = prefs.getString("visibility", "Private") ?: "Private"
        if (caption == null) {
            note("No saved draft yet.")
        } else {
            dashboardRow("Saved caption", caption.ifBlank { "(Empty caption)" })
            dashboardRow("Visibility choice", visibility)
            note("Drafts are stored only on this phone. They are not uploaded or published.")
            actionButton("Edit draft") { showCreate() }
            actionButton("Delete draft") {
                prefs.edit().clear().apply()
                showDrafts()
            }
        }
        actionButton("Create a post") { showCreate() }
    }

    private fun showPlannedFeature(title: String, description: String) {
        clearContent()
        heading(title)
        note(description)
        note("This section is reserved in the RTICPZ app. Online content and interactions are not active yet.")
        actionButton("Back to More") { showMore() }
    }

    private fun showSettings() {
        clearContent()
        heading("Settings")
        note("These preferences are stored on this phone. They do not change online account settings yet.")
        val prefs = getSharedPreferences("rticpz_settings", MODE_PRIVATE)
        fun addToggle(label: String, key: String, defaultValue: Boolean) {
            val toggle = android.widget.CheckBox(this).apply {
                text = label
                textSize = 15f
                setTextColor(Color.WHITE)
                buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
                isChecked = prefs.getBoolean(key, defaultValue)
                setPadding(4, 7, 4, 7)
                setOnCheckedChangeListener { _, checked ->
                    prefs.edit().putBoolean(key, checked).apply()
                    android.widget.Toast.makeText(this@MainActivity, "Setting saved", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
            content.addView(toggle, LinearLayout.LayoutParams(-1, -2))
        }
        heading("Playback and media")
        addToggle("Notifications", "notifications", true)
        addToggle("Autoplay videos", "autoplay", false)
        addToggle("Data saver", "data_saver", false)
        addToggle("Sound effects", "sound_effects", true)
        addToggle("Show captions when available", "captions", true)
        addToggle("Remember playback position", "remember_position", true)
        addToggle("Upload using Wi-Fi only (preference)", "wifi_uploads", false)
        heading("Privacy and community")
        addToggle("Show profile information", "profile_visible", true)
        addToggle("Comment notifications", "comment_notifications", true)
        addToggle("Creator update notifications", "creator_updates", true)
        addToggle("Hide sensitive media previews", "hide_sensitive_previews", true)
        addToggle("Reduce animations", "reduce_animations", false)
        heading("Other settings")
        actionButton("Account and profile") { showSettingsSection("Account and profile") }
        actionButton("Gallery and media") { showSettingsSection("Gallery and media") }
        actionButton("Video playback") { showSettingsSection("Video playback") }
        actionButton("Upload preferences") { showSettingsSection("Upload preferences") }
        actionButton("Language") { showSettingsSection("Language") }
        actionButton("Privacy and safety") { showSettingsSection("Privacy and safety") }
        actionButton("Creator Studio") { showSettingsSection("Creator Studio") }
        actionButton("Ads and payments") { showSettingsSection("Ads and payments") }
        actionButton("About RTICPZ") {
            showMessage("RTICPZ Starter 0.5.0\\nThis is a development build. Online services are not connected yet.")
        }
        actionButton("Reset local settings") {
            android.app.AlertDialog.Builder(this)
                .setTitle("Reset settings?")
                .setMessage("All 12 preferences on this phone will return to their defaults.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset") { _, _ -> prefs.edit().clear().apply(); showSettings() }
                .show()
        }
    }

    private fun dividerNote(value: String) {
        note(value)
    }

    private fun chooseMedia(mime: String) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mime
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        try {
            startActivityForResult(intent, REQUEST_MEDIA)
        } catch (e: ActivityNotFoundException) {
            showMessage("इस मोबाइल में फाइल चुनने वाला ऐप नहीं मिला। मोबाइल का Files या Gallery ऐप खोलकर फिर कोशिश करें।")
        } catch (e: Exception) {
            showMessage("फाइल चुनने का पेज नहीं खुला: ${e.localizedMessage ?: "कृपया दोबारा कोशिश करें"}")
        }
    }

    @Deprecated("Compatible with the current simple Activity project")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_MEDIA) return
        if (resultCode != RESULT_OK) {
            showMessage("फाइल नहीं चुनी गई। चुनना हो तो फोटो/वीडियो बटन फिर दबाएँ।")
            return
        }
        val resultData = data
        val uri = resultData?.data
        if (uri == null || resultData == null) {
            showMessage("मोबाइल से फाइल का पता नहीं मिला। कृपया दूसरी फाइल चुनें।")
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
            selectedName = queryDisplayName(uri) ?: "चुनी हुई मीडिया फाइल"
            selectedSize = querySize(uri)
            lastMessage = when {
                selectedType.startsWith("image/") -> "फोटो सफलतापूर्वक चुनी गई।"
                selectedType.startsWith("video/") -> "वीडियो सफलतापूर्वक चुना गया। अभी यह मोबाइल पर प्रीव्यू है, ऑनलाइन अपलोड नहीं।"
                selectedType.startsWith("audio/") -> "ऑडियो सफलतापूर्वक चुना गया।"
                else -> "फाइल चुनी गई, लेकिन इसका फॉर्मेट पहचाना नहीं गया।"
            }
            showCreate()
        } catch (e: Exception) {
            selectedUri = null
            showMessage("फाइल पढ़ने में समस्या आई: ${e.localizedMessage ?: "दूसरी फाइल चुनकर देखें"}")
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
            text = "चुनी हुई फाइल"
            textSize = 18f
            setTextColor(Color.WHITE)
            setPadding(0, 12, 0, 6)
        })
        val sizeText = selectedSize?.let { formatBytes(it) } ?: "आकार उपलब्ध नहीं"
        parent.addView(TextView(this).apply {
            text = "$selectedName\nप्रकार: $selectedType\nआकार: $sizeText\nस्थिति: चयन सफल"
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
            else -> note("इस फाइल का प्रीव्यू इस ऐप में उपलब्ध नहीं है।")
        }
        actionButton("दूसरी फाइल चुनें") { chooseMedia(selectedType.substringBefore('/') + "/*") }
        actionButton("अपलोड स्थिति देखें") {
            showMessage("फाइल मोबाइल में चुनी गई है, लेकिन RTICPZ का ऑनलाइन सर्वर अभी जुड़ा नहीं है। इसलिए यह इंटरनेट पर अपलोड या प्रकाशित नहीं हुई है।")
        }
    }

    private fun showVideoPreview(parent: LinearLayout, uri: Uri) {
        note("वीडियो प्रीव्यू: नीचे चलाएँ दबाएँ। पहली बार लोड होने में कुछ समय लग सकता है।")
        val video = VideoView(this)
        activeVideo = video
        video.setBackgroundColor(Color.BLACK)
        parent.addView(video, LinearLayout.LayoutParams(-1, 230))
        video.setOnPreparedListener { player ->
            player.isLooping = false
            preparedVideoPlayer = player
            applyVideoPlaybackSpeed(videoPlaybackSpeed)
            lastMessage = "वीडियो तैयार है। चलाएँ दबाकर देखें।"
        }
        video.setOnErrorListener { _, what, extra ->
            showMessage("वीडियो चुना गया है, लेकिन यह मोबाइल प्लेयर इसे चला नहीं पाया। दूसरी वीडियो या MP4 फाइल आज़माएँ। (त्रुटि $what/$extra)")
            true
        }
        video.setOnCompletionListener {
            lastMessage = "वीडियो पूरा चल गया।"
        }
        try {
            video.setVideoURI(uri)
        } catch (_: Exception) {
            note("वीडियो का प्रीव्यू शुरू नहीं हो पाया। दूसरी वीडियो चुनकर देखें।")
        }
        actionButton("वीडियो चलाएँ") {
            try {
                if (video.isPlaying) video.pause() else video.start()
            } catch (_: Exception) {
                showMessage("वीडियो नहीं चल पाया। दूसरी फाइल चुनकर देखें।")
            }
        }
        actionButton("वीडियो रोकें") { video.pause() }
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
        note("ऑडियो चुना गया है। नीचे चलाएँ दबाकर सुनें।")
        actionButton("ऑडियो चलाएँ") {
            releaseAudio()
            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(this@MainActivity, uri)
                    setOnPreparedListener { it.start() }
                    setOnCompletionListener { releaseAudio() }
                    setOnErrorListener { _, _, _ ->
                        releaseAudio()
                        showMessage("ऑडियो नहीं चल पाया। दूसरी ऑडियो फाइल चुनकर देखें।")
                        true
                    }
                    prepareAsync()
                }
                note("ऑडियो लोड हो रहा है…")
            } catch (_: Exception) {
                releaseAudio()
                showMessage("ऑडियो शुरू नहीं हो पाया। दूसरी फाइल चुनकर देखें।")
            }
        }
        actionButton("ऑडियो रोकें") {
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
        heading("RTICPZ — जानकारी")
        note(message)
        actionButton("चुनी हुई फाइल पर वापस जाएँ") { showCreate() }
        actionButton("होम पर जाएँ") { showHome() }
    }

    companion object {
        private const val REQUEST_MEDIA = 100
    }
}
