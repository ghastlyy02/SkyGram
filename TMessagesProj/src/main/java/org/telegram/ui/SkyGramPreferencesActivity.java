package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.dynamicanimation.animation.FloatValueHolder;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.exteragram.messenger.ExteraConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.Switch;

import java.util.Random;

/**
 * SkyGram settings screen: Pixel-style Material 3 cards on a pastel sky background.
 */
public class SkyGramPreferencesActivity extends BaseFragment {

    private static final int SKY_BG = 0xFFF2F8FE;
    private static final int SKY_CARD = 0xFFFFFFFF;
    private static final int SKY_ACCENT = 0xFF0B67A3;
    private static final int SKY_TEXT = 0xFF1A1C1E;
    private static final int SKY_TEXT_SECONDARY = 0xFF5F6B7A;
    private static final int SKY_OUTLINE = 0x1F0B67A3;
    private static final int SKY_HERO_START = 0xFFD9EDFF;
    private static final int SKY_HERO_END = 0xFFCBE6FF;

    private interface BooleanSetter {
        void set(boolean value);
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        if (simpleActionBar != null) {
            simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
            simpleActionBar.setTitle(LocaleController.getString(R.string.Preferences));
            simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
                @Override
                public void onItemClick(int id) {
                    if (id == -1) {
                        finishFragment();
                    }
                }
            });
        }

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(SKY_BG);
        fragmentView = root;

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setClipToPadding(false);
        root.addView(scrollView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, AndroidUtilities.dp(12), 0, AndroidUtilities.dp(32));
        scrollView.addView(content, LayoutHelper.createScroll(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.TOP | Gravity.START));

        // Hero card
        LinearLayout hero = new LinearLayout(context);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(24), AndroidUtilities.dp(24), AndroidUtilities.dp(22));
        GradientDrawable heroBg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{SKY_HERO_START, SKY_HERO_END});
        heroBg.setCornerRadius(AndroidUtilities.dp(28));
        hero.setBackground(heroBg);
        hero.setClickable(true);
        hero.setFocusable(true);
        hero.setElevation(AndroidUtilities.dp(1));
        content.addView(hero, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 16, 0, 16, 0));

        ImageView cloud = new ImageView(context);
        cloud.setImageResource(R.drawable.ic_launcher_foreground);
        GradientDrawable cloudBadge = new GradientDrawable();
        cloudBadge.setShape(GradientDrawable.OVAL);
        cloudBadge.setColors(new int[]{0xFFBFE1FF, 0xFF8EC7F5});
        cloud.setBackground(cloudBadge);
        cloud.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12), AndroidUtilities.dp(12));
        hero.addView(cloud, LayoutHelper.createLinear(112, 112, Gravity.CENTER_HORIZONTAL));

        TextView title = new TextView(context);
        title.setText(LocaleController.getString(R.string.exteraAppName));
        title.setTextColor(SKY_ACCENT);
        title.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 28);
        title.setTypeface(AndroidUtilities.bold());
        title.setGravity(Gravity.CENTER);
        hero.addView(title, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 0, 8, 0, 0));

        TextView subtitle = new TextView(context);
        subtitle.setText(LocaleController.getString(R.string.SkyGramTapHint));
        subtitle.setTextColor(SKY_TEXT_SECONDARY);
        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13);
        subtitle.setTypeface(AndroidUtilities.regular());
        subtitle.setGravity(Gravity.CENTER);
        hero.addView(subtitle, LayoutHelper.createLinear(LayoutHelper.WRAP_CONTENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 0, 4, 0, 0));

        hero.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
            SpringAnimation spring = new SpringAnimation(new FloatValueHolder(1f));
            spring.setStartValue(0.88f);
            spring.setSpring(new SpringForce(1f)
                    .setStiffness(SpringForce.STIFFNESS_LOW)
                    .setDampingRatio(SpringForce.DAMPING_RATIO_HIGH_BOUNCY));
            spring.addUpdateListener((animation, value, velocity) -> {
                v.setScaleX(value);
                v.setScaleY(value);
            });
            spring.start();
            String[] quotes = context.getResources().getStringArray(R.array.SkyGramQuotes);
            if (quotes != null && quotes.length > 0) {
                String quote = quotes[new Random().nextInt(quotes.length)];
                Toast.makeText(v.getContext(), quote, Toast.LENGTH_SHORT).show();
            }
        });

        // Card 1: Material You design
        LinearLayout designCard = createCard(context, content, R.string.SkyGramDesignCard);
        addToggle(context, designCard, R.string.SkyGramSkyTheme, ExteraConfig.getSkyTheme(),
                value -> ExteraConfig.setSkyTheme(value));
        addToggle(context, designCard, R.string.SkyGramCookieAvatars, ExteraConfig.getCookieAvatars(),
                value -> ExteraConfig.setCookieAvatars(value));
        addToggle(context, designCard, R.string.SkyGramPlayerSwipe, ExteraConfig.getSkyPlayerSwipe(),
                value -> {
                    ExteraConfig.setSkyPlayerSwipe(value);
                    ExteraConfig.setNewPlayerStyle(value);
                });

        // Card 2: Ghost mode
        LinearLayout ghostCard = createCard(context, content, R.string.SkyGramGhostCard);
        addToggle(context, ghostCard, R.string.SkyGramGhostRead, ExteraConfig.getGhostReadMessages(),
                value -> ExteraConfig.setGhostReadMessages(value));
        addToggle(context, ghostCard, R.string.SkyGramGhostTyping, ExteraConfig.getGhostHideTyping(),
                value -> ExteraConfig.setGhostHideTyping(value));
        addToggle(context, ghostCard, R.string.SkyGramGhostStories, ExteraConfig.getGhostHideStories(),
                value -> ExteraConfig.setGhostHideStories(value));

        // Card 3: Fun & tricks
        LinearLayout funCard = createCard(context, content, R.string.SkyGramFunCard);
        addToggle(context, funCard, R.string.SkyGramSkyRain, ExteraConfig.getSkyRain(),
                value -> ExteraConfig.setSkyRain(value));
        addToggle(context, funCard, R.string.SkyGramFakePentagon, ExteraConfig.getFakePentagonStatus(),
                value -> ExteraConfig.setFakePentagonStatus(value));
        addToggle(context, funCard, R.string.SkyGramAntiDelete, ExteraConfig.getAntiDeleteMessages(),
                value -> ExteraConfig.setAntiDeleteMessages(value));

        return fragmentView;
    }

    private LinearLayout createCard(Context context, LinearLayout parent, int titleRes) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = AndroidUtilities.dp(18);
        card.setPadding(pad, AndroidUtilities.dp(16), pad, AndroidUtilities.dp(8));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(SKY_CARD);
        bg.setCornerRadius(AndroidUtilities.dp(24));
        bg.setStroke(Math.max(1, AndroidUtilities.dp(1)), SKY_OUTLINE);
        card.setBackground(bg);
        card.setElevation(AndroidUtilities.dp(1));
        parent.addView(card, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT,
                Gravity.CENTER_HORIZONTAL, 16, 12, 16, 0));

        TextView heading = new TextView(context);
        heading.setText(titleRes);
        heading.setTextColor(SKY_ACCENT);
        heading.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 16);
        heading.setTypeface(AndroidUtilities.bold());
        heading.setPadding(0, 0, 0, AndroidUtilities.dp(6));
        card.addView(heading, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
        return card;
    }

    private void addToggle(Context context, LinearLayout card, int titleRes, boolean checked, BooleanSetter setter) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setClickable(true);
        row.setFocusable(true);
        row.setPadding(0, AndroidUtilities.dp(4), 0, AndroidUtilities.dp(4));

        TextView label = new TextView(context);
        label.setText(titleRes);
        label.setTextColor(SKY_TEXT);
        label.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 15);
        label.setTypeface(AndroidUtilities.regular());
        label.setLineSpacing(AndroidUtilities.dp(2), 1f);
        row.addView(label, LayoutHelper.createLinear(0, LayoutHelper.WRAP_CONTENT, 1f, Gravity.CENTER_VERTICAL));

        Switch toggle = new Switch(context);
        toggle.setColors(Theme.key_switchTrack, Theme.key_switchTrackChecked,
                Theme.key_windowBackgroundWhite, Theme.key_windowBackgroundWhite);
        toggle.setChecked(checked, false);
        toggle.setOnCheckedChangeListener((view, isChecked) -> setter.set(isChecked));
        row.addView(toggle, LayoutHelper.createLinear(50, 30, Gravity.CENTER_VERTICAL, 12, 0, 2, 0));

        row.setOnClickListener(v -> toggle.setChecked(!toggle.isChecked(), true));
        card.addView(row, LayoutHelper.createLinear(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (fragmentView != null) {
            fragmentView.requestLayout();
        }
    }
}
