package com.example

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AsmaUlHusnaRepository
import com.example.data.model.AthkarRepository
import com.example.data.model.AthkarType
import com.example.ui.screens.heatmapTierColor
import com.example.ui.screens.heatmapTierForCount
import com.example.ui.theme.AppThemeStyle
import com.example.util.AudioHapticManager
import com.example.util.SoundEffectType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppLaunchRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun audioHapticManager_generatesValidWavAndPlaysAllSoundEffects() {
        val manager = AudioHapticManager(ApplicationProvider.getApplicationContext())
        val pcm = manager.synthesizeMultiModalBead(
            f1 = 680.0,
            f2 = 1260.0,
            f3 = 2120.0,
            decay1 = 36.0,
            decay2 = 62.0,
            decay3 = 110.0,
            transientStrength = 0.34,
            durationMs = 85,
            seed = 101
        )
        assertTrue(pcm.size > 4000)

        val chimePcm = manager.synthesizeHarmonicChime(
            frequenciesHz = listOf(587.33, 880.0),
            noteOffsetSeconds = 0.085,
            durationMs = 460
        )
        assertTrue(chimePcm.size > 8000)
        assertEquals(0, chimePcm.size % 2)

        val wav = manager.buildWavBytes(pcm)
        assertEquals(pcm.size + 44, wav.size)
        assertEquals('R'.code.toByte(), wav[0])
        assertEquals('I'.code.toByte(), wav[1])
        assertEquals('F'.code.toByte(), wav[2])
        assertEquals('F'.code.toByte(), wav[3])
        assertEquals('W'.code.toByte(), wav[8])
        assertEquals('A'.code.toByte(), wav[9])
        assertEquals('V'.code.toByte(), wav[10])
        assertEquals('E'.code.toByte(), wav[11])

        SoundEffectType.entries.forEach { sound ->
            manager.playBeadSound(sound)
        }
        manager.playLapChime()
        manager.playMilestoneChime()
        manager.destroy()
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun mainActivity_launchesAndNavigatesAllTabsWithoutCrashing() {
        composeTestRule.waitForIdle()

        // Interact with main Tasbih bead screen (rapid pulls for overlapping Noor Ripples), Daily Goal Dialog, Focus Mode, and Guided Set
        composeTestRule.onNodeWithTag("draggable_prayer_beads").performClick()
        composeTestRule.onNodeWithTag("draggable_prayer_beads").performClick()
        composeTestRule.onNodeWithTag("center_counter_button").performClick()
        composeTestRule.onNodeWithTag("center_counter_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("bead_studio_button").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bead_studio_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bead_studio_done_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("studio_material_royal_jade").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("bead_studio_done_btn").performClick()
        composeTestRule.mainClock.advanceTimeBy(400)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("today_count_badge").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("goal_preset_500").performClick()
        composeTestRule.onNodeWithTag("save_daily_goal_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("focus_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("night_mode_toggle").assertDoesNotExist()
        composeTestRule.onNodeWithTag("focus_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("night_mode_toggle").assertIsDisplayed()

        composeTestRule.onNodeWithTag("night_mode_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("night_mode_toggle").performClick()
        composeTestRule.waitForIdle()

        // Verify 99 Names Daily Companion shortcut on Tasbih main screen
        composeTestRule.onNodeWithTag("daily_name_shortcut").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("name_of_day_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("deepen_name_ai_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recite_name_dua_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recite_name_on_beads_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Navigate to dedicated 99 Names Sanctuary tab, verify Name of the Day Hero, Short Lesson, Du'a Preview, Category Filter & Recite on 3D Beads
        composeTestRule.onNodeWithTag("nav_tab_names").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("name_of_day_card").assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("names_category_mercy_love"))
        composeTestRule.onNodeWithTag("hero_short_lesson", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("hero_name_dua_preview", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("names_category_mercy_love").performClick()
        composeTestRule.onNodeWithTag("names_category_all").performClick()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("name_of_day_reflect_btn"))
        composeTestRule.onNodeWithTag("name_of_day_reflect_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("name_of_day_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("name_short_lesson_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("deepen_name_ai_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recite_name_on_beads_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recite_name_dua_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("name_sheet_close_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("allah_name_row_1"))
        composeTestRule.onNodeWithTag("allah_name_row_1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("name_of_day_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("deepen_name_ai_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("recite_name_dua_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_tab_names").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("name_of_day_pray_dua_btn"))
        composeTestRule.onNodeWithTag("name_of_day_pray_dua_btn").performClick()
        composeTestRule.waitForIdle()

        // Navigate back to Adhkar Library, open AI Playlist builder & Sleep Adhkar Reader, create a custom playlist, and launch a guided playlist
        composeTestRule.onNodeWithTag("nav_tab_library").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("ai_playlist_builder_btn"))
        composeTestRule.onNodeWithTag("ai_playlist_builder_btn").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ai_playlist_builder_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ai_playlist_intention_input").performScrollTo().performTextInput("Calm and patience")
        composeTestRule.onNodeWithTag("ai_playlist_close_btn").performClick()
        composeTestRule.waitForIdle()

        // Verify Sleep Athkar data & UI flow
        val sleepList = AthkarRepository.forType(AthkarType.SLEEP)
        assertEquals(15, sleepList.size)
        assertTrue(sleepList.all { it.arabicText.isNotBlank() && it.targetCount > 0 && it.reference.isNotBlank() })

        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("sleep_adhkar_booklet_card"))
        composeTestRule.onNodeWithTag("sleep_adhkar_booklet_card").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("athkar_tab_sleep").assertIsDisplayed()
        composeTestRule.onNodeWithTag("athkar_reflect_btn").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("athkar_tap_counter").performClick()
        composeTestRule.onNodeWithTag("athkar_tab_morning").performClick()
        composeTestRule.onNodeWithTag("athkar_tab_sleep").performClick()
        composeTestRule.onNodeWithTag("athkar_reader_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("playlists_section"))
        composeTestRule.onNodeWithTag("create_playlist_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("playlist_name_input").performTextInput("Evening Peace")
        composeTestRule.onNodeWithTag("playlist_add_dhikr_1").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("playlist_add_dhikr_2").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("save_playlist_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("playlist_card_2").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("playlist_stepper_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("center_counter_button").performClick()
        composeTestRule.onNodeWithTag("exit_playlist_chip").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_tab_qibla").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_tab_analytics").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("daily_goal_card"))
        composeTestRule.onNodeWithTag("daily_goal_card").assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("weekly_ai_insight_card"))
        composeTestRule.onNodeWithTag("weekly_ai_insight_card").assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollAction()).onFirst().performScrollToNode(hasTestTag("heatmap_legend_row"))
        composeTestRule.onNodeWithTag("monthly_consistency_heatmap").assertIsDisplayed()
        composeTestRule.onNodeWithTag("heatmap_legend_row").assertIsDisplayed()

        // Open Settings and interact with Bead Materials, Islamic Bead Craft, 99 Names Reminder, Sound, Chimes, and Themes
        composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("reminder_switch_4"))
        composeTestRule.onNodeWithTag("reminder_switch_4").assertIsDisplayed()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("bead_material_black_onyx"))
        composeTestRule.onNodeWithTag("bead_material_black_onyx").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("bead_material_carnelian_aqiq"))
        composeTestRule.onNodeWithTag("bead_material_carnelian_aqiq").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("bead_material_turquoise_firoza"))
        composeTestRule.onNodeWithTag("bead_material_turquoise_firoza").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("bead_material_madinah_rose"))
        composeTestRule.onNodeWithTag("bead_material_madinah_rose").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("bead_design_rub_al_hizb"))
        composeTestRule.onNodeWithTag("bead_design_rub_al_hizb").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("bead_design_damascene_filigree"))
        composeTestRule.onNodeWithTag("bead_design_damascene_filigree").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("bead_design_kufi_geometric"))
        composeTestRule.onNodeWithTag("bead_design_kufi_geometric").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("sound_chip_pearl_tap"))
        composeTestRule.onNodeWithTag("sound_chip_pearl_tap").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("milestone_chime_switch"))
        composeTestRule.onNodeWithTag("milestone_chime_switch").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("milestone_chime_switch").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("noor_ripple_switch"))
        composeTestRule.onNodeWithTag("noor_ripple_switch").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("noor_ripple_switch").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("theme_chip_kaaba_kiswah"))
        composeTestRule.onNodeWithTag("theme_chip_kaaba_kiswah").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("theme_chip_andalusian_night"))
        composeTestRule.onNodeWithTag("theme_chip_andalusian_night").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("theme_chip_madinah_marble"))
        composeTestRule.onNodeWithTag("theme_chip_madinah_marble").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("theme_chip_ottoman_iznik"))
        composeTestRule.onNodeWithTag("theme_chip_ottoman_iznik").performClick()
        composeTestRule.waitForIdle()

        // Verify 99 Names, Library, Qibla, Analytics, and Tasbih render cleanly under Ottoman Iznik theme
        composeTestRule.onNodeWithTag("nav_tab_names").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_tab_library").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_tab_qibla").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_tab_analytics").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_tab_tasbih").performClick()
        composeTestRule.waitForIdle()

        // Switch back to Settings and restore Midnight Emerald
        composeTestRule.onNodeWithTag("nav_tab_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("theme_chip_midnight_emerald"))
        composeTestRule.onNodeWithTag("theme_chip_midnight_emerald").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_tab_tasbih").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun monthlyHeatmap_producesFiveDistinctTiersAndColorsAcrossAllThemes() {
        assertEquals(0, heatmapTierForCount(0, 100))
        assertEquals(1, heatmapTierForCount(10, 100))
        assertEquals(2, heatmapTierForCount(30, 100))
        assertEquals(3, heatmapTierForCount(70, 100))
        assertEquals(4, heatmapTierForCount(100, 100))
        assertEquals(4, heatmapTierForCount(250, 100))

        // Verify small targets still preserve 5 distinct tiers
        assertEquals(0, heatmapTierForCount(0, 1))
        assertEquals(1, heatmapTierForCount(1, 1))
        assertEquals(2, heatmapTierForCount(2, 1))
        assertEquals(3, heatmapTierForCount(3, 1))
        assertEquals(4, heatmapTierForCount(4, 1))

        AppThemeStyle.entries.forEach { style ->
            val colors = (0..4).map { tier -> heatmapTierColor(tier, style) }
            assertEquals("Theme $style should have 5 distinct heatmap colors", 5, colors.distinct().size)
        }
    }

    @Test
    fun asmaUlHusnaRepository_containsAll99DistinctNamesAndProducesValidDailyDhikr() {
        val names = AsmaUlHusnaRepository.allNames
        assertEquals(99, names.size)
        assertEquals(99, names.map { it.number }.distinct().size)
        assertTrue(
            names.all {
                val dua = it.propheticOrQuranicDua
                val duaItem = it.duaToDhikrItem()
                it.arabic.isNotBlank() &&
                    it.transliteration.isNotBlank() &&
                    it.meaning.isNotBlank() &&
                    it.dailyPractice.isNotBlank() &&
                    it.shortLesson.isNotBlank() &&
                    it.rootHint.isNotBlank() &&
                    it.quranReference.isNotBlank() &&
                    dua.arabic.isNotBlank() &&
                    dua.transliteration.isNotBlank() &&
                    dua.meaning.isNotBlank() &&
                    dua.source.isNotBlank() &&
                    dua.suggestedCount > 0 &&
                    duaItem.id == 9100L + it.number &&
                    duaItem.arabicText == dua.arabic &&
                    duaItem.reference == dua.source
            }
        )

        val alWahhab = names.first { it.number == 16 }
        val wahhabDua = alWahhab.propheticOrQuranicDua
        assertTrue(wahhabDua.source.contains("3:8"))
        assertTrue(wahhabDua.transliteration.contains("Wahhab", ignoreCase = true))

        val today = AsmaUlHusnaRepository.nameOfTheDay()
        assertTrue(today.number in 1..99)
        val dhikr = today.toDhikrItem()
        assertTrue(dhikr.arabicText.isNotBlank() && dhikr.transliteration.startsWith("Ya ") && dhikr.defaultTarget > 0)
    }
}
