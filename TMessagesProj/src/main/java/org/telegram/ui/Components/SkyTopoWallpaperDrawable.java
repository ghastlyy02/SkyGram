package org.telegram.ui.Components;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.ui.ActionBar.SkyPalette;

/**
 * Procedural topographic contour wallpaper for SkyGram chats.
 *
 * Dark:  #2A4D6E at alpha 0.35 over #0D151E
 * Light: #B8D9F5 at alpha 0.45 over #EEF6FD
 */
public class SkyTopoWallpaperDrawable extends Drawable {

    private static final int CONTOURS = 11;
    private static final int STEPS = 128;

    private final Paint backgroundPaint = new Paint();
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path[] paths = new Path[CONTOURS];
    private int cachedWidth;
    private int cachedHeight;

    public SkyTopoWallpaperDrawable() {
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        linePaint.setStrokeJoin(Paint.Join.ROUND);
        for (int i = 0; i < CONTOURS; i++) {
            paths[i] = new Path();
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        final Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        final boolean dark = SkyPalette.isDark();
        backgroundPaint.setColor(dark ? 0xFF0D151E : 0xFFEEF6FD);
        canvas.drawRect(bounds, backgroundPaint);
        ensurePaths(bounds.width(), bounds.height());
        linePaint.setColor(dark ? 0xFF2A4D6E : 0xFFB8D9F5);
        linePaint.setAlpha(dark ? Math.round(255 * 0.35f) : Math.round(255 * 0.45f));
        linePaint.setStrokeWidth(Math.max(1f, Math.min(bounds.width(), bounds.height()) * 0.0022f));
        final int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        for (Path path : paths) {
            canvas.drawPath(path, linePaint);
        }
        canvas.restoreToCount(save);
    }

    private void ensurePaths(int width, int height) {
        if (cachedWidth == width && cachedHeight == height) {
            return;
        }
        cachedWidth = width;
        cachedHeight = height;
        final float cx = width * 0.5f;
        final float cy = height * 0.48f;
        final float maxR = (float) Math.hypot(width * 0.58f, height * 0.58f);
        for (int c = 0; c < CONTOURS; c++) {
            final Path path = paths[c];
            path.rewind();
            final float base = maxR * (0.12f + c * 0.088f);
            final float wobbleA = base * (0.055f + (c % 3) * 0.012f);
            final float wobbleB = base * 0.035f;
            final float phase = c * 0.71f;
            for (int i = 0; i <= STEPS; i++) {
                final double angle = Math.PI * 2.0 * i / STEPS;
                final float r = base
                        + wobbleA * (float) Math.sin(3.0 * angle + phase)
                        + wobbleB * (float) Math.cos(5.0 * angle - phase * 1.3f)
                        + wobbleA * 0.35f * (float) Math.sin(2.0 * angle + phase * 0.6f);
                final float x = cx + r * (float) Math.cos(angle) * 1.08f;
                final float y = cy + r * (float) Math.sin(angle) * 0.94f;
                if (i == 0) {
                    path.moveTo(x, y);
                } else {
                    path.lineTo(x, y);
                }
            }
            path.close();
        }
    }

    @Override
    public void setAlpha(int alpha) {
        linePaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        linePaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.OPAQUE;
    }
}
