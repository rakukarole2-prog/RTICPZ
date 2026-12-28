package com.rticpz.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class ProfileHubActivity : Activity() {
    private lateinit var root: LinearLayout
    private val prefs by lazy { getSharedPreferences("rticpz_profile", MODE_PRIVATE) }
    private val requestPhoto = 711
    private val requestCover = 712
    private var pendingImageType = requestPhoto

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(15, 15, 15)
        window.navigationBarColor = Color.rgb(15, 15, 15)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 24)
            setBackgroundColor(Color.rgb(18, 18, 18))
        }
        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
        render()
    }

    private fun render() {
        root.removeAllViews()
        title("RTICPZ Profile")
        line("Profile setup • Items 1–10")
        val photoUri = prefs.getString("profile_photo_uri", null)
        val coverUri = prefs.getString("cover_photo_uri", null)
        if (coverUri != null) imagePreview(coverUri, 150, "Cover photo")
        else line("2. Cover photo: not selected")
        button("2. Choose cover photo") { chooseImage(requestCover) }
        if (coverUri != null) button("Remove cover photo") { confirmRemoveImage("cover_photo_uri", "cover photo") }
        if (photoUri != null) imagePreview(photoUri, 120, "Profile photo")
        else line("1. Profile photo: not selected")
        button("1. Choose profile photo") { chooseImage(requestPhoto) }
        if (photoUri != null) button("Remove profile photo") { confirmRemoveImage("profile_photo_uri", "profile photo") }

        val name = edit("3. Display name", "name")
        val username = edit("4. Username", "username")
        val bio = edit("5. Bio / Description", "bio", true)
        val links = edit("Creator links", "creator_links", true)

        val creator = CheckBox(this).apply {
            text = "6. Creator profile"
            setTextColor(Color.WHITE)
            buttonTintList = android.content.res.ColorStateList.valueOf(Color.WHITE)
            isChecked = prefs.getBoolean("creator_profile", false)
        }
        root.addView(creator)
        line("7. Profile visibility")
        val visibility = Spinner(this)
        val visibilityOptions = listOf("Public", "Private")
        visibility.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, visibilityOptions)
        visibility.setSelection(if ((prefs.getString("visibility", "Public") ?: "Public") == "Private") 1 else 0)
        root.addView(visibility, params())

        button("Save profile details") {
            val cleanName = name.text.toString().trim()
            val cleanUsername = username.text.toString().trim().removePrefix("@")
            if (cleanName.isBlank() || cleanUsername.isBlank()) {
                toast("Please enter both display name and username.")
            } else if (!cleanUsername.matches(Regex("[A-Za-z0-9._]{3,30}"))) {
                toast("Username must be 3–30 characters and use only letters, numbers, dots or underscores.")
            } else {
                prefs.edit()
                    .putString("name", cleanName)
                    .putString("username", cleanUsername)
                    .putString("bio", bio.text.toString().trim())
                    .putString("creator_links", links.text.toString().trim())
                    .putBoolean("creator_profile", creator.isChecked)
                    .putString("visibility", visibility.selectedItem.toString())
                    .apply()
                toast("Profile saved on this device.")
                render()
            }
        }

        button("Connect account and sync profile") {
            startActivity(Intent(this, CloudDataActivity::class.java).putExtra("sync_profile_after_login", true))
        }

        line("Cloud profile and content")
        line("Profile text and selected avatar/cover are still stored on this device until the cloud sync/upload step succeeds. This screen does not claim that local images are public profile media.")
        button("Connect account and sync profile") {
            startActivity(Intent(this, CloudDataActivity::class.java).putExtra("sync_profile_after_login", true))
        }
        button("View my private cloud uploads") {
            startActivity(Intent(this, CloudDataActivity::class.java).putExtra("show_cloud_media", true))
        }
        line("Video, photo and audio uploaded through Cloud are private owner-only files. Public feed, public creator page and public publishing are not live yet.")
        button("Back to RTICPZ") { finish() }
    }

    private fun showContentTab(type: String) {
        root.removeAllViews()
        title(type)
        line("No $type have been published from this profile yet.")
        line("This tab is ready in the profile interface. Online content will appear after secure upload and server integration.")
        button("Back to Profile") { render() }
    }

    private fun chooseImage(request: Int) {
        pendingImageType = request
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        }
        startActivityForResult(intent, request)
    }

    @Deprecated("Legacy picker callback for current starter project")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK || data?.data == null) return
        val sourceUri = data.data!!
        val mime = contentResolver.getType(sourceUri).orEmpty()
        if (!mime.startsWith("image/")) {
            toast("Please choose an image file.")
            return
        }
        var destination: java.io.File? = null
        try {
            val directory = java.io.File(filesDir, "profile_media")
            if (!directory.exists() && !directory.mkdirs()) throw java.io.IOException("Could not create profile image storage.")
            val fileName = if (requestCode == requestCover) "cover_${System.currentTimeMillis()}.img" else "avatar_${System.currentTimeMillis()}.img"
            destination = java.io.File(directory, fileName)
            var totalBytes = 0L
            contentResolver.openInputStream(sourceUri)?.use { input ->
                java.io.FileOutputStream(destination).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        totalBytes += count
                        if (totalBytes > 10L * 1024L * 1024L) throw java.io.IOException("Image must be 10 MB or smaller.")
                        output.write(buffer, 0, count)
                    }
                }
            } ?: throw java.io.IOException("Could not read the selected image.")
            if (totalBytes == 0L) throw java.io.IOException("The selected image is empty.")

            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            android.graphics.BitmapFactory.decodeFile(destination.absolutePath, bounds)
            val pixelCount = bounds.outWidth.toLong() * bounds.outHeight.toLong()
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0 || pixelCount > 40_000_000L) {
                throw java.io.IOException("This image is invalid or its dimensions are too large.")
            }

            val key = if (requestCode == requestCover) "cover_photo_uri" else "profile_photo_uri"
            val oldPath = prefs.getString(key, null)
            prefs.edit().putString(key, destination.absolutePath).apply()
            if (!oldPath.isNullOrBlank() && oldPath.startsWith(directory.absolutePath + java.io.File.separator)) {
                runCatching { java.io.File(oldPath).delete() }
            }
            render()
            toast("Image saved on this device.")
        } catch (error: Exception) {
            destination?.let { runCatching { if (it.exists()) it.delete() } }
            toast(error.message ?: "Could not save this image. Please choose it again.")
        }
    }

    private fun edit(label: String, key: String, multi: Boolean = false): EditText {
        line(label)
        return EditText(this).apply {
            hint = label
            setHintTextColor(Color.GRAY)
            setTextColor(Color.WHITE)
            setPadding(12, 10, 12, 10)
            setBackgroundColor(Color.rgb(45, 45, 45))
            setText(prefs.getString(key, ""))
            if (multi) minLines = 3 else isSingleLine = true
            root.addView(this, params())
        }
    }

    private fun confirmRemoveImage(key: String, label: String) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Remove $label?")
            .setMessage("This removes the saved $label from this device.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Remove") { _, _ ->
                val oldPath = prefs.getString(key, null)
                prefs.edit().remove(key).apply()
                if (!oldPath.isNullOrBlank()) {
                    val directory = java.io.File(filesDir, "profile_media")
                    if (oldPath.startsWith(directory.absolutePath + java.io.File.separator)) {
                        runCatching { java.io.File(oldPath).delete() }
                    }
                }
                render()
                toast("$label removed.")
            }
            .show()
    }

    private fun imagePreview(value: String, height: Int, label: String) {
        line(label)
        try {
            val view = ImageView(this).apply {
                val file = java.io.File(value)
                if (file.isAbsolute && file.exists()) {
                    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    android.graphics.BitmapFactory.decodeFile(file.absolutePath, bounds)
                    val options = android.graphics.BitmapFactory.Options()
                    var sampleSize = 1
                    while (bounds.outWidth / sampleSize > 1200 || bounds.outHeight / sampleSize > 1200) {
                        sampleSize *= 2
                    }
                    options.inSampleSize = sampleSize
                    setImageBitmap(android.graphics.BitmapFactory.decodeFile(file.absolutePath, options))
                } else {
                    setImageURI(Uri.parse(value))
                }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            root.addView(view, LinearLayout.LayoutParams(-1, height))
        } catch (_: Exception) { line("Image preview unavailable. Please choose again.") }
    }

    private fun title(value: String) {
        root.addView(TextView(this).apply {
            text = value
            textSize = 23f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 14)
        })
    }

    private fun line(value: String) {
        root.addView(TextView(this).apply {
            text = value
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 8)
        })
    }

    private fun button(value: String, action: () -> Unit) {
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
