package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import org.telegram.ui.ActionBar.Theme;

/**
 * SkyGram's Material 3 Expressive morph badge.
 *
 * At rest the badge is a perfect circle (morph = 0). On press, selection or toggle the badge
 * springs through 90 degrees while smoothly morphing into a soft 12-lobe Material You cookie
 * (morph = 1, wave amplitude 3.5% of the radius, no sharp teeth). The outline lives in a single
 * cached Path keyed by (width, height, morph), so scrolling does not allocate.
 */
public class SkyMorphBadgeDrawable extends Drawable {

    private static final int LOBES = 12;
    private static final int STEPS = 144;
    private static final float AMPLITUDE = 0.035f; // 3.5% of radius
    private static final long DURATION_MS = 300L;

    private static final FloatPropertyCompat<SkyMorphBadgeDrawable> MORPH_PROPERTY =
            new FloatPropertyCompat<SkyMorphBadgeDrawable>("skyMorph") {
                @Override
                public float getValue(SkyMorphBadgeDrawable drawable) {
                    return drawable.morph;
                }

                @Override
                public void setValue(SkyMorphBadgeDrawable drawable, float value) {
                    drawable.morph = Math.max(0f, Math.min(1f, value));
                    drawable.invalidateSelf();
                }
            };

    private static final FloatPropertyCompat<SkyMorphBadgeDrawable> ROTATION_PROPERTY =
            new FloatPropertyCompat<SkyMorphBadgeDrawable>("skyRotation") {
                @Override
                public float getValue(SkyMorphBadgeDrawable drawable) {
                    return drawable.rotation;
                }

                @Override
                public void setValue(SkyMorphBadgeDrawable drawable, float value) {
                    drawable.rotation = value;
                    drawable.invalidateSelf();
                }
            };

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shapePath = new Path();
    private final Rect cachedBounds = new Rect();

    private int topColor;
    private int bottomColor;
    private boolean monetApplied;
    private float morph;
    private float rotation;
    private float cachedMorph = -1f;
    private float cachedWidth = -1f;
    private float cachedHeight = -1f;
    private SpringAnimation morphAnimation;
    private SpringAnimation rotationAnimation;
    private float targetRotation;
    private long lastPressTime;

    public SkyMorphBadgeDrawable() {
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(0xFF0B67A3);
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
        fillPaint.setShader(new LinearGradient(0, 0, 0, Math.max(dp(1), dp(28)), new int[]{top, bottom}, new float[]{0f, 1f}, Shader.TileMode.CLAMP));
        invalidateSelf();
    }

    public void setColor(int color) {
        topColor = color;
        bottomColor = color;
        monetApplied = false;
        fillPaint.setShader(null);
        fillPaint.setColor(color);
        invalidateSelf();
    }

    public void updateColors() {
        if (topColor != 0 || bottomColor != 0) {
            setColor(topColor, bottomColor, monetApplied);
        }
    }

    /** Kept for API compatibility. SkyGram badges never draw strokes. */
    public void setDrawBorder(boolean drawBorder) {
    }

    /** Kept for API compatibility. SkyGram badges never draw strokes. */
    public void setBorderColor(int color) {
    }

    public void setRotation(float degrees) {
        cancelRotationAnimation();
        rotation = degrees;
        targetRotation = degrees;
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
        final float targetMorph = cookie ? 1f : 0f;
        cancelMorphAnimation();
        morphAnimation = new SpringAnimation(this, MORPH_PROPERTY);
        morphAnimation.setSpring(new SpringForce(targetMorph)
                .setStiffness(520f)
                .setDampingRatio(0.62f));
        morphAnimation.start();

        if (rotate && cookie) {
            final long now = System.currentTimeMillis();
            // A quick double tap still visibly turns another 90 degrees.
            if (now - lastPressTime < 120L) {
                targetRotation += 90f;
            } else {
                targetRotation = Math.round((rotation + 90f) / 90f) * 90f;
                if (targetRotation < rotation + 45f) {
                    targetRotation += 90f;
                }
            }
            lastPressTime = now;
            cancelRotationAnimation();
            rotationAnimation = new SpringAnimation(this, ROTATION_PROPERTY);
            rotationAnimation.setSpring(new SpringForce(targetRotation)
                    .setStiffness(450f)
                    .setDampingRatio(0.56f));
            rotationAnimation.start();
        }
    }

    public void jumpTo(boolean cookie) {
        cancelMorphAnimation();
        cancelRotationAnimation();
        morph = cookie ? 1f : 0f;
        cachedMorph = -1f;
        invalidateSelf();
    }

    private void cancelMorphAnimation() {
        if (morphAnimation != null) {
            SpringAnimation running = morphAnimation;
            morphAnimation = null;
            running.cancel();
        }
    }

    private void cancelRotationAnimation() {
        if (rotationAnimation != null) {
            SpringAnimation running = rotationAnimation;
            rotationAnimation = null;
            running.cancel();
        }
    }

    private void ensurePath(float width, float height) {
        if (cachedWidth == width && cachedHeight == height && cachedMorph == morph
                && cachedBounds.width() == (int) width && cachedBounds.height() == (int) height) {
            return;
        }
        cachedWidth = width;
        cachedHeight = height;
        cachedMorph = morph;
        cachedBounds.set(0, 0, (int) width, (int) height);
        shapePath.rewind();
        final float min = Math.min(width, height);
        final float cx = width / 2f;
        final float cy = height / 2f;
        final float amount = Math.max(0f, Math.min(1f, morph));
        final float baseRadius = min * (0.5f - AMPLITUDE * 0.5f * amount);
        final float amplitude = min * 0.5f * AMPLITUDE * amount;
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
        final float width = bounds.width();
        final float height = bounds.height();
        ensurePath(width, height);
        final int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        if (rotation % 360f != 0f) {
            canvas.rotate(rotation, width / 2f, height / 2f);
        }
        canvas.drawPath(shapePath, fillPaint);
        canvas.restoreToCount(save);
    }

    @Override
    public void setAlpha(int alpha) {
        fillPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        fillPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSPARENT;
    }
}
