package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.lerp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.Interpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.interpolator.view.animation.FastOutSlowInInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import android.util.Log;

import org.telegram.messenger.AndroidUtilities;
import com.exteragram.messenger.ExteraConfig;
import com.exteragram.messenger.config.BottomNavigationBar;
import com.exteragram.messenger.utils.ui.tabs.MainTabsUiHelper;
import org.telegram.ui.ActionBar.SkyPalette;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AnimatedLinearLayout;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.glass.GlassTabView;

import java.util.HashSet;
import java.util.Set;

import me.vkryl.android.animator.BoolAnimator;
import me.vkryl.android.animator.ListAnimator;
import me.vkryl.android.util.ClickHelper;

@SuppressLint("ViewConstructor")
public class MainTabsLayout extends AnimatedLinearLayout {

    private final Theme.ResourcesProvider resourcesProvider;

    public MainTabsLayout(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        dividerPaint.setStrokeWidth(1);
    }

    private static final float[] PASS_TEXT_SIZES_DP = {12f, 12f, 10f};
    private static final int[] PASS_PADDINGS_DP = {16, 8, 4};

    private int maxWidthPx;
    private boolean fillAvailableWidth;
    private boolean swipeSelectionEnabled = true;
    private boolean drawTopDivider;

    public void setMaxWidth(int maxWidthPx) {
        if (this.maxWidthPx != maxWidthPx) {
            this.maxWidthPx = maxWidthPx;
            requestLayout();
        }
    }

    public void setFillAvailableWidth(boolean fillAvailableWidth) {
        if (this.fillAvailableWidth != fillAvailableWidth) {
            this.fillAvailableWidth = fillAvailableWidth;
            requestLayout();
        }
    }

    public void setSwipeSelectionEnabled(boolean swipeSelectionEnabled) {
        this.swipeSelectionEnabled = swipeSelectionEnabled;
    }

    public void setDrawTopDivider(boolean drawTopDivider) {
        if (this.drawTopDivider != drawTopDivider) {
            this.drawTopDivider = drawTopDivider;
            invalidate();
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        final int height = MeasureSpec.getSize(heightMeasureSpec);
        if (MainTabsUiHelper.isSkyGramPillBar()) {
            measureSkyBar(width, height);
            return;
        }
        final int tabHeight = height - getPaddingTop() - getPaddingBottom();

        if (maxWidthPx > 0 && width > maxWidthPx) {
            width = maxWidthPx;
        }

        final int maxTotalWidthForTabs = width - getPaddingLeft() - getPaddingRight();
        final int minTotalWidthForTabs = Math.min(dp(320), maxTotalWidthForTabs);

        int chosenPass = PASS_TEXT_SIZES_DP.length - 1;
        float lastMeasuredTextSize = -1;
        for (int pass = 0; pass < PASS_TEXT_SIZES_DP.length; pass++) {
            if (PASS_TEXT_SIZES_DP[pass] != lastMeasuredTextSize) {
                measureTabTexts(PASS_TEXT_SIZES_DP[pass]);
                lastMeasuredTextSize = PASS_TEXT_SIZES_DP[pass];
            }
            final int padding = dp(PASS_PADDINGS_DP[pass]);
            float total = 0;
            for (int a = 0, N = getChildCount(); a < N; a++) {
                if (!isViewVisible(getChildAt(a))) continue;
                final float withMargin = tabsTextWidth[a] + padding * 2;
                total += withMargin;
            }
            final boolean fits = total <= maxTotalWidthForTabs;
            if (fits || pass == PASS_TEXT_SIZES_DP.length - 1) {
                chosenPass = pass;
                break;
            }
        }

        applyPassTextSize(chosenPass);

        final int tabPadding = dp(PASS_PADDINGS_DP[chosenPass]);

        if (fillAvailableWidth && visibleChildCount > 0) {
            final float equalWidth = maxTotalWidthForTabs / (float) visibleChildCount;
            for (int a = 0, N = getChildCount(); a < N; a++) {
                final View child = getChildAt(a);
                if (!isViewVisible(child)) {
                    tabsTextWidth[a] = tabsTextWidthWithMargin[a] = 0;
                    tabsWeight[a] = 0;
                    continue;
                }
                tabsTextWidthWithMargin[a] = equalWidth;
                tabsWeight[a] = 0;
            }
        } else {
            final int maxTabTextWidthIfEq = (maxTotalWidthForTabs / Math.max(1, visibleChildCount)) - tabPadding * 2;

            float totalWidth = 0;
            int totalWeight = 0;
            for (int a = 0, N = getChildCount(); a < N; a++) {
                final View child = getChildAt(a);
                if (!isViewVisible(child)) {
                    tabsTextWidth[a] = tabsTextWidthWithMargin[a] = 0;
                    tabsWeight[a] = 0;
                    continue;
                }

                tabsTextWidthWithMargin[a] = tabsTextWidth[a] + tabPadding * 2;
                tabsWeight[a] = tabsTextWidthWithMargin[a] > (maxTabTextWidthIfEq + tabPadding * 2) ? 0 : 1;

                totalWidth += tabsTextWidthWithMargin[a];
                totalWeight += tabsWeight[a];
            }

            if (visibleChildCount > 0) {
                float preferredEqualWidth = biggestTabTextWidth + dp(16) * 2;
                float fillEqualWidth = minTotalWidthForTabs / (float) visibleChildCount;

                if (preferredEqualWidth < fillEqualWidth) {
                    totalWidth = 0;
                    totalWeight = -1;
                    for (int a = 0, N = getChildCount(); a < N; a++) {
                        if (isViewVisible(getChildAt(a))) {
                            tabsTextWidthWithMargin[a] = preferredEqualWidth;
                            totalWidth += preferredEqualWidth;
                            tabsWeight[a] = 0;
                        }
                    }
                } else {
                    boolean canBeEqual = true;
                    for (int a = 0, N = getChildCount(); a < N; a++) {
                        if (isViewVisible(getChildAt(a)) && tabsTextWidth[a] + dp(13) * 2 > fillEqualWidth) {
                            canBeEqual = false;
                            break;
                        }
                    }
                    if (canBeEqual) {
                        totalWidth = 0;
                        totalWeight = 0;
                        for (int a = 0, N = getChildCount(); a < N; a++) {
                            if (isViewVisible(getChildAt(a))) {
                                tabsTextWidthWithMargin[a] = fillEqualWidth;
                                totalWidth += fillEqualWidth;
                                tabsWeight[a] = 0;
                            }
                        }
                    }
                }
            }

            if (totalWeight == 0) {
                for (int a = 0, N = getChildCount(); a < N; a++) {
                    tabsWeight[a] = isViewVisible(getChildAt(a)) ? 1 : 0;
                }
                totalWeight = visibleChildCount;
            }

            if (totalWidth > maxTotalWidthForTabs) {
                final float m = maxTotalWidthForTabs / totalWidth;
                for (int a = 0, N = getChildCount(); a < N; a++) {
                    tabsTextWidthWithMargin[a] *= m;
                }
            } else if (totalWidth < minTotalWidthForTabs && totalWeight > 0) {
                final float growW = minTotalWidthForTabs - totalWidth;
                final float growP = growW / totalWeight;

                for (int a = 0, N = getChildCount(); a < N; a++) {
                    tabsTextWidthWithMargin[a] += growP * tabsWeight[a];
                }
            }
        }

        int l = 0;
        for (int a = 0, N = getChildCount(); a < N; a++) {
            if (!isViewVisible(getChildAt(a))) {
                continue;
            }

            tabsWidth[a] = Math.round(tabsTextWidthWithMargin[a]);
            tabsLeftPos[a] = l;
            l += tabsWidth[a];
        }
        setMeasuredDimension(l + getPaddingLeft() + getPaddingRight(), height);
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            child.measure(
                MeasureSpec.makeMeasureSpec(tabsWidth[a], MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(tabHeight, MeasureSpec.EXACTLY));
        }

        calculateTotalSizesAfterMeasure();
    }

    // ---- SkyGram Dynamic Expanding Pill ------------------------------------

    private static final float SKY_SPRING_DAMPING = 0.78f;
    private static final float SKY_SPRING_STIFFNESS = 520f;
    private static final float SKY_SPRING_DURATION_SEC = 0.28f;
    private static final long SKY_EXPAND_DURATION_MS = 280L;
    private static final long SKY_PRESS_DOWN_MS = 90L;
    private static final float SKY_PRESS_SCALE = 0.94f;

    /** Per-tab expand progress: 1 = icon + full label, 0 = icon only. */
    private float[] skyExpand;
    /** Cached expanded widths (icon + gap + full label + paddings); text is never re-measured per frame. */
    private float[] skyExpandedWidths;
    private int skyActiveIndex = -1;
    private int skyVisibleMask = -1;
    private boolean skyTapAnimating;
    private boolean skyIgnorePagerSelection;
    private ValueAnimator skyTapAnimator;
    private final Paint skyPillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint skyCapsulePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private static final int SKY_CAPSULE_HEIGHT_DP = 60;
    private static final int SKY_CAPSULE_RADIUS_DP = 30;
    private static final int SKY_PILL_HEIGHT_DP = 48;
    private static final int SKY_CAPSULE_PADDING_DP = 6;
    private static final int SKY_SEARCH_SIZE_DP = 56;
    private static final int SKY_SEARCH_RADIUS_DP = 20;
    private static final int SKY_SEARCH_GAP_DP = 10;

    private View skySearchSibling;
    private boolean skySearchTouchInstalled;
    private ValueAnimator skySearchPressAnimator;

    /** Short grace window after a tap so a still-settling ViewPager cannot collapse the pill. */
    private final Runnable skyReleasePagerIgnore = () -> {
        if (!skyIgnorePagerSelection) {
            return;
        }
        skyIgnorePagerSelection = false;
        requestLayout();
        invalidate();
    };

    private static boolean skyIsLightTheme() {
        return ColorUtils.calculateLuminance(Theme.getColor(Theme.key_windowBackgroundWhite)) > 0.5f;
    }

    // Google Pixel Material 3 Expressive tonal palette, opaque by design.
    private static int skyCapsuleColor(boolean light) {
        return light ? 0xFFE8F2FC : 0xFF172331;
    }

    private static int skyPillColor(boolean light) {
        return light ? 0xFFC8E4FF : 0xFF22405F;
    }

    private static int skySearchColor(boolean light) {
        return light ? 0xFFD3EAFF : 0xFF1F3B58;
    }

    private static int skySearchIconColor(boolean light) {
        return light ? 0xFF0B67A3 : 0xFFA8D6FF;
    }

    private static void skyApplySearchIconTint(View view, int color) {
        if (view instanceof ImageView) {
            ((ImageView) view).setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
            view.invalidate();
        } else if (view instanceof ViewGroup) {
            final ViewGroup group = (ViewGroup) view;
            for (int a = 0; a < group.getChildCount(); a++) {
                skyApplySearchIconTint(group.getChildAt(a), color);
            }
        }
    }

    /**
     * Applies the opaque Pixel capsule elevation/outline and restyles the search button that
     * lives next to the capsule in the same row, so both share one visual language.
     */
    private void applySkyChrome() {
        if (!MainTabsUiHelper.isSkyGramPillBar()) {
            return;
        }
        final boolean light = skyIsLightTheme();
        skyCapsulePaint.setColor(skyCapsuleColor(light));
        skyPillPaint.setColor(skyPillColor(light));

        // No old glass/background plate behind the floating capsule.
        setBackground(null);
        setElevation(dp(4));
        setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                final int capsuleHeight = dp(SKY_CAPSULE_HEIGHT_DP);
                final int top = Math.max(0, (view.getHeight() - capsuleHeight) / 2);
                outline.setRoundRect(0, top, view.getWidth(), top + capsuleHeight, dp(SKY_CAPSULE_RADIUS_DP));
            }
        });
        setClipToOutline(false);
        if (getParent() instanceof ViewGroup) {
            final ViewGroup parent = (ViewGroup) getParent();
            parent.setBackground(null);
            parent.setClipChildren(false);
            parent.setClipToPadding(false);
            if (parent.getParent() instanceof ViewGroup) {
                final ViewGroup row = (ViewGroup) parent.getParent();
                row.setBackground(null);
                if (row instanceof LinearLayout) {
                    ((LinearLayout) row).setGravity(Gravity.CENTER_VERTICAL);
                }
                row.setClipChildren(false);
                row.setClipToPadding(false);
            }
        }

        // The search button is a sibling in the same row (capsule + search). Restyle it here so
        // the pair always matches without touching the activity layout.
        if (skySearchSibling == null && getParent() instanceof ViewGroup) {
            final ViewGroup wrapper = (ViewGroup) getParent();
            if (wrapper.getParent() instanceof ViewGroup) {
                final ViewGroup row = (ViewGroup) wrapper.getParent();
                for (int a = 0; a < row.getChildCount(); a++) {
                    final View child = row.getChildAt(a);
                    if (child != wrapper && child instanceof ViewGroup) {
                        skySearchSibling = child;
                        break;
                    }
                }
            }
        }
        if (skySearchSibling != null) {
            final ViewGroup.LayoutParams raw = skySearchSibling.getLayoutParams();
            final int size = dp(SKY_SEARCH_SIZE_DP);
            final int gap = dp(SKY_SEARCH_GAP_DP);
            if (raw instanceof ViewGroup.MarginLayoutParams) {
                final ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
                boolean changed = false;
                if (lp.width != size || lp.height != size || lp.leftMargin != gap) {
                    lp.width = size;
                    lp.height = size;
                    lp.leftMargin = gap;
                    changed = true;
                }
                if (raw instanceof LinearLayout.LayoutParams) {
                    final LinearLayout.LayoutParams llp = (LinearLayout.LayoutParams) raw;
                    if (llp.gravity != Gravity.CENTER_VERTICAL) {
                        llp.gravity = Gravity.CENTER_VERTICAL;
                        changed = true;
                    }
                }
                if (changed) {
                    skySearchSibling.setLayoutParams(lp);
                }
            }
            final GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            bg.setCornerRadius(dp(SKY_SEARCH_RADIUS_DP));
            bg.setColor(skySearchColor(light));
            skySearchSibling.setBackground(bg);
            skySearchSibling.setClipToOutline(true);
            skySearchSibling.setTranslationX(0f);
            skyApplySearchIconTint(skySearchSibling, skySearchIconColor(light));
            if (!skySearchTouchInstalled) {
                skySearchTouchInstalled = true;
                skySearchSibling.setOnTouchListener((v, event) -> {
                    switch (event.getActionMasked()) {
                        case MotionEvent.ACTION_DOWN:
                            animateSkySearchPress(v, true);
                            break;
                        case MotionEvent.ACTION_UP:
                        case MotionEvent.ACTION_CANCEL:
                            animateSkySearchPress(v, false);
                            break;
                    }
                    return false;
                });
            }
            skySearchSibling.invalidate();
        }
        invalidate();
    }

    private void animateSkySearchPress(View view, boolean pressed) {
        if (view == null) {
            return;
        }
        final ValueAnimator previous = skySearchPressAnimator;
        skySearchPressAnimator = null;
        if (previous != null) {
            previous.cancel();
        }
        final float from = view.getScaleX();
        final float to = pressed ? SKY_PRESS_SCALE : 1f;
        if (from == to) {
            return;
        }
        final ValueAnimator animator = ValueAnimator.ofFloat(from, to);
        animator.setDuration(pressed ? SKY_PRESS_DOWN_MS : SKY_EXPAND_DURATION_MS);
        animator.setInterpolator(pressed ? new FastOutSlowInInterpolator() : new SkySpringInterpolator());
        animator.addUpdateListener(animation -> {
            final float scale = (float) animation.getAnimatedValue();
            view.setScaleX(scale);
            view.setScaleY(scale);
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (skySearchPressAnimator == animation) {
                    skySearchPressAnimator = null;
                }
            }
        });
        skySearchPressAnimator = animator;
        animator.start();
    }

    /** Soft Material 3 Expressive spring curve (damping 0.78, stiffness 520, 280ms). */
    private static final class SkySpringInterpolator implements Interpolator {
        private static final float DECAY = SKY_SPRING_DAMPING * (float) Math.sqrt(SKY_SPRING_STIFFNESS);
        private static final float OMEGA_D = (float) Math.sqrt(SKY_SPRING_STIFFNESS)
                * (float) Math.sqrt(Math.max(0.0001f, 1f - SKY_SPRING_DAMPING * SKY_SPRING_DAMPING));
        private static final float END_CURVE = curve(SKY_SPRING_DURATION_SEC);

        private static float curve(float seconds) {
            final float env = (float) Math.exp(-DECAY * seconds);
            return 1f - env * (float) (Math.cos(OMEGA_D * seconds)
                    + (DECAY / OMEGA_D) * Math.sin(OMEGA_D * seconds));
        }

        @Override
        public float getInterpolation(float input) {
            if (input <= 0f) {
                return 0f;
            }
            if (input >= 1f) {
                return 1f;
            }
            return curve(input * SKY_SPRING_DURATION_SEC) / END_CURVE;
        }
    }

    private void ensureSkyExpand(int childCount) {
        if (skyExpand == null || skyExpand.length < childCount) {
            final float[] old = skyExpand;
            skyExpand = new float[childCount];
            if (old != null) {
                System.arraycopy(old, 0, skyExpand, 0, old.length);
            }
            if (skyActiveIndex >= 0 && skyActiveIndex < childCount) {
                skyExpand[skyActiveIndex] = 1f;
            }
        }
    }

    /**
     * The single source of truth for the expanded tab. Taps, programmatic selection and swipes
     * all end up here, so the pill always expands exactly once with the same overshoot motion.
     */
    private void startSkyExpandAnimation(int newIndex, boolean animated) {
        final int childCount = getChildCount();
        if (newIndex < 0 || newIndex >= childCount) {
            return;
        }
        ensureSkyExpand(childCount);
        final int oldIndex = skyActiveIndex;
        skyActiveIndex = newIndex;
        if (!animated) {
            final ValueAnimator previous = skyTapAnimator;
            skyTapAnimator = null;
            if (previous != null) {
                previous.cancel();
            }
            skyTapAnimating = false;
            skyIgnorePagerSelection = false;
            AndroidUtilities.cancelRunOnUIThread(skyReleasePagerIgnore);
            for (int c = 0; c < childCount; c++) {
                skyExpand[c] = c == newIndex ? 1f : 0f;
            }
            requestLayout();
            invalidate();
            return;
        }
        if (oldIndex == newIndex) {
            return;
        }
        final float[] from = new float[childCount];
        System.arraycopy(skyExpand, 0, from, 0, childCount);
        final float[] to = new float[childCount];
        to[newIndex] = 1f;
        final ValueAnimator previous = skyTapAnimator;
        skyTapAnimator = null;
        if (previous != null) {
            previous.cancel();
        }
        skyTapAnimating = true;
        skyIgnorePagerSelection = false;
        AndroidUtilities.cancelRunOnUIThread(skyReleasePagerIgnore);
        final ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(SKY_EXPAND_DURATION_MS);
        animator.setInterpolator(new SkySpringInterpolator());
        animator.addUpdateListener(animation -> {
            final float t = (float) animation.getAnimatedValue();
            for (int c = 0; c < skyExpand.length; c++) {
                skyExpand[c] = from[c] + (to[c] - from[c]) * t;
            }
            // Widths and the search button position update together in this single frame pass.
            requestLayout();
            if (skySearchSibling != null) {
                skySearchSibling.setTranslationX(0f);
            }
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (skyTapAnimator != animator) {
                    return;
                }
                skyTapAnimator = null;
                skyTapAnimating = false;
                for (int c = 0; c < skyExpand.length; c++) {
                    skyExpand[c] = to[c];
                }
                skyIgnorePagerSelection = true;
                AndroidUtilities.cancelRunOnUIThread(skyReleasePagerIgnore);
                AndroidUtilities.runOnUIThread(skyReleasePagerIgnore, 200);
                // No requestLayout here: the last animated frame already laid the final widths
                // out, so the pill never jumps after the animation finishes.
                invalidate();
            }
        });
        skyTapAnimator = animator;
        animator.start();
    }

    /**
     * Called by a tab the moment its selected state changes, so a tap expands the pill right away
     * instead of waiting for a ViewPager scroll callback.
     */
    public void onSkyTabSelected(View tab, boolean selected) {
        if (!MainTabsUiHelper.isSkyGramPillBar() || !selected) {
            return;
        }
        final int index = indexOfChild(tab);
        if (index < 0) {
            return;
        }
        if (skyTapAnimating && index != skyActiveIndex) {
            // ViewPager scroll noise while the tap animation runs: keep the tapped tab expanded.
            return;
        }
        if (index != skyActiveIndex) {
            // Before the first layout there is nothing to animate from.
            startSkyExpandAnimation(index, skyVisibleMask != -1);
        } else {
            requestLayout();
            invalidate();
        }
    }

    /** icon slot + 6dp gap + the full label + 14dp horizontal padding. */
    private float skyExpandedWidth(int index) {
        final int childCount = getChildCount();
        if (skyExpandedWidths == null || skyExpandedWidths.length < childCount) {
            skyExpandedWidths = new float[childCount];
            for (int a = 0; a < childCount; a++) {
                skyExpandedWidths[a] = -1f;
            }
        }
        if (skyExpandedWidths[index] < 0f) {
            final View child = getChildAt(index);
            float label = 0;
            if (child instanceof MainTabsLayout.Tab) {
                label = ((MainTabsLayout.Tab) child).measureTextWidth(13f);
            }
            skyExpandedWidths[index] = dp(SKY_PILL_HEIGHT_DP) + dp(6) + label + dp(14);
        }
        return skyExpandedWidths[index];
    }

    /** Called before the click listener runs, so the pill starts expanding immediately. */
    public void onSkyTabClicked(View tab) {
        if (!MainTabsUiHelper.isSkyGramPillBar() || tab == null) {
            return;
        }
        final int index = indexOfChild(tab);
        if (index >= 0 && index != skyActiveIndex) {
            startSkyExpandAnimation(index, skyVisibleMask != -1);
        }
    }

    private float[] computeSkyWidths(int childCount, int mask, int innerWidth) {
        final float[] out = new float[childCount];
        final float collapsed = dp(SKY_PILL_HEIGHT_DP);
        float total = 0;
        for (int a = 0; a < childCount; a++) {
            if ((mask & (1 << a)) == 0) {
                out[a] = 0;
                continue;
            }
            final float progress = Math.max(0f, Math.min(1f, skyExpand[a]));
            out[a] = lerp(collapsed, skyExpandedWidth(a), progress);
            total += out[a];
        }
        if (total > innerWidth && total > 0) {
            final float scale = innerWidth / total;
            for (int a = 0; a < childCount; a++) {
                out[a] *= scale;
            }
        }
        return out;
    }

    private void measureSkyBar(int width, int height) {
        int tabsWidth = width;
        if (maxWidthPx > 0 && tabsWidth > maxWidthPx) {
            tabsWidth = maxWidthPx;
        }
        final int tabHeight = height - getPaddingTop() - getPaddingBottom();
        final int innerWidth = Math.max(0, tabsWidth - getPaddingLeft() - getPaddingRight());
        final int childCount = getChildCount();
        ensureSkyExpand(childCount);

        int mask = 0;
        int selected = -1;
        for (int a = 0; a < childCount; a++) {
            final View child = getChildAt(a);
            if (isViewVisible(child)) {
                mask |= (1 << a);
                if (child instanceof GlassTabView && ((GlassTabView) child).isTabSelected()) {
                    selected = a;
                }
            }
        }
        if ((skyTapAnimating || skyIgnorePagerSelection) && skyActiveIndex >= 0 && skyActiveIndex < childCount
                && (mask & (1 << skyActiveIndex)) != 0) {
            // A tap animation is running: ignore intermediate ViewPager selections so the pill
            // never collapses back to a narrow icon circle halfway through.
            selected = skyActiveIndex;
        }
        if (selected == -1) {
            for (int a = 0; a < childCount; a++) {
                if (isViewVisible(getChildAt(a))) {
                    selected = a;
                    break;
                }
            }
        }
        if (selected != skyActiveIndex) {
            startSkyExpandAnimation(selected, skyVisibleMask != -1);
        }
        final float[] widths = computeSkyWidths(childCount, mask, innerWidth);
        int compactWidth = 0;
        for (int a = 0; a < childCount; a++) {
            final View child = getChildAt(a);
            if (child instanceof GlassTabView) {
                ((GlassTabView) child).setSkyExpandProgress(skyExpand[a]);
            }
            final int w = (mask & (1 << a)) == 0 ? 0 : Math.round(Math.max(0, widths[a]));
            child.measure(
                    MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(tabHeight, MeasureSpec.EXACTLY));
            if ((mask & (1 << a)) != 0) {
                compactWidth += w;
            }
        }
        compactWidth = Math.min(innerWidth, compactWidth);
        skyVisibleMask = mask;
        setMeasuredDimension(compactWidth + getPaddingLeft() + getPaddingRight(), height);
        calculateTotalSizesAfterMeasure();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (!MainTabsUiHelper.isSkyGramPillBar()) {
            return;
        }
        // Strict 6dp inner padding on all four sides of the capsule.
        final int side = dp(SKY_CAPSULE_PADDING_DP);
        if (getPaddingLeft() != side || getPaddingTop() != side
                || getPaddingRight() != side || getPaddingBottom() != side) {
            super.setPadding(side, side, side, side);
        }
        applySkyChrome();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        final ValueAnimator animator = skyTapAnimator;
        skyTapAnimator = null;
        if (animator != null) {
            animator.cancel();
        }
        final ValueAnimator pressAnimator = skySearchPressAnimator;
        skySearchPressAnimator = null;
        if (pressAnimator != null) {
            pressAnimator.cancel();
        }
        skyTapAnimating = false;
        skyIgnorePagerSelection = false;
        AndroidUtilities.cancelRunOnUIThread(skyReleasePagerIgnore);
    }

    private View findSkySelectedTab() {
        if (skyTapAnimating && skyActiveIndex >= 0 && skyActiveIndex < getChildCount()) {
            final View target = getChildAt(skyActiveIndex);
            if (target != null && target.getVisibility() == View.VISIBLE) {
                return target;
            }
        }
        for (int a = 0; a < getChildCount(); a++) {
            final View child = getChildAt(a);
            if (child.getVisibility() == View.VISIBLE && child instanceof GlassTabView && ((GlassTabView) child).isTabSelected()) {
                return child;
            }
        }
        return null;
    }

    @Override
    public void onViewAdded(View child) {
        super.onViewAdded(child);
        if (MainTabsUiHelper.isSkyGramPillBar() && child instanceof GlassTabView) {
            ((GlassTabView) child).setSkipDrawSelector(true);
        }
    }

    @Override
    protected void setChildVisibilityFactor(View view, float factor) {
        final float s = lerp(0.7f, 1f, factor);
        view.setAlpha(factor);
        view.setScaleX(s);
        view.setScaleY(s);
        if (MainTabsUiHelper.isSkyGramPillBar()) {
            view.setTranslationX(0);
        }
    }

    public interface Tab {
        float measureTextWidth();
        default float measureTextWidth(float textSizeDp) { return measureTextWidth(); }
        default void setTextSizeDp(float textSizeDp) {}
    }



    // fills tabsTextWidth[] and return visible child count;

    private float[] tabsTextWidth;
    private float[] tabsTextWidthWithMargin;
    private int[] tabsWeight;
    private int[] tabsWidth;

    private int[] tabsLeftPos;


    private int visibleChildCount;
    private int biggestTabTextWidth;

    private void measureTabTexts(float textSizeDp) {
        final int childCount = getChildCount();
        if (tabsTextWidth == null || tabsTextWidth.length < childCount) {
            tabsTextWidth = new float[childCount];
            tabsTextWidthWithMargin = new float[childCount];
            tabsWeight = new int[childCount];
            tabsLeftPos = new int[childCount];
            tabsWidth = new int[childCount];
        }

        float maxTabWidthF = 0;
        int index = 0;

        for (int a = 0; a < childCount; a++) {
            final View child = getChildAt(a);
            if (!isViewVisible(child)) {
                tabsTextWidth[a] = -1;
                continue;
            }

            final float tabWidth;
            if (child instanceof MainTabsLayout.Tab) {
                tabWidth = ((MainTabsLayout.Tab) child).measureTextWidth(textSizeDp);
            } else {
                tabWidth = 0;
            }

            tabsTextWidth[a] = tabWidth;
            maxTabWidthF = Math.max(maxTabWidthF, tabWidth);
            index++;
        }

        biggestTabTextWidth = (int) Math.ceil(maxTabWidthF);
        visibleChildCount = index;
    }

    private void applyPassTextSize(int pass) {
        final float textSizeDp = PASS_TEXT_SIZES_DP[pass];
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child instanceof MainTabsLayout.Tab) {
                ((MainTabsLayout.Tab) child).setTextSizeDp(textSizeDp);
            }
        }
    }

    @Override
    protected void onLayout(boolean changed, int l, int t, int r, int b) {
        super.onLayout(changed, l, t, r, b);
        checkVisualWidth();
    }

    @Override
    protected void onItemsChanged() {
        super.onItemsChanged();
        checkVisualWidth();
    }

    private void checkVisualWidth() {
        for (int a = 0, N = getEntriesCount(); a < N; a++) {
            final ListAnimator.Entry<Holder> entry = getEntry(a);
            final float width = entry.getRectF().width();
            ((GlassTabView) entry.item.view).setVisualWidth(width);
        }
    }








    public void setTabSelected(View tab, boolean animated) {
        final boolean skyBar = MainTabsUiHelper.isSkyGramPillBar();
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child instanceof GlassTabView) {
                ((GlassTabView) child).setSelected(child == tab, animated);
                if (skyBar) {
                    ((GlassTabView) child).setSkipDrawSelector(true);
                }
            }
        }
        if (skyBar) {
            // A swipe ends here: run the same single expand animation a tap uses.
            final int index = tab == null ? -1 : indexOfChild(tab);
            if (index >= 0) {
                startSkyExpandAnimation(index, animated);
            }
            requestLayout();
            invalidate();
        }
    }

    private View findSelectedTab() {
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }

            if (child instanceof GlassTabView) {
                if (((GlassTabView) child).isTabSelected()) {
                    return child;
                }
            }
        }
        return null;
    }

    private final Runnable restoreDrawSelector = () -> setSkipDrawSelector(false);

    private boolean drawCustomSelector;
    private void setSkipDrawSelector(boolean skipDrawSelector) {
        drawCustomSelector = skipDrawSelector;
        if (drawCustomSelector) {
            if (BottomNavigationBar.floating() && ExteraConfig.getSkyTheme()) {
                selectorPaint.setColor(SkyPalette.getPill());
            } else {
                selectorPaint.setColor(Theme.multAlpha(Theme.getColor(Theme.key_glass_tabSelected, resourcesProvider), 0.09f));
            }
        }
        for (int a = 0, N = getChildCount(); a < N; a++) {
            final View child = getChildAt(a);
            if (child.getVisibility() != View.VISIBLE) {
                continue;
            }

            if (child instanceof GlassTabView) {
                ((GlassTabView) child).setSkipDrawSelector(skipDrawSelector);
            }
        }
        invalidate();
    }







    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        if (MainTabsUiHelper.isSkyGramPillBar()) {
            final boolean light = skyIsLightTheme();
            final float capsuleHeight = dp(SKY_CAPSULE_HEIGHT_DP);
            final float capsuleTop = Math.max(0f, (getHeight() - capsuleHeight) / 2f);
            final float capsuleBottom = capsuleTop + capsuleHeight;
            final float capsuleRadius = dp(SKY_CAPSULE_RADIUS_DP);
            skyCapsulePaint.setColor(skyCapsuleColor(light));
            canvas.drawRoundRect(0, capsuleTop, getWidth(), capsuleBottom, capsuleRadius, capsuleRadius, skyCapsulePaint);
            final View selected = findSkySelectedTab();
            if (selected != null && selected.getWidth() > 0) {
                final float pillHeight = dp(SKY_PILL_HEIGHT_DP);
                final float top = Math.max(0f, (getHeight() - pillHeight) / 2f);
                final float bottom = top + pillHeight;
                final float left = selected.getLeft();
                final float right = selected.getRight();
                if (right > left && bottom > top) {
                    skyPillPaint.setColor(skyPillColor(light));
                    final float radius = pillHeight / 2f;
                    canvas.drawRoundRect(left, top, right, bottom, radius, radius, skyPillPaint);
                }
            }
        } else if (drawCustomSelector) {
            final float x = animatedLongSelectedViewCenterX + animatedLongSelectedViewOffsetX;
            final float sWidth = getInterpolatedWidthByX(x, this);
            final float sHeight = getHeight() - getPaddingTop() - getPaddingBottom();

            canvas.drawRoundRect(
                    x - sWidth / 2f, (getHeight() - sHeight) / 2f,
                    x + sWidth / 2f, (getHeight() + sHeight) / 2f,
                    sHeight / 2f, sHeight / 2f, selectorPaint);
        }

        super.dispatchDraw(canvas);

        if (drawTopDivider) {
            dividerPaint.setColor(Theme.getDividerColor(resourcesProvider));
            canvas.drawLine(0, 1, getMeasuredWidth(), 1, dividerPaint);
        }
    }


    final Paint selectorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Paint dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    final SpringAnimation scaleX = new SpringAnimation(this, DynamicAnimation.SCALE_X, 1f);
    final SpringAnimation scaleY = new SpringAnimation(this, DynamicAnimation.SCALE_Y, 1f);

    final SpringAnimation selectedTabPositionOffsetX = new SpringAnimation(this, new FloatPropertyCompat<MainTabsLayout>("selectedTabPositionOffsetX") {
        @Override
        public float getValue(MainTabsLayout object) {
            return object.animatedLongSelectedViewOffsetX;
        }

        @Override
        public void setValue(MainTabsLayout object, float value) {
            object.animatedLongSelectedViewOffsetX = value;
            object.invalidate();
        }
    });
    final SpringAnimation selectedTabPositionX = new SpringAnimation(this, new FloatPropertyCompat<MainTabsLayout>("selectedTabPositionX") {
        @Override
        public float getValue(MainTabsLayout object) {
            return object.animatedLongSelectedViewCenterX;
        }

        @Override
        public void setValue(MainTabsLayout object, float value) {
            object.animatedLongSelectedViewCenterX = value;
            object.invalidate();
        }
    });

    {
        selectedTabPositionOffsetX.setSpring(new SpringForce(1)
            .setStiffness(SpringForce.STIFFNESS_MEDIUM)
            .setDampingRatio(SpringForce.DAMPING_RATIO_LOW_BOUNCY));
        scaleX.setSpring(new SpringForce(1f)
            .setStiffness(250)
            .setDampingRatio(0.25f));
        scaleY.setSpring(new SpringForce(1f)
            .setStiffness(250)
            .setDampingRatio(0.25f));
        selectedTabPositionX.setSpring(new SpringForce(1f)
            .setStiffness(SpringForce.STIFFNESS_MEDIUM)
            .setDampingRatio(SpringForce.DAMPING_RATIO_LOW_BOUNCY));
    }

    private float animatedLongSelectedViewCenterX;
    private float animatedLongSelectedViewOffsetX;

    private boolean isInLongPress;
    private float lastLongSelectedViewCenterX;
    private float lastLongSelectedViewWidth;
    private View lastLongSelectedView;
    private View touchStartView;
    private float touchStartX;
    private float touchStartY;
    private long touchStartTime;
    private boolean manuallyStartedLongMove;




    public static View findChildUnder(ViewGroup parent, float x, float y) {
        for (int i = parent.getChildCount() - 1; i >= 0; i--) {
            View child = parent.getChildAt(i);

            if (child.getVisibility() != View.VISIBLE) continue;

            if (x >= child.getLeft() && x <= child.getRight()
                    && y >= child.getTop() && y <= child.getBottom()) {
                return child;
            }
        }
        return null;
    }

    private void checkLongMove(float x_, float y, boolean start, boolean end) {
        final float x = clampXToChildrenCenters(x_, this);
        final View found = findNearestVisibleChildByX(x, this);
        if (start) {
            View selected = findSelectedTab();
            if (selected != null) {
                animatedLongSelectedViewCenterX = selected.getX() + selected.getWidth() / 2f;
                animatedLongSelectedViewOffsetX = animatedLongSelectedViewCenterX - x;
                selectedTabPositionOffsetX.animateToFinalPosition(0);
                if (selected != found && found != null) {
                    found.performClick();
                }
            }
            selectedTabPositionX.cancel();
        }

        if (!end) {
            animatedLongSelectedViewCenterX = x;
            invalidate();
        }

        if (found != null) {
            lastLongSelectedView = found;
            setTabSelected(found, true);

            if (end) {
                final float vw = found.getWidth();
                final float cx = found.getX() + vw / 2f;
                if (lastLongSelectedViewWidth != vw || lastLongSelectedViewCenterX != cx) {
                    selectedTabPositionX.animateToFinalPosition(cx);
                }
            }
        }
    }

    private final Set<View> tabsWithIgnoreClick = new HashSet<>();
    public void addTabToIgnoreClick(View v) {
        tabsWithIgnoreClick.add(v);
    }

    private final BoolAnimator animatorIsScaled = new BoolAnimator(0, (a, factor, c, g) -> {
        setScaleX(lerp(1, 1.019f, factor));
        setScaleY(lerp(1, 1.019f, factor));
    }, CubicBezierInterpolator.EASE_OUT_QUINT, 380);

    // extera
    private void startTabsLongMove(float x, float y) {
        if (!swipeSelectionEnabled) {
            return;
        }
        checkPivot(this, x, y);
        isInLongPress = true;
        AndroidUtilities.cancelRunOnUIThread(restoreDrawSelector);
        setSkipDrawSelector(true);
        checkLongMove(x, y, true, false);
        invalidate();
        animatorIsScaled.setValue(true, true);
    }

    private void finishTabsLongMove(float x, float y, boolean apply) {
        checkPivot(this, x, y);
        checkLongMove(x, y, false, true);
        isInLongPress = false;
        manuallyStartedLongMove = false;
        AndroidUtilities.runOnUIThread(restoreDrawSelector, 450);
        if (apply && lastLongSelectedView != null) {
            lastLongSelectedView.performClick();
        }
        lastLongSelectedView = null;
        invalidate();
        animatorIsScaled.setValue(false, true);
    }
    // extera

    private final ClickHelper clickHelper = new ClickHelper(new ClickHelper.Delegate() {
        @Override
        public boolean needClickAt(View view, float x, float y) {
            lastLongSelectedView = null;
            final View found = findChildUnder(MainTabsLayout.this, x, y);
            return found != null && !tabsWithIgnoreClick.contains(found);
        }

        @Override
        public void onClickAt(View view, float x, float y) {
        }

        @Override
        public boolean needLongPress(float x, float y) {
            return false;
        }

        @Override
        public boolean needCancelTouchBySlopMove() {
            return false;
        }


        @Override
        public boolean onLongPressRequestedAt(View view, float x, float y) {
            startTabsLongMove(x, y);
            return true;
        }

        @Override
        public void onLongPressMove(View view, MotionEvent e, float x, float y, float startX, float startY) {
            checkPivot(view, x, y);
            checkLongMove(x, y, false, false);
            invalidate();
        }

        @Override
        public void onLongPressFinish(View view, float x, float y) {
            finishTabsLongMove(x, y, true);
        }

        @Override
        public void onLongPressCancelled(View view, float x, float y) {
            finishTabsLongMove(x, y, false);
        }

        @Override
        public void onClickTouchDown(View view, float x, float y) {
        }

        @Override
        public void onClickTouchMove(View view, float x, float y) {
            if (isInLongPress) {
                checkPivot(view, x, y);
            }
        }

        @Override
        public void onClickTouchUp(View view, float x, float y) {
        }
    });

    @Override
    public void setScaleY(float scaleY) {
        super.setScaleY(scaleY);
        checkLayerType();
    }

    @Override
    public void setScaleX(float scaleX) {
        super.setScaleX(scaleX);
        checkLayerType();
    }

    private void checkLayerType() {
        final int layerType = Math.abs(getScaleX() - 1f) < 0.0001f && Math.abs(getScaleY() - 1f) < 0.0001f ?
            View.LAYER_TYPE_NONE : View.LAYER_TYPE_HARDWARE;

        if (getLayerType() != layerType) {
            setLayerType(layerType, null);
            invalidate();
        }
    }


    private void checkPivot(View view, float x, float y) {
        float w = view.getWidth();
        float h = view.getHeight();

        if (w <= 0f || h <= 0f) {
            return;
        }

        float cx = w * 0.5f;
        float cy = h * 0.5f;

        float dx = x - cx;
        float dy = y - cy;

        float halfW = w * 0.5f;
        float halfH = h * 0.5f;

        float nx = dx / halfW;
        float ny = dy / halfH;

        float r = (float) Math.sqrt(nx * nx + ny * ny);

        float pivotX;
        float pivotY;

        if (r > 1e-4f) {
            float mappedR = 1.5f * r / (r + 0.5f);

            float scale = mappedR / r;
            pivotX = cx + dx * scale;
            pivotY = cy + dy * scale;
        } else {
            pivotX = cx;
            pivotY = cy;
        }

        pivotX = lerp(cx, pivotX, 0.95f);
        pivotY = lerp(cy, pivotY, 2.83f);

        view.setPivotX(pivotX);
        view.setPivotY(pivotY);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        // extera
        if (swipeSelectionEnabled) {
            final int action = ev.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                touchStartX = ev.getX();
                touchStartY = ev.getY();
                touchStartTime = ev.getEventTime();
                touchStartView = findChildUnder(this, touchStartX, touchStartY);
                manuallyStartedLongMove = false;
            } else if (action == MotionEvent.ACTION_MOVE) {
                if (manuallyStartedLongMove) {
                    checkPivot(this, ev.getX(), ev.getY());
                    checkLongMove(ev.getX(), ev.getY(), false, false);
                    invalidate();
                    return true;
                } else if (touchStartView instanceof GlassTabView glassTabView
                        && glassTabView.isTabSelected()
                        && ev.getEventTime() - touchStartTime < ViewConfiguration.getLongPressTimeout()) {
                    final float dx = ev.getX() - touchStartX;
                    final float dy = ev.getY() - touchStartY;
                    final float tabsSwipeDistance = Math.max(dp(24), AndroidUtilities.getPixelsInCM(0.3f, true));
                    if (Math.abs(dx) > tabsSwipeDistance && Math.abs(dx) > Math.abs(dy)) {
                        clickHelper.cancel(this, ev.getX(), ev.getY());
                        touchStartView.cancelLongPress();
                        touchStartView.setPressed(false);
                        if (getParent() != null) {
                            getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                        manuallyStartedLongMove = true;
                        startTabsLongMove(touchStartX, touchStartY);
                        checkPivot(this, ev.getX(), ev.getY());
                        checkLongMove(ev.getX(), ev.getY(), false, false);
                        return true;
                    }
                }
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                if (manuallyStartedLongMove) {
                    finishTabsLongMove(ev.getX(), ev.getY(), action == MotionEvent.ACTION_UP);
                    return true;
                }
            }
        }
        // extera
        clickHelper.onTouchEvent(this, ev);
        return super.dispatchTouchEvent(ev);
    }


    private static float clampXToChildrenCenters(float x, ViewGroup parent) {
        if (parent == null || parent.getChildCount() == 0) {
            return x;
        }

        float min = Float.MAX_VALUE;
        float max = -Float.MAX_VALUE;
        boolean found = false;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (view == null || view.getVisibility() != View.VISIBLE) {
                continue;
            }

            float centerX = view.getX() + view.getWidth() * 0.5f;

            if (centerX < min) min = centerX;
            if (centerX > max) max = centerX;

            found = true;
        }

        if (!found) {
            return x;
        }

        if (x < min) return min;
        if (x > max) return max;
        return x;
    }

    @Nullable
    private static View findNearestVisibleChildByX(float x, ViewGroup parent) {
        if (parent == null || parent.getChildCount() == 0) {
            return null;
        }

        View nearest = null;
        float nearestDistance = Float.MAX_VALUE;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (view == null || view.getVisibility() != View.VISIBLE) {
                continue;
            }

            float centerX = view.getX() + view.getWidth() * 0.5f;
            float distance = Math.abs(centerX - x);

            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = view;
            }
        }

        return nearest;
    }

    private static float getInterpolatedWidthByX(float x, ViewGroup parent) {
        if (parent == null || parent.getChildCount() == 0) {
            return 0f;
        }

        View left = null;
        View right = null;

        for (int i = 0; i < parent.getChildCount(); i++) {
            View view = parent.getChildAt(i);
            if (view == null || view.getVisibility() != View.VISIBLE) {
                continue;
            }

            float centerX = view.getX() + view.getWidth() * 0.5f;

            if (centerX <= x && (left == null || centerX > getCenterX(left))) {
                left = view;
            }

            if (centerX >= x && (right == null || centerX < getCenterX(right))) {
                right = view;
            }
        }

        if (left == null && right == null) {
            return 0f;
        }

        if (left == null) {
            return right.getWidth();
        }

        if (right == null) {
            return left.getWidth();
        }

        float leftX = getCenterX(left);
        float rightX = getCenterX(right);

        if (left == right || leftX == rightX) {
            return left.getWidth();
        }

        float ratio = (x - leftX) / (rightX - leftX);
        return lerp(left.getWidth(), right.getWidth(), ratio);
    }

    private static float getCenterX(View v) {
        return v.getX() + v.getWidth() * 0.5f;
    }
}
