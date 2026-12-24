package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.ui.ActionBar.SkyPalette;
import org.telegram.ui.ActionBar.Theme;

/** Inset Material 3 card background used by SkyGram's profile rows (flat, no stroke). */
public class SkyCardDrawable extends Drawable {

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private boolean groupedTop;
    private boolean groupedBottom;

    public void setGrouped(boolean top, boolean bottom) {
        groupedTop = top;
        groupedBottom = bottom;
        invalidateSelf();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        final Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        final float hInset = dp(12);
        final float vInset = dp(1.25f);
        final float large = dp(22);
        final float small = dp(8);
        rect.set(bounds.left + hInset, bounds.top + vInset, bounds.right - hInset, bounds.bottom - vInset);
        if (rect.width() <= 0 || rect.height() <= 0) {
            return;
        }
        final boolean sky = com.exteragram.messenger.ExteraConfig.getSkyTheme();
        fillPaint.setColor(sky ? SkyPalette.getSurfaceContainer() : Theme.getColor(Theme.key_dialogBackground));
        final float top = groupedTop ? small : large;
        final float bottom = groupedBottom ? small : large;
        final float[] radii = {top, top, top, top, bottom, bottom, bottom, bottom};
        path.reset();
        path.addRoundRect(rect, radii, Path.Direction.CW);
        canvas.drawPath(path, fillPaint);
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSPARENT;
    }
}
