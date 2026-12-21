package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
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
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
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
import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.SkyPalette;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.Switch;

import java.util.ArrayList;
import java.util.Random;

/**
 * SkyGram settings screen: Pixel-style Material 3 cards on a pastel sky background,
 * with a waving hero cloud, four sky palettes and rotating circle-to-cookie toggle badges.
 */
public class SkyGramPreferencesActivity extends BaseFragment {

    private interface BooleanSetter {
        void set(boolean value);
    }

    private final ArrayList<View> cardViews = new ArrayList<>();
    private final ArrayList<GradientDrawable> cardBackgrounds = new ArrayList<>();
    private final ArrayList<TextView> cardHeadings = new ArrayList<>();
    private final ArrayList<TextView> toggleLabels = new ArrayList<>();
    private final ArrayList<MorphBadgeView> badges = new ArrayList<>();
    private final ArrayList<Switch> switches = new ArrayList<>();
    private final ArrayList<PaletteDotView> paletteDots = new ArrayList<>();
    private final ArrayList<TextView> paletteNames = new ArrayList<>();

    private FrameLayout rootView;
    private HeroBackgroundDrawable heroBackground;
    private TextView heroTitle;
    private GradientDrawable heroPillBg;
    private TextView heroPill;
    private GradientDrawable backPillBg;
    private TextView backPill;
    private ImageView cloudView;
    private SpringAnimation cloudSpring;
    private final Random random = new Random();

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
        rootView.setBackgroundColor(SkyPalette.getBackground());
        fragmentView = rootView;

        final int safeTop = AndroidUtilities.statusBarHeight + dp(12);

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        rootView.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, safeTop + dp(38) + dp(14), 0, dp(32));
        scrollView.addView(content, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.START));

        // Hero card
        FrameLayout hero = new FrameLayout(context);
        hero.setClickable(true);
        hero.setFocusable(true);
        hero.setElevation(dp(1));
        heroBackground = new HeroBackgroundDrawable();
        hero.setBackground(heroBackground);
        hero.setOnClickListener(this::onCloudClick);
        content.addView(hero, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 16, 0, 16, 0));

        LinearLayout heroInner = new LinearLayout(context);
        heroInner.setOrientation(LinearLayout.VERTICAL);
        heroInner.setGravity(Gravity.CENTER_HORIZONTAL);
        heroInner.setPadding(dp(24), dp(22), dp(24), dp(20));
        hero.addView(heroInner, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        cloudView = new ImageView(context);
        cloudView.setImageResource(R.drawable.ic_skygram_cloud);
        cloudView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cloudView.setContentDescription(LocaleController.getString(R.string.SkyGramTapHint));
        cloudView.setClickable(true);
        cloudView.setFocusable(true);
        cloudView.setOnClickListener(this::onCloudClick);
        heroInner.addView(cloudView, LayoutHelper.createLinear(138, 114, Gravity.CENTER_HORIZONTAL));

        heroTitle = new TextView(context);
        heroTitle.setText(LocaleController.getString(R.string.exteraAppName));
        heroTitle.setTextColor(SkyPalette.getAccent());
        heroTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 30);
        heroTitle.setTypeface(AndroidUtilities.bold());
        heroTitle.setGravity(Gravity.CENTER);
        heroInner.addView(heroTitle, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 0, 2, 0, 0));

        heroPill = new TextView(context);
        heroPill.setText(LocaleController.getString(R.string.SkyGramEditionPill));
        heroPill.setTextColor(SkyPalette.getAccent());
        heroPill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        heroPill.setTypeface(AndroidUtilities.bold());
        heroPill.setGravity(Gravity.CENTER);
        heroPill.setIncludeFontPadding(false);
        heroPill.setPadding(dp(14), dp(6), dp(14), dp(6));
        heroPillBg = new GradientDrawable();
        heroPillBg.setShape(GradientDrawable.RECTANGLE);
        heroPillBg.setCornerRadius(dp(14));
        heroPillBg.setColor(SkyPalette.getPill());
        heroPill.setBackground(heroPillBg);
        heroInner.addView(heroPill, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 0, 10, 0, 0));

        TextView hint = new TextView(context);
        hint.setText(LocaleController.getString(R.string.SkyGramTapHint));
        hint.setTextColor(SkyPalette.getTextSecondary());
        hint.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12);
        hint.setGravity(Gravity.CENTER);
        heroInner.addView(hint, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 0, 8, 0, 0));

        // Card 1: Material You design
        LinearLayout designCard = createCard(context, content, R.string.SkyGramDesignCard);
        addPalettePicker(context, designCard);
        addToggle(context, designCard, R.string.SkyGramSkyTheme, R.drawable.menu_day_mode_solar,
                ExteraConfig.getSkyTheme(), value -> {
                    ExteraConfig.setSkyTheme(value);
                    Theme.refreshThemeColors();
                    refreshPaletteUi();
                });
        addToggle(context, designCard, R.string.SkyGramCookieAvatars, R.drawable.filled_profile_photo,
                ExteraConfig.getCookieAvatars(), value -> ExteraConfig.setCookieAvatars(value));
        addToggle(context, designCard, R.string.SkyGramPlayerSwipe, R.drawable.ic_action_play,
                ExteraConfig.getSkyPlayerSwipe(), value -> {
                    ExteraConfig.setSkyPlayerSwipe(value);
                    ExteraConfig.setNewPlayerStyle(value);
                });

        // Card 2: Ghost mode
        LinearLayout ghostCard = createCard(context, content, R.string.SkyGramGhostCard);
        addToggle(context, ghostCard, R.string.SkyGramGhostRead, R.drawable.msg2_secret,
                ExteraConfig.getGhostReadMessages(), value -> ExteraConfig.setGhostReadMessages(value));
        addToggle(context, ghostCard, R.string.SkyGramGhostTyping, R.drawable.menu_hide_from_profile,
                ExteraConfig.getGhostHideTyping(), value -> ExteraConfig.setGhostHideTyping(value));
        addToggle(context, ghostCard, R.string.SkyGramGhostStories, R.drawable.outline_profile_story,
                ExteraConfig.getGhostHideStories(), value -> ExteraConfig.setGhostHideStories(value));

        // Card 3: Fun & tricks
        LinearLayout funCard = createCard(context, content, R.string.SkyGramFunCard);
        addToggle(context, funCard, R.string.SkyGramSkyRain, R.drawable.weather_rainy,
                ExteraConfig.getSkyRain(), value -> ExteraConfig.setSkyRain(value));
        addToggle(context, funCard, R.string.SkyGramFakePentagon, R.drawable.outline_shield_plain_24,
                ExteraConfig.getFakePentagonStatus(), value -> ExteraConfig.setFakePentagonStatus(value));
        addToggle(context, funCard, R.string.SkyGramAntiDelete, R.drawable.menu_reaction_delete_24,
                ExteraConfig.getAntiDeleteMessages(), value -> ExteraConfig.setAntiDeleteMessages(value));

        // Translucent floating back pill
        backPill = new TextView(context);
        backPill.setText("\u2039  " + LocaleController.getString(R.string.SkyGramBack));
        backPill.setTextColor(SkyPalette.getAccent());
        backPill.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14);
        backPill.setTypeface(AndroidUtilities.bold());
        backPill.setGravity(Gravity.CENTER);
        backPill.setIncludeFontPadding(false);
        backPill.setPadding(dp(16), 0, dp(16), 0);
        backPillBg = new GradientDrawable();
        backPillBg.setShape(GradientDrawable.RECTANGLE);
        backPillBg.setCornerRadius(dp(19));
        backPillBg.setColor(0xCCFFFFFF);
        backPillBg.setStroke(Math.max(1, dp(1)), SkyPalette.getOutline());
        backPill.setBackground(backPillBg);
        backPill.setElevation(dp(1));
        backPill.setClickable(true);
        backPill.setFocusable(true);
        backPill.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            finishFragment();
        });
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, dp(38));
        backLp.gravity = Gravity.TOP | Gravity.START;
        backLp.leftMargin = dp(16);
        backLp.topMargin = safeTop;
        rootView.addView(backPill, backLp);

        refreshPaletteUi();
        return rootView;
    }

    private void onCloudClick(View v) {
        if (cloudView == null) {
            return;
        }
        cloudView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        if (cloudSpring != null) {
            cloudSpring.cancel();
        }
        SpringAnimation spring = new SpringAnimation(new FloatValueHolder(1f));
        spring.setStartValue(0.84f);
        spring.setSpring(new SpringForce(1f)
                .setStiffness(SpringForce.STIFFNESS_LOW)
                .setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY));
        spring.addUpdateListener((animation, value, velocity) -> {
            cloudView.setScaleX(value);
            cloudView.setScaleY(value);
        });
        cloudSpring = spring;
        spring.start();

        String[] quotes = v.getContext().getResources().getStringArray(R.array.SkyGramQuotes);
        if (quotes != null && quotes.length > 0) {
            String quote = quotes[random.nextInt(quotes.length)];
            Toast.makeText(v.getContext(), quote, Toast.LENGTH_SHORT).show();
        }
    }

    private LinearLayout createCard(Context context, LinearLayout parent, int titleRes) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int padH = dp(18);
        card.setPadding(padH, dp(16), padH, dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SkyPalette.getSurface());
        bg.setCornerRadius(dp(24));
        bg.setStroke(Math.max(1, dp(1)), SkyPalette.getOutline());
        card.setBackground(bg);
        card.setElevation(dp(1));
        parent.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 16, 12, 16, 0));
        cardViews.add(card);
        cardBackgrounds.add(bg);

        TextView heading = new TextView(context);
        heading.setText(titleRes);
        heading.setTextColor(SkyPalette.getAccent());
        heading.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        heading.setTypeface(AndroidUtilities.bold());
        heading.setPadding(0, 0, 0, dp(6));
        card.addView(heading, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        cardHeadings.add(heading);
        return card;
    }

    private void addPalettePicker(Context context, LinearLayout card) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(2), 0, dp(8));
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));

        final int selected = SkyPalette.getCurrentIndex();
        for (int i = 0; i < SkyPalette.COUNT; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER_HORIZONTAL);
            item.setClickable(true);
            item.setFocusable(true);
            item.setPadding(dp(2), dp(2), dp(2), dp(4));
            item.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                selectPalette(index);
            });

            PaletteDotView dot = new PaletteDotView(context);
            dot.setColor(SkyPalette.getAccent(i));
            dot.setSelectedState(i == selected);
            item.addView(dot, LayoutHelper.createLinear(34, 34, Gravity.CENTER_HORIZONTAL));
            paletteDots.add(dot);

            TextView name = new TextView(context);
            name.setText(SkyPalette.getPaletteNameRes(i));
            name.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11);
            name.setGravity(Gravity.CENTER);
            name.setMaxLines(2);
            name.setLineSpacing(0f, 0.95f);
            name.setTextColor(i == selected ? SkyPalette.getAccent() : SkyPalette.getTextSecondary());
            name.setTypeface(i == selected ? AndroidUtilities.bold() : AndroidUtilities.regular());
            name.setPadding(dp(2), dp(4), dp(2), 0);
            item.addView(name, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT, Gravity.CENTER_HORIZONTAL));
            paletteNames.add(name);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            row.addView(item, lp);
        }
    }

    private void selectPalette(int index) {
        if (ExteraConfig.getSkyPalette() == index) {
            return;
        }
        ExteraConfig.setSkyPalette(index);
        Theme.refreshThemeColors();
        refreshPaletteUi();
    }

    private void addToggle(Context context, LinearLayout card, int titleRes, int iconRes, boolean checked, BooleanSetter setter) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setMinimumHeight(dp(48));
        row.setPadding(0, dp(5), 0, dp(5));

        MorphBadgeView badge = new MorphBadgeView(context, iconRes);
        badge.setChecked(checked, false);
        badges.add(badge);
        row.addView(badge, LayoutHelper.createLinear(38, 38, Gravity.CENTER_VERTICAL, 0, 0, 12, 0));

        TextView label = new TextView(context);
        label.setText(titleRes);
        label.setTextColor(SkyPalette.getTextPrimary());
        label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        label.setTypeface(AndroidUtilities.regular());
        label.setLineSpacing(dp(2), 1f);
        toggleLabels.add(label);
        row.addView(label, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));

        Switch toggle = new Switch(context);
        toggle.setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked,
                Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
        toggle.setChecked(checked, false);
        toggle.setOnCheckedChangeListener((view, isChecked) -> {
            badge.setChecked(isChecked, true);
            setter.set(isChecked);
        });
        switches.add(toggle);
        row.addView(toggle, LayoutHelper.createLinear(50, 30, Gravity.CENTER_VERTICAL, 12, 0, 2, 0));

        row.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            toggle.setChecked(!toggle.isChecked(), true);
        });
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    private void refreshPaletteUi() {
        final int accent = SkyPalette.getAccent();
        if (rootView != null) {
            rootView.setBackgroundColor(SkyPalette.getBackground());
            rootView.invalidate();
        }
        if (heroBackground != null) {
            heroBackground.invalidateSelf();
        }
        if (heroTitle != null) {
            heroTitle.setTextColor(accent);
            heroTitle.invalidate();
        }
        if (heroPillBg != null) {
            heroPillBg.setColor(SkyPalette.getPill());
        }
        if (heroPill != null) {
            heroPill.setTextColor(accent);
            heroPill.invalidate();
        }
        if (backPillBg != null) {
            backPillBg.setColor(0xCCFFFFFF);
            backPillBg.setStroke(Math.max(1, dp(1)), SkyPalette.getOutline());
        }
        if (backPill != null) {
            backPill.setTextColor(accent);
            backPill.invalidate();
        }
        for (GradientDrawable bg : cardBackgrounds) {
            bg.setColor(SkyPalette.getSurface());
            bg.setStroke(Math.max(1, dp(1)), SkyPalette.getOutline());
        }
        for (View card : cardViews) {
            card.invalidate();
        }
        for (TextView heading : cardHeadings) {
            heading.setTextColor(accent);
        }
        for (TextView label : toggleLabels) {
            label.setTextColor(SkyPalette.getTextPrimary());
        }
        final int selected = SkyPalette.getCurrentIndex();
        for (int i = 0; i < paletteDots.size(); i++) {
            PaletteDotView dot = paletteDots.get(i);
            if (dot != null) {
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
        for (MorphBadgeView badge : badges) {
            badge.invalidate();
        }
        for (Switch toggle : switches) {
            toggle.updateColors();
            toggle.invalidate();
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
            paint.setColor(0x1FFFFFFF);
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
            paint.setColor(0x30FFFFFF);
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
        private final Path shapePath = new Path();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Drawable icon;
        private final OvershootInterpolator overshoot = new OvershootInterpolator(1.6f);
        private boolean checked;
        private float morph;
        private float rotation;
        private ValueAnimator animator;

        MorphBadgeView(Context context, int iconRes) {
            super(context);
            Drawable drawable = ContextCompat.getDrawable(context, iconRes);
            icon = drawable != null ? drawable.mutate() : null;
        }

        void setChecked(boolean checked, boolean animate) {
            this.checked = checked;
            final float targetMorph = checked ? 1f : 0f;
            final float targetRotation = checked ? 360f : 0f;
            if (!animate) {
                cancelAnimator();
                morph = targetMorph;
                rotation = targetRotation;
                invalidate();
                return;
            }
            cancelAnimator();
            final float startMorph = morph;
            final float startRotation = rotation;
            ValueAnimator valueAnimator = ValueAnimator.ofFloat(0f, 1f);
            valueAnimator.setDuration(520L);
            valueAnimator.setInterpolator(overshoot);
            valueAnimator.addUpdateListener(animation -> {
                float t = (float) animation.getAnimatedValue();
                morph = Math.max(0f, Math.min(1f, startMorph + (targetMorph - startMorph) * t));
                rotation = startRotation + (targetRotation - startRotation) * t;
                invalidate();
            });
            valueAnimator.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    morph = targetMorph;
                    rotation = targetRotation;
                    invalidate();
                }
            });
            animator = valueAnimator;
            valueAnimator.start();
        }

        private void cancelAnimator() {
            if (animator != null) {
                ValueAnimator running = animator;
                animator = null;
                running.cancel();
            }
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            cancelAnimator();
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
            final float m = morph;
            final int steps = 160;
            shapePath.rewind();
            for (int i = 0; i <= steps; i++) {
                double angle = Math.PI * 2.0 * i / steps;
                float cookieFactor = 0.89f + 0.09f * (float) Math.cos(12.0 * angle);
                float factor = 1f + (cookieFactor - 1f) * m;
                float x = cx + half * factor * (float) Math.cos(angle);
                float y = cy + half * factor * (float) Math.sin(angle);
                if (i == 0) {
                    shapePath.moveTo(x, y);
                } else {
                    shapePath.lineTo(x, y);
                }
            }
            shapePath.close();

            paint.setStyle(Paint.Style.FILL);
            paint.setShader(null);
            paint.setColor(ColorUtils.blendARGB(SkyPalette.getPill(), SkyPalette.getAccent(), m));
            canvas.save();
            canvas.rotate(rotation, cx, cy);
            canvas.drawPath(shapePath, paint);
            if (icon != null) {
                int size = dp(20);
                int left = (w - size) / 2;
                int top = (h - size) / 2;
                icon.setBounds(left, top, left + size, top + size);
                DrawableCompat.setTint(icon, ColorUtils.blendARGB(SkyPalette.getAccent(), SkyPalette.getPill(), m));
                icon.draw(canvas);
            }
            canvas.restore();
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
