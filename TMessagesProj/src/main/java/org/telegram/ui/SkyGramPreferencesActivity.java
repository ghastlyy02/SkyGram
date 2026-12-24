package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.exteragram.messenger.ExteraConfig;
import com.exteragram.messenger.appicons.ui.AppIconsActivity;
import com.exteragram.messenger.backup.PreferencesUtils;
import com.exteragram.messenger.feed.ui.FeedActivity;
import com.exteragram.messenger.nowplaying.ui.SetupNowPlayingActivity;
import com.exteragram.messenger.plugins.ui.PluginsActivity;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.SkyPalette;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.SkyMorphBadgeDrawable;
import org.telegram.ui.Components.SkySpringTouch;
import org.telegram.ui.Components.Switch;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Random;

/**
 * SkyGram settings screen: Pixel Material 3 Expressive Bento layout on a sky surface.
 * Light: #F2F8FE surface, #FFFFFF cards, #0B67A3 primary, #CBE6FF pill.
 * Dark:  #0D151E surface, #162230 cards, #8CCBFF primary, #1B3B5A pill.
 */
public class SkyGramPreferencesActivity extends BaseFragment {

    private static final int REQUEST_IMPORT_SETTINGS = 7744;

    private static final int BG_CONTAINER = 0;
    private static final int BG_CONTAINER_LOW = 1;
    private static final int BG_PILL = 2;
    private static final int BG_ACCENT = 3;

    private static final int TEXT_PRIMARY = 0;
    private static final int TEXT_SECONDARY = 1;
    private static final int TEXT_ACCENT = 2;
    private static final int TEXT_ON_ACCENT = 3;

    private interface BooleanSetter {
        void set(boolean value);
    }

    private interface IntSetter {
        void set(int value);
    }

    private final Random random = new Random();
    private final ArrayList<Runnable> refreshers = new ArrayList<>();
    private final ArrayList<MorphBadgeView> badges = new ArrayList<>();
    private final ArrayList<Switch> switches = new ArrayList<>();
    private final ArrayList<PaletteDotView> paletteDots = new ArrayList<>();
    private final ArrayList<TextView> paletteNames = new ArrayList<>();
    private final ArrayList<TextView> stylePillTexts = new ArrayList<>();
    private final ArrayList<GradientDrawable> stylePillBgs = new ArrayList<>();
    private final ArrayList<String> stylePillLabels = new ArrayList<>();
    private final ArrayList<AaBadgeView> aaBadges = new ArrayList<>();
    private final ArrayList<MiniAvatarView> miniAvatars = new ArrayList<>();
    private final ArrayList<SkyMzSliderView> mzSliders = new ArrayList<>();
    private final ArrayList<TextView> avatarShapeTexts = new ArrayList<>();
    private final ArrayList<GradientDrawable> avatarShapeBgs = new ArrayList<>();
    private final ArrayList<String> avatarShapeLabels = new ArrayList<>();

    private FrameLayout rootView;
    private ScrollView scrollView;
    private View topBarRow;
    private TextView scrollPill;
    private boolean scrollPillShown;
    private float pillProgress;
    private ValueAnimator pillAnimator;
    private ImageView cloudView;
    private SpringAnimation cloudSpring;
    private HeroBackgroundDrawable heroBackground;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        if (simpleActionBar != null) {
            simpleActionBar.setVisibility(View.GONE);
        }

        rootView = new FrameLayout(context);
        rootView.setBackgroundColor(SkyPalette.getSurface());
        fragmentView = rootView;

        final int safeTop = AndroidUtilities.statusBarHeight + dp(8);

        scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        rootView.addView(scrollView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, safeTop + dp(52), 0, dp(40));
        scrollView.addView(content, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START));

        // ---- Clean top bar: only a round Back button, safely inset ----
        View backButton = createRoundButton(context, R.drawable.ic_ab_back,
                LocaleController.getString(R.string.SkyGramBack), this::finishFragment);
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(40), dp(40));
        backLp.gravity = Gravity.TOP | Gravity.START;
        backLp.leftMargin = dp(14);
        backLp.topMargin = safeTop;
        rootView.addView(backButton, backLp);

        // ---- Hero: cloud on wavy sky + title + version pill ----
        FrameLayout hero = new FrameLayout(context);
        hero.setClickable(true);
        hero.setFocusable(true);
        heroBackground = new HeroBackgroundDrawable();
        hero.setBackground(heroBackground);
        hero.setOnClickListener(this::onCloudClick);
        content.addView(hero, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(16), 0, dp(16), 0));

        LinearLayout heroInner = new LinearLayout(context);
        heroInner.setOrientation(LinearLayout.VERTICAL);
        heroInner.setGravity(Gravity.CENTER_HORIZONTAL);
        heroInner.setPadding(dp(24), dp(18), dp(24), dp(18));
        hero.addView(heroInner, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        cloudView = new ImageView(context);
        cloudView.setImageResource(R.drawable.ic_skygram_cloud);
        cloudView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cloudView.setContentDescription(LocaleController.getString(R.string.SkyGramTapHint));
        cloudView.setClickable(true);
        cloudView.setFocusable(true);
        cloudView.setOnClickListener(this::onCloudClick);
        heroInner.addView(cloudView, linearParams(dp(132), dp(108), 0, 0, 0, 0, 0));

        TextView heroTitle = makeText(context, LocaleController.getString(R.string.exteraAppName), 30f, TEXT_ACCENT, true);
        heroTitle.setGravity(Gravity.CENTER);
        heroInner.addView(heroTitle, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, dp(2), 0, 0));

        TextView versionPill = makeText(context, LocaleController.getString(R.string.SkyGramVersionPill), 12f, TEXT_ACCENT, true);
        versionPill.setGravity(Gravity.CENTER);
        versionPill.setIncludeFontPadding(false);
        versionPill.setPadding(dp(14), dp(6), dp(14), dp(6));
        versionPill.setBackground(makeBg(14f, BG_PILL, false));
        heroInner.addView(versionPill, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, dp(8), 0, 0));

        // ---- 3 quick links: Канал / Чат / Исходники ----
        LinearLayout quickRow = new LinearLayout(context);
        quickRow.setOrientation(LinearLayout.HORIZONTAL);
        content.addView(quickRow, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(16), dp(12), dp(16), 0));
        addQuickLink(context, quickRow, R.drawable.msg_filled_menu_channels,
                R.string.SkyGramQuickChannel, R.string.SkyGramChannelUrl, 0);
        addQuickLink(context, quickRow, R.drawable.msg_filled_menu_groups,
                R.string.SkyGramQuickChat, R.string.SkyGramChatUrl, 1);
        addQuickLink(context, quickRow, R.drawable.msg_share,
                R.string.SkyGramQuickSource, R.string.SkyGramSourceUrl, 2);

        // ---- Bento 2x2 quick toggles ----
        LinearLayout bento = new LinearLayout(context);
        bento.setOrientation(LinearLayout.VERTICAL);
        content.addView(bento, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(16), dp(12), dp(16), 0));

        final boolean ghostOn = ExteraConfig.getGhostReadMessages()
                || ExteraConfig.getGhostHideTyping()
                || ExteraConfig.getGhostHideStories();

        LinearLayout bentoRow1 = new LinearLayout(context);
        bentoRow1.setOrientation(LinearLayout.HORIZONTAL);
        bento.addView(bentoRow1, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));
        addBentoTile(context, bentoRow1, 0, R.string.SkyGramToggleGhost, R.string.SkyGramToggleGhostSub,
                R.drawable.msg2_secret, ghostOn, value -> {
                    ExteraConfig.setGhostReadMessages(value);
                    ExteraConfig.setGhostHideTyping(value);
                    ExteraConfig.setGhostHideStories(value);
                });
        addBentoTile(context, bentoRow1, 1, R.string.SkyGramToggleFast, R.string.SkyGramToggleFastSub,
                R.drawable.msg_speed_fast, ExteraConfig.getSkyFastMode(),
                value -> ExteraConfig.setSkyFastMode(value));

        LinearLayout bentoRow2 = new LinearLayout(context);
        bentoRow2.setOrientation(LinearLayout.HORIZONTAL);
        bento.addView(bentoRow2, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, dp(10), 0, 0));
        addBentoTile(context, bentoRow2, 0, R.string.SkyGramToggleRain, R.string.SkyGramToggleRainSub,
                R.drawable.weather_rainy, ExteraConfig.getSkyRain(),
                value -> ExteraConfig.setSkyRain(value));
        addBentoTile(context, bentoRow2, 1, R.string.SkyGramToggleSway, R.string.SkyGramToggleSwaySub,
                R.drawable.msg2_animations, ExteraConfig.getSkySway(),
                value -> ExteraConfig.setSkySway(value));

        // ---- "Оформление" card (26dp, Aa cookie, 5 palettes, 3 style pills) ----
        LinearLayout designCard = createCard(context, content, R.string.SkyGramAppearanceTitle, 26f);
        LinearLayout designHeader = (LinearLayout) designCard.getChildAt(0);
        AaBadgeView aaBadge = new AaBadgeView(context);
        aaBadges.add(aaBadge);
        designHeader.addView(aaBadge, linearParams(dp(38), dp(38), 0, dp(8), 0, 0, 0));

        addPalettePicker(context, designCard);
        addMzSlider(context, designCard, R.string.SkyGramSliderBubbleRadius, 16, 24, ExteraConfig.getSkyBubbleRadius(),
                value -> {
                    ExteraConfig.setSkyBubbleRadius(value);
                    if (fragmentView != null) {
                        fragmentView.invalidate();
                    }
                });
        addMzSlider(context, designCard, R.string.SkyGramSliderAvatarCorners, 4, 20, ExteraConfig.getSkyAvatarCorners(),
                ExteraConfig::setSkyAvatarCorners);
        addAvatarShapePicker(context, designCard);
        addStylePills(context, designCard);

        addCompactToggle(context, designCard, R.string.SkyGramSkyTheme, R.drawable.menu_day_mode_solar,
                ExteraConfig.getSkyTheme(), value -> {
                    ExteraConfig.setSkyTheme(value);
                    Theme.refreshThemeColors();
                    refreshPaletteUi();
                });
        addCompactToggle(context, designCard, R.string.SkyGramCookieAvatars, R.drawable.filled_profile_photo,
                ExteraConfig.getCookieAvatars(), value -> ExteraConfig.setCookieAvatars(value));
        addCompactToggle(context, designCard, R.string.SkyGramPlayerSwipe, R.drawable.ic_action_play,
                ExteraConfig.getSkyPlayerSwipe(), value -> {
                    ExteraConfig.setSkyPlayerSwipe(value);
                    ExteraConfig.setNewPlayerStyle(value);
                });
        addCompactToggle(context, designCard, R.string.SkyGramAntiDelete, R.drawable.outline_shield_plain_24,
                ExteraConfig.getAntiDeleteMessages(), value -> ExteraConfig.setAntiDeleteMessages(value));
        addCompactToggle(context, designCard, R.string.SkyGramFakePentagon, R.drawable.msg_smile_status,
                ExteraConfig.getFakePentagonStatus(), value -> ExteraConfig.setFakePentagonStatus(value));

        // ---- "Разделы" heading ----
        TextView sectionsTitle = makeText(context, LocaleController.getString(R.string.SkyGramSectionsTitle), 16f, TEXT_ACCENT, true);
        content.addView(sectionsTitle, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(22), dp(18), dp(8), dp(6)));

        LinearLayout sections = new LinearLayout(context);
        sections.setOrientation(LinearLayout.VERTICAL);
        content.addView(sections, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(16), 0, dp(16), 0));

        // Row 1: tall Профиль + Лента / Защита входа
        LinearLayout profileRow = new LinearLayout(context);
        profileRow.setOrientation(LinearLayout.HORIZONTAL);
        sections.addView(profileRow, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(196), 0, 0, 0, 0, 0));

        LinearLayout profileCard = new LinearLayout(context);
        profileCard.setOrientation(LinearLayout.VERTICAL);
        profileCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        profileCard.setBackground(makeBg(26f, BG_CONTAINER, true));
        profileCard.setClickable(true);
        profileCard.setFocusable(true);
        SkySpringTouch.attachLarge(profileCard);
        profileCard.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            springBounce(v);
            openMyProfile();
        });
        MiniAvatarView profileAvatar = new MiniAvatarView(context);
        miniAvatars.add(profileAvatar);
        profileCard.addView(profileAvatar, linearParams(dp(50), dp(50), 0, 0, 0, 0, 0));
        profileCard.addView(new View(context), linearParams(1, 1, 1f, 0, 0, 0, 0));
        TextView profileTitle = makeText(context, LocaleController.getString(R.string.SkyGramSectionProfile), 15.5f, TEXT_PRIMARY, true);
        profileCard.addView(profileTitle, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));
        TextView profileSub = makeText(context, LocaleController.getString(R.string.SkyGramSectionProfileSub), 11.5f, TEXT_SECONDARY, false);
        profileCard.addView(profileSub, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, dp(3), 0, 0));
        profileRow.addView(profileCard, linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, 0, 0, dp(5), 0));

        LinearLayout profileSide = new LinearLayout(context);
        profileSide.setOrientation(LinearLayout.VERTICAL);
        profileRow.addView(profileSide, linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, dp(5), 0, 0, 0));

        LinearLayout feedCard = createActionCard(context, R.string.SkyGramSectionFeed, R.drawable.ic_feed,
                () -> presentFragment(new FeedActivity()));
        profileSide.addView(feedCard, linearParams(0, 0, 1f, 0, 0, 0, dp(5)));

        LinearLayout loginCard = createActionCard(context, R.string.SkyGramSectionLogin, R.drawable.outline_header_lock_24,
                this::openLoginProtection);
        profileSide.addView(loginCard, linearParams(0, 0, 1f, dp(5), 0, dp(5), 0));

        // Row 2: wide Антивыгорание toggle
        LinearLayout antiBurnCard = createHorizontalToggleCard(context,
                R.string.SkyGramSectionAntiBurn, R.string.SkyGramSectionAntiBurnSub,
                R.drawable.menu_night_mode_24, ExteraConfig.getSkyAntiBurnIn(), value -> {
                    ExteraConfig.setSkyAntiBurnIn(value);
                    Theme.refreshThemeColors();
                    refreshPaletteUi();
                });
        sections.addView(antiBurnCard, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(78), 0, 0, dp(10), 0, 0));

        // Row 3: 2x2 Серии / Уведомления / Регион / Значок
        LinearLayout gridRow1 = new LinearLayout(context);
        gridRow1.setOrientation(LinearLayout.HORIZONTAL);
        sections.addView(gridRow1, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(76), 0, 0, dp(10), 0, 0));
        gridRow1.addView(createActionCard(context, R.string.SkyGramSectionStreaks, R.drawable.filled_fire,
                this::openMyProfile), linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, 0, 0, dp(5), 0));
        gridRow1.addView(createActionCard(context, R.string.SkyGramSectionNotifications, R.drawable.msg2_notifications,
                () -> presentFragment(new NotificationsSettingsActivity())),
                linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, dp(5), 0, 0, 0));

        LinearLayout gridRow2 = new LinearLayout(context);
        gridRow2.setOrientation(LinearLayout.HORIZONTAL);
        sections.addView(gridRow2, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(76), 0, 0, dp(10), 0, 0));
        gridRow2.addView(createActionCard(context, R.string.SkyGramSectionRegion, R.drawable.msg_language,
                () -> presentFragment(new LanguageSelectActivity())),
                linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, 0, 0, dp(5), 0));
        gridRow2.addView(createActionCard(context, R.string.SkyGramSectionBadge, R.drawable.icon_plane,
                () -> presentFragment(new AppIconsActivity())),
                linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, dp(5), 0, 0, 0));

        // Row 4: wide Плагины
        LinearLayout pluginsCard = createWideActionCard(context, R.string.SkyGramSectionPlugins,
                R.string.SkyGramSectionPluginsSub, R.drawable.msg_plugins,
                () -> presentFragment(new PluginsActivity()));
        sections.addView(pluginsCard, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(78), 0, 0, dp(10), 0, 0));

        // Row 5: wide Смешнявки with easter egg
        LinearLayout funCard = createWideActionCard(context, R.string.SkyGramSectionFun,
                R.string.SkyGramSectionFunSub, R.drawable.msg_smile_status,
                null);
        sections.addView(funCard, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(84), 0, 0, dp(10), 0, 0));
        funCard.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            springBounce(v);
            if (funCard.getTag() instanceof MorphBadgeView) {
                ((MorphBadgeView) funCard.getTag()).spin();
            }
            showRandomQuote();
            bounceCloud();
        });

        // ---- SkyGram version card with "Проверить" ----
        LinearLayout versionCard = new LinearLayout(context);
        versionCard.setOrientation(LinearLayout.HORIZONTAL);
        versionCard.setGravity(Gravity.CENTER_VERTICAL);
        versionCard.setPadding(dp(16), 0, dp(14), 0);
        versionCard.setBackground(makeBg(26f, BG_CONTAINER, true));
        sections.addView(versionCard, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(82), 0, 0, dp(12), 0, 0));

        MiniAvatarView versionAvatar = new MiniAvatarView(context);
        miniAvatars.add(versionAvatar);
        versionCard.addView(versionAvatar, linearParams(dp(38), dp(38), 0, 0, 0, dp(12), 0));

        LinearLayout versionTexts = new LinearLayout(context);
        versionTexts.setOrientation(LinearLayout.VERTICAL);
        versionTexts.addView(makeText(context, LocaleController.getString(R.string.exteraAppName), 16f, TEXT_PRIMARY, true),
                linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0, 0));
        versionTexts.addView(makeText(context, LocaleController.getString(R.string.SkyGramVersionPill), 12f, TEXT_ACCENT, true),
                linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, dp(2), 0, 0));
        versionCard.addView(versionTexts, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, dp(8), 0));

        TextView checkButton = makeText(context, LocaleController.getString(R.string.SkyGramCheckUpdates), 13f, TEXT_ON_ACCENT, true);
        checkButton.setGravity(Gravity.CENTER);
        checkButton.setIncludeFontPadding(false);
        checkButton.setPadding(dp(16), 0, dp(16), 0);
        checkButton.setBackground(makeBg(18f, BG_ACCENT, false));
        checkButton.setClickable(true);
        checkButton.setFocusable(true);
        checkButton.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            springBounce(v);
            Toast.makeText(v.getContext(), R.string.SkyGramUpToDate, Toast.LENGTH_SHORT).show();
        });
        versionCard.addView(checkButton, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(36), 0, 0, 0, 0, 0));

        // ---- Экспорт / Импорт ----
        LinearLayout exportRow = new LinearLayout(context);
        exportRow.setOrientation(LinearLayout.HORIZONTAL);
        sections.addView(exportRow, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46), 0, 0, dp(10), 0, 0));
        exportRow.addView(createPillButton(context, R.drawable.msg_shareout, R.string.SkyGramExport,
                () -> PreferencesUtils.getInstance().exportSettings(this)),
                linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, 0, 0, dp(5), 0));
        exportRow.addView(createPillButton(context, R.drawable.msg_mini_upload, R.string.SkyGramImport,
                this::startImportSettingsPicker),
                linearParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f, dp(5), 0, 0, 0));

        refreshPaletteUi();
        return rootView;
    }

    // ---- Layout / styling helpers ------------------------------------------

    private static LinearLayout.LayoutParams linearParams(int width, int height, float weight,
                                                         int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(width, height, weight);
        p.setMargins(left, top, right, bottom);
        return p;
    }

    private int resolveBgColor(int type) {
        switch (type) {
            case BG_CONTAINER_LOW:
                return SkyPalette.getSurfaceContainerLow();
            case BG_PILL:
                return SkyPalette.getPill();
            case BG_ACCENT:
                return SkyPalette.getAccent();
            case BG_CONTAINER:
            default:
                return SkyPalette.getSurfaceContainer();
        }
    }

    private int resolveTextColor(int type) {
        switch (type) {
            case TEXT_SECONDARY:
                return SkyPalette.getTextSecondary();
            case TEXT_ACCENT:
                return SkyPalette.getAccent();
            case TEXT_ON_ACCENT:
                return SkyPalette.isDark() ? 0xFF0D151E : Color.WHITE;
            case TEXT_PRIMARY:
            default:
                return SkyPalette.getTextPrimary();
        }
    }

    private GradientDrawable makeBg(float radiusDp, int type, boolean stroke) {
        final GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dp(radiusDp));
        Runnable apply = () -> {
            bg.setColor(resolveBgColor(type));
            if (stroke) {
            }
        };
        apply.run();
        refreshers.add(apply);
        return bg;
    }

    private TextView makeText(Context context, CharSequence text, float sizeDp, int colorType, boolean bold) {
        TextView tv = new TextView(context);
        tv.setText(text);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_DIP, sizeDp);
        tv.setTypeface(bold ? AndroidUtilities.bold() : AndroidUtilities.regular());
        tv.setTextColor(resolveTextColor(colorType));
        refreshers.add(() -> tv.setTextColor(resolveTextColor(colorType)));
        return tv;
    }

    private static void springBounce(View view) {
        view.setScaleX(0.86f);
        view.setScaleY(0.86f);
        new SpringAnimation(view, DynamicAnimation.SCALE_X)
                .setSpring(new SpringForce(1f)
                        .setStiffness(SpringForce.STIFFNESS_LOW)
                        .setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY))
                .start();
        new SpringAnimation(view, DynamicAnimation.SCALE_Y)
                .setSpring(new SpringForce(1f)
                        .setStiffness(SpringForce.STIFFNESS_LOW)
                        .setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY))
                .start();
    }

    // ---- Top bar / scroll pill ---------------------------------------------

    private View createTopBar(Context context) {
        LinearLayout bar = new LinearLayout(context);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        View back = createRoundButton(context, R.drawable.ic_ab_back,
                LocaleController.getString(R.string.SkyGramBack), this::finishFragment);
        bar.addView(back, linearParams(dp(40), dp(40), 0, 0, 0, 0, 0));

        LinearLayout capsule = new LinearLayout(context);
        capsule.setOrientation(LinearLayout.HORIZONTAL);
        capsule.setGravity(Gravity.CENTER_VERTICAL);
        capsule.setPadding(dp(5), 0, dp(14), 0);
        capsule.setBackground(makeBg(20f, BG_CONTAINER, true));
        MiniAvatarView avatar = new MiniAvatarView(context);
        miniAvatars.add(avatar);
        capsule.addView(avatar, linearParams(dp(30), dp(30), 0, 0, 0, 0, 0));
        TextView name = makeText(context, LocaleController.getString(R.string.exteraAppName), 15f, TEXT_PRIMARY, true);
        capsule.addView(name, linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(8), 0, 0, 0));
        bar.addView(capsule, linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40), 0, dp(8), 0, 0, 0));

        View spacer = new View(context);
        bar.addView(spacer, linearParams(0, 1, 1f, 0, 0, 0, 0));

        View music = createRoundButton(context, R.drawable.ic_action_play, "Music",
                () -> presentFragment(new SetupNowPlayingActivity()));
        bar.addView(music, linearParams(dp(40), dp(40), 0, dp(8), 0, 0, 0));

        View messages = createRoundButton(context, R.drawable.msg_filled_menu_users,
                LocaleController.getString(R.string.SkyGramQuickChat),
                () -> presentFragment(new DialogsActivity(new Bundle())));
        bar.addView(messages, linearParams(dp(40), dp(40), 0, dp(8), 0, 0, 0));

        View search = createRoundButton(context, R.drawable.outline_search_1_24,
                LocaleController.getString(R.string.Search),
                () -> presentFragment(new DialogsActivity(new Bundle())));
        bar.addView(search, linearParams(dp(40), dp(40), 0, dp(8), 0, 0, 0));
        return bar;
    }

    private View createRoundButton(Context context, int iconRes, CharSequence desc, Runnable action) {
        FrameLayout button = new FrameLayout(context);
        final GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        Runnable apply = () -> {
            bg.setColor(SkyPalette.getSurfaceContainer());
        };
        apply.run();
        refreshers.add(apply);
        button.setBackground(bg);
        button.setClickable(true);
        button.setFocusable(true);
        SkySpringTouch.attach(button);
        if (desc != null) {
            button.setContentDescription(desc);
        }
        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setScaleType(ImageView.ScaleType.CENTER);
        icon.setColorFilter(SkyPalette.getAccent());
        refreshers.add(() -> icon.setColorFilter(SkyPalette.getAccent()));
        button.addView(icon, new FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER));
        button.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            springBounce(v);
            action.run();
        });
        return button;
    }

    private void animateScrollPill(final boolean show) {
        if (pillAnimator != null) {
            pillAnimator.cancel();
        }
        final float from = pillProgress;
        final float to = show ? 1f : 0f;
        ValueAnimator animator = ValueAnimator.ofFloat(from, to);
        animator.setDuration(show ? 380L : 260L);
        animator.setInterpolator(new OvershootInterpolator(show ? 1.4f : 1.0f));
        animator.addUpdateListener(a -> {
            final float p = (float) a.getAnimatedValue();
            pillProgress = p;
            final float clamped = Math.max(0f, Math.min(1f, p));
            if (scrollPill != null) {
                scrollPill.setAlpha(clamped);
                scrollPill.setScaleX(0.86f + 0.14f * p);
                scrollPill.setScaleY(0.86f + 0.14f * p);
                scrollPill.setTranslationY((1f - clamped) * -dp(10));
                scrollPill.setClickable(clamped > 0.5f);
            }
            if (topBarRow != null) {
                topBarRow.setAlpha(1f - clamped);
                topBarRow.setTranslationY(-dp(6) * clamped);
            }
        });
        pillAnimator = animator;
        animator.start();
    }

    // ---- Quick links -------------------------------------------------------

    private void addQuickLink(Context context, LinearLayout parent, int iconRes, int labelRes, int urlRes, int index) {
        LinearLayout pill = new LinearLayout(context);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER);
        pill.setBackground(makeBg(18f, BG_CONTAINER, true));
        pill.setClickable(true);
        pill.setFocusable(true);
        SkySpringTouch.attach(pill);
        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setScaleType(ImageView.ScaleType.CENTER);
        icon.setColorFilter(SkyPalette.getAccent());
        refreshers.add(() -> icon.setColorFilter(SkyPalette.getAccent()));
        pill.addView(icon, linearParams(dp(18), dp(18), 0, 0, 0, dp(6), 0));
        TextView label = makeText(context, LocaleController.getString(labelRes), 12.5f, TEXT_PRIMARY, true);
        label.setSingleLine(true);
        label.setIncludeFontPadding(false);
        pill.addView(label, linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));
        final String url = LocaleController.getString(urlRes);
        pill.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            springBounce(v);
            Browser.openUrl(getParentActivity(), url);
        });
        int left = index == 0 ? 0 : dp(4);
        int right = index == 2 ? 0 : dp(4);
        parent.addView(pill, linearParams(0, dp(46), 1f, left, 0, right, 0));
    }

    // ---- Bento tiles / toggles ---------------------------------------------

    private void addBentoTile(Context context, LinearLayout parent, int column, int titleRes, int subtitleRes,
                              int iconRes, boolean checked, BooleanSetter setter) {
        LinearLayout tile = new LinearLayout(context);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setPadding(dp(14), dp(12), dp(14), dp(12));
        tile.setBackground(makeBg(24f, BG_CONTAINER, true));
        tile.setClickable(true);
        tile.setFocusable(true);
        SkySpringTouch.attachLarge(tile);

        LinearLayout top = new LinearLayout(context);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        tile.addView(top, linearParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36), 0, 0, 0, 0, 0));

        MorphBadgeView badge = new MorphBadgeView(context, iconRes);
        badge.setChecked(checked, false);
        badges.add(badge);
        top.addView(badge, linearParams(dp(36), dp(36), 0, 0, 0, 0, 0));
        top.addView(new View(context), linearParams(0, 1, 1f, 0, 0, 0, 0));

        Switch toggle = createSwitch(context, checked, setter, badge);
        top.addView(toggle, linearParams(dp(46), dp(28), 0, 0, 0, 0, 0));

        TextView title = makeText(context, LocaleController.getString(titleRes), 14f, TEXT_PRIMARY, true);
        title.setSingleLine(true);
        tile.addView(title, linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, dp(10), 0, 0));

        TextView subtitle = makeText(context, LocaleController.getString(subtitleRes), 11f, TEXT_SECONDARY, false);
        subtitle.setMaxLines(2);
        subtitle.setLineSpacing(0f, 0.95f);
        tile.addView(subtitle, linearParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, dp(2), 0, 0));

        tile.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            toggle.setChecked(!toggle.isChecked(), true);
        });

        int left = column == 0 ? 0 : dp(5);
        int right = column == 0 ? dp(5) : 0;
        parent.addView(tile, linearParams(0, dp(118), 1f, left, 0, right, 0));
    }

    private Switch createSwitch(Context context, boolean checked, BooleanSetter setter, MorphBadgeView badge) {
        Switch toggle = new Switch(context);
        toggle.setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked,
                Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
        toggle.setChecked(checked, false);
        toggle.setOnCheckedChangeListener((view, isChecked) -> {
            if (badge != null) {
                badge.setChecked(isChecked, true);
            }
            setter.set(isChecked);
        });
        switches.add(toggle);
        return toggle;
    }

    private LinearLayout createHorizontalToggleCard(Context context, int titleRes, int subtitleRes, int iconRes,
                                                    boolean checked, BooleanSetter setter) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), 0, dp(14), 0);
        card.setBackground(makeBg(24f, BG_CONTAINER, true));
        card.setClickable(true);
        card.setFocusable(true);
        SkySpringTouch.attachLarge(card);

        MorphBadgeView badge = new MorphBadgeView(context, iconRes);
        badge.setChecked(checked, false);
        badges.add(badge);
        card.addView(badge, linearParams(dp(38), dp(38), 0, 0, 0, dp(12), 0));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(makeText(context, LocaleController.getString(titleRes), 15f, TEXT_PRIMARY, true),
                linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0, 0));
        texts.addView(makeText(context, LocaleController.getString(subtitleRes), 11.5f, TEXT_SECONDARY, false),
                linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, dp(2), 0, 0));
        card.addView(texts, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, dp(10), 0));

        Switch toggle = createSwitch(context, checked, setter, badge);
        card.addView(toggle, linearParams(dp(46), dp(28), 0, 0, 0, 0, 0));

        card.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            toggle.setChecked(!toggle.isChecked(), true);
        });
        return card;
    }

    private LinearLayout createCard(Context context, LinearLayout parent, int titleRes, float radiusDp) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(12));
        card.setBackground(makeBg(radiusDp, BG_CONTAINER, true));
        parent.addView(card, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(16), dp(12), dp(16), 0));

        LinearLayout header = new LinearLayout(context);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        card.addView(header, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));
        TextView heading = makeText(context, LocaleController.getString(titleRes), 16f, TEXT_ACCENT, true);
        header.addView(heading, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 0, 0));
        return card;
    }

    private void addPalettePicker(Context context, LinearLayout card) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(8), 0, dp(8));
        card.addView(row, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));

        final int selected = SkyPalette.getCurrentIndex();
        for (int i = 0; i < SkyPalette.COUNT; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setClickable(true);
            item.setFocusable(true);
            item.setPadding(dp(1), dp(2), dp(1), dp(4));
            SkySpringTouch.attach(item);
            item.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                selectPalette(index);
            });

            PaletteDotView dot = new PaletteDotView(context);
            dot.setColor(SkyPalette.getAccent(i));
            dot.setSelectedState(i == selected);
            item.addView(dot, linearParams(dp(30), dp(30), 0, 0, 0, 0, 0));
            paletteDots.add(dot);

            TextView name = new TextView(context);
            name.setText(SkyPalette.getPaletteNameRes(i));
            name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 10f);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            name.setLineSpacing(0f, 0.92f);
            name.setIncludeFontPadding(false);
            name.setTextColor(i == selected ? SkyPalette.getAccent() : SkyPalette.getTextSecondary());
            name.setTypeface(i == selected ? AndroidUtilities.bold() : AndroidUtilities.regular());
            name.setPadding(dp(1), dp(4), dp(1), 0);
            item.addView(name, linearParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, 0, 0));
            paletteNames.add(name);

            row.addView(item, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 0, 0));
        }
    }

    private void addMzSlider(Context context, LinearLayout card, int titleRes, int min, int max,
                             int initialValue, IntSetter setter) {
        LinearLayout wrap = new LinearLayout(context);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.setPadding(0, dp(4), 0, dp(4));
        card.addView(wrap, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));

        LinearLayout labels = new LinearLayout(context);
        labels.setOrientation(LinearLayout.HORIZONTAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        wrap.addView(labels, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));
        TextView title = makeText(context, LocaleController.getString(titleRes), 13f, TEXT_SECONDARY, true);
        labels.addView(title, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 0, 0));
        TextView valueText = makeText(context, initialValue + " dp", 12f, TEXT_ACCENT, true);
        labels.addView(valueText, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0, 0));

        SkyMzSliderView slider = new SkyMzSliderView(context, min, max, initialValue, value -> {
            valueText.setText(value + " dp");
            setter.set(value);
        });
        slider.setContentDescription(LocaleController.getString(titleRes));
        mzSliders.add(slider);
        wrap.addView(slider, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(38), 0, 0, 0, 0, 0));
    }

    private void addAvatarShapePicker(Context context, LinearLayout card) {
        TextView caption = makeText(context, LocaleController.getString(R.string.SkyGramAvatarShape), 13f, TEXT_SECONDARY, true);
        card.addView(caption, linearParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, dp(6), dp(14), 0, dp(6)));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, dp(6));
        card.addView(row, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));

        final int[] labelRes = {
                R.string.SkyGramShapeCookie,
                R.string.SkyGramShapeCircle,
                R.string.SkyGramShapeSquircle
        };
        for (int i = 0; i < labelRes.length; i++) {
            final int index = i;
            final String label = LocaleController.getString(labelRes[i]);
            TextView pill = new TextView(context);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12.5f);
            pill.setGravity(Gravity.CENTER);
            pill.setIncludeFontPadding(false);
            pill.setSingleLine(true);
            pill.setClickable(true);
            pill.setFocusable(true);
            SkySpringTouch.attach(pill);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(18));
            pill.setBackground(bg);
            avatarShapeTexts.add(pill);
            avatarShapeBgs.add(bg);
            avatarShapeLabels.add(label);
            pill.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                springBounce(v);
                selectAvatarShape(index);
            });
            int left = i == 0 ? 0 : dp(4);
            int right = i == 2 ? 0 : dp(4);
            row.addView(pill, linearParams(0, dp(36), 1f, left, 0, right, 0));
        }
        refreshAvatarShapePills();
    }

    private void refreshAvatarShapePills() {
        final int selected = Math.max(0, Math.min(2, ExteraConfig.getSkyAvatarShape()));
        for (int i = 0; i < avatarShapeTexts.size(); i++) {
            final boolean sel = i == selected;
            GradientDrawable bg = avatarShapeBgs.get(i);
            bg.setColor(sel ? SkyPalette.getPill() : SkyPalette.getSurfaceContainerLow());
            TextView pill = avatarShapeTexts.get(i);
            pill.setText((sel ? "\u2713 " : "") + avatarShapeLabels.get(i));
            pill.setTextColor(sel ? SkyPalette.getAccent() : SkyPalette.getTextSecondary());
            pill.setTypeface(sel ? AndroidUtilities.bold() : AndroidUtilities.regular());
            pill.invalidate();
        }
    }

    private void selectAvatarShape(int index) {
        if (ExteraConfig.getSkyAvatarShape() == index) {
            return;
        }
        ExteraConfig.setSkyAvatarShape(index);
        refreshAvatarShapePills();
        if (fragmentView != null) {
            fragmentView.invalidate();
        }
    }

    private void addStylePills(Context context, LinearLayout card) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(2), 0, dp(10));
        card.addView(row, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));

        final int[] labelRes = {
                R.string.SkyGramStyleMd3,
                R.string.SkyGramStyleGlass,
                R.string.SkyGramStyleFluent
        };
        for (int i = 0; i < labelRes.length; i++) {
            final int index = i;
            final String label = LocaleController.getString(labelRes[i]);
            TextView pill = new TextView(context);
            pill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f);
            pill.setGravity(Gravity.CENTER);
            pill.setIncludeFontPadding(false);
            pill.setSingleLine(true);
            pill.setClickable(true);
            pill.setFocusable(true);
            SkySpringTouch.attach(pill);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(18));
            pill.setBackground(bg);
            stylePillTexts.add(pill);
            stylePillBgs.add(bg);
            stylePillLabels.add(label);
            pill.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                springBounce(v);
                selectStyle(index);
            });
            int left = i == 0 ? 0 : dp(4);
            int right = i == 2 ? 0 : dp(4);
            row.addView(pill, linearParams(0, dp(36), 1f, left, 0, right, 0));
        }
        refreshStylePills();
    }

    private void refreshStylePills() {
        final int selected = Math.max(0, Math.min(2, ExteraConfig.getSkyUiStyle()));
        for (int i = 0; i < stylePillTexts.size(); i++) {
            final boolean sel = i == selected;
            GradientDrawable bg = stylePillBgs.get(i);
            bg.setColor(sel ? SkyPalette.getPill() : SkyPalette.getSurfaceContainerLow());
            TextView pill = stylePillTexts.get(i);
            pill.setText((sel ? "\u2713 " : "") + stylePillLabels.get(i));
            pill.setTextColor(sel ? SkyPalette.getAccent() : SkyPalette.getTextSecondary());
            pill.setTypeface(sel ? AndroidUtilities.bold() : AndroidUtilities.regular());
            pill.invalidate();
        }
    }

    private void selectStyle(int index) {
        if (ExteraConfig.getSkyUiStyle() == index) {
            return;
        }
        ExteraConfig.setSkyUiStyle(index);
        refreshStylePills();
    }

    private void addCompactToggle(Context context, LinearLayout card, int titleRes, int iconRes,
                                  boolean checked, BooleanSetter setter) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(46));
        row.setPadding(0, dp(3), 0, dp(3));
        row.setClickable(true);
        row.setFocusable(true);
        SkySpringTouch.attach(row);

        MorphBadgeView badge = new MorphBadgeView(context, iconRes);
        badge.setChecked(checked, false);
        badges.add(badge);
        row.addView(badge, linearParams(dp(34), dp(34), 0, 0, 0, dp(10), 0));

        TextView label = makeText(context, LocaleController.getString(titleRes), 14.5f, TEXT_PRIMARY, false);
        label.setLineSpacing(dp(2), 1f);
        row.addView(label, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, dp(8), 0));

        Switch toggle = createSwitch(context, checked, setter, badge);
        row.addView(toggle, linearParams(dp(46), dp(28), 0, 0, 0, 0, 0));

        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            toggle.setChecked(!toggle.isChecked(), true);
        });
        card.addView(row, linearParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));
    }

    // ---- Sections ----------------------------------------------------------

    private FrameLayout createIconWrap(Context context, int iconRes) {
        FrameLayout wrap = new FrameLayout(context);
        final GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        Runnable apply = () -> {
            bg.setColor(SkyPalette.getPill());
        };
        apply.run();
        refreshers.add(apply);
        wrap.setBackground(bg);
        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setScaleType(ImageView.ScaleType.CENTER);
        icon.setColorFilter(SkyPalette.getAccent());
        refreshers.add(() -> icon.setColorFilter(SkyPalette.getAccent()));
        wrap.addView(icon, new FrameLayout.LayoutParams(dp(18), dp(18), Gravity.CENTER));
        return wrap;
    }

    private LinearLayout createActionCard(Context context, int titleRes, int iconRes, Runnable action) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), 0, dp(12), 0);
        card.setBackground(makeBg(24f, BG_CONTAINER, true));
        card.setClickable(true);
        card.setFocusable(true);
        SkySpringTouch.attachLarge(card);

        card.addView(createIconWrap(context, iconRes), linearParams(dp(34), dp(34), 0, 0, 0, dp(10), 0));
        TextView title = makeText(context, LocaleController.getString(titleRes), 13f, TEXT_PRIMARY, true);
        title.setSingleLine(true);
        card.addView(title, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, 0, 0));

        card.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            springBounce(v);
            if (action != null) {
                action.run();
            }
        });
        return card;
    }

    private LinearLayout createWideActionCard(Context context, int titleRes, int subtitleRes, int iconRes, Runnable action) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(14), 0, dp(14), 0);
        card.setBackground(makeBg(24f, BG_CONTAINER, true));
        card.setClickable(true);
        card.setFocusable(true);
        SkySpringTouch.attachLarge(card);

        if (action == null) {
            // Easter egg card gets a cookie badge instead of a plain round icon.
            MorphBadgeView badge = new MorphBadgeView(context, iconRes);
            badge.setChecked(true, false);
            badges.add(badge);
            card.setTag(badge);
            card.addView(badge, linearParams(dp(40), dp(40), 0, 0, 0, dp(12), 0));
        } else {
            card.addView(createIconWrap(context, iconRes), linearParams(dp(38), dp(38), 0, 0, 0, dp(12), 0));
        }

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(makeText(context, LocaleController.getString(titleRes), 15f, TEXT_PRIMARY, true),
                linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, 0, 0, 0));
        texts.addView(makeText(context, LocaleController.getString(subtitleRes), 11.5f, TEXT_SECONDARY, false),
                linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 0, 0, dp(2), 0, 0));
        card.addView(texts, linearParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f, 0, 0, dp(8), 0));

        if (action != null) {
            TextView chevron = makeText(context, "\u203A", 22f, TEXT_ACCENT, true);
            chevron.setIncludeFontPadding(false);
            card.addView(chevron, linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                    0, 0, 0, 0, 0));
            card.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                springBounce(v);
                action.run();
            });
        }
        return card;
    }

    private View createPillButton(Context context, int iconRes, int labelRes, Runnable action) {
        LinearLayout button = new LinearLayout(context);
        button.setOrientation(LinearLayout.HORIZONTAL);
        button.setGravity(Gravity.CENTER);
        button.setBackground(makeBg(16f, BG_CONTAINER_LOW, true));
        button.setClickable(true);
        button.setFocusable(true);
        SkySpringTouch.attach(button);

        ImageView icon = new ImageView(context);
        icon.setImageResource(iconRes);
        icon.setScaleType(ImageView.ScaleType.CENTER);
        icon.setColorFilter(SkyPalette.getAccent());
        refreshers.add(() -> icon.setColorFilter(SkyPalette.getAccent()));
        button.addView(icon, linearParams(dp(18), dp(18), 0, 0, 0, dp(6), 0));

        TextView label = makeText(context, LocaleController.getString(labelRes), 13.5f, TEXT_ACCENT, true);
        label.setSingleLine(true);
        label.setIncludeFontPadding(false);
        button.addView(label, linearParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT,
                0, 0, 0, 0, 0));

        button.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            springBounce(v);
            action.run();
        });
        return button;
    }

    // ---- Actions -----------------------------------------------------------

    private void openMyProfile() {
        Bundle args = new Bundle();
        args.putLong("user_id", UserConfig.getInstance(currentAccount).getClientUserId());
        args.putBoolean("my_profile", true);
        presentFragment(new ProfileActivity(args));
    }

    private void openLoginProtection() {
        final boolean hasPasscode = SharedConfig.passcodeHash != null && !SharedConfig.passcodeHash.isEmpty();
        presentFragment(new PasscodeActivity(hasPasscode
                ? PasscodeActivity.TYPE_MANAGE_CODE_SETTINGS
                : PasscodeActivity.TYPE_SETUP_CODE));
    }

    private void startImportSettingsPicker() {
        if (getParentActivity() == null) {
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            startActivityForResult(intent, REQUEST_IMPORT_SETTINGS);
        } catch (Exception e) {
            Toast.makeText(getParentActivity(), R.string.SkyGramImportFailed, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_IMPORT_SETTINGS) {
            if (resultCode != Activity.RESULT_OK || data == null || data.getData() == null || getParentActivity() == null) {
                return;
            }
            final Uri uri = data.getData();
            final Activity activity = getParentActivity();
            final Context appContext = activity.getApplicationContext();
            new Thread(() -> {
                final File tmp = new File(appContext.getCacheDir(), "skygram_import.extera");
                boolean copied = false;
                try (InputStream in = appContext.getContentResolver().openInputStream(uri);
                     FileOutputStream out = new FileOutputStream(tmp)) {
                    if (in != null) {
                        byte[] buf = new byte[8192];
                        int n;
                        while ((n = in.read(buf)) > 0) {
                            out.write(buf, 0, n);
                        }
                        copied = true;
                    }
                } catch (Exception ignored) {
                }
                final boolean ok = copied;
                AndroidUtilities.runOnUIThread(() -> {
                    if (!ok || getParentActivity() == null || getParentLayout() == null) {
                        Toast.makeText(appContext, R.string.SkyGramImportFailed, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        PreferencesUtils.getInstance().importSettings(tmp, getParentActivity(), getParentLayout());
                        Toast.makeText(appContext, R.string.SkyGramImported, Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(appContext, R.string.SkyGramImportFailed, Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
            return;
        }
        super.onActivityResultFragment(requestCode, resultCode, data);
    }

    private void onCloudClick(View v) {
        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        bounceCloud();
        showRandomQuote();
    }

    private void bounceCloud() {
        if (cloudView == null) {
            return;
        }
        if (cloudSpring != null) {
            cloudSpring.cancel();
        }
        cloudView.setScaleX(0.84f);
        cloudView.setScaleY(0.84f);
        SpringAnimation spring = new SpringAnimation(cloudView, DynamicAnimation.SCALE_X);
        spring.setSpring(new SpringForce(1f)
                .setStiffness(SpringForce.STIFFNESS_LOW)
                .setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY));
        cloudSpring = spring;
        spring.start();
        new SpringAnimation(cloudView, DynamicAnimation.SCALE_Y)
                .setSpring(new SpringForce(1f)
                        .setStiffness(SpringForce.STIFFNESS_LOW)
                        .setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY))
                .start();
    }

    private void showRandomQuote() {
        if (getParentActivity() == null) {
            return;
        }
        String[] quotes = getParentActivity().getResources().getStringArray(R.array.SkyGramQuotes);
        if (quotes != null && quotes.length > 0) {
            Toast.makeText(getParentActivity(), quotes[random.nextInt(quotes.length)], Toast.LENGTH_SHORT).show();
        }
    }

    private void selectPalette(int index) {
        if (ExteraConfig.getSkyPalette() == index) {
            return;
        }
        ExteraConfig.setSkyPalette(index);
        Theme.refreshThemeColors();
        refreshPaletteUi();
        for (AaBadgeView aa : aaBadges) {
            aa.spin();
        }
    }

    // ---- Palette refresh ---------------------------------------------------

    private void refreshPaletteUi() {
        if (rootView != null) {
            rootView.setBackgroundColor(SkyPalette.getSurface());
            rootView.invalidate();
        }
        if (heroBackground != null) {
            heroBackground.invalidateSelf();
        }
        for (int i = 0; i < refreshers.size(); i++) {
            refreshers.get(i).run();
        }
        final int accent = SkyPalette.getAccent();
        final int selected = SkyPalette.getCurrentIndex();
        for (int i = 0; i < paletteDots.size(); i++) {
            PaletteDotView dot = paletteDots.get(i);
            if (dot != null) {
                dot.setColor(SkyPalette.getAccent(i));
                dot.setSelectedState(i == selected);
                dot.invalidate();
            }
            TextView name = paletteNames.get(i);
            if (name != null) {
                name.setTextColor(i == selected ? accent : SkyPalette.getTextSecondary());
                name.setTypeface(i == selected ? AndroidUtilities.bold() : AndroidUtilities.regular());
                name.invalidate();
            }
        }
        refreshStylePills();
        refreshAvatarShapePills();
        for (MorphBadgeView badge : badges) {
            badge.refreshColors();
        }
        for (Switch toggle : switches) {
            toggle.updateColors();
            toggle.invalidate();
        }
        for (AaBadgeView aa : aaBadges) {
            aa.invalidate();
        }
        for (MiniAvatarView avatar : miniAvatars) {
            avatar.invalidate();
        }
        for (SkyMzSliderView slider : mzSliders) {
            slider.invalidate();
        }
        if (cloudView != null) {
            cloudView.invalidate();
        }
        if (fragmentView != null) {
            fragmentView.invalidate();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (simpleActionBar != null) {
            simpleActionBar.setVisibility(View.GONE);
        }
        refreshPaletteUi();
        if (fragmentView != null) {
            fragmentView.requestLayout();
        }
    }

    // ---- Custom drawables & views -----------------------------------------

    private static final class HeroBackgroundDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path clipPath = new Path();
        private final Path wavePath = new Path();
        private final RectF rect = new RectF();

        @Override
        public void draw(@NonNull Canvas canvas) {
            final Rect bounds = getBounds();
            if (bounds.isEmpty()) {
                return;
            }
            final float radius = dp(28);
            rect.set(bounds);
            paint.setShader(new LinearGradient(0, bounds.top, 0, bounds.bottom,
                    SkyPalette.getHeroStart(), SkyPalette.getHeroEnd(), Shader.TileMode.CLAMP));
            canvas.drawRoundRect(rect, radius, radius, paint);

            clipPath.rewind();
            clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
            final int save = canvas.save();
            canvas.clipPath(clipPath);
            paint.setShader(null);

            final float left = bounds.left;
            final float top = bounds.top;
            final float right = bounds.right;
            final float bottom = bounds.bottom;
            final float w = bounds.width();
            final float h = bounds.height();

            // Soft translucent Material You blobs behind the cloud.
            paint.setColor(SkyPalette.isDark() ? 0x14FFFFFF : 0x1FFFFFFF);
            canvas.drawCircle(left + w * 0.16f, top + h * 0.22f, h * 0.48f, paint);
            paint.setColor(Theme.multAlpha(SkyPalette.getAccent(), 0.055f));
            canvas.drawCircle(right - w * 0.04f, bottom - h * 0.02f, h * 0.55f, paint);

            // First translucent wave.
            wavePath.rewind();
            wavePath.moveTo(left - w * 0.1f, top + h * 0.68f);
            wavePath.cubicTo(left + w * 0.18f, top + h * 0.48f, left + w * 0.38f, top + h * 0.88f, left + w * 0.62f, top + h * 0.66f);
            wavePath.cubicTo(left + w * 0.78f, top + h * 0.52f, right - w * 0.08f, top + h * 0.64f, right + w * 0.1f, top + h * 0.53f);
            wavePath.lineTo(right + w * 0.1f, bottom + h * 0.12f);
            wavePath.lineTo(left - w * 0.1f, bottom + h * 0.12f);
            wavePath.close();
            paint.setColor(SkyPalette.isDark() ? 0x14FFFFFF : 0x30FFFFFF);
            canvas.drawPath(wavePath, paint);

            // Second wave with a hint of the active palette accent.
            wavePath.rewind();
            wavePath.moveTo(left - w * 0.1f, top + h * 0.86f);
            wavePath.cubicTo(left + w * 0.2f, top + h * 0.72f, left + w * 0.42f, top + h * 0.98f, left + w * 0.66f, top + h * 0.82f);
            wavePath.cubicTo(left + w * 0.82f, top + h * 0.72f, right - w * 0.05f, top + h * 0.80f, right + w * 0.1f, top + h * 0.70f);
            wavePath.lineTo(right + w * 0.1f, bottom + h * 0.12f);
            wavePath.lineTo(left - w * 0.1f, bottom + h * 0.12f);
            wavePath.close();
            paint.setColor(Theme.multAlpha(SkyPalette.getAccent(), 0.075f));
            canvas.drawPath(wavePath, paint);

            canvas.restoreToCount(save);
        }

        @Override
        public void setAlpha(int alpha) {
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter colorFilter) {
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSPARENT;
        }
    }

    private static final class MorphBadgeView extends View {
        private final SkyMorphBadgeDrawable badgeDrawable = new SkyMorphBadgeDrawable();
        private final Drawable icon;

        MorphBadgeView(Context context, int iconRes) {
            super(context);
            icon = ContextCompat.getDrawable(context, iconRes);
            badgeDrawable.setColor(SkyPalette.getPill());
            setBackground(badgeDrawable);
            setWillNotDraw(false);
        }

        void setChecked(boolean checked, boolean animate) {
            if (animate) {
                badgeDrawable.animateTo(checked, true);
            } else {
                badgeDrawable.jumpTo(checked);
            }
            invalidate();
        }

        /** Playful spring spin used by the "Смешнявки" easter egg. */
        void spin() {
            badgeDrawable.animateTo(true, true);
            invalidate();
        }

        void refreshColors() {
            badgeDrawable.setColor(SkyPalette.getPill());
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (icon == null) {
                return;
            }
            final int w = getWidth();
            final int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            final int size = dp(20);
            final int left = (w - size) / 2;
            final int top = (h - size) / 2;
            icon.setBounds(left, top, left + size, top + size);
            DrawableCompat.setTint(icon, ColorUtils.blendARGB(
                    SkyPalette.getAccent(), SkyPalette.getPill(), badgeDrawable.getMorph()));
            icon.draw(canvas);
        }
    }

    private static final class AaBadgeView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final OvershootInterpolator overshoot = new OvershootInterpolator(1.5f);
        private float rotation;
        private ValueAnimator animator;
        private int cachedW = -1;
        private int cachedH = -1;

        AaBadgeView(Context context) {
            super(context);
            textPaint.setTextAlign(Paint.Align.CENTER);
            textPaint.setTypeface(AndroidUtilities.bold());
            textPaint.setTextSize(dp(13));
            setClickable(true);
            setFocusable(true);
            setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                spin();
            });
        }

        void spin() {
            if (animator != null) {
                animator.cancel();
            }
            final float start = rotation;
            ValueAnimator va = ValueAnimator.ofFloat(0f, 1f);
            va.setDuration(520L);
            va.setInterpolator(overshoot);
            va.addUpdateListener(a -> {
                rotation = start + 360f * (float) a.getAnimatedValue();
                invalidate();
            });
            animator = va;
            va.start();
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            if (animator != null) {
                animator.cancel();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int w = getWidth();
            final int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            final float cx = w / 2f;
            final float cy = h / 2f;
            final float half = Math.min(w, h) / 2f * 0.94f;
            if (cachedW != w || cachedH != h) {
                cachedW = w;
                cachedH = h;
                path.rewind();
                final int steps = 120;
                for (int i = 0; i <= steps; i++) {
                    double angle = Math.PI * 2.0 * i / steps;
                    float cookieFactor = 0.965f + 0.035f * (float) Math.cos(12.0 * angle);
                    float r = half * cookieFactor;
                    float x = cx + r * (float) Math.cos(angle);
                    float y = cy + r * (float) Math.sin(angle);
                    if (i == 0) {
                        path.moveTo(x, y);
                    } else {
                        path.lineTo(x, y);
                    }
                }
                path.close();
            }
            canvas.save();
            canvas.rotate(rotation, cx, cy);
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setColor(SkyPalette.getPill());
            canvas.drawPath(path, fillPaint);
            textPaint.setColor(SkyPalette.getAccent());
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float baseline = cy - (fm.ascent + fm.descent) / 2f;
            canvas.drawText("Aa", cx, baseline, textPaint);
            canvas.restore();
        }
    }

    private static final class MiniAvatarView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glyphPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private int cachedW = -1;
        private int cachedH = -1;

        MiniAvatarView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int w = getWidth();
            final int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            final float cx = w / 2f;
            final float cy = h / 2f;
            final float half = Math.min(w, h) / 2f * 0.94f;
            if (cachedW != w || cachedH != h) {
                cachedW = w;
                cachedH = h;
                path.rewind();
                final int steps = 120;
                for (int i = 0; i <= steps; i++) {
                    double angle = Math.PI * 2.0 * i / steps;
                    float cookieFactor = 0.965f + 0.035f * (float) Math.cos(12.0 * angle);
                    float r = half * cookieFactor;
                    float x = cx + r * (float) Math.cos(angle);
                    float y = cy + r * (float) Math.sin(angle);
                    if (i == 0) {
                        path.moveTo(x, y);
                    } else {
                        path.lineTo(x, y);
                    }
                }
                path.close();
            }
            fillPaint.setStyle(Paint.Style.FILL);
            fillPaint.setShader(new LinearGradient(cx - half, cy - half, cx + half, cy + half,
                    SkyPalette.getAccent(), SkyPalette.getPill(), Shader.TileMode.CLAMP));
            canvas.drawPath(path, fillPaint);
            fillPaint.setShader(null);

            glyphPaint.setColor(SkyPalette.isDark() ? 0xFF0D151E : Color.WHITE);
            final float r = half;
            canvas.drawCircle(cx - r * 0.22f, cy + r * 0.06f, r * 0.24f, glyphPaint);
            canvas.drawCircle(cx, cy - r * 0.08f, r * 0.30f, glyphPaint);
            canvas.drawCircle(cx + r * 0.26f, cy + r * 0.08f, r * 0.20f, glyphPaint);
            canvas.drawRoundRect(cx - r * 0.45f, cy + r * 0.05f, cx + r * 0.45f, cy + r * 0.28f,
                    r * 0.14f, r * 0.14f, glyphPaint);
        }
    }

    /** Material 3 Expressive slider: 16dp track, 8dp radius, step dots and a 4x28dp thumb with a 4dp gap. */
    private static final class SkyMzSliderView extends View {
        private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private final int min;
        private final int max;
        private final IntSetter listener;
        private int value;

        SkyMzSliderView(Context context, int min, int max, int value, IntSetter listener) {
            super(context);
            this.min = min;
            this.max = Math.max(min + 1, max);
            this.value = Math.max(min, Math.min(this.max, value));
            this.listener = listener;
            setClickable(true);
            setFocusable(true);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(resolveSize(dp(240), widthMeasureSpec), resolveSize(dp(38), heightMeasureSpec));
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (!isEnabled()) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(true);
                    }
                    updateFromTouch(event.getX());
                    return true;
                case MotionEvent.ACTION_MOVE:
                    updateFromTouch(event.getX());
                    return true;
                case MotionEvent.ACTION_UP:
                    updateFromTouch(event.getX());
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(false);
                    }
                    performClick();
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    if (getParent() != null) {
                        getParent().requestDisallowInterceptTouchEvent(false);
                    }
                    return true;
                default:
                    return super.onTouchEvent(event);
            }
        }

        @Override
        public boolean performClick() {
            return super.performClick();
        }

        private void updateFromTouch(float x) {
            final float left = dp(4);
            final float right = Math.max(left + 1f, getWidth() - dp(4));
            final float fraction = Math.max(0f, Math.min(1f, (x - left) / (right - left)));
            final int next = Math.max(min, Math.min(max, Math.round(min + fraction * (max - min))));
            if (next != value) {
                value = next;
                if (listener != null) {
                    listener.set(value);
                }
                invalidate();
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final int w = getWidth();
            final int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            final float left = dp(4);
            final float right = w - dp(4);
            final float cy = h / 2f;
            final float trackHeight = dp(16);
            final float trackRadius = dp(8);
            final float fraction = (value - min) / (float) (max - min);
            final float thumbX = left + (right - left) * fraction;
            final float gap = dp(4);
            final float thumbHalf = dp(2);
            final float thumbHeight = dp(28);

            trackPaint.setColor(SkyPalette.getNestedPill());
            final float rightStart = Math.min(right, thumbX + thumbHalf + gap);
            if (rightStart < right) {
                rect.set(rightStart, cy - trackHeight / 2f, right, cy + trackHeight / 2f);
                canvas.drawRoundRect(rect, trackRadius, trackRadius, trackPaint);
            }
            fillPaint.setColor(SkyPalette.getAccent());
            final float leftEnd = Math.max(left, thumbX - thumbHalf - gap);
            if (leftEnd > left) {
                rect.set(left, cy - trackHeight / 2f, leftEnd, cy + trackHeight / 2f);
                canvas.drawRoundRect(rect, trackRadius, trackRadius, fillPaint);
            }

            // Step dots.
            final int steps = max - min;
            for (int i = 0; i <= steps; i++) {
                final float sx = left + (right - left) * i / (float) steps;
                final boolean active = sx <= thumbX;
                dotPaint.setColor(active ? SkyPalette.getAccent() : SkyPalette.getOnSurfaceVariant());
                dotPaint.setAlpha(active ? 210 : 110);
                canvas.drawCircle(sx, cy, dp(1.35f), dotPaint);
            }
            dotPaint.setAlpha(255);

            // 4dp wide, 28dp tall thumb.
            thumbPaint.setColor(SkyPalette.getAccent());
            rect.set(thumbX - thumbHalf, cy - thumbHeight / 2f, thumbX + thumbHalf, cy + thumbHeight / 2f);
            canvas.drawRoundRect(rect, dp(2), dp(2), thumbPaint);
        }
    }

    private static final class PaletteDotView extends View {
        private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint checkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path checkPath = new Path();
        private int color;
        private boolean selected;

        PaletteDotView(Context context) {
            super(context);
            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(dp(2));
            checkPaint.setStyle(Paint.Style.STROKE);
            checkPaint.setStrokeWidth(dp(2));
            checkPaint.setStrokeCap(Paint.Cap.ROUND);
            checkPaint.setStrokeJoin(Paint.Join.ROUND);
            checkPaint.setColor(Color.WHITE);
        }

        void setColor(int color) {
            this.color = color;
        }

        void setSelectedState(boolean selected) {
            this.selected = selected;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            final float cx = getWidth() / 2f;
            final float cy = getHeight() / 2f;
            final float radius = Math.min(getWidth(), getHeight()) / 2f - dp(4);
            if (radius <= 0) {
                return;
            }
            if (selected) {
                ringPaint.setColor(color);
                ringPaint.setStrokeWidth(dp(2));
                canvas.drawCircle(cx, cy, radius + dp(2.5f), ringPaint);
            } else {
                ringPaint.setColor(ColorUtils.setAlphaComponent(color, 0x44));
                ringPaint.setStrokeWidth(dp(1));
                canvas.drawCircle(cx, cy, radius + dp(1.5f), ringPaint);
            }
            fillPaint.setColor(color);
            canvas.drawCircle(cx, cy, radius, fillPaint);
            if (selected) {
                checkPath.rewind();
                checkPath.moveTo(cx - radius * 0.38f, cy + radius * 0.02f);
                checkPath.lineTo(cx - radius * 0.08f, cy + radius * 0.32f);
                checkPath.lineTo(cx + radius * 0.42f, cy - radius * 0.30f);
                canvas.drawPath(checkPath, checkPaint);
            }
        }
    }
}
