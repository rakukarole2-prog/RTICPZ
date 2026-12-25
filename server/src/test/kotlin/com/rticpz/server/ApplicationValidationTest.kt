package com.rticpz.server

import org.json.JSONArray
import org.json.JSONObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ApplicationValidationTest {
    @Test fun profileRequiresAtLeastOneEditableField() {
        assertNull(safeProfilePayload(JSONObject(), "00000000-0000-0000-0000-000000000001"))
    }

    @Test fun profileBindsAuthenticatedUserIdInsteadOfClientValue() {
        val result = safeProfilePayload(JSONObject().put("user_id", "attacker").put("display_name", "Creator"), "00000000-0000-0000-0000-000000000001")
        assertNotNull(result)
        assertEquals("00000000-0000-0000-0000-000000000001", result.getString("user_id"))
        assertFalse(result.has("ignored"))
    }

    @Test fun profileAcceptsValidDisplayNameAndBio() {
        val result = safeProfilePayload(JSONObject().put("display_name", "RTICPZ Creator").put("bio", "Hello"), "u")
        assertNotNull(result)
        assertEquals("RTICPZ Creator", result.getString("display_name"))
        assertEquals("Hello", result.getString("bio"))
    }

    @Test fun profileRejectsBlankDisplayName() {
        assertNull(safeProfilePayload(JSONObject().put("display_name", "  "), "u"))
    }

    @Test fun profileRejectsDisplayNameOver80Characters() {
        assertNull(safeProfilePayload(JSONObject().put("display_name", "x".repeat(81)), "u"))
    }

    @Test fun profileAcceptsDisplayNameAt80Characters() {
        assertNotNull(safeProfilePayload(JSONObject().put("display_name", "x".repeat(80)), "u"))
    }

    @Test fun profileRejectsBioOver1000Characters() {
        assertNull(safeProfilePayload(JSONObject().put("bio", "x".repeat(1001)), "u"))
    }

    @Test fun profileAcceptsBioAt1000Characters() {
        assertNotNull(safeProfilePayload(JSONObject().put("bio", "x".repeat(1000)), "u"))
    }

    @Test fun profileAcceptsOnlyPublicOrPrivateVisibility() {
        assertNotNull(safeProfilePayload(JSONObject().put("visibility", "public"), "u"))
        assertNotNull(safeProfilePayload(JSONObject().put("visibility", "private"), "u"))
        assertNull(safeProfilePayload(JSONObject().put("visibility", "everyone"), "u"))
    }

    @Test fun profileRejectsNonBooleanFlags() {
        listOf("discoverable", "creator_mode", "creator_badge_visible").forEach {
            assertNull(safeProfilePayload(JSONObject().put(it, "true"), "u"), it)
        }
    }

    @Test fun profileAcceptsBooleanFlags() {
        val result = safeProfilePayload(JSONObject().put("discoverable", true).put("creator_mode", false).put("creator_badge_visible", true), "u")
        assertNotNull(result)
        assertTrue(result.getBoolean("discoverable"))
        assertFalse(result.getBoolean("creator_mode"))
    }

    @Test fun profileRejectsNonArrayLinks() {
        assertNull(safeProfilePayload(JSONObject().put("links", "https://example.com"), "u"))
    }

    @Test fun profileAcceptsTenLinksAndRejectsEleven() {
        assertNotNull(safeProfilePayload(JSONObject().put("links", JSONArray((0 until 10).map { "https://example.com/$it" })), "u"))
        assertNull(safeProfilePayload(JSONObject().put("links", JSONArray((0 until 11).map { "https://example.com/$it" })), "u"))
    }

    @Test fun settingsRequiresAtLeastOneEditableField() {
        assertNull(safeSettingsPayload(JSONObject(), "u"))
    }

    @Test fun settingsAcceptsSupportedLanguages() {
        assertNotNull(safeSettingsPayload(JSONObject().put("language", "en"), "u"))
        assertNotNull(safeSettingsPayload(JSONObject().put("language", "hi"), "u"))
        assertNull(safeSettingsPayload(JSONObject().put("language", "fr"), "u"))
    }

    @Test fun settingsAcceptsSupportedThemes() {
        listOf("system", "light", "dark").forEach { assertNotNull(safeSettingsPayload(JSONObject().put("theme", it), "u")) }
        assertNull(safeSettingsPayload(JSONObject().put("theme", "neon"), "u"))
    }

    @Test fun settingsRejectsNonBooleanToggles() {
        listOf("reduce_motion", "high_contrast", "data_saver", "autoplay", "captions_default", "download_wifi_only").forEach {
            assertNull(safeSettingsPayload(JSONObject().put(it, "yes"), "u"), it)
        }
    }

    @Test fun settingsAcceptsBooleanToggles() {
        val result = safeSettingsPayload(JSONObject().put("data_saver", true).put("autoplay", false), "u")
        assertNotNull(result)
        assertTrue(result.getBoolean("data_saver"))
        assertFalse(result.getBoolean("autoplay"))
    }

    @Test fun settingsAcceptsTextScaleWithinRange() {
        assertNotNull(safeSettingsPayload(JSONObject().put("text_scale", 0.8), "u"))
        assertNotNull(safeSettingsPayload(JSONObject().put("text_scale", 1.5), "u"))
    }

    @Test fun settingsRejectsTextScaleOutsideRangeAndNonFiniteValues() {
        listOf(-1.0, 0.79, 1.51).forEach {
            assertNull(safeSettingsPayload(JSONObject().put("text_scale", it), "u"))
        }
    }

    @Test fun settingsAcceptsPlaybackSpeedWithinRange() {
        assertNotNull(safeSettingsPayload(JSONObject().put("playback_speed", 0.25), "u"))
        assertNotNull(safeSettingsPayload(JSONObject().put("playback_speed", 3.0), "u"))
    }

    @Test fun settingsRejectsPlaybackSpeedOutsideRange() {
        listOf(0.24, 3.01, -1.0).forEach {
            assertNull(safeSettingsPayload(JSONObject().put("playback_speed", it), "u"))
        }
    }

    @Test fun settingsRequiresObjectPreferences() {
        listOf("notification_preferences", "privacy_preferences").forEach {
            assertNull(safeSettingsPayload(JSONObject().put(it, "not-json-object"), "u"), it)
        }
    }

    @Test fun settingsAcceptsPreferenceObjects() {
        val result = safeSettingsPayload(JSONObject().put("privacy_preferences", JSONObject().put("profile", "private")), "u")
        assertNotNull(result)
        assertEquals("private", result.getJSONObject("privacy_preferences").getString("profile"))
    }

    @Test fun settingsRejectsPreferenceObjectsOverFortyFields() {
        val tooMany = JSONObject()
        repeat(41) { tooMany.put("key$it", it) }
        assertNull(safeSettingsPayload(JSONObject().put("notification_preferences", tooMany), "u"))
    }

    @Test fun settingsBindsAuthenticatedUserId() {
        val result = safeSettingsPayload(JSONObject().put("user_id", "attacker").put("language", "hi"), "verified-user")
        assertNotNull(result)
        assertEquals("verified-user", result.getString("user_id"))
    }
    @Test fun profileAcceptsEmptyLinksArray() { assertNotNull(safeProfilePayload(JSONObject().put("links", JSONArray()), "u")) }
    @Test fun profileAcceptsSingleLinkEntry() { assertNotNull(safeProfilePayload(JSONObject().put("links", JSONArray().put("https://example.com")), "u")) }
    @Test fun profileRejectsNullLinks() { assertNull(safeProfilePayload(JSONObject().put("links", JSONObject.NULL), "u")) }
    @Test fun profileRejectsObjectInsteadOfLinksArray() { assertNull(safeProfilePayload(JSONObject().put("links", JSONObject().put("url", "https://example.com")), "u")) }
    @Test fun profileTrimsDisplayNameBeforeSaving() { val result = safeProfilePayload(JSONObject().put("display_name", "  Creator  "), "u"); assertNotNull(result); assertEquals("Creator", result.getString("display_name")) }
    @Test fun profileAllowsEmptyBio() { assertNotNull(safeProfilePayload(JSONObject().put("bio", ""), "u")) }
    @Test fun profileVisibilityIsCaseSensitive() { assertNull(safeProfilePayload(JSONObject().put("visibility", "PUBLIC"), "u")) }
    @Test fun profileDoesNotCopyUntrustedExtraProperties() { val result = safeProfilePayload(JSONObject().put("display_name", "Creator").put("role", "admin").put("is_admin", true), "u"); assertNotNull(result); assertFalse(result.has("role")); assertFalse(result.has("is_admin")) }
    @Test fun settingsAcceptsEmptyNotificationPreferences() { assertNotNull(safeSettingsPayload(JSONObject().put("notification_preferences", JSONObject()), "u")) }
    @Test fun settingsAcceptsEmptyPrivacyPreferences() { assertNotNull(safeSettingsPayload(JSONObject().put("privacy_preferences", JSONObject()), "u")) }
    @Test fun settingsAcceptsExactlyFortyPreferenceFields() { val prefs = JSONObject(); repeat(40) { prefs.put("key$it", it) }; assertNotNull(safeSettingsPayload(JSONObject().put("notification_preferences", prefs), "u")) }
    @Test fun settingsRejectsUppercaseLanguageCode() { assertNull(safeSettingsPayload(JSONObject().put("language", "EN"), "u")) }
    @Test fun settingsRejectsUppercaseThemeName() { assertNull(safeSettingsPayload(JSONObject().put("theme", "DARK"), "u")) }
    @Test fun settingsAcceptsDefaultTextScale() { val result = safeSettingsPayload(JSONObject().put("text_scale", 1.0), "u"); assertNotNull(result); assertEquals(1.0, result.getDouble("text_scale")) }
    @Test fun settingsAcceptsDefaultPlaybackSpeed() { val result = safeSettingsPayload(JSONObject().put("playback_speed", 1.0), "u"); assertNotNull(result); assertEquals(1.0, result.getDouble("playback_speed")) }
    @Test fun settingsAcceptsAllSixBooleanPreferencesIndividually() { listOf("reduce_motion", "high_contrast", "data_saver", "autoplay", "captions_default", "download_wifi_only").forEach { assertNotNull(safeSettingsPayload(JSONObject().put(it, true), "u"), it) } }
    @Test fun settingsRejectsNumericTextScale() { assertNull(safeSettingsPayload(JSONObject().put("text_scale", "1.2"), "u")) }
    @Test fun settingsRejectsBooleanTextScale() { assertNull(safeSettingsPayload(JSONObject().put("text_scale", true), "u")) }
    @Test fun settingsRejectsNumericTextPlaybackSpeed() { assertNull(safeSettingsPayload(JSONObject().put("playback_speed", "1.5"), "u")) }
    @Test fun settingsRejectsBooleanPlaybackSpeed() { assertNull(safeSettingsPayload(JSONObject().put("playback_speed", false), "u")) }
    @Test fun settingsRejectsNullTextScale() { assertNull(safeSettingsPayload(JSONObject().put("text_scale", JSONObject.NULL), "u")) }
    @Test fun settingsRejectsNullPlaybackSpeed() { assertNull(safeSettingsPayload(JSONObject().put("playback_speed", JSONObject.NULL), "u")) }
    @Test fun settingsDoesNotCopyUntrustedRoleFields() { val result = safeSettingsPayload(JSONObject().put("language", "en").put("role", "admin").put("is_admin", true), "u"); assertNotNull(result); assertFalse(result.has("role")); assertFalse(result.has("is_admin")) }
    @Test fun settingsRejectsPayloadWhenAnyKnownFieldIsInvalid() { assertNull(safeSettingsPayload(JSONObject().put("language", "en").put("autoplay", "yes"), "u")) }
    @Test fun profileRejectsNumericDisplayName() { assertNull(safeProfilePayload(JSONObject().put("display_name", 42), "u")) }
    @Test fun profileRejectsNumericBio() { assertNull(safeProfilePayload(JSONObject().put("bio", 42), "u")) }
    @Test fun profileRejectsBooleanVisibility() { assertNull(safeProfilePayload(JSONObject().put("visibility", true), "u")) }
    @Test fun profileRejectsBlankLink() { assertNull(safeProfilePayload(JSONObject().put("links", JSONArray().put(" ")), "u")) }
    @Test fun profileRejectsLinkLongerThan2048Characters() { assertNull(safeProfilePayload(JSONObject().put("links", JSONArray().put("x".repeat(2049))), "u")) }
    @Test fun profileAcceptsLinkAt2048Characters() { assertNotNull(safeProfilePayload(JSONObject().put("links", JSONArray().put("x".repeat(2048))), "u")) }
    @Test fun profileRejectsNonStringLink() { assertNull(safeProfilePayload(JSONObject().put("links", JSONArray().put(7)), "u")) }
    @Test fun settingsRejectsNumericLanguage() { assertNull(safeSettingsPayload(JSONObject().put("language", 1), "u")) }
    @Test fun settingsRejectsBooleanTheme() { assertNull(safeSettingsPayload(JSONObject().put("theme", true), "u")) }
    @Test fun settingsRejectsNullLanguage() { assertNull(safeSettingsPayload(JSONObject().put("language", JSONObject.NULL), "u")) }
    @Test fun settingsRejectsNullTheme() { assertNull(safeSettingsPayload(JSONObject().put("theme", JSONObject.NULL), "u")) }
}
