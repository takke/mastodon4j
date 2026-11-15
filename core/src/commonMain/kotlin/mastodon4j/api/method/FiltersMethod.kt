package mastodon4j.api.method

import androidx.annotation.CheckResult
import mastodon4j.MastodonClient
import mastodon4j.MastodonRequest
import mastodon4j.Parameter
import mastodon4j.api.entity.Filter
import mastodon4j.api.entity.FilterKeyword
import mastodon4j.api.entity.FilterStatus

/**
 * フィルター (Filters v2) に関するAPIメソッドクラス
 *
 * Mastodon 4.0+ / fedibird.com (fedibird_capabilities の filter_v2) で利用できる
 *
 * See more https://docs.joinmastodon.org/methods/filters/
 */
class FiltersMethod(private val client: MastodonClient) {

    /**
     * フィルター作成・更新時に同時に送るキーワード (keywords_attributes の1要素)
     *
     * @param keyword キーワード
     * @param wholeWord 単語全体にマッチ (日本語では効かないため既定は false)
     * @param id 既存キーワードを更新・削除する場合のキーワードID (新規追加なら null)
     * @param destroy true なら id のキーワードを削除する
     */
    data class KeywordAttribute(
        val keyword: String? = null,
        val wholeWord: Boolean? = null,
        val id: String? = null,
        val destroy: Boolean = false,
    )

    /**
     * フィルター一覧を取得
     * GET /api/v2/filters
     */
    fun getFilters(): MastodonRequest<List<Filter>> {
        return client.createListGetRequest<Filter>("/api/v2/filters")
    }

    /**
     * 指定されたIDのフィルターを取得
     * GET /api/v2/filters/:id
     */
    fun getFilter(filterId: String): MastodonRequest<Filter> {
        return client.createGetRequest<Filter>("/api/v2/filters/$filterId")
    }

    /**
     * フィルターを作成
     * POST /api/v2/filters
     *
     * @param title フィルター名
     * @param contexts 適用先 (1つ以上必須)
     * @param filterAction warn / hide / blur (未指定時はサーバー側で warn)
     * @param expiresIn 有効期限までの秒数 (未指定なら無期限)
     * @param keywords 同時に登録するキーワード
     */
    @CheckResult
    fun createFilter(
        title: String,
        contexts: List<Filter.Context>,
        filterAction: Filter.Action? = null,
        expiresIn: Long? = null,
        keywords: List<KeywordAttribute>? = null,
    ): MastodonRequest<Filter> {
        val params = Parameter().apply {
            append("title", title)
            append("context", contexts.map { it.value })
            filterAction?.let { append("filter_action", it.value) }
            expiresIn?.let { append("expires_in", it) }
            keywords?.let { appendKeywordAttributes(it) }
        }
        return client.createPostRequest<Filter>("/api/v2/filters", params)
    }

    /**
     * フィルターを更新
     * PUT /api/v2/filters/:id
     *
     * null の項目は変更しない
     *
     * @param expiresIn 有効期限までの秒数
     * @param clearExpiration true なら無期限にする (expires_in を空で送る。expiresIn より優先)
     * @param keywords 追加・更新・削除するキーワード (id 付きは更新、id + destroy は削除、id なしは追加)
     */
    @CheckResult
    fun updateFilter(
        filterId: String,
        title: String? = null,
        contexts: List<Filter.Context>? = null,
        filterAction: Filter.Action? = null,
        expiresIn: Long? = null,
        clearExpiration: Boolean = false,
        keywords: List<KeywordAttribute>? = null,
    ): MastodonRequest<Filter> {
        val params = Parameter().apply {
            title?.let { append("title", it) }
            contexts?.let { append("context", it.map { context -> context.value }) }
            filterAction?.let { append("filter_action", it.value) }
            if (clearExpiration) {
                append("expires_in", "")
            } else {
                expiresIn?.let { append("expires_in", it) }
            }
            keywords?.let { appendKeywordAttributes(it) }
        }
        return client.createPutRequest<Filter>("/api/v2/filters/$filterId", params)
    }

    /**
     * フィルターを削除
     * DELETE /api/v2/filters/:id
     */
    @CheckResult
    fun deleteFilter(filterId: String): MastodonRequest<Unit> {
        return client.createDeleteRequest<Unit>("/api/v2/filters/$filterId")
    }

    /**
     * フィルターのキーワード一覧を取得
     * GET /api/v2/filters/:filter_id/keywords
     */
    fun getKeywords(filterId: String): MastodonRequest<List<FilterKeyword>> {
        return client.createListGetRequest<FilterKeyword>("/api/v2/filters/$filterId/keywords")
    }

    /**
     * フィルターにキーワードを追加
     * POST /api/v2/filters/:filter_id/keywords
     */
    @CheckResult
    fun addKeyword(filterId: String, keyword: String, wholeWord: Boolean? = null): MastodonRequest<FilterKeyword> {
        val params = Parameter().apply {
            append("keyword", keyword)
            wholeWord?.let { append("whole_word", it) }
        }
        return client.createPostRequest<FilterKeyword>("/api/v2/filters/$filterId/keywords", params)
    }

    /**
     * キーワードを取得
     * GET /api/v2/filters/keywords/:id
     */
    fun getKeyword(keywordId: String): MastodonRequest<FilterKeyword> {
        return client.createGetRequest<FilterKeyword>("/api/v2/filters/keywords/$keywordId")
    }

    /**
     * キーワードを更新
     * PUT /api/v2/filters/keywords/:id
     */
    @CheckResult
    fun updateKeyword(keywordId: String, keyword: String, wholeWord: Boolean? = null): MastodonRequest<FilterKeyword> {
        val params = Parameter().apply {
            append("keyword", keyword)
            wholeWord?.let { append("whole_word", it) }
        }
        return client.createPutRequest<FilterKeyword>("/api/v2/filters/keywords/$keywordId", params)
    }

    /**
     * キーワードを削除
     * DELETE /api/v2/filters/keywords/:id
     */
    @CheckResult
    fun deleteKeyword(keywordId: String): MastodonRequest<Unit> {
        return client.createDeleteRequest<Unit>("/api/v2/filters/keywords/$keywordId")
    }

    /**
     * フィルター対象として登録された投稿の一覧を取得
     * GET /api/v2/filters/:filter_id/statuses
     */
    fun getFilterStatuses(filterId: String): MastodonRequest<List<FilterStatus>> {
        return client.createListGetRequest<FilterStatus>("/api/v2/filters/$filterId/statuses")
    }

    /**
     * 投稿をフィルター対象に追加 (「この投稿をフィルター」)
     * POST /api/v2/filters/:filter_id/statuses
     *
     * 登録済みの投稿を指定すると 422 になる
     */
    @CheckResult
    fun addFilterStatus(filterId: String, statusId: String): MastodonRequest<FilterStatus> {
        val params = Parameter().apply {
            append("status_id", statusId)
        }
        return client.createPostRequest<FilterStatus>("/api/v2/filters/$filterId/statuses", params)
    }

    /**
     * フィルター対象の投稿を取得
     * GET /api/v2/filters/statuses/:id
     *
     * @param filterStatusId FilterStatus の id (投稿IDではない)
     */
    fun getFilterStatus(filterStatusId: String): MastodonRequest<FilterStatus> {
        return client.createGetRequest<FilterStatus>("/api/v2/filters/statuses/$filterStatusId")
    }

    /**
     * 投稿をフィルター対象から外す
     * DELETE /api/v2/filters/statuses/:id
     *
     * @param filterStatusId FilterStatus の id (投稿IDではない)
     */
    @CheckResult
    fun deleteFilterStatus(filterStatusId: String): MastodonRequest<Unit> {
        return client.createDeleteRequest<Unit>("/api/v2/filters/statuses/$filterStatusId")
    }

    /**
     * keywords_attributes を添字付き (keywords_attributes[0][keyword]=...) で追加する
     *
     * 添字なしの keywords_attributes[][keyword] 形式は「同じキーが再登場したら次の要素」と解釈されるため、
     * 要素ごとに持つキーが違う (追加は keyword のみ、削除は id + _destroy) と隣の要素に混ざってしまう
     */
    private fun Parameter.appendKeywordAttributes(keywords: List<KeywordAttribute>) {
        keywords.forEachIndexed { index, attribute ->
            val prefix = "keywords_attributes[$index]"
            attribute.id?.let { append("$prefix[id]", it) }
            attribute.keyword?.let { append("$prefix[keyword]", it) }
            attribute.wholeWord?.let { append("$prefix[whole_word]", it) }
            if (attribute.destroy) {
                append("$prefix[_destroy]", true)
            }
        }
    }
}
