package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;

import androidx.annotation.NonNull;

import org.telegram.ui.ActionBar.SkyPalette;

/**
 * SkyGram's cyclic Material 3 Expressive shape loader.
 *
 * The shape flows cookie -> oval -> pentagon -> clover -> cookie over a 2200 ms loop.
 */
public class SkyExpressiveLoaderView extends View {

    private static final long CYCLE_MS = 2200L;
    private static final int STEPS = 96;

    private static final Paint SHARED_PAINT = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final Path SHARED_PATH = new Path();

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private long startTime;
    private boolean running;

    public SkyExpressiveLoaderView(Context context) {
        super(context);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(SkyPalette.getAccent());
        startTime = SystemClock.uptimeMillis();
    }

    public void setColor(int color) {
        paint.setColor(color);
        invalidate();
    }

    public void start() {
        running = true;
        startTime = SystemClock.uptimeMillis();
        invalidate();
    }

    public void stop() {
        running = false;
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        running = false;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        final int size = dp(48);
        setMeasuredDimension(resolveSize(size, widthMeasureSpec), resolveSize(size, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        final int w = getWidth();
        final int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        final float phase = ((SystemClock.uptimeMillis() - startTime) % CYCLE_MS) / (float) CYCLE_MS;
        final float t = phase * 4f;
        final int index = ((int) t) % 4;
        final int next = (index + 1) % 4;
        float f = t - (int) t;
        f = f * f * (3f - 2f * f);
        final float cx = w / 2f;
        final float cy = h / 2f;
        final float r = Math.min(w, h) * 0.44f;
        path.rewind();
        for (int i = 0; i <= STEPS; i++) {
            final double angle = Math.PI * 2.0 * i / STEPS;
            final float ra = shapeRadius(index, angle);
            final float rb = shapeRadius(next, angle);
            final float radius = r * (ra + (rb - ra) * f);
            final float x = cx + radius * (float) Math.cos(angle);
            final float y = cy + radius * (float) Math.sin(angle);
            if (i == 0) {
                path.moveTo(x, y);
            } else {
                path.lineTo(x, y);
            }
        }
        path.close();
        canvas.drawPath(path, paint);
        if (running) {
            postInvalidateOnAnimation();
        }
    }

    /** Draws one frame of the cyclic loloader onto any canvas (e.g. inside a chat message cell). */
    public static void drawAt(@NonNull Canvas canvas, float cx, float cy, float size, int color) {
        SHARED_PATH.rewind();
        drawShapePath(SHARED_PATH, cx, cy, size * 0.5f, SystemClock.uptimeMillis());
        SHARED_PAINT.setStyle(Paint.Style.FILL);
        SHARED_PAINT.setColor(color);
        canvas.drawPath(SHARED_PATH, SHARED_PAINT);
    }

    private static void drawShapePath(Path target, float cx, float cy, float half, long time) {
        final float phase = ((time - (time / CYCLE_MS) * CYCLE_MS) % CYCLE_MS) / (float) CYCLE_MS;
        final float t = phase * 4f;
        final int index = ((int) t) % 4;
        final int next = (index + 1) % 4;
        float f = t - (int) t;
        f = f * f * (3f - 2f * f);
        final float r = half * 0.88f;
        target.rewind();
        for (int i = 0; i <= STEPS; i++) {
            final double angle = Math.PI * 2.0 * i / STEPS;
            final float ra = shapeRadius(index, angle);
            final float rb = shapeRadius(next, angle);
            final float radius = r * (ra + (rb - ra) * f);
            final float x = cx + radius * (float) Math.cos(angle);
            final float y = cy + radius * (float) Math.sin(angle);
            if (i == 0) {
                target.moveTo(x, y);
            } else {
                target.lineTo(x, y);
            }
        }
        target.close();
    }

    private static float shapeRadius(int shape, double angle) {
        switch (shape) {
            case 1: {
                // Oval.
                final float c = (float) Math.cos(angle);
                final float s = (float) Math.sin(angle);
                final float rx = 1.22f;
                final float ry = 0.78f;
                return (float) (1.0 / Math.sqrt((c * c) / (rx * rx) + (s * s) / (ry * ry)));
            }
            case 2: {
                // Regular pentagon.
                final double sector = Math.PI * 2.0 / 5.0;
                final double a = ((angle % sector) + sector) % sector - sector / 2.0;
                return (float) (Math.cos(sector / 2.0) / Math.cos(a));
            }
            case 3: {
                // Four-leaf clover.
                return 1f + 0.18f * (float) Math.cos(4.0 * angle);
            }
            case 0:
            default:
                // Cookie.
                return 1f + 0.07f * (float) Math.cos(12.0 * angle);
        }
    }
}
