package mastodon4j.api.entity

import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AnnouncementTest {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    @Test
    fun parseReactionsAllowedFalse() {
        // Mastodon 5.0 以降でリアクションが無効なお知らせ
        val jsonString = """
        {
            "id": "8",
            "content": "<p>メンテナンスのお知らせ</p>",
            "published_at": "2026-12-01T00:00:00.000Z",
            "updated_at": "2026-12-01T00:00:00.000Z",
            "reactions": [],
            "reactions_allowed": false
        }
        """.trimIndent()

        val announcement = json.decodeFromString<Announcement>(jsonString)
        assertFalse(announcement.reactionsAllowed)
    }

    @Test
    fun parseReactionsAllowedMissing() {
        // 5.0 より前のサーバーは reactions_allowed を返さない → 付けられるものとして扱う
        val jsonString = """
        {
            "id": "8",
            "content": "<p>メンテナンスのお知らせ</p>",
            "published_at": "2026-12-01T00:00:00.000Z",
            "updated_at": "2026-12-01T00:00:00.000Z",
            "reactions": []
        }
        """.trimIndent()

        val announcement = json.decodeFromString<Announcement>(jsonString)
        assertTrue(announcement.reactionsAllowed)
    }
}
