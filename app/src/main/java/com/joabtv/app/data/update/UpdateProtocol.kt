// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.update

import org.json.JSONArray
import org.json.JSONObject

data class AppRelease(
    val version: String,
    val assetId: Long,
    val url: String,
    val page: String,
    val size: Long,
    val sha256: String,
    val notes: String,
)

private val versionPattern = Regex("(0|[1-9]\\d{0,7})\\.(0|[1-9]\\d{0,7})\\.(0|[1-9]\\d{0,7})(?:-([0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*))?(?:\\+[0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*)?")

internal fun compareAppVersions(a: String, b: String): Int {
    val leftMatch = versionPattern.matchEntire(a)
    val rightMatch = versionPattern.matchEntire(b)
    require(leftMatch != null && rightMatch != null && a.length <= 100 && b.length <= 100) { "Versão inválida" }
    require((leftMatch.groupValues[4].split('.') + rightMatch.groupValues[4].split('.'))
        .none { it.all(Char::isDigit) && it.length > 1 && it.startsWith('0') }) { "Versão inválida" }
    val left = (1..3).map { leftMatch.groupValues[it].toInt() }
    val right = (1..3).map { rightMatch.groupValues[it].toInt() }
    for (i in 0..2) if (left[i] != right[i]) return left[i].compareTo(right[i])
    val preA = leftMatch.groupValues[4]
    val preB = rightMatch.groupValues[4]
    if (preA.isEmpty() || preB.isEmpty()) return when {
        preA == preB -> 0
        preA.isEmpty() -> 1
        else -> -1
    }
    val idsA = preA.split('.')
    val idsB = preB.split('.')
    for (i in 0 until minOf(idsA.size, idsB.size)) {
        val x = idsA[i]; val y = idsB[i]
        val numericX = x.all(Char::isDigit); val numericY = y.all(Char::isDigit)
        val comparison = when {
            numericX && numericY -> if (x.length != y.length) x.length.compareTo(y.length) else x.compareTo(y)
            numericX != numericY -> if (numericX) -1 else 1
            else -> x.compareTo(y)
        }
        if (comparison != 0) return comparison
    }
    return idsA.size.compareTo(idsB.size)
}

internal fun selectAndroidRelease(releases: JSONArray, current: String, repository: String): AppRelease? {
    require(repository.matches(Regex("[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9_.-]{1,100}")))
    var selected: AppRelease? = null
    val encoder = { value: String -> java.net.URLEncoder.encode(value, "UTF-8").replace("+", "%20") }
    for (i in 0 until releases.length()) {
        val release = releases.optJSONObject(i) ?: continue
        if (release.optBoolean("draft") || release.optBoolean("prerelease")) continue
        val tag = release.optString("tag_name")
        if (tag.isBlank() || tag.length > 200) continue
        val assets = release.optJSONArray("assets") ?: continue
        for (j in 0 until assets.length()) {
            val asset = assets.optJSONObject(j) ?: continue
            if (asset.optString("state") != "uploaded") continue
            val name = asset.optString("name")
            // Canal estável universal Android. Não selecionar private-test/debug, desktop ou APKs do upstream.
            val version = Regex("NARVISION-v((?:0|[1-9]\\d{0,7})\\.(?:0|[1-9]\\d{0,7})\\.(?:0|[1-9]\\d{0,7}))\\.apk")
                .matchEntire(name)?.groupValues?.get(1) ?: continue
            if (compareAppVersions(version, current) <= 0 || selected?.let { compareAppVersions(version, it.version) <= 0 } == true) continue
            val size = asset.optLong("size")
            val id = asset.optLong("id")
            if (size !in 1..300L * 1024 * 1024 || id <= 0) continue
            val url = "https://github.com/$repository/releases/download/${encoder(tag)}/$name"
            if (asset.optString("browser_download_url") != url) continue
            selected = AppRelease(version, id, url, "https://github.com/$repository/releases/tag/${encoder(tag)}", size,
                asset.optString("digest").takeIf { it.matches(Regex("sha256:[a-fA-F0-9]{64}")) }?.substring(7)?.lowercase().orEmpty(),
                release.optString("body").takeUnless { it == "null" }.orEmpty().take(3000))
        }
    }
    return selected
}

/** Intervalo mínimo entre duas consultas automáticas ao GitHub. A versão em cache já aparece sozinha quando o app abre. */
internal const val AUTO_CHECK_INTERVAL_MS = 15 * 60_000L

/** A consulta automática está vencida. Relógio que voltou para trás conta como vencida. */
internal fun autoCheckDue(lastCheckedMs: Long, nowMs: Long, intervalMs: Long = AUTO_CHECK_INTERVAL_MS): Boolean =
    lastCheckedMs <= 0 || nowMs < lastCheckedMs || nowMs - lastCheckedMs >= intervalMs

/** De onde continuar um download interrompido. Parcial vazio, igual ou maior que o arquivo esperado recomeça do zero. */
internal fun resumeOffset(partialBytes: Long, expectedSize: Long): Long = if (partialBytes in 1 until expectedSize) partialBytes else 0L

/** Notas da Release para o aviso. Corta perto do limite e na quebra de linha ou de frase, para a janela não virar um muro de texto. */
internal fun releaseNotesPreview(notes: String, maxChars: Int = 700): String {
    val text = notes.replace("\r\n", "\n").trim()
    if (text.length <= maxChars) return text
    val head = text.take(maxChars)
    val end = head.lastIndexOfAny(charArrayOf('\n', '.')).takeIf { it >= maxChars / 2 } ?: head.lastIndexOf(' ').takeIf { it >= maxChars / 2 } ?: maxChars
    return head.take(end + if (head.getOrNull(end) == '.') 1 else 0).trimEnd() + "…"
}

internal fun AppRelease.toJson() = JSONObject().put("version", version).put("assetId", assetId).put("url", url)
    .put("page", page).put("size", size).put("sha256", sha256).put("notes", notes)

internal fun cachedAppRelease(text: String, current: String, repository: String): AppRelease? = runCatching {
    val item = JSONObject(text)
    val prefix = "https://github.com/$repository/releases/tag/"
    require(item.getString("page").startsWith(prefix))
    val tag = java.net.URLDecoder.decode(item.getString("page").removePrefix(prefix), "UTF-8")
    selectAndroidRelease(JSONArray().put(JSONObject().put("tag_name", tag).put("body", item.optString("notes"))
        .put("assets", JSONArray().put(JSONObject().put("name", item.getString("url").substringAfterLast('/'))
            .put("id", item.getLong("assetId")).put("size", item.getLong("size")).put("state", "uploaded")
            .put("browser_download_url", item.getString("url")).put("digest", "sha256:" + item.optString("sha256"))))), current, repository)
}.getOrNull()
