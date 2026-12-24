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
            0xFFEBF4FD,
            0xFFEBF4FD,
            0xFFEBF4FD,
            0xFFEBF4FD,
            0xFFEBF4FD
    };

    private static final int[] CONTAINERS = {
            0xFFFFFFFF,
            0xFFFFFFFF,
            0xFFFFFFFF,
            0xFFFFFFFF,
            0xFFFFFFFF
    };

    private static final int[] CONTAINERS_LOW = {
            0xFFE4F0FC,
            0xFFE4F0FC,
            0xFFE4F0FC,
            0xFFE4F0FC,
            0xFFE4F0FC
    };

    private static final int DARK_SURFACE = 0xFF0D151E;
    private static final int DARK_CONTAINER = 0xFF14202D;
    private static final int DARK_CONTAINER_HIGH = 0xFF1C3146;
    private static final int DARK_NESTED_PILL = 0xFF1E2E40;
    private static final int DARK_PINNED_CARD = 0xFF1C3146;
    private static final int DARK_PILL = 0xFF1B3B5A;
    private static final int DARK_BURN_IN_SURFACE = 0xFF000000;
    private static final int DARK_BURN_IN_CONTAINER = 0xFF0E141B;
    private static final int DARK_BURN_IN_CONTAINER_HIGH = 0xFF121A23;

    private static final int[] PILLS = {
            0xFFCBE6FF,
            0xFFCBE6FF,
            0xFFCBE6FF,
            0xFFCBE6FF,
            0xFFCBE6FF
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
            return burnIn() ? DARK_BURN_IN_CONTAINER_HIGH : DARK_NESTED_PILL;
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

    /** Nested pill inside a card: #E4F0FC light / #1E2E40 dark. */
    public static int getNestedPill() {
        return getSurfaceContainerLow();
    }

    /** Pinned chat card: pastel accent tint light / #1C3146 dark. */
    public static int getPinnedCard() {
        if (isDark()) {
            return DARK_PINNED_CARD;
        }
        return ColorUtils.blendARGB(0xFFFFFFFF, getAccent(), 0.11f);
    }

    /** Active folder / tab pill: #CBE6FF light / #1B3B5A dark. */
    public static int getActivePill() {
        return getPill();
    }

    public static int getOnActivePill() {
        return getOnSecondaryContainer();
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

    public static int getSecondaryContainer() {
        return getPill();
    }

    /** Secondary color sitting on top of the pill (onSecondaryContainer). */
    public static int getOnPill() {
        return getOnSecondaryContainer();
    }

    public static int getOnSecondaryContainer() {
        return isDark() ? 0xFFD2E9FF : 0xFF063B61;
    }

    public static int getPrimary() {
        return getAccent();
    }

    public static int getOnPrimary() {
        return isDark() ? 0xFF082740 : 0xFFFFFFFF;
    }

    public static int getOnAccent() {
        return getOnPrimary();
    }

    public static int getOnSurface() {
        return isDark() ? 0xFFE6F1FC : 0xFF0E1C2A;
    }

    public static int getOnSurfaceVariant() {
        return isDark() ? 0xFF8DA4BA : 0xFF486076;
    }

    /** Incoming bubble surface. */
    public static int getInBubble() {
        return isDark() ? DARK_CONTAINER : 0xFFFFFFFF;
    }

    /** Quoted / reply preview panel background inside a bubble. */
    public static int getQuoteBackground(boolean out) {
        if (isDark()) {
            return out ? 0xFF16324D : 0xFF111E2C;
        }
        return out ? 0xFFBFDFFC : 0xFFE7F2FC;
    }

    /** Date / service pill behind message dates. */
    public static int getDateBackground() {
        return isDark() ? 0xCC162230 : 0xD9FFFFFF;
    }

    public static int getDateText() {
        return getOnSurfaceVariant();
    }

    /** Reaction capsule background under messages. */
    public static int getReactionBackground(boolean out) {
        if (isDark()) {
            return out ? 0xFF183A59 : 0xFF1C2B3D;
        }
        return out ? 0xFFBCDEFC : 0xFFE7F2FC;
    }

    /** Soft shadow color for floating cards in the light theme. */
    public static int getCardShadow() {
        return isDark() ? 0x33000000 : 0x1A0B4A7A;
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
        return getOnSurface();
    }

    public static int getTextSecondary() {
        return getOnSurfaceVariant();
    }

    public static int getOutline() {
        return isDark() ? 0x1FFFFFFF : ColorUtils.setAlphaComponent(getAccent(), 0x1F);
    }

    public static int getPaletteNameRes(int index) {
        return NAME_RES[Math.max(0, Math.min(COUNT - 1, index))];
    }

    /** Message bubble corner radius: soft Material 3 Expressive bubbles in SkyGram (default 22dp). */
    public static int getBubbleRadius() {
        if (ExteraConfig.getSkyTheme()) {
            final int radius = ExteraConfig.getSkyBubbleRadius();
            return radius <= 0 ? 22 : Math.max(8, Math.min(28, radius));
        }
        return SharedConfig.bubbleRadius;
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
        final int onSurface = getOnSurface();
        final int onSurfaceVariant = getOnSurfaceVariant();
        final int onPrimary = getOnPrimary();
        final int secondaryContainer = getSecondaryContainer();
        final int onSecondaryContainer = getOnSecondaryContainer();

        colors.put(Theme.key_windowBackgroundWhite, background);
        colors.put(Theme.key_windowBackgroundGray, background);
        colors.put(Theme.key_dialogBackgroundGray, background);
        if (dark) {
            colors.put(Theme.key_dialogBackground, burnIn() ? DARK_BURN_IN_CONTAINER : DARK_CONTAINER);
            colors.put(Theme.key_windowBackgroundGrayShadow, 0xFF000000);
        } else {
            colors.put(Theme.key_dialogBackground, CONTAINERS[index]);
        }
        colors.put(Theme.key_windowBackgroundWhiteBlackText, onSurface);
        colors.put(Theme.key_windowBackgroundWhiteGrayText, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayText2, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayText3, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayText4, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayText5, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayText6, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayText7, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayText8, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteGrayIcon, onSurfaceVariant);
        colors.put(Theme.key_windowBackgroundWhiteValueText, accent);
        colors.put(Theme.key_dialogTextBlack, onSurface);
        colors.put(Theme.key_dialogTextGray, onSurfaceVariant);
        colors.put(Theme.key_dialogTextGray2, onSurfaceVariant);
        colors.put(Theme.key_dialogTextGray3, onSurfaceVariant);
        colors.put(Theme.key_dialogIcon, onSurfaceVariant);
        colors.put(Theme.key_actionBarDefault, background);
        colors.put(Theme.key_actionBarDefaultTitle, onSurface);
        colors.put(Theme.key_actionBarDefaultSubtitle, onSurfaceVariant);
        colors.put(Theme.key_actionBarDefaultIcon, onSurface);
        colors.put(Theme.key_actionBarDefaultSearch, onSurface);
        colors.put(Theme.key_actionBarDefaultSearchPlaceholder, onSurfaceVariant);
        colors.put(Theme.key_actionBarDefaultArchived, background);
        colors.put(Theme.key_actionBarDefaultArchivedTitle, onSurface);
        colors.put(Theme.key_actionBarDefaultArchivedIcon, onSurface);
        colors.put(Theme.key_actionBarDefaultArchivedSearch, onSurface);
        colors.put(Theme.key_actionBarDefaultArchivedSearchPlaceholder, onSurfaceVariant);
        colors.put(Theme.key_chats_actionIcon, onSurface);
        colors.put(Theme.key_chats_name, onSurface);
        colors.put(Theme.key_chats_message, onSurfaceVariant);
        colors.put(Theme.key_chats_date, onSurfaceVariant);
        colors.put(Theme.key_chats_nameMessage, onSurfaceVariant);
        colors.put(Theme.key_chats_attachMessage, accent);
        colors.put(Theme.key_chats_actionMessage, accent);
        colors.put(Theme.key_chats_draft, 0xFFD9534F);
        colors.put(Theme.key_chats_unreadCounter, accent);
        colors.put(Theme.key_chats_unreadCounterMuted, onSurfaceVariant);
        colors.put(Theme.key_chats_unreadCounterText, onPrimary);
        colors.put(Theme.key_chats_archiveBackground, background);
        colors.put(Theme.key_chats_archivePinBackground, background);
        colors.put(Theme.key_chats_archiveIcon, accent);
        colors.put(Theme.key_chats_archiveText, onSurface);
        colors.put(Theme.key_chats_verifiedBackground, accent);
        colors.put(Theme.key_chats_verifiedCheck, onPrimary);
        colors.put(Theme.key_chats_muteIcon, onSurfaceVariant);
        colors.put(Theme.key_chats_onlineCircle, accent);
        colors.put(Theme.key_divider, 0x00000000);
        colors.put(Theme.key_graySection, background);
        colors.put(Theme.key_graySectionText, onSurfaceVariant);
        colors.put(Theme.key_chat_inBubble, getInBubble());
        colors.put(Theme.key_chat_inBubbleSelected, ColorUtils.blendARGB(getInBubble(), accent, 0.08f));
        colors.put(Theme.key_chat_inBubbleShadow, 0x00000000);
        colors.put(Theme.key_chat_outBubble, dark ? 0xFF1D4266 : OUT_BUBBLES[index]);
        colors.put(Theme.key_chat_outBubbleSelected, ColorUtils.blendARGB(dark ? 0xFF1D4266 : OUT_BUBBLES[index], accent, 0.10f));
        colors.put(Theme.key_chat_outBubbleShadow, 0x00000000);
        colors.put(Theme.key_chat_outBubbleGradientAnimated, 0);
        colors.delete(Theme.key_chat_outBubbleGradient1);
        colors.delete(Theme.key_chat_outBubbleGradient2);
        colors.delete(Theme.key_chat_outBubbleGradient3);
        colors.put(Theme.key_chat_serviceText, onSurfaceVariant);
        colors.put(Theme.key_chat_serviceLink, accent);
        colors.put(Theme.key_chat_serviceIcon, onSurfaceVariant);
        colors.put(Theme.key_chat_serviceBackground, getDateBackground());
        colors.put(Theme.key_chat_serviceBackgroundSelected, getDateBackground());
        colors.put(Theme.key_chat_inQuote, getQuoteBackground(false));
        colors.put(Theme.key_chat_outQuote, getQuoteBackground(true));
        colors.put(Theme.key_chat_inReplyLine, accent);
        colors.put(Theme.key_chat_outReplyLine, accent);
        colors.put(Theme.key_chat_outReplyLine2, accent);
        colors.put(Theme.key_chat_inReplyNameText, accent);
        colors.put(Theme.key_chat_outReplyNameText, onSecondaryContainer);
        colors.put(Theme.key_chat_inReplyMessageText, onSurface);
        colors.put(Theme.key_chat_outReplyMessageText, onSurface);
        colors.put(Theme.key_chat_inReplyMediaMessageText, onSurfaceVariant);
        colors.put(Theme.key_chat_outReplyMediaMessageText, onSurfaceVariant);
        colors.put(Theme.key_chat_inReplyMediaMessageSelectedText, onSurfaceVariant);
        colors.put(Theme.key_chat_outReplyMediaMessageSelectedText, onSurfaceVariant);
        colors.put(Theme.key_chat_messagePanelBackground, background);
        colors.put(Theme.key_chat_messagePanelShadow, 0x00000000);
        colors.put(Theme.key_chat_messagePanelText, onSurface);
        colors.put(Theme.key_chat_messagePanelHint, onSurfaceVariant);
        colors.put(Theme.key_chat_messagePanelCursor, accent);
        colors.put(Theme.key_chat_messagePanelIcons, onSurfaceVariant);
        colors.put(Theme.key_chat_messagePanelSend, accent);
        colors.put(Theme.key_chat_messagePanelVoicePressed, accent);
        colors.put(Theme.key_chat_messagePanelVoiceBackground, accent);
        colors.put(Theme.key_chat_messagePanelVoiceDuration, onSurfaceVariant);
        colors.put(Theme.key_chat_recordedVoiceBackground, accent);
        colors.put(Theme.key_chat_recordedVoiceDarkerBackground, ColorUtils.blendARGB(accent, Color.BLACK, 0.16f));
        colors.put(Theme.key_chat_recordedVoicePlayPause, onPrimary);
        colors.put(Theme.key_chat_recordedVoiceProgress, ColorUtils.blendARGB(accent, Color.WHITE, 0.35f));
        colors.put(Theme.key_chat_recordedVoiceProgressInner, 0x00000000);
        colors.put(Theme.key_chat_recordTime, onSurfaceVariant);
        colors.put(Theme.key_chat_recordVoiceCancel, accent);
        colors.put(Theme.key_chat_reactionServiceButtonBackgroundSelected, pill);
        colors.put(Theme.key_chat_reactionServiceButtonTextSelected, onSecondaryContainer);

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
        colors.put(Theme.key_switchTrack, onSurfaceVariant);
        colors.put(Theme.key_switch2Track, onSurfaceVariant);
        colors.put(Theme.key_dialogFloatingButton, accent);
        colors.put(Theme.key_chat_messageLinkIn, accent);
        colors.put(Theme.key_chat_messageLinkOut, accent);
        colors.put(Theme.key_glass_tabSelected, pill);
        colors.put(Theme.key_glass_tabSelectedText, accent);
        colors.put(Theme.key_actionBarDefaultSelector, pill);
        colors.put(Theme.key_profile_actionBackground, secondaryContainer);
        colors.put(Theme.key_profile_actionPressedBackground, pressedPill);
        colors.put(Theme.key_profile_actionIcon, onSecondaryContainer);
        colors.put(Theme.key_listSelector, ColorUtils.setAlphaComponent(accent, dark ? 0x26 : 0x18));
    }
}
