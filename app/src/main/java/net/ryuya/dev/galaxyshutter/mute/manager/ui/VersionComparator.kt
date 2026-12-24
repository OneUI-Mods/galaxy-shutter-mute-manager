package net.ryuya.dev.galaxyshutter.mute.manager.ui

import java.math.BigInteger

private val VersionPrefix = Regex("^[vV]")
private val PreReleaseIdentifier = Regex("[0-9A-Za-z-]+")

internal data class SemVer(
    val core: List<BigInteger>,
    val preRelease: List<String>
) : Comparable<SemVer> {
    override fun compareTo(other: SemVer): Int {
        // 既存のタグに合わせて、1.2 と 1.2.0 のような末尾のゼロの省略を許容する。
        for (i in 0 until maxOf(core.size, other.core.size)) {
            val left = core.getOrElse(i) { BigInteger.ZERO }
            val right = other.core.getOrElse(i) { BigInteger.ZERO }
            val result = left.compareTo(right)
            if (result != 0) return result
        }

        if (preRelease.isEmpty() && other.preRelease.isEmpty()) return 0
        if (preRelease.isEmpty()) return 1
        if (other.preRelease.isEmpty()) return -1

        for (i in 0 until minOf(preRelease.size, other.preRelease.size)) {
            val result = compareIdentifiers(preRelease[i], other.preRelease[i])
            if (result != 0) return result
        }
        return preRelease.size.compareTo(other.preRelease.size)
    }
}

private fun String.isAsciiNumber(): Boolean = isNotEmpty() && all { it in '0'..'9' }

private fun compareIdentifiers(left: String, right: String): Int {
    val leftNumeric = left.isAsciiNumber()
    val rightNumeric = right.isAsciiNumber()
    return when {
        leftNumeric && rightNumeric -> left.toBigInteger().compareTo(right.toBigInteger())
        leftNumeric -> -1
        rightNumeric -> 1
        else -> left.compareTo(right)
    }
}

internal fun parseSemVer(raw: String): SemVer? {
    // メタデータ内のハイフンをプレリリースの区切りと誤認しないよう、先に取り除く。
    val version = raw.trim().replaceFirst(VersionPrefix, "").substringBefore('+')
    val separator = version.indexOf('-')
    val coreText = if (separator < 0) version else version.substring(0, separator)
    val core = coreText.split('.').map { part ->
        if (!part.isAsciiNumber()) return null
        part.toBigInteger()
    }
    val preRelease = if (separator < 0) emptyList() else version.substring(separator + 1).split('.')
    if (preRelease.any { !PreReleaseIdentifier.matches(it) }) return null
    return SemVer(core, preRelease)
}

internal fun isVersionUpToDate(installedVersion: String?, latestTagName: String?): Boolean {
    // 比較できない場合は更新ボタンを無効にしない。
    if (installedVersion == null || latestTagName == null) return false
    val installed = parseSemVer(installedVersion) ?: return false
    val latest = parseSemVer(latestTagName) ?: return false
    return installed >= latest
}
