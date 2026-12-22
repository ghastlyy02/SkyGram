package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.animation.ValueAnimator;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.view.animation.OvershootInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.ui.ActionBar.Theme;

/**
 * SkyGram's Material 3 Expressive badge background.
 *
 * At rest the badge is a smooth circle. On press or toggle it springs 90 degrees and morphs
 * into a smooth 12-lobe (3.5% amplitude) Material You cookie. The outline is kept in one
 * reusable Path so scrolling and pressed states do not allocate.
 */
public class SkyMorphBadgeDrawable extends Drawable {

    private static final int LOBES = 12;
    private static final int STEPS = 144;
    private static final float AMPLITUDE = 0.0175f; // 3.5% total diameter variation
    private static final long DURATION_MS = 300L;

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();
    private final Path shapePath = new Path();
    private final Rect cachedBounds = new Rect();

    private int topColor;
    private int bottomColor;
    private boolean monetApplied;
    private boolean border;
    private float morph;
    private float rotation;
    private float cachedMorph = -1f;
    private float cachedWidth = -1f;
    private float cachedHeight = -1f;
    private ValueAnimator morphAnimator;
    private ValueAnimator rotationAnimator;

    public SkyMorphBadgeDrawable() {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setColor(0x40FFFFFF);
    }

    /** Shares the API of the old SettingCell icon background. */
    public void setColor(int topColor, int bottomColor) {
        setColor(topColor, bottomColor, Theme.isCurrentThemeMonet() && (topColor != 0 || bottomColor != 0));
    }

    public void setColor(int topColor, int bottomColor, boolean applyMonet) {
        this.topColor = topColor;
        this.bottomColor = bottomColor;
        this.monetApplied = applyMonet;
        final int top = applyMonet ? Theme.getColor(Theme.key_chats_actionBackground) : topColor;
        final int bottom = applyMonet ? Theme.getColor(Theme.key_chats_actionBackground) : bottomColor;
        fillPaint.setShader(new LinearGradient(0, 0, 0, dp(28), new int[]{top, bottom}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        invalidateSelf();
    }

    public void updateColors() {
        if (topColor != 0 || bottomColor != 0) {
            setColor(topColor, bottomColor, monetApplied);
        }
    }

    public void setDrawBorder(boolean drawBorder) {
        border = drawBorder && !Theme.isCurrentThemeMonet();
        invalidateSelf();
    }

    public void setBorderColor(int color) {
        strokePaint.setColor(color);
        invalidateSelf();
    }

    public void setRotation(float degrees) {
        rotation = degrees;
        invalidateSelf();
    }

    public float getRotation() {
        return rotation;
    }

    public float getMorph() {
        return morph;
    }

    /** Spring press / toggle: 90 degree turn and circle to 12-lobe cookie. */
    public void animatePress(final boolean pressed) {
        animateTo(pressed, true);
    }

    public void setPressedState(boolean pressed) {
        animateTo(pressed, true);
    }

    public void animateTo(boolean cookie, boolean rotate) {
        final float target = cookie ? 1f : 0f;
        if (morphAnimator != null) {
            morphAnimator.cancel();
        }
        morphAnimator = ValueAnimator.ofFloat(morph, target);
        morphAnimator.setDuration(DURATION_MS);
        morphAnimator.setInterpolator(new OvershootInterpolator(1.1f));
        morphAnimator.addUpdateListener(a -> {
            morph = Math.max(0f, Math.min(1f, (float) a.getAnimatedValue()));
            invalidateSelf();
        });
        morphAnimator.start();
        if (cookie && rotate) {
            if (rotationAnimator != null) {
                rotationAnimator.cancel();
            }
            final float from = rotation;
            rotationAnimator = ValueAnimator.ofFloat(from, from + 90f);
            rotationAnimator.setDuration(DURATION_MS);
            rotationAnimator.setInterpolator(new OvershootInterpolator(1.1f));
            rotationAnimator.addUpdateListener(a -> {
                rotation = (float) a.getAnimatedValue();
                invalidateSelf();
            });
            rotationAnimator.start();
        }
    }

    public void jumpTo(boolean cookie) {
        if (morphAnimator != null) {
            morphAnimator.cancel();
        }
        if (rotationAnimator != null) {
            rotationAnimator.cancel();
        }
        morph = cookie ? 1f : 0f;
        cachedMorph = -1f;
        invalidateSelf();
    }

    private void ensurePath(float width, float height) {
        if (cachedBounds.left == getBounds().left && cachedBounds.top == getBounds().top
                && cachedBounds.right == getBounds().right && cachedBounds.bottom == getBounds().bottom
                && cachedWidth == width && cachedHeight == height && cachedMorph == morph) {
            return;
        }
        cachedBounds.set(getBounds());
        cachedWidth = width;
        cachedHeight = height;
        cachedMorph = morph;
        shapePath.rewind();
        final float min = Math.min(width, height);
        final float cx = width / 2f;
        final float cy = height / 2f;
        final float amount = Math.max(0f, Math.min(1f, morph));
        final float baseRadius = min * (0.5f - AMPLITUDE * amount);
        final float amplitude = min * AMPLITUDE * amount;
        for (int i = 0; i <= STEPS; i++) {
            final double angle = Math.PI * 2.0 * i / STEPS;
            final float r = baseRadius + amplitude * (float) Math.cos(LOBES * angle);
            final float x = cx + r * (float) Math.cos(angle);
            final float y = cy + r * (float) Math.sin(angle);
            if (i == 0) {
                shapePath.moveTo(x, y);
            } else {
                shapePath.lineTo(x, y);
            }
        }
        shapePath.close();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        final Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        ensurePath(bounds.width(), bounds.height());
        final int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        if (rotation % 360f != 0f) {
            canvas.rotate(rotation, bounds.width() / 2f, bounds.height() / 2f);
        }
        canvas.drawPath(shapePath, fillPaint);
        if (border) {
            strokePaint.setStrokeWidth(Math.max(1f, dp(1)));
            canvas.drawPath(shapePath, strokePaint);
        }
        canvas.restoreToCount(save);
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        strokePaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        strokePaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSPARENT;
    }
}
