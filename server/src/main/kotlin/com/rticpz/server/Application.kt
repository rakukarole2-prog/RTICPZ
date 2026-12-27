package com.rticpz.server

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.request.receiveChannel
import io.ktor.utils.io.readAvailable
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.io.ByteArrayOutputStream
import java.util.UUID

private suspend fun ApplicationCall.receiveBoundedText(maxBytes: Int): String? {
    val channel = receiveChannel()
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(4_096)
    while (true) {
        val remaining = maxBytes + 1 - output.size()
        if (remaining <= 0) return null
        val count = channel.readAvailable(buffer, 0, minOf(buffer.size, remaining))
        if (count < 0) break
        if (count == 0) continue
        output.write(buffer, 0, count)
        if (output.size() > maxBytes) return null
    }
    return output.toString(Charsets.UTF_8)
}

private data class Upstream(val status: Int, val body: String)
private data class AuthIdentity(val internalId: String, val authUserId: String)

private class SupabaseGateway {
    private val base = (System.getenv("SUPABASE_URL") ?: "").trim().trimEnd('/')
    private val key = (System.getenv("SUPABASE_PUBLISHABLE_KEY") ?: "").trim()

    fun configured(): Boolean = base.isNotBlank() && key.isNotBlank()

    fun readiness(): Pair<Boolean, Int?> {
        if (!configured()) return false to null
        val result = runCatching { execute("/auth/v1/settings", "GET", null) }.getOrNull()
            ?: return false to null
        return (result.status in 200..299) to result.status
    }

    private fun connection(path: String, method: String, token: String?, body: String?, prefer: String?): HttpURLConnection {
        require(configured()) { "Cloud backend is not configured." }
        val uri = java.net.URI(base)
        require(uri.scheme == "https" && uri.userInfo == null && uri.port == -1 &&
            uri.rawPath.isNullOrEmpty() && uri.rawQuery == null && uri.rawFragment == null &&
            uri.host?.matches(Regex("^[a-z0-9-]+\\.supabase\\.co$")) == true) {
            "SUPABASE_URL must be a valid HTTPS Supabase project URL."
        }
        val conn = (URL(base + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8_000
            readTimeout = 20_000
            instanceFollowRedirects = false
            setRequestProperty("apikey", key)
            setRequestProperty("Accept", "application/json")
            if (token != null) setRequestProperty("Authorization", "Bearer $token")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            if (prefer != null) setRequestProperty("Prefer", prefer)
        }
        if (body != null) conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
        return conn
    }

    private fun execute(path: String, method: String, token: String?, body: String? = null, prefer: String? = null): Upstream {
        val conn = connection(path, method, token, body, prefer)
        return try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(4_096)
                while (output.size() < 12_000) {
                    val count = input.read(buffer, 0, minOf(buffer.size, 12_000 - output.size()))
                    if (count < 0) break
                    output.write(buffer, 0, count)
                }
                output.toString(Charsets.UTF_8)
            } ?: ""
            Upstream(code, text)
        } finally {
            conn.disconnect()
        }
    }

    fun authenticate(token: String): Pair<String?, Upstream?> {
        val (identity, failure) = authenticateIdentity(token)
        return identity?.internalId to failure
    }

    fun authenticateIdentity(token: String): Pair<AuthIdentity?, Upstream?> {
        if (!configured()) return null to Upstream(503, """{"error":"cloud_not_configured"}""")
        if (token.length !in 20..8192 || token.any { it.isWhitespace() }) {
            return null to Upstream(401, """{"error":"invalid_bearer_token"}""")
        }
        val auth = execute("/auth/v1/user", "GET", token)
        if (auth.status !in 200..299) return null to Upstream(401, """{"error":"authentication_required"}""")
        val authId = try { JSONObject(auth.body).optString("id") } catch (_: Exception) { "" }
        if (runCatching { UUID.fromString(authId) }.isFailure) {
            return null to Upstream(401, """{"error":"invalid_auth_subject"}""")
        }
        val user = execute("/rest/v1/users?select=id&auth_user_id=eq.$authId", "GET", token)
        if (user.status !in 200..299) return null to Upstream(403, """{"error":"account_mapping_unavailable"}""")
        val internalId = try {
            val rows = JSONArray(user.body)
            if (rows.length() == 1) rows.getJSONObject(0).optString("id") else ""
        } catch (_: Exception) { "" }
        if (runCatching { UUID.fromString(internalId) }.isFailure) {
            return null to Upstream(403, """{"error":"active_account_required"}""")
        }
        return AuthIdentity(internalId, authId) to null
    }

    fun absoluteStorageUrl(relative: String): String? {
        if (!relative.startsWith("/object/upload/sign/") || relative.contains("..") || relative.contains("\\")) return null
        return "$base/storage/v1$relative"
    }

    fun absoluteSignedPlaybackUrl(relative: String): String? {
        if (!relative.startsWith("/object/sign/") || relative.contains("..") ||
            relative.contains(92.toChar()) || relative.startsWith("//")) return null
        return "$base/storage/v1$relative"
    }

    fun request(path: String, method: String, token: String, body: String? = null, prefer: String? = null): Upstream =
        execute(path, method, token, body, prefer)
}

private suspend fun ApplicationCall.respondJson(status: HttpStatusCode, value: JSONObject) {
    respondText(value.toString(), ContentType.Application.Json, status)
}

private fun ApplicationCall.bearerToken(): String? {
    val header = request.headers[HttpHeaders.Authorization] ?: return null
    if (!header.startsWith("Bearer ", ignoreCase = true)) return null
    return header.substringAfter(' ').trim().takeIf { it.isNotBlank() }
}

private fun jsonObject(raw: String): JSONObject? = try { JSONObject(raw) } catch (_: Exception) { null }

private fun safeProfilePayload(input: JSONObject, userId: String): JSONObject? {
    val out = JSONObject().put("user_id", userId)
    if (input.has("display_name")) {
        val value = input.optString("display_name").trim()
        if (value.isBlank() || value.length > 80) return null
        out.put("display_name", value)
    }
    if (input.has("bio")) {
        val value = input.optString("bio")
        if (value.length > 1000) return null
        out.put("bio", value)
    }
    if (input.has("visibility")) {
        val value = input.optString("visibility")
        if (value !in setOf("public", "private")) return null
        out.put("visibility", value)
    }
    listOf("discoverable", "creator_mode", "creator_badge_visible").forEach { key ->
        if (input.has(key)) {
            if (input.opt(key) !is Boolean) return null
            out.put(key, input.getBoolean(key))
        }
    }
    if (input.has("links")) {
        val links = input.optJSONArray("links") ?: return null
        if (links.length() > 10) return null
        out.put("links", links)
    }
    return if (out.length() > 1) out else null
}

private fun safeSettingsPayload(input: JSONObject, userId: String): JSONObject? {
    val out = JSONObject().put("user_id", userId)
    val stringFields = mapOf(
        "language" to setOf("en", "hi"),
        "theme" to setOf("system", "light", "dark")
    )
    stringFields.forEach { (key, allowed) ->
        if (input.has(key)) {
            val value = input.optString(key)
            if (value !in allowed) return null
            out.put(key, value)
        }
    }
    val boolFields = listOf("reduce_motion", "high_contrast", "data_saver", "autoplay", "captions_default", "download_wifi_only")
    boolFields.forEach { key ->
        if (input.has(key)) {
            if (input.opt(key) !is Boolean) return null
            out.put(key, input.getBoolean(key))
        }
    }
    if (input.has("text_scale")) {
        val v = input.optDouble("text_scale", -1.0)
        if (!v.isFinite() || v !in 0.8..1.5) return null
        out.put("text_scale", v)
    }
    if (input.has("playback_speed")) {
        val v = input.optDouble("playback_speed", -1.0)
        if (!v.isFinite() || v !in 0.25..3.0) return null
        out.put("playback_speed", v)
    }
    listOf("notification_preferences", "privacy_preferences").forEach { key ->
        if (input.has(key)) {
            val v = input.optJSONObject(key) ?: return null
            if (v.length() > 40) return null
            out.put(key, v)
        }
    }
    return if (out.length() > 1) out else null
}

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    val gateway = SupabaseGateway()
    embeddedServer(Netty, port = port) {
        routing {
            get("/health/live") {
                call.respondJson(HttpStatusCode.OK, JSONObject().put("service", "rticpz-api").put("status", "alive"))
            }
            get("/health/ready") {
                val (ready, upstreamStatus) = withContext(Dispatchers.IO) { gateway.readiness() }
                val status = if (ready) "cloud_reachable" else if (upstreamStatus == null) "not_configured" else "cloud_unavailable"
                call.respondJson(if (ready) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable,
                    JSONObject().put("service", "rticpz-api").put("status", status)
                        .put("supabase_http_status", upstreamStatus ?: JSONObject.NULL))
            }
            route("/v1") {
                suspend fun authenticated(routeCall: ApplicationCall, block: suspend (String, String) -> Unit) {
                    val token = routeCall.bearerToken()
                    if (token == null) {
                        routeCall.respondJson(HttpStatusCode.Unauthorized, JSONObject().put("error", "bearer_token_required"))
                        return
                    }
                    val (userId, failure) = withContext(Dispatchers.IO) { gateway.authenticate(token) }
                    if (failure != null || userId == null) {
                        val status = when (failure?.status) {
                            503 -> HttpStatusCode.ServiceUnavailable
                            403 -> HttpStatusCode.Forbidden
                            else -> HttpStatusCode.Unauthorized
                        }
                        routeCall.respondJson(status, JSONObject().put("error", try { JSONObject(failure?.body ?: "").optString("error") } catch (_: Exception) { "authentication_failed" }))
                        return
                    }
                    block(token, userId)
                }

                suspend fun authenticatedIdentity(routeCall: ApplicationCall, block: suspend (String, AuthIdentity) -> Unit) {
                    val token = routeCall.bearerToken()
                    if (token == null) {
                        routeCall.respondJson(HttpStatusCode.Unauthorized, JSONObject().put("error", "bearer_token_required"))
                        return
                    }
                    val (identity, failure) = withContext(Dispatchers.IO) { gateway.authenticateIdentity(token) }
                    if (failure != null || identity == null) {
                        val status = when (failure?.status) {
                            503 -> HttpStatusCode.ServiceUnavailable
                            403 -> HttpStatusCode.Forbidden
                            else -> HttpStatusCode.Unauthorized
                        }
                        routeCall.respondJson(status, JSONObject().put("error", try { JSONObject(failure?.body ?: "").optString("error") } catch (_: Exception) { "authentication_failed" }))
                        return
                    }
                    block(token, identity)
                }

                get("/profile/me") {
                    authenticated(call) { token, uid ->
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/profiles?select=user_id,display_name,bio,visibility,discoverable,creator_mode,creator_badge_visible,links,updated_at&user_id=eq.$uid", "GET", token)
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                put("/profile/me") {
                    authenticated(call) { token, uid ->
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        val payload = input?.let { safeProfilePayload(it, uid) }
                        if (payload == null) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_profile_payload"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/profiles?on_conflict=user_id", "POST", token, payload.toString(), "resolution=merge-duplicates,return=representation")
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                get("/settings/me") {
                    authenticated(call) { token, uid ->
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/user_settings?select=user_id,language,theme,text_scale,reduce_motion,high_contrast,data_saver,autoplay,playback_speed,captions_default,download_wifi_only,notification_preferences,privacy_preferences,updated_at&user_id=eq.$uid", "GET", token)
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                put("/settings/me") {
                    authenticated(call) { token, uid ->
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        val payload = input?.let { safeSettingsPayload(it, uid) }
                        if (payload == null) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_settings_payload"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/user_settings?on_conflict=user_id", "POST", token, payload.toString(), "resolution=merge-duplicates,return=representation")
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                get("/feed") {
                    authenticated(call) { token, _ ->
                        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 30
                        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0
                        if (limit !in 1..50 || offset !in 0..10_000) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "feed_pagination_out_of_range"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request(
                                "/rest/v1/media?select=id,owner_id,media_type,title,description,thumbnail_storage_key,created_at,published_at&visibility=eq.public&processing_status=eq.ready&deleted_at=is.null&order=published_at.desc,id.desc&limit=$limit&offset=$offset",
                                "GET", token
                            )
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                get("/notifications") {
                    authenticated(call) { token, uid ->
                        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 30
                        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0
                        if (limit !in 1..100 || offset !in 0..10_000) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "notification_pagination_out_of_range"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request(
                                "/rest/v1/notifications?select=id,category,title,body,payload,read_at,created_at&user_id=eq.$uid&order=created_at.desc,id.desc&limit=$limit&offset=$offset",
                                "GET", token
                            )
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                patch("/notifications/{notificationId}") {
                    authenticated(call) { token, uid ->
                        val notificationId = call.parameters["notificationId"]
                        if (runCatching { UUID.fromString(notificationId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_notification_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(4_096)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        if (input == null || input.length() != 1 || !input.has("read") || input.opt("read") !is Boolean) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "read_boolean_required"))
                            return@authenticated
                        }
                        val payload = JSONObject().put(
                            "read_at",
                            if (input.getBoolean("read")) java.time.Instant.now().toString() else JSONObject.NULL
                        )
                        val r = withContext(Dispatchers.IO) {
                            gateway.request(
                                "/rest/v1/notifications?id=eq.$notificationId&user_id=eq.$uid",
                                "PATCH", token, payload.toString(), "return=representation"
                            )
                        }
                        if (r.status !in 200..299) {
                            call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                            return@authenticated
                        }
                        val rows = runCatching { JSONArray(r.body) }.getOrNull()
                        if (rows == null || rows.length() == 0) {
                            call.respondJson(HttpStatusCode.NotFound, JSONObject().put("error", "notification_not_found"))
                            return@authenticated
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.OK)
                    }
                }
                get("/creator/analytics") {
                    authenticated(call) { token, uid ->
                        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 90
                        if (limit !in 1..90) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "creator_metrics_limit_out_of_range"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request(
                                "/rest/v1/creator_daily_metrics?select=metric_date,views,watch_seconds,completions,booms,boomers,comments&creator_id=eq.$uid&order=metric_date.desc&limit=$limit",
                                "GET", token
                            )
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                post("/media/{mediaId}/events") {
                    authenticated(call) { token, uid ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(4_096)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        if (input == null || input.length() != 2 || !input.has("event_type") || !input.has("watch_seconds") ||
                            input.opt("event_type") !is String || input.opt("watch_seconds") !is Number) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_event_payload"))
                            return@authenticated
                        }
                        val eventType = input.getString("event_type")
                        val watchValue = input.getDouble("watch_seconds")
                        if (eventType !in setOf("play_start", "watch_progress", "complete", "share") ||
                            !watchValue.isFinite() || watchValue % 1.0 != 0.0 || watchValue !in 0.0..3600.0 ||
                            (eventType == "watch_progress" && watchValue < 1.0) ||
                            (eventType != "watch_progress" && watchValue != 0.0)) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "unsupported_media_event_or_watch_seconds"))
                            return@authenticated
                        }
                        val media = withContext(Dispatchers.IO) {
                            gateway.request(
                                "/rest/v1/media?select=id,owner_id,visibility,processing_status,deleted_at&id=eq.$mediaId&limit=1",
                                "GET", token
                            )
                        }
                        if (media.status !in 200..299) {
                            call.respondText(media.body, ContentType.Application.Json, HttpStatusCode.fromValue(media.status))
                            return@authenticated
                        }
                        val record = runCatching { JSONArray(media.body).optJSONObject(0) }.getOrNull()
                        if (record == null || record.optString("deleted_at").isNotBlank() ||
                            record.optString("processing_status") != "ready" ||
                            (record.optString("visibility") != "public" && record.optString("owner_id") != uid)) {
                            call.respondJson(HttpStatusCode.NotFound, JSONObject().put("error", "media_not_found_or_not_eligible"))
                            return@authenticated
                        }
                        val payload = JSONObject().put("media_id", mediaId).put("viewer_id", uid)
                            .put("event_type", eventType).put("watch_seconds", watchValue.toInt())
                        val inserted = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/media_events", "POST", token, payload.toString(), "return=minimal")
                        }
                        if (inserted.status in 200..299) {
                            call.respondJson(HttpStatusCode.Accepted, JSONObject().put("accepted", true))
                        } else {
                            call.respondText(inserted.body, ContentType.Application.Json, HttpStatusCode.fromValue(inserted.status))
                        }
                    }
                }
                post("/media/uploads") {
                    authenticatedIdentity(call) { token, identity ->
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticatedIdentity
                        }
                        val input = jsonObject(requestBody)
                        if (input == null) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_upload_payload"))
                            return@authenticatedIdentity
                        }
                        val mediaType = input.optString("media_type", "")
                        val mimeType = input.optString("mime_type", "").lowercase()
                        val allowedExtensions = mapOf(
                            "video/mp4" to "mp4", "video/webm" to "webm", "video/quicktime" to "mov", "video/3gpp" to "3gp",
                            "image/jpeg" to "jpg", "image/png" to "png", "image/webp" to "webp", "image/heic" to "heic", "image/heif" to "heif",
                            "audio/mpeg" to "mp3", "audio/mp4" to "m4a", "audio/aac" to "aac", "audio/wav" to "wav",
                            "audio/x-wav" to "wav", "audio/ogg" to "ogg", "audio/flac" to "flac"
                        )
                        val expectedType = when {
                            mimeType.startsWith("video/") -> "video"
                            mimeType.startsWith("image/") -> "photo"
                            mimeType.startsWith("audio/") -> "audio"
                            else -> ""
                        }
                        val sizeBytes = input.optLong("size_bytes", -1L)
                        val title = input.optString("title", "").trim()
                        val description = input.optString("description", "").trim()
                        val originalName = input.optString("original_filename", "").substringAfterLast('/').substringAfterLast('\\').filter { it.isLetterOrDigit() || it in "._- " }.take(120)
                        if (mediaType != expectedType || mediaType !in setOf("video", "photo", "audio") ||
                            mimeType !in allowedExtensions || sizeBytes !in 1L..104857600L ||
                            title.isBlank() || title.length > 120 || description.length > 5000 ||
                            input.opt("rights_confirmed") != true) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "upload_metadata_invalid_or_unsupported"))
                            return@authenticatedIdentity
                        }
                        val mediaId = UUID.randomUUID().toString()
                        val storageKey = "${identity.authUserId}/$mediaId.${allowedExtensions.getValue(mimeType)}"
                        val signed = withContext(Dispatchers.IO) {
                            gateway.request("/storage/v1/object/upload/sign/rticpz-private-media/$storageKey", "POST", token, "{}")
                        }
                        if (signed.status !in 200..299) {
                            call.respondText(signed.body, ContentType.Application.Json, HttpStatusCode.fromValue(signed.status))
                            return@authenticatedIdentity
                        }
                        val signedJson = jsonObject(signed.body)
                        val relativeUrl = signedJson?.optString("url", "").orEmpty()
                        val uploadUrl = gateway.absoluteStorageUrl(relativeUrl)
                        val uploadToken = signedJson?.optString("token", "").orEmpty().ifBlank {
                            runCatching {
                                java.net.URI(relativeUrl).rawQuery
                                    ?.split("&")
                                    ?.firstOrNull { it.startsWith("token=") }
                                    ?.substringAfter("token=")
                                    ?.let { java.net.URLDecoder.decode(it, Charsets.UTF_8.name()) }
                                    .orEmpty()
                            }.getOrDefault("")
                        }
                        if (uploadUrl == null || uploadToken.isBlank()) {
                            call.respondJson(HttpStatusCode.BadGateway, JSONObject().put("error", "storage_signed_upload_response_invalid"))
                            return@authenticatedIdentity
                        }
                        call.respondJson(HttpStatusCode.Created, JSONObject()
                            .put("upload_id", mediaId)
                            .put("bucket", "rticpz-private-media")
                            .put("storage_key", storageKey)
                            .put("upload_url", uploadUrl)
                            .put("upload_token", uploadToken)
                            .put("expires_in_seconds", 7200)
                            .put("status", "upload_pending"))
                    }
                }

                post("/media/uploads/complete") {
                    authenticatedIdentity(call) { token, identity ->
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticatedIdentity
                        }
                        val input = jsonObject(requestBody)
                        if (input == null) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_upload_completion_payload"))
                            return@authenticatedIdentity
                        }
                        val mimeType = input.optString("mime_type", "").lowercase()
                        val allowedExtensions = mapOf(
                            "video/mp4" to "mp4", "video/webm" to "webm", "video/quicktime" to "mov", "video/3gpp" to "3gp",
                            "image/jpeg" to "jpg", "image/png" to "png", "image/webp" to "webp", "image/heic" to "heic", "image/heif" to "heif",
                            "audio/mpeg" to "mp3", "audio/mp4" to "m4a", "audio/aac" to "aac", "audio/wav" to "wav",
                            "audio/x-wav" to "wav", "audio/ogg" to "ogg", "audio/flac" to "flac"
                        )
                        val storageKey = input.optString("storage_key", "")
                        val sizeBytes = input.optLong("size_bytes", -1L)
                        val title = input.optString("title", "").trim()
                        val description = input.optString("description", "").trim()
                        val originalName = input.optString("original_filename", "").substringAfterLast('/').substringAfterLast('\\').filter { it.isLetterOrDigit() || it in "._- " }.take(120)
                        val mediaType = when {
                            mimeType.startsWith("video/") -> "video"
                            mimeType.startsWith("image/") -> "photo"
                            mimeType.startsWith("audio/") -> "audio"
                            else -> ""
                        }
                        val extension = allowedExtensions[mimeType]
                        val objectName = storageKey.substringAfter('/', "")
                        val uploadId = objectName.substringBeforeLast('.', "")
                        val validObjectId = runCatching { UUID.fromString(uploadId) }.isSuccess
                        if (extension == null || mediaType !in setOf("video", "photo", "audio") ||
                            !storageKey.startsWith("${identity.authUserId}/") ||
                            storageKey.contains('/') && storageKey.substringAfter('/').contains('/') ||
                            storageKey.contains("..") || storageKey.contains('\\') ||
                            !objectName.endsWith(".$extension") || !validObjectId ||
                            sizeBytes !in 1L..104857600L || title.isBlank() || title.length > 120 ||
                            description.length > 5000 || input.opt("rights_confirmed") != true) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "upload_completion_metadata_invalid"))
                            return@authenticatedIdentity
                        }
                        val verifiedObject = withContext(Dispatchers.IO) {
                            gateway.request("/storage/v1/object/info/rticpz-private-media/$storageKey", "HEAD", token)
                        }
                        if (verifiedObject.status !in 200..299) {
                            call.respondJson(HttpStatusCode.Conflict, JSONObject().put("error", "uploaded_private_object_not_found"))
                            return@authenticatedIdentity
                        }
                        val payload = JSONObject()
                            .put("owner_id", identity.internalId)
                            .put("media_type", mediaType)
                            .put("storage_key", storageKey)
                            .put("original_filename", originalName)
                            .put("mime_type", mimeType)
                            .put("size_bytes", sizeBytes)
                            .put("title", title)
                            .put("description", description)
                            .put("visibility", "private")
                            .put("rights_confirmed", true)
                        val created = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/media", "POST", token, payload.toString(), "return=representation")
                        }
                        if (created.status !in 200..299) {
                            call.respondText(created.body, ContentType.Application.Json, HttpStatusCode.fromValue(created.status))
                            return@authenticatedIdentity
                        }
                        val storedMediaId = try {
                            JSONArray(created.body).optJSONObject(0)?.optString("id").orEmpty()
                        } catch (_: Exception) { "" }
                        if (runCatching { UUID.fromString(storedMediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadGateway, JSONObject().put("error", "storage_media_record_response_invalid"))
                            return@authenticatedIdentity
                        }
                        call.respondJson(HttpStatusCode.Created, JSONObject()
                            .put("media_id", storedMediaId)
                            .put("upload_id", uploadId)
                            .put("processing_status", "pending")
                            .put("visibility", "private"))
                    }
                }

                patch("/media/{mediaId}") {
                    authenticated(call) { token, uid ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        if (input == null || input.length() == 0) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "empty_media_update"))
                            return@authenticated
                        }
                        val allowed = setOf("title", "description", "category", "tags", "language", "comments_enabled", "sharing_enabled")
                        val keys = input.keys().asSequence().toSet()
                        if (keys.isEmpty() || keys.any { it !in allowed }) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "unsupported_media_update_field"))
                            return@authenticated
                        }
                        val payload = JSONObject()
                        if (input.has("title")) {
                            val title = input.optString("title", "").trim()
                            if (title.isBlank() || title.length > 200) {
                                call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "title_must_be_1_to_200_characters"))
                                return@authenticated
                            }
                            payload.put("title", title)
                        }
                        if (input.has("description")) {
                            val description = input.optString("description", "")
                            if (description.length > 5000) {
                                call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "description_too_long"))
                                return@authenticated
                            }
                            payload.put("description", description)
                        }
                        if (input.has("category")) {
                            val category = input.optString("category", "").trim()
                            if (category.length > 80) {
                                call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "category_too_long"))
                                return@authenticated
                            }
                            payload.put("category", category.ifBlank { JSONObject.NULL })
                        }
                        if (input.has("tags")) {
                            val tags = input.optJSONArray("tags")
                            if (tags == null || tags.length() > 30) {
                                call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_tags"))
                                return@authenticated
                            }
                            val cleanTags = JSONArray()
                            for (i in 0 until tags.length()) {
                                val tag = tags.optString(i, "").trim()
                                if (tag.isBlank() || tag.length > 40) {
                                    call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "tag_must_be_1_to_40_characters"))
                                    return@authenticated
                                }
                                cleanTags.put(tag)
                            }
                            payload.put("tags", cleanTags)
                        }
                        if (input.has("language")) {
                            val language = input.optString("language", "").trim()
                            if (language.length !in 2..20) {
                                call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_language"))
                                return@authenticated
                            }
                            payload.put("language", language)
                        }
                        for (field in listOf("comments_enabled", "sharing_enabled")) {
                            if (input.has(field)) {
                                if (input.opt(field) !is Boolean) {
                                    call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "${field}_must_be_boolean"))
                                    return@authenticated
                                }
                                payload.put(field, input.getBoolean(field))
                            }
                        }
                        payload.put("updated_at", java.time.Instant.now().toString())
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/media?id=eq.$mediaId&owner_id=eq.$uid&deleted_at=is.null", "PATCH", token, payload.toString(), "return=representation")
                        }
                        if (r.status in 200..299 && runCatching { JSONArray(r.body).length() }.getOrDefault(0) == 0) {
                            call.respondJson(HttpStatusCode.NotFound, JSONObject().put("error", "media_not_found_or_not_owned"))
                        } else {
                            call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                        }
                    }
                }

                post("/media/{mediaId}/reports") {
                    authenticated(call) { token, uid ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        val reason = input?.optString("reason", "")?.trim().orEmpty()
                        val details = input?.optString("details", "")?.trim().orEmpty()
                        val allowedReasons = setOf("spam", "harassment", "dangerous_content", "child_safety", "copyright", "misinformation", "other")
                        if (reason !in allowedReasons || details.length > 2000) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_report_payload"))
                            return@authenticated
                        }
                        val payload = JSONObject().put("reporter_id", uid).put("media_id", mediaId)
                            .put("reason", reason).put("details", details)
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/reports", "POST", token, payload.toString(), "return=representation")
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                put("/users/{targetUserId}/connect") {
                    authenticated(call) { token, uid ->
                        val targetId = call.parameters["targetUserId"]
                        if (runCatching { UUID.fromString(targetId) }.isFailure || targetId == uid) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_connection_target"))
                            return@authenticated
                        }
                        val payload = JSONObject().put("actor_id", uid).put("target_id", targetId).put("relationship_type", "connect")
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/relationships?on_conflict=actor_id,target_id,relationship_type", "POST", token, payload.toString(), "resolution=ignore-duplicates,return=minimal")
                        }
                        if (r.status in 200..299) call.respondText("", ContentType.Application.Json, HttpStatusCode.NoContent)
                        else call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                delete("/users/{targetUserId}/connect") {
                    authenticated(call) { token, uid ->
                        val targetId = call.parameters["targetUserId"]
                        if (runCatching { UUID.fromString(targetId) }.isFailure || targetId == uid) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_connection_target"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/relationships?actor_id=eq.$uid&target_id=eq.$targetId&relationship_type=eq.connect", "DELETE", token, null, "return=minimal")
                        }
                        if (r.status in 200..299) call.respondText("", ContentType.Application.Json, HttpStatusCode.NoContent)
                        else call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                post("/media/{mediaId}/publish") {
                    authenticated(call) { token, uid ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        if (input == null || input.opt("rights_confirmed") != true) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "publish_rights_confirmation_required"))
                            return@authenticated
                        }
                        val check = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/media?select=id,owner_id,visibility,processing_status,deleted_at,rights_confirmed,storage_key,mime_type&id=eq.$mediaId&owner_id=eq.$uid&deleted_at=is.null", "GET", token)
                        }
                        if (check.status !in 200..299) {
                            call.respondText(check.body, ContentType.Application.Json, HttpStatusCode.fromValue(check.status))
                            return@authenticated
                        }
                        val record = try { JSONArray(check.body).optJSONObject(0) } catch (_: Exception) { null }
                        if (record == null) {
                            call.respondJson(HttpStatusCode.NotFound, JSONObject().put("error", "media_not_found_or_not_owned"))
                            return@authenticated
                        }
                        val status = record.optString("processing_status", "")
                        val mime = record.optString("mime_type", "")
                        val key = record.optString("storage_key", "")
                        val allowed = mime in setOf("video/mp4","video/webm","video/quicktime","video/3gpp","image/jpeg","image/png","image/webp","image/heic","image/heif","audio/mpeg","audio/mp4","audio/aac","audio/wav","audio/x-wav","audio/ogg","audio/flac")
                        if (record.opt("rights_confirmed") != true || status != "ready" || key.isBlank() || !allowed) {
                            call.respondJson(HttpStatusCode.Conflict, JSONObject().put("error", "media_not_ready_or_rights_gate_failed"))
                            return@authenticated
                        }
                        val payload = JSONObject().put("visibility", "public").put("published_at", java.time.Instant.now().toString())
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/media?id=eq.$mediaId&owner_id=eq.$uid&deleted_at=is.null&processing_status=eq.ready&rights_confirmed=eq.true", "PATCH", token, payload.toString(), "return=representation")
                        }
                        if (r.status in 200..299 && runCatching { JSONArray(r.body).length() }.getOrDefault(0) == 0) {
                            call.respondJson(HttpStatusCode.Conflict, JSONObject().put("error", "publish_gate_changed_or_media_missing"))
                        } else {
                            call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                        }
                    }
                }

                post("/media/{mediaId}/unpublish") {
                    authenticated(call) { token, uid ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        if (input == null || input.length() != 0) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "empty_body_required"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/media?id=eq.$mediaId&owner_id=eq.$uid&deleted_at=is.null", "PATCH", token,
                                JSONObject().put("visibility", "private").put("published_at", JSONObject.NULL).toString(), "return=representation")
                        }
                        if (r.status in 200..299 && runCatching { JSONArray(r.body).length() }.getOrDefault(0) == 0) {
                            call.respondJson(HttpStatusCode.NotFound, JSONObject().put("error", "media_not_found_or_not_owned"))
                        } else {
                            call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                        }
                    }
                }

                get("/media/{mediaId}/playback") {
                    authenticatedIdentity(call) { token, identity ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticatedIdentity
                        }
                        val rows = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/media?select=id,owner_id,visibility,processing_status,deleted_at,storage_key,mime_type&id=eq.$mediaId&owner_id=eq.${identity.internalId}", "GET", token)
                        }
                        if (rows.status !in 200..299) {
                            call.respondText(rows.body, ContentType.Application.Json, HttpStatusCode.fromValue(rows.status))
                            return@authenticatedIdentity
                        }
                        val record = try { JSONArray(rows.body).optJSONObject(0) } catch (_: Exception) { null }
                        if (record == null || record.optString("deleted_at").isNotBlank()) {
                            call.respondJson(HttpStatusCode.NotFound, JSONObject().put("error", "media_not_found_or_not_owned"))
                            return@authenticatedIdentity
                        }
                        if (record.optString("processing_status") != "ready" || record.optString("storage_key").isBlank()) {
                            call.respondJson(HttpStatusCode.Conflict, JSONObject().put("error", "media_not_ready"))
                            return@authenticatedIdentity
                        }
                        val key = record.optString("storage_key")
                        val bucket = "rticpz-private-media"
                        if (!key.startsWith("${identity.authUserId}/") || key.contains("..") || key.contains("\\") || key.startsWith("/")) {
                            call.respondJson(HttpStatusCode.Forbidden, JSONObject().put("error", "invalid_owner_storage_key"))
                            return@authenticatedIdentity
                        }
                        val sign = withContext(Dispatchers.IO) {
                            gateway.request("/storage/v1/object/sign/$bucket/$key", "POST", token,
                                JSONObject().put("expiresIn", 300).toString())
                        }
                        if (sign.status !in 200..299) {
                            call.respondText(sign.body, ContentType.Application.Json, HttpStatusCode.fromValue(sign.status))
                            return@authenticatedIdentity
                        }
                        val signedPath = try { JSONObject(sign.body).optString("signedURL") } catch (_: Exception) { "" }
                        val absolute = if (signedPath.startsWith("/object/sign/")) gateway.absoluteSignedPlaybackUrl(signedPath) else null
                        if (absolute == null) {
                            call.respondJson(HttpStatusCode.BadGateway, JSONObject().put("error", "invalid_signed_playback_url"))
                            return@authenticatedIdentity
                        }
                        call.respondJson(HttpStatusCode.OK, JSONObject().put("media_id", mediaId).put("mime_type", record.optString("mime_type"))
                            .put("playback_url", absolute).put("expires_in", 300))
                    }
                }

                get("/media/{mediaId}/comments") {
                    authenticated(call) { token, _ ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
                        val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0
                        if (limit !in 1..100 || offset !in 0..10_000) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "comment_pagination_out_of_range"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request(
                                "/rest/v1/comments?select=id,media_id,author_id,parent_id,body,created_at&media_id=eq.$mediaId&status=eq.visible&order=created_at.asc,id.asc&limit=$limit&offset=$offset",
                                "GET", token
                            )
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                post("/media/{mediaId}/comments") {
                    authenticated(call) { token, uid ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        val body = input?.optString("body", "")?.trim().orEmpty()
                        if (body.isBlank() || body.length > 4000) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "comment_must_be_1_to_4000_characters"))
                            return@authenticated
                        }
                        val payload = JSONObject().put("media_id", mediaId).put("author_id", uid).put("body", body)
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/comments", "POST", token, payload.toString(), "return=representation")
                        }
                        call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                delete("/comments/{commentId}") {
                    authenticated(call) { token, _ ->
                        val commentId = call.parameters["commentId"]
                        if (runCatching { UUID.fromString(commentId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_comment_id"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request(
                                "/rest/v1/comments?id=eq.$commentId",
                                "DELETE", token, null, "return=minimal"
                            )
                        }
                        if (r.status in 200..299) {
                            call.respondText("", ContentType.Application.Json, HttpStatusCode.NoContent)
                        } else {
                            call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                        }
                    }
                }
                put("/media/{mediaId}/reactions") {
                    authenticated(call) { token, uid ->
                        val mediaId = call.parameters["mediaId"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_media_id"))
                            return@authenticated
                        }
                        val requestBody = call.receiveBoundedText(16_384)
                        if (requestBody == null) {
                            call.respondJson(HttpStatusCode.PayloadTooLarge, JSONObject().put("error", "request_body_too_large"))
                            return@authenticated
                        }
                        val input = jsonObject(requestBody)
                        val reaction = input?.optString("reaction_type", "").orEmpty()
                        if (reaction !in setOf("boom", "boomer")) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "reaction_type_must_be_boom_or_boomer"))
                            return@authenticated
                        }
                        val payload = JSONObject().put("user_id", uid).put("media_id", mediaId).put("reaction_type", reaction)
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/reactions?on_conflict=user_id,media_id,reaction_type", "POST", token, payload.toString(), "resolution=merge-duplicates,return=minimal")
                        }
                        if (r.status in 200..299) call.respondText("", ContentType.Application.Json, HttpStatusCode.NoContent)
                        else call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
                delete("/media/{mediaId}/reactions/{reactionType}") {
                    authenticated(call) { token, _ ->
                        val mediaId = call.parameters["mediaId"]
                        val reaction = call.parameters["reactionType"]
                        if (runCatching { UUID.fromString(mediaId) }.isFailure || reaction !in setOf("boom", "boomer")) {
                            call.respondJson(HttpStatusCode.BadRequest, JSONObject().put("error", "invalid_reaction_request"))
                            return@authenticated
                        }
                        val r = withContext(Dispatchers.IO) {
                            gateway.request("/rest/v1/reactions?media_id=eq.$mediaId&reaction_type=eq.$reaction", "DELETE", token, null, "return=minimal")
                        }
                        if (r.status in 200..299) call.respondText("", ContentType.Application.Json, HttpStatusCode.NoContent)
                        else call.respondText(r.body, ContentType.Application.Json, HttpStatusCode.fromValue(r.status))
                    }
                }
            }
        }
    }.start(wait = true)
}
