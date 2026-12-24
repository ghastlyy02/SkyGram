package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Flat Material 3 Expressive rounded card background with per-corner radii (no stroke). */
public class SkyRoundedDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private final float[] radii = new float[8];
    private int color;

    public SkyRoundedDrawable() {
        paint.setStyle(Paint.Style.FILL);
    }

    public SkyRoundedDrawable(int color, float radiusDp) {
        this();
        this.color = color;
        setRadius(radiusDp);
    }

    public void setColor(int color) {
        if (this.color != color) {
            this.color = color;
            invalidateSelf();
        }
    }

    public void setRadius(float radiusDp) {
        final float r = dp(radiusDp);
        radii[0] = r;
        radii[1] = r;
        radii[2] = r;
        radii[3] = r;
        radii[4] = r;
        radii[5] = r;
        radii[6] = r;
        radii[7] = r;
        invalidateSelf();
    }

    public void setTopRadius(float topDp, float bottomDp) {
        final float t = dp(topDp);
        final float b = dp(bottomDp);
        radii[0] = t;
        radii[1] = t;
        radii[2] = t;
        radii[3] = t;
        radii[4] = b;
        radii[5] = b;
        radii[6] = b;
        radii[7] = b;
        invalidateSelf();
    }

    public void setCornerRadii(float topLeftDp, float topRightDp, float bottomRightDp, float bottomLeftDp) {
        radii[0] = radii[1] = dp(topLeftDp);
        radii[2] = radii[3] = dp(topRightDp);
        radii[4] = radii[5] = dp(bottomRightDp);
        radii[6] = radii[7] = dp(bottomLeftDp);
        invalidateSelf();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        final android.graphics.Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        paint.setColor(color);
        rect.set(bounds);
        path.reset();
        path.addRoundRect(rect, radii, Path.Direction.CW);
        canvas.drawPath(path, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSPARENT;
    }
}
