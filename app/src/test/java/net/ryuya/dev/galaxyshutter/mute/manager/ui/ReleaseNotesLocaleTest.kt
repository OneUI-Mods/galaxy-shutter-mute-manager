package net.ryuya.dev.galaxyshutter.mute.manager.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseNotesLocaleTest {
    @Test fun bilingualNotesShowOnlySelectedLanguage() {
        val body = "## 日本語\n日本語の説明。\n\n## English\nEnglish description."
        assertEquals("日本語の説明。", releaseNotesForLocale(body, "ja"))
        assertEquals("English description.", releaseNotesForLocale(body, "en"))
    }

    @Test fun notesWithoutLanguageSectionsRemainVisible() {
        assertEquals("Maintenance update", releaseNotesForLocale("  Maintenance update  ", "ja"))
    }

    @Test fun releaseChangesHeadingsShowOnlySelectedLanguage() {
        val body = "## 変更点\n\n- 日本語の説明。\n\n## Changes\n\n- English description."
        assertEquals("- 日本語の説明。", releaseNotesForLocale(body, "ja"))
        assertEquals("- English description.", releaseNotesForLocale(body, "en"))
    }

    @Test fun multilingualNotesShowOnlySelectedLanguage() {
        val body = "## 日本語\n説明\n## English\nDescription\n## 简体中文\n说明\n## 한국어\n설명"
        assertEquals("説明", releaseNotesForLocale(body, "ja"))
        assertEquals("Description", releaseNotesForLocale(body, "en"))
        assertEquals("说明", releaseNotesForLocale(body, "zh"))
        assertEquals("설명", releaseNotesForLocale(body, "ko"))
    }

    @Test fun recognizesChineseAndKoreanHeadingVariants() {
        for (heading in listOf("中文", "更新内容", "更新日志")) {
            val body = "## Changes\n- Fix\n## $heading\n- 修复\n## 변경 사항\n- 수정"
            assertEquals(heading, "- 修复", releaseNotesForLocale(body, "zh"))
        }
        for (heading in listOf("변경 사항", "변경사항")) {
            val body = "## Changes\n- Fix\n## $heading\n- 수정\n## 更新日志\n- 修复"
            assertEquals(heading, "- 수정", releaseNotesForLocale(body, "ko"))
        }
    }

    @Test fun missingChineseOrKoreanFallsBackToEnglishBeforeFirstSection() {
        for (heading in listOf("English", "Changes")) {
            val body = "## 日本語\n説明\n## $heading\nDescription"
            assertEquals("Description", releaseNotesForLocale(body, "zh"))
            assertEquals("Description", releaseNotesForLocale(body, "ko"))
        }
    }

    @Test fun missingPreferredLanguageAndEnglishFallsBackToFirstSection() {
        assertEquals("설명", releaseNotesForLocale("## 한국어\n설명\n## 日本語\n説明", "zh"))
        assertEquals("说明", releaseNotesForLocale("## 中文\n说明\n## 日本語\n説明", "ko"))
    }

    @Test fun recognizesAdditionalSixLocaleHeadings() {
        val body = """
            ## English
            English notes
            ## 繁體中文
            繁體說明
            ## Русский
            Русское описание
            ## Português (Brasil)
            Descrição em português
            ## Bahasa Indonesia
            Catatan bahasa Indonesia
            ## Türkçe
            Türkçe açıklama
            ## Español
            Descripción en español
        """.trimIndent()
        assertEquals("繁體說明", releaseNotesForLocale(body, "zh-TW"))
        assertEquals("Русское описание", releaseNotesForLocale(body, "ru"))
        assertEquals("Descrição em português", releaseNotesForLocale(body, "pt"))
        assertEquals("Descrição em português", releaseNotesForLocale(body, "pt-BR"))
        assertEquals("Catatan bahasa Indonesia", releaseNotesForLocale(body, "id"))
        assertEquals("Catatan bahasa Indonesia", releaseNotesForLocale(body, "in"))
        assertEquals("Türkçe açıklama", releaseNotesForLocale(body, "tr"))
        assertEquals("Descripción en español", releaseNotesForLocale(body, "es"))
    }
}
