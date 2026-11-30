package mastodon4j.api.entity

/**
 * ステータス投稿時に添付するアンケートの指定(リクエスト用)
 *
 * POST /api/v1/statuses の `poll[...]` パラメータに対応する。
 * メディア添付(media_ids)とは同時に指定できない(サーバー側でエラーになる)。
 *
 * @param options 選択肢(2個以上。上限数・1選択肢あたりの文字数はインスタンスの configuration.polls に従う)
 * @param expiresIn 締め切りまでの秒数
 * @param multiple 複数選択を許可するか
 * @param hideTotals 締め切りまで投票数を隠すか
 */
data class PollParameter(
    val options: List<String>,
    val expiresIn: Int,
    val multiple: Boolean? = null,
    val hideTotals: Boolean? = null,
)
