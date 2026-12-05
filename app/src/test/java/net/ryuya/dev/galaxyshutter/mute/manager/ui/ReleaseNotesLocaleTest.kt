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
}
