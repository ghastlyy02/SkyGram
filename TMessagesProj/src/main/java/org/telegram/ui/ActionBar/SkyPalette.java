package org.telegram.ui.ActionBar;

import android.graphics.Color;
import android.util.SparseIntArray;

import androidx.core.graphics.ColorUtils;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.R;

/**
 * SkyGram's four Material You sky palettes. The selected palette tweaks the theme color table
 * after the active theme and accent colors have been applied.
 */
public final class SkyPalette {

    public static final int COUNT = 4;

    private static final int[] ACCENTS = {
            0xFF0B67A3, // Облачный рассвет
            0xFF006874, // Небесная лазурь
            0xFF355CA8, // Мягкий лёд
            0xFF1E3A5F  // Ночное небо
    };

    private static final int[] BACKGROUNDS = {
            0xFFF2F8FE,
            0xFFF0F7F8,
            0xFFF1F5FD,
            0xFFEEF2F7
    };

    private static final int[] PILLS = {
            0xFFCBE6FF,
            0xFFBFE9EC,
            0xFFCFE0FF,
            0xFFC9D8EC
    };

    private static final int[] HERO_STARTS = {
            0xFFDCEEFF,
            0xFFD8F1F2,
            0xFFDCE8FF,
            0xFFD6E1F0
    };

    private static final int[] HERO_ENDS = {
            0xFFC4E3FF,
            0xFFBFE6E8,
            0xFFC6D9FF,
            0xFFBFCFE4
    };

    private static final int[] OUT_BUBBLES = {
            0xFFD0E9FF,
            0xFFCDEDEE,
            0xFFD6E3FF,
            0xFFD3DDEA
    };

    private static final int[] NAME_RES = {
            R.string.SkyGramPaletteCloudDawn,
            R.string.SkyGramPaletteSkyAzure,
            R.string.SkyGramPaletteSoftIce,
            R.string.SkyGramPaletteNightSky
    };

    private SkyPalette() {
    }

    public static int getCurrentIndex() {
        return Math.max(0, Math.min(COUNT - 1, ExteraConfig.getSkyPalette()));
    }

    public static int getAccent() {
        return ACCENTS[getCurrentIndex()];
    }

    public static int getAccent(int index) {
        return ACCENTS[Math.max(0, Math.min(COUNT - 1, index))];
    }

    public static int getBackground() {
        return BACKGROUNDS[getCurrentIndex()];
    }

    public static int getSurface() {
        return 0xFFFFFFFF;
    }

    public static int getPill() {
        return PILLS[getCurrentIndex()];
    }

    public static int getHeroStart() {
        return HERO_STARTS[getCurrentIndex()];
    }

    public static int getHeroEnd() {
        return HERO_ENDS[getCurrentIndex()];
    }

    public static int getOutBubble() {
        return OUT_BUBBLES[getCurrentIndex()];
    }

    public static int getTextPrimary() {
        return 0xFF1A1C1E;
    }

    public static int getTextSecondary() {
        return 0xFF5F6B7A;
    }

    public static int getOutline() {
        return ColorUtils.setAlphaComponent(getAccent(), 0x1F);
    }

    public static int getPaletteNameRes(int index) {
        return NAME_RES[Math.max(0, Math.min(COUNT - 1, index))];
    }

    public static void applyToColors(SparseIntArray colors) {
        if (!ExteraConfig.getSkyTheme() || colors == null) {
            return;
        }
        if (Theme.isCurrentThemeDark()) {
            return;
        }

        final int index = getCurrentIndex();
        final int accent = ACCENTS[index];
        final int background = BACKGROUNDS[index];
        final int pill = PILLS[index];
        final int pressedAccent = ColorUtils.blendARGB(accent, Color.BLACK, 0.16f);
        final int pressedPill = ColorUtils.blendARGB(pill, accent, 0.14f);

        colors.put(Theme.key_windowBackgroundWhite, background);
        colors.put(Theme.key_windowBackgroundGray, background);
        colors.put(Theme.key_dialogBackgroundGray, background);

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
        colors.put(Theme.key_chats_actionBackground, accent);
        colors.put(Theme.key_chats_actionPressedBackground, pressedAccent);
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
        colors.put(Theme.key_chat_outBubble, OUT_BUBBLES[index]);
        colors.put(Theme.key_chat_outBubbleSelected, ColorUtils.blendARGB(OUT_BUBBLES[index], accent, 0.10f));
        colors.delete(Theme.key_chat_outBubbleGradient1);
        colors.delete(Theme.key_chat_outBubbleGradient2);
        colors.delete(Theme.key_chat_outBubbleGradient3);
        colors.put(Theme.key_chat_outBubbleGradientAnimated, 0);
    }
}
