package org.telegram.ui.Components;

import android.view.MotionEvent;
import android.view.View;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

/**
 * SkyGram's elastic Material 3 Expressive press physics.
 *
 * Buttons, pills and badges stretch to 1.055 x 0.935, larger tiles and cards breathe to
 * 1.018 x 0.978, then spring back to 1.0 on up/cancel. The listener never consumes events,
 * so clicks and vertical scrolling keep working untouched.
 */
public final class SkySpringTouch {

    public static final float BUTTON_SCALE_X = 1.055f;
    public static final float BUTTON_SCALE_Y = 0.935f;
    public static final float TILE_SCALE_X = 1.018f;
    public static final float TILE_SCALE_Y = 0.978f;

    private SkySpringTouch() {
    }

    public static void attach(View view) {
        attach(view, false);
    }

    public static void attachLarge(View view) {
        attach(view, true);
    }

    public static void attach(View view, boolean large) {
        if (view == null) {
            return;
        }
        final float scaleX = large ? TILE_SCALE_X : BUTTON_SCALE_X;
        final float scaleY = large ? TILE_SCALE_Y : BUTTON_SCALE_Y;
        view.setOnTouchListener((v, event) -> {
            if (v == null || !v.isEnabled()) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().cancel();
                    v.setScaleX(scaleX);
                    v.setScaleY(scaleY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    springBack(v, DynamicAnimation.SCALE_X);
                    springBack(v, DynamicAnimation.SCALE_Y);
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    private static void springBack(View view, DynamicAnimation.ViewProperty property) {
        if (view == null) {
            return;
        }
        SpringAnimation animation = new SpringAnimation(view, property, 1f);
        animation.setSpring(new SpringForce(1f)
                .setStiffness(460f)
                .setDampingRatio(0.58f));
        animation.start();
    }
}
