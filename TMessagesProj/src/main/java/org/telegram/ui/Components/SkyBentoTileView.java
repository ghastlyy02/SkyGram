package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.SkyPalette;

/**
 * Reusable Google Pixel Material 3 Expressive Bento tile:
 * large rounded flat surface, translucent watermark icon on the right, morph badge in the corner
 * and title + subtitle anchored bottom-left.
 */
public class SkyBentoTileView extends FrameLayout {

    private final SkyRoundedDrawable background;
    private final ImageView watermark;
    private final FrameLayout badgeWrap;
    private final SkyMorphBadgeDrawable badgeDrawable;
    private final ImageView badgeIcon;
    private final TextView titleView;
    private final TextView subtitleView;
    private final TextView valueView;

    public SkyBentoTileView(Context context, float radiusDp) {
        super(context);
        setClickable(true);
        setFocusable(true);
        setClipChildren(false);
        background = new SkyRoundedDrawable(SkyPalette.getSurfaceContainer(), radiusDp);
        setBackground(background);
        setPadding(dp(16), dp(12), dp(16), dp(14));

        watermark = new ImageView(context);
        watermark.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        watermark.setAlpha(0.16f);
        watermark.setColorFilter(new PorterDuffColorFilter(SkyPalette.getAccent(), PorterDuff.Mode.SRC_IN));
        addView(watermark, new FrameLayout.LayoutParams(dp(74), dp(74), Gravity.END | Gravity.CENTER_VERTICAL));

        badgeWrap = new FrameLayout(context);
        badgeDrawable = new SkyMorphBadgeDrawable();
        badgeDrawable.setColor(SkyPalette.getPill());
        badgeWrap.setBackground(badgeDrawable);
        badgeIcon = new ImageView(context);
        badgeIcon.setScaleType(ImageView.ScaleType.CENTER);
        badgeIcon.setColorFilter(new PorterDuffColorFilter(SkyPalette.getAccent(), PorterDuff.Mode.SRC_IN));
        badgeWrap.addView(badgeIcon, new FrameLayout.LayoutParams(dp(19), dp(19), Gravity.CENTER));
        addView(badgeWrap, new FrameLayout.LayoutParams(dp(38), dp(38), Gravity.START | Gravity.TOP));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.BOTTOM);
        addView(texts, new FrameLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START));

        titleView = new TextView(context);
        titleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15.5f);
        titleView.setTypeface(AndroidUtilities.bold());
        titleView.setTextColor(SkyPalette.getOnSurface());
        titleView.setMaxLines(2);
        texts.addView(titleView, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        subtitleView = new TextView(context);
        subtitleView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11.5f);
        subtitleView.setTypeface(AndroidUtilities.regular());
        subtitleView.setTextColor(SkyPalette.getOnSurfaceVariant());
        subtitleView.setMaxLines(2);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
        subLp.topMargin = dp(2);
        texts.addView(subtitleView, subLp);

        valueView = new TextView(context);
        valueView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f);
        valueView.setTypeface(AndroidUtilities.bold());
        valueView.setTextColor(SkyPalette.getAccent());
        valueView.setVisibility(GONE);
        LinearLayout.LayoutParams valLp = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        valLp.topMargin = dp(4);
        texts.addView(valueView, valLp);

        SkySpringTouch.attachLarge(this);
    }

    public void bind(int iconRes, CharSequence title, CharSequence subtitle, boolean checked, CharSequence value) {
        if (iconRes != 0) {
            watermark.setImageResource(iconRes);
            badgeIcon.setImageResource(iconRes);
            watermark.setVisibility(VISIBLE);
            badgeWrap.setVisibility(VISIBLE);
        } else {
            watermark.setVisibility(GONE);
            badgeWrap.setVisibility(GONE);
        }
        titleView.setText(title);
        if (subtitle == null || subtitle.length() == 0) {
            subtitleView.setVisibility(GONE);
        } else {
            subtitleView.setVisibility(VISIBLE);
            subtitleView.setText(subtitle);
        }
        if (value == null || value.length() == 0) {
            valueView.setVisibility(GONE);
        } else {
            valueView.setVisibility(VISIBLE);
            valueView.setText(value);
        }
        badgeDrawable.jumpTo(checked);
    }

    public void setChecked(boolean checked, boolean animate) {
        if (animate) {
            badgeDrawable.animateTo(checked, true);
        } else {
            badgeDrawable.jumpTo(checked);
        }
    }

    public SkyMorphBadgeDrawable getBadgeDrawable() {
        return badgeDrawable;
    }

    public void refreshPalette() {
        background.setColor(SkyPalette.getSurfaceContainer());
        titleView.setTextColor(SkyPalette.getOnSurface());
        subtitleView.setTextColor(SkyPalette.getOnSurfaceVariant());
        valueView.setTextColor(SkyPalette.getAccent());
        badgeDrawable.setColor(SkyPalette.getPill());
        badgeIcon.setColorFilter(new PorterDuffColorFilter(SkyPalette.getAccent(), PorterDuff.Mode.SRC_IN));
        watermark.setColorFilter(new PorterDuffColorFilter(SkyPalette.getAccent(), PorterDuff.Mode.SRC_IN));
    }
}
