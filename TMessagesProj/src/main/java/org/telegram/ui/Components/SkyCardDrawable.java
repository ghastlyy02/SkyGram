package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.SkyPalette;
import org.telegram.ui.ActionBar.Theme;

/** Inset Material 3 card background used by SkyGram's profile rows. */
public class SkyCardDrawable extends Drawable {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    public SkyCardDrawable() {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(Math.max(1, dp(1)));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        final Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        final float hInset = dp(8);
        final float vInset = dp(3);
        final float radius = dp(18);
        rect.set(bounds.left + hInset, bounds.top + vInset, bounds.right - hInset, bounds.bottom - vInset);
        if (rect.width() <= 0 || rect.height() <= 0) {
            return;
        }
        final boolean sky = com.exteragram.messenger.ExteraConfig.getSkyTheme();
        fillPaint.setColor(sky ? SkyPalette.getSurfaceContainer() : Theme.getColor(Theme.key_dialogBackground));
        canvas.drawRoundRect(rect, radius, radius, fillPaint);

        final boolean dark = Theme.isCurrentThemeDark();
        final int strokeColor = dark
                ? Theme.multAlpha(0xFFFFFFFF, 0.10f)
                : (sky ? SkyPalette.getOutline() : Theme.multAlpha(SkyPalette.getAccent(), 0.10f));
        strokePaint.setColor(strokeColor);
        canvas.drawRoundRect(rect, radius, radius, strokePaint);
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        strokePaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        strokePaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSPARENT;
    }
}
