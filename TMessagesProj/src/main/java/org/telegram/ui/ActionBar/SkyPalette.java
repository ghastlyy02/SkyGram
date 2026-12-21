package org.telegram.ui.ActionBar;

import android.graphics.Color;
import android.util.SparseIntArray;

import androidx.core.graphics.ColorUtils;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;

/**
 * SkyGram's five Material You sky palettes and the Google Pixel Material 3 Expressive
 * design tokens (light cloudy-sky and dark deep-azure themes).
 *
 * Light:  surface #F2F8FE, cards #FFFFFF / #E7F2FC, primary #0B67A3, pill #CBE6FF, out #D0E9FF
 * Dark:   surface #0D151E, cards #162230 / #1C2B3D, primary #8CCBFF, pill #1B3B5A, out #1D4266
 */
public final class SkyPalette {

    public static final int COUNT = 5;

    // ---- Light (Cloudy sky) tokens --------------------------------------
    private static final int[] ACCENTS = {
            0xFF0B67A3, // Облачный рассвет
            0xFF006874, // Небесная лазурь
            0xFF355CA8, // Мягкий лёд
            0xFF1E3A5F, // Ночное небо
            0xFF5B4B9A  // Лавандовое небо
    };

    // ---- Dark (Deep night sky) tokens -----------------------------------
    private static final int[] ACCENTS_DARK = {
            0xFF8CCBFF,
            0xFF7FD6DC,
            0xFFAAC8FF,
            0xFFB9CEE8,
            0xFFC9BFFF
    };

    private static final int[] BACKGROUNDS = {
            0xFFF2F8FE,
            0xFFF0F7F8,
            0xFFF1F5FD,
            0xFFEEF2F7,
            0xFFF6F3FD
    };

    private static final int[] CONTAINERS = {
            0xFFFFFFFF,
            0xFFFFFFFF,
            0xFFFFFFFF,
            0xFFFFFFFF,
            0xFFFFFFFF
    };

    private static final int[] CONTAINERS_LOW = {
            0xFFE7F2FC,
            0xFFE3F2F2,
            0xFFE6EEFF,
            0xFFE2EAF4,
            0xFFEAE3FF
    };

    private static final int DARK_SURFACE = 0xFF0D151E;
    private static final int DARK_CONTAINER = 0xFF162230;
    private static final int DARK_CONTAINER_HIGH = 0xFF1C2B3D;
    private static final int DARK_PILL = 0xFF1B3B5A;
    private static final int DARK_BURN_IN_SURFACE = 0xFF000000;
    private static final int DARK_BURN_IN_CONTAINER = 0xFF0E141B;
    private static final int DARK_BURN_IN_CONTAINER_HIGH = 0xFF121A23;

    private static final int[] PILLS = {
            0xFFCBE6FF,
            0xFFBFE9EC,
            0xFFCFE0FF,
            0xFFC9D8EC,
            0xFFE7DDFF
    };

    private static final int[] HERO_STARTS = {
            0xFFDCEEFF,
            0xFFD8F1F2,
            0xFFDCE8FF,
            0xFFD6E1F0,
            0xFFEDE6FF
    };

    private static final int[] HERO_ENDS = {
            0xFFC4E3FF,
            0xFFBFE6E8,
            0xFFC6D9FF,
            0xFFBFCFE4,
            0xFFD9CCFF
    };

    private static final int[] OUT_BUBBLES = {
            0xFFD0E9FF,
            0xFFCDEDEE,
            0xFFD6E3FF,
            0xFFD3DDEA,
            0xFFE5DCFF
    };

    private static final int[] NAME_RES = {
            R.string.SkyGramPaletteCloudDawn,
            R.string.SkyGramPaletteSkyAzure,
            R.string.SkyGramPaletteSoftIce,
            R.string.SkyGramPaletteNightSky,
            R.string.SkyGramPaletteLavender
    };

    private SkyPalette() {
    }

    public static int getCurrentIndex() {
        return Math.max(0, Math.min(COUNT - 1, ExteraConfig.getSkyPalette()));
    }

    public static boolean isDark() {
        return Theme.isCurrentThemeDark();
    }

    private static boolean burnIn() {
        return isDark() && ExteraConfig.getSkyAntiBurnIn();
    }

    /** Main screen background (surface). */
    public static int getSurface() {
        if (isDark()) {
            return burnIn() ? DARK_BURN_IN_SURFACE : DARK_SURFACE;
        }
        return BACKGROUNDS[getCurrentIndex()];
    }

    public static int getBackground() {
        return getSurface();
    }

    /** Tonal card (surfaceContainer): #FFFFFF light / #162230 dark. */
    public static int getSurfaceContainer() {
        if (isDark()) {
            return burnIn() ? DARK_BURN_IN_CONTAINER : DARK_CONTAINER;
        }
        return CONTAINERS[getCurrentIndex()];
    }

    /** Secondary tonal card (surfaceContainerLow): #E7F2FC light / #1C2B3D dark. */
    public static int getSurfaceContainerLow() {
        if (isDark()) {
            return burnIn() ? DARK_BURN_IN_CONTAINER_HIGH : DARK_CONTAINER_HIGH;
        }
        return CONTAINERS_LOW[getCurrentIndex()];
    }

    /** Emphasised tonal card (surfaceContainerHigh). */
    public static int getSurfaceContainerHigh() {
        if (isDark()) {
            return burnIn() ? DARK_BURN_IN_CONTAINER_HIGH : DARK_CONTAINER_HIGH;
        }
        return CONTAINERS_LOW[getCurrentIndex()];
    }

    public static int getAccent() {
        final int index = getCurrentIndex();
        return isDark() ? ACCENTS_DARK[index] : ACCENTS[index];
    }

    public static int getAccent(int index) {
        final int i = Math.max(0, Math.min(COUNT - 1, index));
        return isDark() ? ACCENTS_DARK[i] : ACCENTS[i];
    }

    public static int getPill() {
        return isDark() ? DARK_PILL : PILLS[getCurrentIndex()];
    }

    /** Secondary color sitting on top of the pill (onSecondaryContainer). */
    public static int getOnPill() {
        return getAccent();
    }

    public static int getHeroStart() {
        return isDark() ? DARK_CONTAINER : HERO_STARTS[getCurrentIndex()];
    }

    public static int getHeroEnd() {
        return isDark() ? 0xFF1D3B5A : HERO_ENDS[getCurrentIndex()];
    }

    public static int getOutBubble() {
        return isDark() ? 0xFF1D4266 : OUT_BUBBLES[getCurrentIndex()];
    }

    public static int getTextPrimary() {
        return isDark() ? 0xFFE3EDF7 : 0xFF1A1C1E;
    }

    public static int getTextSecondary() {
        return isDark() ? 0xFF9DB2C8 : 0xFF5F6B7A;
    }

    public static int getOutline() {
        return isDark() ? 0x1FFFFFFF : ColorUtils.setAlphaComponent(getAccent(), 0x1F);
    }

    public static int getPaletteNameRes(int index) {
        return NAME_RES[Math.max(0, Math.min(COUNT - 1, index))];
    }

    /** Message bubble corner radius: soft 22dp Material 3 Expressive bubbles in SkyGram. */
    public static int getBubbleRadius() {
        return ExteraConfig.getSkyTheme() ? 22 : SharedConfig.bubbleRadius;
    }

    /** Small corner of the bubble tail-side (near corner). */
    public static int getNearBubbleRadius() {
        return ExteraConfig.getSkyTheme() ? 8 : Math.min(6, SharedConfig.bubbleRadius);
    }

    public static void applyToColors(SparseIntArray colors) {
        if (!ExteraConfig.getSkyTheme() || colors == null) {
            return;
        }
        final int index = getCurrentIndex();
        final boolean dark = Theme.isCurrentThemeDark();
        final int accent = dark ? ACCENTS_DARK[index] : ACCENTS[index];
        final int background = getSurface();
        final int pill = dark ? DARK_PILL : PILLS[index];
        final int pressedAccent = ColorUtils.blendARGB(accent, Color.BLACK, 0.16f);
        final int pressedPill = ColorUtils.blendARGB(pill, accent, 0.14f);

        colors.put(Theme.key_windowBackgroundWhite, background);
        colors.put(Theme.key_windowBackgroundGray, background);
        colors.put(Theme.key_dialogBackgroundGray, background);
        if (dark) {
            colors.put(Theme.key_dialogBackground, DARK_CONTAINER_HIGH);
            colors.put(Theme.key_windowBackgroundGrayShadow, 0xFF000000);
        }

        colors.put(Theme.key_windowBackgroundWhiteBlueText, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText2, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText3, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText4, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText5, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText6, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueText7, accent);
        colors.put(Theme.key_windowBackgroundWhiteBlueHeader, accent);
        colors.put(Theme.key_windowBackgroundWhiteLinkText, accent);
        colors.put(Theme.key_dialogTextBlue, accent);
        colors.put(Theme.key_dialogTextBlue2, accent);
        colors.put(Theme.key_dialogTextBlue4, accent);
        colors.put(Theme.key_dialogTextLink, accent);
        colors.put(Theme.key_dialogButton, accent);
        colors.put(Theme.key_chats_actionBackground, dark ? 0xFF1D4266 : accent);
        colors.put(Theme.key_chats_actionPressedBackground, dark ? 0xFF285477 : pressedAccent);
        colors.put(Theme.key_chat_messagePanelSend, accent);
        colors.put(Theme.key_chat_messagePanelVoicePressed, accent);
        colors.put(Theme.key_featuredStickers_addButton, accent);
        colors.put(Theme.key_featuredStickers_addButtonPressed, pressedAccent);
        colors.put(Theme.key_switchTrackChecked, accent);
        colors.put(Theme.key_switch2TrackChecked, accent);
        colors.put(Theme.key_dialogFloatingButton, accent);
        colors.put(Theme.key_chat_messageLinkIn, accent);
        colors.put(Theme.key_chat_messageLinkOut, accent);
        colors.put(Theme.key_glass_tabSelected, pill);
        colors.put(Theme.key_glass_tabSelectedText, accent);
        colors.put(Theme.key_actionBarDefaultSelector, pill);
        colors.put(Theme.key_profile_actionBackground, pill);
        colors.put(Theme.key_profile_actionPressedBackground, pressedPill);
        colors.put(Theme.key_profile_actionIcon, accent);
        colors.put(Theme.key_chat_outBubble, dark ? 0xFF1D4266 : OUT_BUBBLES[index]);
        colors.put(Theme.key_chat_outBubbleSelected, ColorUtils.blendARGB(dark ? 0xFF1D4266 : OUT_BUBBLES[index], accent, 0.10f));
        colors.put(Theme.key_chat_outBubbleGradientAnimated, 0);
        colors.delete(Theme.key_chat_outBubbleGradient1);
        colors.delete(Theme.key_chat_outBubbleGradient2);
        colors.delete(Theme.key_chat_outBubbleGradient3);
    }
}
