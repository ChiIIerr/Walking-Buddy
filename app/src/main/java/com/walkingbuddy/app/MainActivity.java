package com.walkingbuddy.app;

import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.ClipDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.util.Log;
import android.view.View;
import android.view.WindowInsets;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Space;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.ComponentActivity;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.core.view.GravityCompat;
import androidx.work.WorkRequest;
import com.walkingbuddy.app.AppColors;
import com.walkingbuddy.app.GameState;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/* loaded from: classes.dex */
public final class MainActivity extends ComponentActivity {
    private int BG;
    private int GREEN;
    private int INK;
    private int LINE;
    private int MINT;
    private int MUTED;
    private int WHITE;
    private int chosen;
    private LinearLayout content;
    private String exportKind;
    private TextView feedButton;
    private TextView foodHint;
    private TextView goalLabel;
    private ProgressBar healthBar;
    private TextView healthLabel;
    private PixelView hero;
    private TextView leafLabel;
    private ProgressBar levelBar;
    private TextView levelLabel;
    private TextView moodLabel;
    private LinearLayout nav;
    private TextView remainingLabel;
    private LocalDate renderedDay;
    private int renderedHealth;
    private int renderedLeaves;
    private boolean renderedPotionReady;
    private int renderedSteps;
    private int renderedUnlocked;
    private String restoredNickname;
    private AlertDialog editorDialog;
    private EditText editorInput;
    private String editorKind;
    private int editorBuddy = -1;
    private int editorLife = -1;
    private boolean resumed;
    private TextView reviveProgress;
    private LinearLayout root;
    private ScrollView scroll;
    private int setup;
    private EditText setupName;
    private GameState state;
    private ProgressBar stepBar;
    private TextView stepNumber;
    private StateStore store;
    private TextView streakLabel;
    private int tab;
    private TextView trackLabel;
    private int setupGoal = 6000;
    private final ActivityResultLauncher<Set<String>> healthPermissions = registerForActivityResult(HealthSteps.permissionContract(), new ActivityResultCallback<Set<String>>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda4
        @Override // androidx.activity.result.ActivityResultCallback
        public final void onActivityResult(Set<String> obj) {
            MainActivity.this.lambda$new$0((Set) obj);
        }
    });
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final BroadcastReceiver updates = new BroadcastReceiver() { // from class: com.walkingbuddy.app.MainActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            MainActivity.this.refresh();
        }
    };
    private final Runnable clock = new Runnable() { // from class: com.walkingbuddy.app.MainActivity.2
        @Override // java.lang.Runnable
        public void run() {
            if (MainActivity.this.resumed) {
                MainActivity.this.refresh();
                if (MainActivity.this.state.healthConnected) {
                    HealthSteps.sync(MainActivity.this, null);
                }
                MainActivity.this.handler.postDelayed(this, WorkRequest.DEFAULT_BACKOFF_DELAY_MILLIS);
            }
        }
    };

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$new$0(Set set) {
        HealthSteps.acceptPermissions(this, set);
        this.state = this.store.read();
        render();
        if (this.state.healthConnected) {
            syncHealth(true);
        } else {
            toast("Step access was not granted. You can connect again in Settings.");
        }
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        StateStore stateStore = StateStore.get(this);
        this.store = stateStore;
        GameState gameState = stateStore.read();
        this.state = gameState;
        boolean zIsDark = AppColors.isDark(this, gameState.appearance);
        setTheme(zIsDark ? R.style.AppThemeDark : R.style.AppTheme);
        super.onCreate(bundle);
        AppColors.Palette palette = AppColors.get(this, this.state.appearance);
        this.INK = palette.ink;
        this.MUTED = palette.muted;
        this.GREEN = palette.green;
        this.BG = palette.background;
        this.MINT = palette.mint;
        this.LINE = palette.line;
        this.WHITE = palette.card;
        if (bundle != null) {
            this.tab = bundle.getInt("tab");
            this.setup = bundle.getInt("setup");
            this.chosen = bundle.getInt("chosen");
            this.setupGoal = bundle.getInt("setupGoal", 6000);
            this.exportKind = bundle.getString("exportKind");
            this.restoredNickname = bundle.getString("setupName");
        }
        getWindow().setStatusBarColor(this.BG);
        getWindow().setNavigationBarColor(Build.VERSION.SDK_INT >= 27 ? this.BG : this.INK);
        getWindow().getDecorView().setSystemUiVisibility(zIsDark ? 0 : 8208);
        LinearLayout linearLayout = new LinearLayout(this);
        this.root = linearLayout;
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        this.root.setBackgroundColor(this.BG);
        this.root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda56
            @Override // android.view.View.OnApplyWindowInsetsListener
            public final WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                return MainActivity.this.lambda$onCreate$1(view, windowInsets);
            }
        });
        if (Build.VERSION.SDK_INT < 35) {
            getWindow().getDecorView().setSystemUiVisibility((zIsDark ? 0 : 8208) | 1792);
        }
        setContentView(this.root);
        this.root.requestApplyInsets();
        render();
        if (bundle != null && state.adopted) {
            String kind = bundle.getString("editorKind");
            boolean sameBuddy = bundle.getInt("editorBuddy", -1) == state.buddy
                    && bundle.getInt("editorLife", -1) == state.buddyLives[state.buddy];
            if ("goal".equals(kind)) goalDialog(bundle.getString("editorDraft", ""));
            if ("nickname".equals(kind) && sameBuddy) renameDialog(bundle.getString("editorDraft", ""));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ WindowInsets lambda$onCreate$1(View view, WindowInsets windowInsets) {
        if (Build.VERSION.SDK_INT < 30) {
            this.root.setPadding(windowInsets.getSystemWindowInsetLeft(), windowInsets.getSystemWindowInsetTop(), windowInsets.getSystemWindowInsetRight(), windowInsets.getSystemWindowInsetBottom());
            return windowInsets;
        }
        Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
        this.root.setPadding(insets.left, insets.top, insets.right, insets.bottom);
        return windowInsets;
    }

    private void registerLegacyReceiver() {
        androidx.core.content.ContextCompat.registerReceiver(this, this.updates, new IntentFilter(StepService.UPDATE), getPackageName() + ".permission.INTERNAL", null, androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.resumed = true;
        registerLegacyReceiver();
        GameState gameState = this.store.read();
        this.state = gameState;
        if (gameState.tracking) {
            if (StepService.allowed(this) && StepService.available(this)) {
                startServiceSafely();
            } else {
                this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda55
                    @Override // java.util.function.Consumer
                    public final void accept(GameState obj) {
                        ((GameState) obj).tracking = false;
                    }
                });
            }
        }
        refresh();
        if (this.state.healthConnected) {
            HealthSteps.schedule(this);
            HealthSteps.sync(this, null);
        }
        this.handler.postDelayed(this.clock, WorkRequest.DEFAULT_BACKOFF_DELAY_MILLIS);
    }

    @Override // android.app.Activity
    protected void onPause() {
        this.resumed = false;
        this.handler.removeCallbacks(this.clock);
        unregisterReceiver(this.updates);
        this.store.save();
        super.onPause();
    }

    @Override // androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        bundle.putInt("tab", this.tab);
        bundle.putInt("setup", this.setup);
        bundle.putInt("chosen", this.chosen);
        bundle.putInt("setupGoal", this.setupGoal);
        bundle.putString("exportKind", this.exportKind);
        if (editorDialog != null && editorDialog.isShowing() && editorInput != null) {
            bundle.putString("editorKind", editorKind);
            bundle.putString("editorDraft", editorInput.getText().toString());
            bundle.putInt("editorBuddy", editorBuddy);
            bundle.putInt("editorLife", editorLife);
        }
        EditText editText = this.setupName;
        if (editText != null) {
            bundle.putString("setupName", editText.getText().toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refresh() {
        TextView textView;
        GameState gameState = this.store.read();
        this.state = gameState;
        LocalDate localDate = this.renderedDay;
        if (localDate != null && !localDate.equals(gameState.day)) {
            render();
            return;
        }
        if (this.state.adopted && this.setup != 2 && this.tab == 0) {
            if ((this.renderedHealth == 0) != (this.state.health == 0) || this.renderedUnlocked != this.state.unlockedCount()) {
                render();
                return;
            }
        }
        if (this.state.adopted && this.setup != 2 && ((this.tab == 1 && this.renderedUnlocked != this.state.unlockedCount()) || ((this.tab == 3 && this.renderedSteps != this.state.steps()) || (this.tab == 2 && (this.renderedLeaves != this.state.leaves || this.renderedHealth != this.state.health || this.renderedPotionReady != this.state.potionReady(System.currentTimeMillis())))))) {
            final int scrollY = this.scroll.getScrollY();
            render();
            this.scroll.post(new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda63
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$refresh$3(scrollY);
                }
            });
            return;
        }
        if (this.tab != 0 || !this.state.adopted || this.setup == 2 || (textView = this.stepNumber) == null) {
            return;
        }
        textView.setText(n(this.state.steps()));
        this.goalLabel.setText("  of " + n(this.state.goal) + " steps");
        this.stepBar.setProgress(Math.min(100, (this.state.steps() * 100) / this.state.goal));
        this.remainingLabel.setText(stepProgressDescription());
        this.leafLabel.setText(" " + n(this.state.leaves) + " / 50");
        this.moodLabel.setText(this.state.mood());
        TextView textView2 = this.healthLabel;
        if (textView2 != null) {
            textView2.setText(this.state.health + " / 100");
            this.healthBar.setProgress(this.state.health);
            this.healthBar.setContentDescription("Buddy health " + this.state.health + " percent");
        }
        this.streakLabel.setText(this.state.streak() + " day" + (this.state.streak() == 1 ? "" : "s") + " streak");
        TextView textView3 = this.foodHint;
        if (textView3 != null) {
            textView3.setText(foodDescription());
            updateFeedButton();
        }
        this.levelLabel.setText(levelDescription(this.state.buddy));
        ProgressBar progressBar = this.levelBar;
        GameState gameState2 = this.state;
        progressBar.setProgress(gameState2.levelProgress(gameState2.buddy));
        TextView textView4 = this.reviveProgress;
        if (textView4 != null) {
            textView4.setText(reviveProgressDescription());
        }
        this.trackLabel.setText(trackingDescription());
        this.hero.setBuddy(this.state.buddy, this.state.theme, this.state.reduceMotion, this.state.health == 0);
        this.hero.setHat(this.state.hat);
        this.hero.setStick(this.state.stick);
        this.hero.setHealth(this.state.health);
        this.hero.setTag("buddy_visual");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$refresh$3(int i) {
        this.scroll.scrollTo(0, i);
    }

    private void render() {
        GameState gameState = this.store.read();
        this.state = gameState;
        this.renderedDay = gameState.day;
        this.renderedSteps = this.state.steps();
        this.renderedUnlocked = this.state.unlockedCount();
        this.renderedLeaves = this.state.leaves;
        this.renderedHealth = this.state.health;
        this.renderedPotionReady = this.state.potionReady(System.currentTimeMillis());
        this.root.removeAllViews();
        this.hero = null;
        this.stepNumber = null;
        this.healthLabel = null;
        this.healthBar = null;
        this.foodHint = null;
        this.feedButton = null;
        this.reviveProgress = null;
        ScrollView scrollView = new ScrollView(this);
        this.scroll = scrollView;
        scrollView.setFillViewport(true);
        this.scroll.setClipToPadding(false);
        this.scroll.setOverScrollMode(2);
        this.scroll.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayoutColumn = column();
        this.content = linearLayoutColumn;
        linearLayoutColumn.setPadding(dp(22.0f), dp(14.0f), dp(22.0f), dp(24.0f));
        this.scroll.addView(this.content, new FrameLayout.LayoutParams(-1, -2));
        this.root.addView(this.scroll, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        if (!this.state.adopted || this.setup == 2) {
            int i = this.setup;
            if (i == 0) {
                chooseScreen();
                return;
            } else if (i == 1) {
                personalizeScreen();
                return;
            } else {
                trackingScreen();
                return;
            }
        }
        int i2 = this.tab;
        if (i2 == 0) {
            today();
        } else if (i2 == 1) {
            buddies();
        } else if (i2 == 2) {
            shop();
        } else if (i2 != 3) {
            settings();
        } else {
            journal();
        }
        bottomNav();
    }

    private void heading(String str, String str2, String str3) {
        TextView textViewText = text(str, 11.0f, this.GREEN, true);
        textViewText.setLetterSpacing(0.13f);
        this.content.addView(textViewText);
        gap(this.content, 8);
        this.content.addView(text(str2, 29.0f, this.INK, true));
        if (str3 != null) {
            gap(this.content, 7);
            this.content.addView(text(str3, 14.0f, this.MUTED, false));
        }
        gap(this.content, 22);
    }

    private void chooseScreen() {
        LinearLayout linearLayoutRow = row();
        linearLayoutRow.addView(icon("leaf", this.GREEN, 26));
        linearLayoutRow.addView(text("  Walking Buddy", 18.0f, this.INK, true));
        this.content.addView(linearLayoutRow);
        gap(this.content, 30);
        heading("YOUR NEXT ADVENTURE", "A little friend.\nA little more walking.", "Turn your everyday steps into a happy life for a tiny buddy. Pick your first companion.");
        for (int i = 0; i < 2; i++) {
            LinearLayout linearLayoutRow2 = row();
            int i2 = 0;
            while (i2 < 2) {
                final int i3 = (i * 2) + i2;
                LinearLayout linearLayoutColumn = column();
                linearLayoutColumn.setGravity(17);
                linearLayoutColumn.setPadding(dp(8.0f), dp(10.0f), dp(8.0f), dp(13.0f));
                int i4 = this.chosen;
                linearLayoutColumn.setBackground(round(i3 == i4 ? this.MINT : this.WHITE, 20, i3 == i4 ? this.GREEN : this.LINE));
                linearLayoutColumn.setTag("starter_" + i3);
                linearLayoutColumn.addView(new PixelView(this, i3, 0, false), new LinearLayout.LayoutParams(-1, dp(105.0f)));
                linearLayoutColumn.addView(text(GameState.NAMES[i3], 17.0f, this.INK, true));
                gap(linearLayoutColumn, 3);
                linearLayoutColumn.addView(text(GameState.SPECIES[i3], 12.0f, this.MUTED, false));
                linearLayoutColumn.setContentDescription("Choose " + GameState.NAMES[i3] + ", " + GameState.SPECIES[i3]);
                click(linearLayoutColumn, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda38
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$chooseScreen$4(i3);
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams.setMargins(i2 == 0 ? 0 : dp(6.0f), 0, i2 == 0 ? dp(6.0f) : 0, dp(12.0f));
                linearLayoutRow2.addView(linearLayoutColumn, layoutParams);
                i2++;
            }
            this.content.addView(linearLayoutRow2);
        }
        gap(this.content, 9);
        this.content.addView(button("Choose " + GameState.NAMES[this.chosen] + "  →", "adopt_continue", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda39
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$chooseScreen$5();
            }
        }, true));
        gap(this.content, 15);
        TextView textViewText = text("A small daily habit. A friend for every step.", 12.0f, this.MUTED, false);
        textViewText.setGravity(17);
        this.content.addView(textViewText);
        gap(content, 8);
        content.addView(button("Restore a backup", "setup_restore", this::restore, false));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$chooseScreen$4(int i) {
        this.chosen = i;
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$chooseScreen$5() {
        this.setup = 1;
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$personalizeScreen$6() {
        this.setup = 0;
        render();
    }

    private void personalizeScreen() {
        backButton(new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda48
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$personalizeScreen$6();
            }
        });
        gap(this.content, 18);
        heading("LET'S MAKE IT YOURS", "Meet your walking buddy.", GameState.TRAITS[this.chosen]);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackground(round(this.MINT, 22, 0));
        frameLayout.setClipToOutline(true);
        frameLayout.addView(new PixelView(this, this.chosen, 0, true), new FrameLayout.LayoutParams(-1, dp(170.0f)));
        this.content.addView(frameLayout);
        gap(this.content, 22);
        this.content.addView(text("What's their name?", 15.0f, this.INK, true));
        gap(this.content, 8);
        String str = this.restoredNickname;
        if (str == null) {
            str = GameState.NAMES[this.chosen];
        }
        EditText editTextInput = input(str, false);
        this.setupName = editTextInput;
        this.restoredNickname = null;
        editTextInput.setTag("buddy_name");
        this.setupName.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
        this.content.addView(this.setupName);
        gap(this.content, 20);
        this.content.addView(text("Your daily step goal", 15.0f, this.INK, true));
        gap(this.content, 4);
        this.content.addView(text("Choose something that fits your day. You can change it anytime.", 13.0f, this.MUTED, false));
        gap(this.content, 10);
        final TextView textViewText = text(n(this.setupGoal) + " steps", 27.0f, this.GREEN, true);
        textViewText.setGravity(17);
        this.content.addView(textViewText);
        gap(this.content, 9);
        final LinearLayout linearLayoutRow = row();
        int[] iArr = {3000, 6000, 10000};
        for (int i = 0; i < 3; i++) {
            final int i2 = iArr[i];
            String strN = n(i2);
            int i3 = this.setupGoal;
            final TextView textViewChip = chip(strN, i2 == i3 ? this.GREEN : this.MINT, i2 == i3 ? this.WHITE : this.GREEN);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(46.0f), 1.0f);
            layoutParams.setMargins(dp(3.0f), 0, dp(3.0f), 0);
            linearLayoutRow.addView(textViewChip, layoutParams);
            click(textViewChip, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda49
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$personalizeScreen$7(i2, textViewText, linearLayoutRow, textViewChip);
                }
            });
        }
        this.content.addView(linearLayoutRow);
        gap(this.content, 22);
        this.content.addView(button("Start our adventure  →", "setup_adopt", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda50
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$personalizeScreen$9();
            }
        }, true));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$personalizeScreen$7(int i, TextView textView, LinearLayout linearLayout, TextView textView2) {
        this.setupGoal = i;
        textView.setText(n(i) + " steps");
        for (int i2 = 0; i2 < linearLayout.getChildCount(); i2++) {
            TextView textView3 = (TextView) linearLayout.getChildAt(i2);
            boolean z = textView3 == textView2;
            textView3.setBackground(round(z ? this.GREEN : this.MINT, 14, 0));
            textView3.setTextColor(z ? this.WHITE : this.GREEN);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$personalizeScreen$9() {
        final String strTrim = this.setupName.getText().toString().trim();
        if (strTrim.isEmpty()) {
            this.setupName.setError("Give your buddy a name");
            return;
        }
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda36
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                MainActivity.this.lambda$personalizeScreen$8(strTrim, (GameState) obj);
            }
        });
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(this.setupName.getWindowToken(), 0);
        this.setup = 2;
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$personalizeScreen$8(String str, GameState gameState) {
        gameState.setGoal(this.setupGoal);
        gameState.adopt(this.chosen, str, System.currentTimeMillis());
    }

    private void trackingScreen() {
        gap(this.content, 34);
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.setGravity(17);
        linearLayoutColumn.addView(icon("foot", this.GREEN, 62));
        this.content.addView(linearLayoutColumn);
        gap(this.content, 28);
        heading("ONE LAST LITTLE STEP", "Let your steps count.", "Your phone can count steps for you, even while Walking Buddy is in the background.");
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(text("Your existing activity", 17.0f, this.INK, true));
        gap(linearLayoutCard, 7);
        linearLayoutCard.addView(text("Connect Health Connect to bring in today's steps already recorded by your phone or activity app. Allow background access to keep the widget synced.", 14.0f, this.MUTED, false));
        gap(linearLayoutCard, 16);
        linearLayoutCard.addView(text("Your walks stay with you", 17.0f, this.INK, true));
        gap(linearLayoutCard, 7);
        linearLayoutCard.addView(text("Your progress is saved on this phone. No account, ads, or data uploads.", 14.0f, this.MUTED, false));
        this.content.addView(linearLayoutCard);
        gap(this.content, 28);
        this.content.addView(button("Privacy policy", "setup_privacy", this::privacyDialog, false));
        gap(this.content, 10);
        this.content.addView(button("Connect existing activity", "setup_health", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda42
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$trackingScreen$10();
            }
        }, true));
        gap(this.content, 10);
        this.content.addView(button("Enable phone step counter", "setup_track", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda43
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$trackingScreen$11();
            }
        }, false));
        gap(this.content, 10);
        this.content.addView(button("Set up later", "setup_later", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda45
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$trackingScreen$12();
            }
        }, false));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$trackingScreen$10() {
        this.setup = 0;
        this.tab = 0;
        render();
        connectHealth();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$trackingScreen$11() {
        this.setup = 0;
        this.tab = 0;
        render();
        enableTracking();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$trackingScreen$12() {
        this.setup = 0;
        this.tab = 0;
        render();
    }

    private void today() {
        LinearLayout linearLayoutRow = row();
        linearLayoutRow.setGravity(16);
        linearLayoutRow.addView(icon("leaf", this.GREEN, 25));
        linearLayoutRow.addView(text("  Walking Buddy", 21.0f, this.INK, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout linearLayoutRow2 = row();
        linearLayoutRow2.setPadding(dp(12.0f), dp(7.0f), dp(12.0f), dp(7.0f));
        linearLayoutRow2.setGravity(17);
        linearLayoutRow2.setBackground(round(this.MINT, 30, 0));
        linearLayoutRow2.addView(icon("leaf", this.GREEN, 17));
        TextView textViewText = text(" " + n(this.state.leaves) + " / 50", 13.0f, this.GREEN, true);
        this.leafLabel = textViewText;
        linearLayoutRow2.addView(textViewText);
        linearLayoutRow2.setContentDescription(this.state.leaves + " of 50 leaves. Open buddy store.");
        click(linearLayoutRow2, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$today$13();
            }
        });
        linearLayoutRow.addView(linearLayoutRow2);
        this.content.addView(linearLayoutRow);
        gap(this.content, 18);
        TextView textViewText2 = text(this.state.day.format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())).toUpperCase(Locale.getDefault()), 11.0f, this.MUTED, true);
        textViewText2.setLetterSpacing(0.12f);
        this.content.addView(textViewText2);
        gap(this.content, 10);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackground(round(this.MINT, 22, 0));
        frameLayout.setClipToOutline(true);
        PixelView pixelView = new PixelView(this, this.state.buddy, this.state.theme, true);
        this.hero = pixelView;
        pixelView.setBuddy(this.state.buddy, this.state.theme, this.state.reduceMotion, this.state.health == 0);
        this.hero.setHat(this.state.hat);
        this.hero.setStick(this.state.stick);
        this.hero.setHealth(this.state.health);
        this.hero.setTag("buddy_visual");
        frameLayout.addView(this.hero, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayoutRow3 = row();
        linearLayoutRow3.setGravity(16);
        linearLayoutRow3.addView(text(this.state.name, 23.0f, this.INK, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        LinearLayout linearLayoutRow4 = row();
        linearLayoutRow4.setGravity(16);
        linearLayoutRow4.addView(icon("fire", Color.rgb(181, 123, 69), 16));
        TextView textViewText3 = text(" " + this.state.streak() + " day" + (this.state.streak() == 1 ? "" : "s") + " streak", 11.0f, this.INK, true);
        this.streakLabel = textViewText3;
        linearLayoutRow4.addView(textViewText3);
        linearLayoutRow3.addView(linearLayoutRow4);
        this.content.addView(frameLayout, new LinearLayout.LayoutParams(-1, dp(222.0f)));
        gap(this.content, 10);
        this.content.addView(linearLayoutRow3);
        gap(this.content, 3);
        TextView textViewText4 = text(this.state.mood(), 13.0f, this.MUTED, false);
        this.moodLabel = textViewText4;
        this.content.addView(textViewText4);
        gap(this.content, 9);
        TextView textViewText5 = text(levelDescription(this.state.buddy), 12.0f, this.GREEN, true);
        this.levelLabel = textViewText5;
        textViewText5.setTag("buddy_level");
        this.content.addView(this.levelLabel);
        gap(this.content, 6);
        ProgressBar progressBarBar = bar(this.GREEN, 5);
        this.levelBar = progressBarBar;
        progressBarBar.setMax(10000);
        ProgressBar progressBar = this.levelBar;
        GameState gameState = this.state;
        progressBar.setProgress(gameState.levelProgress(gameState.buddy));
        this.levelBar.setContentDescription("Steps toward the next buddy level");
        this.content.addView(this.levelBar);
        gap(this.content, 18);
        if (this.state.health == 0) {
            deathCard();
        } else {
            LinearLayout linearLayoutCard = card();
            LinearLayout linearLayoutRow5 = row();
            linearLayoutRow5.setGravity(16);
            linearLayoutRow5.addView(icon("heart", this.GREEN, 25));
            TextView textViewText6 = text("  Buddy health", 23.0f, this.INK, true);
            textViewText6.setTag("health_title");
            linearLayoutRow5.addView(textViewText6, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textViewText7 = text(this.state.health + " / 100", 19.0f, this.GREEN, true);
            this.healthLabel = textViewText7;
            linearLayoutRow5.addView(textViewText7);
            linearLayoutCard.addView(linearLayoutRow5);
            gap(linearLayoutCard, 13);
            ProgressBar progressBarBar2 = bar(this.GREEN, 16);
            this.healthBar = progressBarBar2;
            progressBarBar2.setProgress(this.state.health);
            this.healthBar.setContentDescription("Buddy health " + this.state.health + " percent");
            this.healthBar.setTag("health_bar");
            linearLayoutCard.addView(this.healthBar);
            gap(linearLayoutCard, 12);
            linearLayoutCard.addView(text("Your walks keep " + this.state.name + " healthy.", 15.0f, this.INK, true));
            gap(linearLayoutCard, 5);
            linearLayoutCard.addView(text("Reach your goal: +15 health. Miss a day: −20. Food and potions help on harder days.", 12.0f, this.MUTED, false));
            gap(linearLayoutCard, 14);
            TextView textViewButton = button("Give food · 1 leaf · +2 health", "care_feed", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda6
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$today$15();
                }
            }, true);
            this.feedButton = textViewButton;
            linearLayoutCard.addView(textViewButton);
            updateFeedButton();
            gap(linearLayoutCard, 7);
            TextView textViewText8 = text(foodDescription(), 11.0f, this.MUTED, false);
            this.foodHint = textViewText8;
            linearLayoutCard.addView(textViewText8);
            gap(linearLayoutCard, 12);
            linearLayoutCard.addView(button("Visit buddy store  →", "open_store", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda7
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$today$16();
                }
            }, false));
            this.content.addView(linearLayoutCard);
            gap(this.content, 16);
        }
        LinearLayout linearLayoutCard2 = card();
        LinearLayout linearLayoutRow6 = row();
        linearLayoutRow6.setGravity(16);
        LinearLayout linearLayoutColumn = column();
        TextView textViewText9 = text("TODAY'S STEPS", 10.0f, this.MUTED, true);
        textViewText9.setLetterSpacing(0.12f);
        linearLayoutColumn.addView(textViewText9);
        gap(linearLayoutColumn, 3);
        LinearLayout linearLayoutRow7 = row();
        linearLayoutRow7.setGravity(80);
        TextView textViewText10 = text(n(this.state.steps()), 36.0f, this.INK, true);
        this.stepNumber = textViewText10;
        linearLayoutRow7.addView(textViewText10);
        TextView textViewText11 = text("  of " + n(this.state.goal) + " steps", 13.0f, this.MUTED, false);
        this.goalLabel = textViewText11;
        textViewText11.setPadding(0, 0, 0, dp(6.0f));
        linearLayoutRow7.addView(this.goalLabel);
        linearLayoutColumn.addView(linearLayoutRow7);
        linearLayoutRow6.addView(linearLayoutColumn, new LinearLayout.LayoutParams(0, -2, 1.0f));
        FrameLayout frameLayout2 = new FrameLayout(this);
        frameLayout2.setBackground(round(this.MINT, 30, 0));
        frameLayout2.addView(icon("foot", this.GREEN, 25), new FrameLayout.LayoutParams(dp(25.0f), dp(25.0f), 17));
        linearLayoutRow6.addView(frameLayout2, new LinearLayout.LayoutParams(dp(50.0f), dp(50.0f)));
        linearLayoutCard2.addView(linearLayoutRow6);
        gap(linearLayoutCard2, 8);
        ProgressBar progressBarBar3 = bar(this.GREEN, 8);
        this.stepBar = progressBarBar3;
        progressBarBar3.setProgress(Math.min(100, (this.state.steps() * 100) / this.state.goal));
        linearLayoutCard2.addView(this.stepBar);
        gap(linearLayoutCard2, 9);
        TextView textViewText12 = text(stepProgressDescription(), 12.0f, this.GREEN, true);
        this.remainingLabel = textViewText12;
        textViewText12.setTag("step_progress_hint");
        linearLayoutCard2.addView(this.remainingLabel);
        this.content.addView(linearLayoutCard2);
        gap(this.content, 16);
        LinearLayout linearLayoutRow8 = row();
        linearLayoutRow8.setGravity(16);
        linearLayoutRow8.addView(icon("foot", this.GREEN, 18));
        TextView textViewText13 = text(trackingDescription(), 12.0f, this.GREEN, true);
        this.trackLabel = textViewText13;
        linearLayoutRow8.addView(textViewText13, new LinearLayout.LayoutParams(0, -2, 1.0f));
        click(linearLayoutRow8, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$today$17();
            }
        });
        this.content.addView(linearLayoutRow8);
        gap(this.content, 8);
        TextView textViewText14 = text("1 leaf per 500 steps · +3 leaves at your goal · wallet cap 50.\n".concat(this.state.health == 0 ? "Your steps and leaves still count." : "Tap your buddy for a little hello."), 11.0f, this.MUTED, false);
        textViewText14.setGravity(17);
        this.content.addView(textViewText14);
        click(this.hero, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda9
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$today$18();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$today$13() {
        this.tab = 2;
        render();
    }

    static /* synthetic */ void lambda$today$14(String[] strArr, GameState gameState) {
        strArr[0] = gameState.feed(System.currentTimeMillis());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$today$15() {
        final String[] strArr = {""};
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda33
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                MainActivity.lambda$today$14(strArr, (GameState) obj);
            }
        });
        refresh();
        this.hero.celebrate();
        toast(strArr[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$today$16() {
        this.tab = 2;
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$today$17() {
        if (this.state.healthConnected) {
            syncHealth(true);
        } else if (this.state.tracking) {
            connectHealth();
        } else {
            enableTracking();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$today$18() {
        StringBuilder sbAppend;
        String str;
        if (this.state.health > 0) {
            this.hero.hello();
        }
        if (this.state.health == 0) {
            sbAppend = new StringBuilder("Revive ").append(this.state.name);
            str = " in the store for 50 leaves.";
        } else {
            sbAppend = new StringBuilder().append(this.state.name);
            str = " says hello!";
        }
        toast(sbAppend.append(str).toString());
    }

    private String levelDescription(int i) {
        return "Level " + this.state.levelOf(i) + " · " + n(this.state.buddySteps[i]) + " steps together · " + n(10000 - this.state.levelProgress(i)) + " to level " + (this.state.levelOf(i) + 1);
    }

    private String stepProgressDescription() {
        StringBuilder sbAppend;
        String str;
        if (this.state.health == 0) {
            if (this.state.leaves >= 50) {
                return "Revive ready · visit the store";
            }
            sbAppend = new StringBuilder().append(50 - this.state.leaves);
            str = " more leaves to a revive · keep walking";
        } else {
            if (this.state.steps() >= this.state.goal) {
                return "Goal reached. Look at you go!";
            }
            sbAppend = new StringBuilder().append(n(Math.max(0, this.state.goal - this.state.steps())));
            str = " steps to a happier buddy";
        }
        return sbAppend.append(str).toString();
    }

    private void deathCard() {
        boolean zAllBuddiesDead = this.state.allBuddiesDead();
        LinearLayout linearLayoutCard = card();
        TextView textViewText = text(zAllBuddiesDead ? "All your buddies have died" : this.state.name + " has died", 20.0f, this.INK, true);
        textViewText.setTag("death_title");
        linearLayoutCard.addView(textViewText);
        gap(linearLayoutCard, 8);
        linearLayoutCard.addView(text(zAllBuddiesDead ? "You can still walk, track steps, and earn leaves. Bring any buddy back for 50 leaves in the store." : "Missed daily goals brought their health to zero. Choose a living buddy for your next walk, or bring " + this.state.name + " back for 50 leaves.", 13.0f, this.MUTED, false));
        gap(linearLayoutCard, 9);
        linearLayoutCard.addView(text("Their level and steps together are kept.", 12.0f, this.GREEN, true));
        gap(linearLayoutCard, 14);
        if (!zAllBuddiesDead) {
            linearLayoutCard.addView(button("Choose a living buddy  →", "choose_living_buddy", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda58
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$deathCard$19();
                }
            }, true));
            gap(linearLayoutCard, 8);
        }
        linearLayoutCard.addView(button("Visit store · revive for 50 leaves", "open_store", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda59
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$deathCard$20();
            }
        }, zAllBuddiesDead));
        gap(linearLayoutCard, 8);
        TextView textViewText2 = text(reviveProgressDescription(), 12.0f, this.GREEN, true);
        this.reviveProgress = textViewText2;
        textViewText2.setTag("revive_progress");
        linearLayoutCard.addView(this.reviveProgress);
        this.content.addView(linearLayoutCard);
        gap(this.content, 16);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$deathCard$19() {
        this.tab = 1;
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$deathCard$20() {
        this.tab = 2;
        render();
    }

    private String reviveProgressDescription() {
        return this.state.leaves >= 50 ? "You have enough leaves to revive a buddy." : this.state.leaves + " / 50 leaves saved · " + (50 - this.state.leaves) + " to go";
    }

    private String foodDescription() {
        return "Meals today: " + this.state.feedsToday + " / 3. No waiting between meals. Walking makes the biggest difference.";
    }

    private void updateFeedButton() {
        boolean z = this.state.adopted && this.state.health > 0 && this.state.health < 100 && this.state.leaves > 0 && this.state.feedsToday < 3;
        this.feedButton.setEnabled(z);
        this.feedButton.setAlpha(z ? 1.0f : 0.5f);
    }

    private String trackingDescription() {
        return this.state.healthConnected ? "  Activity connected · tap to sync" : this.state.tracking ? "  Phone counter on · connect past activity" : "  Enable automatic step tracking";
    }

    private void shop() {
        heading("LITTLE REWARDS, REAL CARE", "Buddy store", n(this.state.leaves) + " / 50 leaves · earn 1 per 500 steps, plus 3 at your goal.");
        LinearLayout linearLayoutCard = card();
        PixelView pixelView = new PixelView(this, this.state.buddy, this.state.theme, true);
        pixelView.setBuddy(this.state.buddy, this.state.theme, this.state.reduceMotion, this.state.health == 0);
        pixelView.setHat(this.state.hat);
        pixelView.setStick(this.state.stick);
        pixelView.setHealth(this.state.health);
        linearLayoutCard.addView(pixelView, new LinearLayout.LayoutParams(-1, dp(170.0f)));
        gap(linearLayoutCard, 9);
        linearLayoutCard.addView(text(this.state.name + " · Health " + this.state.health + " / 100", 18.0f, this.INK, true));
        this.content.addView(linearLayoutCard);
        gap(this.content, 20);
        section("Bring a buddy back");
        LinearLayout linearLayoutCard2 = card();
        linearLayoutCard2.addView(text("Buddy revive · 50 leaves", 18.0f, this.INK, true));
        gap(linearLayoutCard2, 7);
        linearLayoutCard2.addView(text("Bring any dead buddy back with 80 health. Their level, name, and steps together stay with them. Revive a friend while walking with another buddy.", 13.0f, this.MUTED, false));
        gap(linearLayoutCard2, 12);
        int i = 0;
        boolean z = false;
        while (true) {
            if (i >= GameState.IDS.length) {
                break;
            }
            if (this.state.unlocked(i) && this.state.healthOf(i) == 0) {
                final int buddyIndex = i;
                TextView textViewButton = button("Revive " + this.state.nameOf(i) + " · 50 leaves", "revive_" + i, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda12
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$shop$22(buddyIndex);
                    }
                }, true);
                boolean z2 = this.state.leaves >= 50;
                textViewButton.setEnabled(z2);
                textViewButton.setAlpha(z2 ? 1.0f : 0.5f);
                linearLayoutCard2.addView(textViewButton);
                gap(linearLayoutCard2, 8);
                z = true;
            }
            i++;
        }
        linearLayoutCard2.addView(text(z ? reviveProgressDescription() : "Everyone is alive. A revive will be here if you need one.", 12.0f, this.GREEN, true));
        this.content.addView(linearLayoutCard2);
        gap(this.content, 24);
        section("Health potions");
        LinearLayout linearLayoutCard3 = card();
        linearLayoutCard3.addView(text("Health potion · +20 health", 18.0f, this.INK, true));
        gap(linearLayoutCard3, 7);
        linearLayoutCard3.addView(text("Buy and use immediately for up to 20 health. Health caps at 100; potions cannot revive a buddy. One potion every 7 days from your last successful purchase.", 13.0f, this.MUTED, false));
        gap(linearLayoutCard3, 12);
        TextView textViewText = text(this.state.potionReady(System.currentTimeMillis()) ? "Available now · purchase starts a 7-day wait" : "Next potion: " + Instant.ofEpochMilli(this.state.nextPotionAt()).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.getDefault())), 12.0f, this.GREEN, true);
        textViewText.setTag("potion_availability");
        linearLayoutCard3.addView(textViewText);
        gap(linearLayoutCard3, 10);
        TextView textViewButton2 = button("Buy & use · 20 leaves", "buy_potion", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$shop$24();
            }
        }, true);
        boolean z3 = this.state.adopted && this.state.health > 0 && this.state.health < 100 && this.state.leaves >= 20 && this.state.potionReady(System.currentTimeMillis());
        textViewButton2.setEnabled(z3);
        textViewButton2.setAlpha(z3 ? 1.0f : 0.5f);
        linearLayoutCard3.addView(textViewButton2);
        this.content.addView(linearLayoutCard3);
        gap(this.content, 24);
        section("Cosmetics · hats");
        for (int i2 = 0; i2 < GameState.HATS.length; i2++) {
            storeItem(GameState.Cosmetic.HAT, i2);
        }
        gap(this.content, 18);
        section("Cosmetics · walking sticks");
        for (int i3 = 0; i3 < GameState.STICKS.length; i3++) {
            storeItem(GameState.Cosmetic.STICK, i3);
        }
        gap(this.content, 18);
        section("Cosmetics · backgrounds");
        for (int i4 = 0; i4 < GameState.SCENES.length; i4++) {
            storeItem(GameState.Cosmetic.BACKGROUND, i4);
        }
        gap(this.content, 12);
        this.content.addView(text("Cosmetics stay in your collection. Equip owned items as often as you like. Spend leaves before you reach the 50-leaf cap.", 12.0f, this.MUTED, false));
    }

    static /* synthetic */ void lambda$shop$21(String[] strArr, int i, GameState gameState) {
        strArr[0] = gameState.revive(i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$shop$22(final int i) {
        final String[] strArr = {""};
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda46
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                MainActivity.lambda$shop$21(strArr, i, (GameState) obj);
            }
        });
        render();
        toast(strArr[0]);
    }

    static /* synthetic */ void lambda$shop$23(String[] strArr, GameState gameState) {
        strArr[0] = gameState.potion(System.currentTimeMillis());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$shop$24() {
        final String[] strArr = {""};
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda41
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                MainActivity.lambda$shop$23(strArr, (GameState) obj);
            }
        });
        render();
        toast(strArr[0]);
    }

    private void storeItem(final GameState.Cosmetic cosmetic, final int i) {
        String str;
        boolean z = cosmetic == GameState.Cosmetic.HAT;
        boolean z2 = cosmetic == GameState.Cosmetic.STICK;
        GameState gameState = this.state;
        boolean zOwnsHat = z ? gameState.ownsHat(i) : z2 ? gameState.ownsStick(i) : gameState.ownsScene(i);
        GameState gameState2 = this.state;
        boolean z3 = (z ? gameState2.hat : z2 ? gameState2.stick : gameState2.theme) == i;
        if (z) {
            str = GameState.HATS[i];
        } else {
            str = z2 ? GameState.STICKS[i] : GameState.SCENES[i];
        }
        int i2 = z ? GameState.HAT_COSTS[i] : z2 ? GameState.STICK_COSTS[i] : GameState.SCENE_COSTS[i];
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutRow = row();
        linearLayoutRow.setGravity(16);
        PixelView pixelView = new PixelView(this, this.state.buddy, (z || z2) ? this.state.theme : i, (z || z2) ? false : true);
        pixelView.setBuddy(this.state.buddy, (z || z2) ? this.state.theme : i, true, this.state.health == 0);
        pixelView.setHat(z ? i : this.state.hat);
        pixelView.setStick(z2 ? i : this.state.stick);
        pixelView.setHealth(this.state.health);
        linearLayoutRow.addView(pixelView, new LinearLayout.LayoutParams(dp(94.0f), dp(88.0f)));
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.setPadding(dp(12.0f), 0, 0, 0);
        linearLayoutColumn.addView(text(str, 17.0f, this.INK, true));
        gap(linearLayoutColumn, 5);
        linearLayoutColumn.addView(text(z3 ? "Equipped" : zOwnsHat ? "Owned · free to equip" : i2 + " leaves · yours to keep", 12.0f, this.MUTED, false));
        linearLayoutRow.addView(linearLayoutColumn, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutCard.addView(linearLayoutRow);
        if (!z3) {
            gap(linearLayoutCard, 10);
            linearLayoutCard.addView(button(zOwnsHat ? "Equip" : "Buy & equip · " + i2 + " leaves", (z ? "hat_" : z2 ? "stick_" : "scene_") + i, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda40
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$storeItem$26(cosmetic, i);
                }
            }, !zOwnsHat));
        }
        this.content.addView(linearLayoutCard);
        gap(this.content, 9);
    }

    static /* synthetic */ void lambda$storeItem$25(String[] strArr, GameState.Cosmetic cosmetic, int i, GameState gameState) {
        strArr[0] = gameState.cosmetic(cosmetic, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$storeItem$26(final GameState.Cosmetic cosmetic, final int i) {
        final String[] strArr = {""};
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda0
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                MainActivity.lambda$storeItem$25(strArr, cosmetic, i, (GameState) obj);
            }
        });
        render();
        toast(strArr[0]);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connectHealth() {
        if (HealthSteps.available(this)) {
            new AlertDialog.Builder(this).setTitle("Connect your existing steps").setMessage("Allow Walking Buddy to read step totals from Health Connect. Enable Health Connect sharing in your activity app first. Today's steps count immediately; the past week fills your journal. Background access keeps your widget updated. Your data stays on this phone.").setNegativeButton("Later", (DialogInterface.OnClickListener) null).setPositiveButton("Connect activity", new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda67
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.lambda$connectHealth$27(dialogInterface, i);
                }
            }).show();
        } else {
            new AlertDialog.Builder(this).setTitle("Set up Health Connect").setMessage("On Android 9–13, install or update Health Connect. On Android 14 or later, enable it in Android Settings. Your activity app must share steps with Health Connect. The phone step counter can track new steps while you set this up.").setNegativeButton("Close", (DialogInterface.OnClickListener) null).setPositiveButton("Open Health Connect", new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda68
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.lambda$connectHealth$28(dialogInterface, i);
                }
            }).show();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$connectHealth$27(DialogInterface dialogInterface, int i) {
        requestHealthAccess();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$connectHealth$28(DialogInterface dialogInterface, int i) {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://play.google.com/store/apps/details?id=com.google.android.apps.healthdata")));
        } catch (ActivityNotFoundException unused) {
            toast("Open Health Connect from Android Settings.");
        }
    }

    private void requestHealthAccess() {
        try {
            this.healthPermissions.launch(HealthSteps.requestedPermissions(this));
        } catch (ActivityNotFoundException | IllegalArgumentException | IllegalStateException | SecurityException e) {
            Log.w("WalkingBuddy", "Couldn't open Health Connect permissions", e);
            info("Couldn't open Health Connect", "Enable or update Health Connect in Android Settings, then try connecting again. Your buddy's progress is saved.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$syncHealth$29(int i) {
        this.scroll.scrollTo(0, i);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$syncHealth$30(boolean z, String str) {
        if (this.resumed) {
            refresh();
            if (z) {
                final int scrollY = this.scroll.getScrollY();
                render();
                this.scroll.post(new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda44
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$syncHealth$29(scrollY);
                    }
                });
                toast(str);
            }
        }
    }

    private void syncHealth(final boolean z) {
        HealthSteps.sync(this, new Consumer<String>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda51
            @Override // java.util.function.Consumer
            public final void accept(String obj) {
                MainActivity.this.lambda$syncHealth$30(z, (String) obj);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void appearanceDialog() {
        new AlertDialog.Builder(this).setTitle("Appearance").setSingleChoiceItems(new String[]{"Follow phone", "Light", "Dark"}, this.state.appearance, new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda61
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.lambda$appearanceDialog$32(dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$appearanceDialog$32(DialogInterface dialogInterface, final int i) {
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda15
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                ((GameState) obj).appearance = i;
            }
        });
        dialogInterface.dismiss();
        recreate();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addWidget() {
        new AlertDialog.Builder(this).setTitle("Choose a widget").setItems(new String[]{"4 × 2 · Large", "4 × 1 · Wide", "2 × 2 · Square"}, new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda70
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.lambda$addWidget$33(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$addWidget$33(DialogInterface dialogInterface, int i) {
        Class cls;
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        if (i == 1) {
            cls = BuddyWidgetWide.class;
        } else {
            cls = i == 2 ? BuddyWidgetSquare.class : BuddyWidget.class;
        }
        if (appWidgetManager.isRequestPinAppWidgetSupported()) {
            appWidgetManager.requestPinAppWidget(new ComponentName(this, (Class<?>) cls), null, null);
        } else {
            info("Add your buddy to Home", "Touch and hold an empty area of your home screen, choose Widgets, then pick a Walking Buddy size. All sizes show your buddy, steps, goal, health, and “Do it for them”. Tap Feed on the buddy portrait to feed directly: 1 leaf, up to 2 health, and the same 3 meals per day. Open the app to refresh recorded steps if background Health Connect access is off.");
        }
    }

    private void buddies() {
        LinearLayout linearLayout;
        StringBuilder sb;
        String string;
        heading("BETTER TOGETHER", "Your little walking club.", this.state.livingCount() + " living buddies · " + this.state.unlockedCount() + " of 8 unlocked. Your lifetime steps unlock new friends.");
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutRow = row();
        linearLayoutRow.addView(icon("foot", this.GREEN, 26));
        boolean z = true;
        linearLayoutRow.addView(text("  " + n(this.state.lifetime()) + " lifetime steps", 18.0f, this.INK, true));
        linearLayoutCard.addView(linearLayoutRow);
        gap(linearLayoutCard, 9);
        int i = 4;
        int i2 = 4;
        while (true) {
            if (i2 >= 8) {
                i2 = 7;
                break;
            } else if (!this.state.unlocked(i2)) {
                break;
            } else {
                i2++;
            }
        }
        ProgressBar progressBarBar = bar(this.GREEN, 7);
        progressBarBar.setProgress((int) Math.min(100L, (this.state.lifetime() * 100) / GameState.UNLOCKS[i2]));
        linearLayoutCard.addView(progressBarBar);
        gap(linearLayoutCard, 9);
        linearLayoutCard.addView(text(this.state.unlockedCount() == 8 ? "The whole club is here. Keep making memories." : n(Math.max(0L, GameState.UNLOCKS[i2] - this.state.lifetime())) + " more steps to meet " + GameState.NAMES[i2], 12.0f, this.GREEN, true));
        this.content.addView(linearLayoutCard);
        gap(this.content, 20);
        int i3 = 0;
        while (i3 < i) {
            LinearLayout linearLayoutRow2 = row();
            int i4 = 0;
            while (i4 < 2) {
                final int i5 = (i3 * 2) + i4;
                boolean zUnlocked = this.state.unlocked(i5);
                boolean z2 = i5 == this.state.buddy ? z : false;
                boolean z3 = (zUnlocked && this.state.healthOf(i5) == 0) ? z : false;
                LinearLayout linearLayoutColumn = column();
                linearLayoutColumn.setGravity(17);
                linearLayoutColumn.setPadding(dp(10.0f), dp(9.0f), dp(10.0f), dp(15.0f));
                linearLayoutColumn.setBackground(round(z2 ? this.MINT : this.WHITE, 20, z2 ? this.GREEN : this.LINE));
                PixelView pixelView = new PixelView(this, i5, 0, false);
                pixelView.setBuddy(i5, 0, this.state.reduceMotion, z3);
                pixelView.setHealth(this.state.healthOf(i5));
                if (i5 == this.state.buddy) {
                    pixelView.setHat(this.state.hat);
                    pixelView.setStick(this.state.stick);
                }
                if (!zUnlocked) {
                    pixelView.setAlpha(0.48f);
                }
                linearLayoutColumn.addView(pixelView, new LinearLayout.LayoutParams(-1, dp(108.0f)));
                linearLayoutColumn.addView(text(this.state.nameOf(i5), 18.0f, this.INK, z));
                gap(linearLayoutColumn, 2);
                linearLayoutColumn.addView(text(GameState.SPECIES[i5], 12.0f, this.MUTED, false));
                gap(linearLayoutColumn, 5);
                if (zUnlocked) {
                    linearLayout = linearLayoutRow2;
                    linearLayoutColumn.addView(text("Level " + this.state.levelOf(i5) + " · " + n(this.state.buddySteps[i5]) + " steps", 11.0f, this.GREEN, z));
                    gap(linearLayoutColumn, 7);
                } else {
                    linearLayout = linearLayoutRow2;
                }
                if (z3) {
                    string = "Dead · revive in store";
                } else if (z2) {
                    string = "Walking with you";
                } else if (zUnlocked) {
                    sb = new StringBuilder("Health ");
                    string = sb.append(this.state.healthOf(i5)).append(" / 100").toString();
                } else {
                    sb = new StringBuilder();
                    string = sb.append(n(GameState.UNLOCKS[i5])).append(" steps").toString();
                }
                linearLayoutColumn.addView(chip(string, z2 ? this.GREEN : zUnlocked ? this.MINT : this.BG, z2 ? this.WHITE : zUnlocked ? this.GREEN : this.MUTED));
                linearLayoutColumn.setTag("buddy_" + i5);
                linearLayoutColumn.setContentDescription(GameState.NAMES[i5] + ", " + GameState.SPECIES[i5] + (zUnlocked ? ", unlocked" : ", unlock at " + GameState.UNLOCKS[i5] + " steps"));
                click(linearLayoutColumn, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda10
                    @Override // java.lang.Runnable
                    public final void run() {
                        MainActivity.this.lambda$buddies$34(i5);
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams.setMargins(i4 == 0 ? 0 : dp(6.0f), 0, i4 == 0 ? dp(6.0f) : 0, dp(13.0f));
                LinearLayout linearLayout2 = linearLayout;
                linearLayout2.addView(linearLayoutColumn, layoutParams);
                i4++;
                linearLayoutRow2 = linearLayout2;
                z = true;
            }
            this.content.addView(linearLayoutRow2);
            i3++;
            i = 4;
            z = true;
        }
        this.content.addView(text("All four starters are unlocked from the beginning. Each buddy keeps their own health, name, level, and steps. Dead buddies need a 50-leaf revive. Levels show time spent walking together and give no bonuses.", 12.0f, this.MUTED, false));
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:20:0x0131  */
    /* renamed from: buddyDialog, reason: merged with bridge method [inline-methods] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void lambda$buddies$34(final int index) {
        GameState current = store.read();
        String name = current.nameOf(index);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
            .setTitle(name + " · " + GameState.SPECIES[index])
            .setMessage(GameState.TRAITS[index] + "\n\nLevel " + current.levelOf(index)
                + " · " + n(current.buddySteps[index]) + " steps\nHealth " + current.healthOf(index) + "/100")
            .setNegativeButton("Close", null);
        if (!current.unlocked(index)) {
            dialog.setMessage(GameState.TRAITS[index] + "\nUnlock at " + n(GameState.UNLOCKS[index]) + " lifetime steps.");
        } else if (current.healthOf(index) == 0) {
            dialog.setPositiveButton("Visit store", (d, w) -> { tab = 2; render(); });
        } else if (index != current.buddy) {
            dialog.setPositiveButton("Walk together", (d, w) -> {
                store.update(g -> g.choose(index)); tab = 0; render();
            });
        }
        dialog.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buddyDialog$35(DialogInterface dialogInterface, int i) {
        this.tab = 2;
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$buddyDialog$37(final int i, DialogInterface dialogInterface, int i2) {
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda47
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                ((GameState) obj).choose(i);
            }
        });
        this.tab = 0;
        render();
    }

    private void journal() {
        int i;
        heading("ONE STEP AT A TIME", "Look how far you've come.", "Little walks add up to wonderful things.");
        LinearLayout linearLayoutRow = row();
        int i2 = 6;
        linearLayoutRow.addView(statCard(n(this.state.lifetime()), "Lifetime steps", "foot"), weighted(0, 6));
        linearLayoutRow.addView(statCard(this.state.bestStreak() + " day" + (this.state.bestStreak() == 1 ? "" : "s"), "Best streak", "fire"), weighted(6, 0));
        this.content.addView(linearLayoutRow);
        gap(this.content, 14);
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutRow2 = row();
        linearLayoutRow2.addView(text("Your week in steps", 17.0f, this.INK, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow2.addView(text("LAST 7 DAYS", 10.0f, this.MUTED, true));
        linearLayoutCard.addView(linearLayoutRow2);
        gap(linearLayoutCard, 14);
        linearLayoutCard.addView(new WeekChart(this, this.state), new LinearLayout.LayoutParams(-1, dp(160.0f)));
        gap(linearLayoutCard, 10);
        long jSteps = this.state.steps();
        for (int i3 = 1; i3 < 7; i3++) {
            if (this.state.history.get(this.state.day.minusDays(i3)) != null) {
                jSteps += this.state.history.get(this.state.day.minusDays(i3)).steps();
            }
        }
        linearLayoutCard.addView(text(n(jSteps) + " steps · about " + String.format(Locale.getDefault(), "%.1f", Double.valueOf(jSteps * 7.2E-4d)) + " km", 13.0f, this.GREEN, true));
        gap(linearLayoutCard, 4);
        linearLayoutCard.addView(text("Distance is an estimate using a 0.72 m stride.", 11.0f, this.MUTED, false));
        this.content.addView(linearLayoutCard);
        gap(this.content, 22);
        section("Little milestones");
        String[] strArr = {"First adventure", "Finding your rhythm", "A wonderful week", "Trail explorer", "The whole walking club", "Care comes naturally"};
        String[] strArr2 = {"Reach your daily goal once", "Build a 3-day streak", "Build a 7-day streak", "Walk 20,000 lifetime steps", "Walk 100,000 lifetime steps", "Care for your buddy 10 times"};
        int i4 = 2;
        int i5 = 3;
        boolean[] zArr = {this.state.goalDays() >= 1, this.state.bestStreak() >= 3, this.state.bestStreak() >= 7, this.state.lifetime() >= 20000, this.state.lifetime() >= 100000, this.state.careCount >= 10};
        String[] strArr3 = {"foot", "fire", "trophy", "map", "paw", "heart"};
        int i6 = 0;
        while (true) {
            i = 16;
            if (i6 >= i2) {
                break;
            }
            LinearLayout linearLayoutRow3 = row();
            linearLayoutRow3.setGravity(16);
            linearLayoutRow3.setPadding(dp(14.0f), dp(14.0f), dp(14.0f), dp(14.0f));
            linearLayoutRow3.setBackground(round(zArr[i6] ? this.MINT : this.WHITE, 16, this.LINE));
            linearLayoutRow3.addView(icon(strArr3[i6], zArr[i6] ? this.GREEN : this.MUTED, 25));
            LinearLayout linearLayoutColumn = column();
            linearLayoutColumn.setPadding(dp(13.0f), 0, dp(8.0f), 0);
            linearLayoutColumn.addView(text(strArr[i6], 14.0f, this.INK, true));
            int i7 = i5;
            gap(linearLayoutColumn, i7);
            linearLayoutColumn.addView(text(strArr2[i6], 11.0f, this.MUTED, false));
            linearLayoutRow3.addView(linearLayoutColumn, new LinearLayout.LayoutParams(0, -2, 1.0f));
            boolean z = zArr[i6];
            linearLayoutRow3.addView(icon(z ? "check" : "lock", z ? this.GREEN : this.MUTED, 18));
            this.content.addView(linearLayoutRow3);
            gap(this.content, 7);
            i6++;
            i5 = i7;
            i2 = 6;
        }
        gap(this.content, 17);
        section("Your personal bests");
        ArrayList arrayList = new ArrayList(this.state.history.entrySet());
        if (this.state.steps() > 0) {
            arrayList.add(new AbstractMap.SimpleEntry(this.state.day, new GameState.Day(this.state.sensorSteps, this.state.goal)));
        }
        arrayList.sort(new Comparator() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda64
            @Override // java.util.Comparator
            public final int compare(Object obj, Object obj2) {
                return Integer.compare(((GameState.Day) ((Map.Entry) obj2).getValue()).steps(), ((GameState.Day) ((Map.Entry) obj).getValue()).steps());
            }
        });
        if (arrayList.isEmpty()) {
            LinearLayout linearLayoutCard2 = card();
            linearLayoutCard2.addView(text("Your first record is waiting.", 15.0f, this.INK, true));
            gap(linearLayoutCard2, 5);
            linearLayoutCard2.addView(text("Connect your recorded activity or take a walk to start your journal.", 13.0f, this.MUTED, false));
            this.content.addView(linearLayoutCard2);
        } else {
            int i8 = 0;
            for (int i9 = 5; i8 < Math.min(i9, arrayList.size()); i9 = 5) {
                Map.Entry entry = (Map.Entry) arrayList.get(i8);
                LinearLayout linearLayoutRow4 = row();
                linearLayoutRow4.setGravity(16);
                linearLayoutRow4.setPadding(dp(5.0f), dp(11.0f), dp(5.0f), dp(11.0f));
                int i10 = i8 + 1;
                linearLayoutRow4.addView(chip(String.valueOf(i10), i8 == 0 ? this.MINT : this.BG, this.GREEN), new LinearLayout.LayoutParams(dp(33.0f), dp(33.0f)));
                LinearLayout linearLayoutColumn2 = column();
                linearLayoutColumn2.setPadding(dp(12.0f), 0, 0, 0);
                linearLayoutColumn2.addView(text(((LocalDate) entry.getKey()).format(DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.getDefault())), 14.0f, this.INK, true));
                int i11 = i4;
                gap(linearLayoutColumn2, i11);
                linearLayoutColumn2.addView(text(((GameState.Day) entry.getValue()).hit() ? "Daily goal reached" : "A little progress", 11.0f, this.MUTED, false));
                linearLayoutRow4.addView(linearLayoutColumn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayoutRow4.addView(text(n(((GameState.Day) entry.getValue()).steps()), 17.0f, this.GREEN, true));
                this.content.addView(linearLayoutRow4);
                i8 = i10;
                i4 = i11;
            }
        }
        gap(this.content, 20);
        section("Recent walks");
        if (this.state.history.isEmpty()) {
            this.content.addView(text("Completed days appear here tomorrow. Your journal keeps recorded days and the goal you chose for each one.", 13.0f, this.MUTED, false));
        } else {
            int i12 = 0;
            for (Map.Entry<LocalDate, GameState.Day> entry2 : this.state.history.descendingMap().entrySet()) {
                int i13 = i12 + 1;
                if (i12 >= 14) {
                    break;
                }
                LinearLayout linearLayoutRow5 = row();
                linearLayoutRow5.setGravity(i);
                linearLayoutRow5.setPadding(0, dp(9.0f), 0, dp(9.0f));
                linearLayoutRow5.addView(text(entry2.getKey().format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())), 13.0f, this.INK, false), new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayoutRow5.addView(text(n(entry2.getValue().steps()) + " / " + n(entry2.getValue().goal), 12.0f, this.MUTED, false));
                linearLayoutRow5.addView(icon(entry2.getValue().hit() ? "check" : "foot", this.GREEN, 18));
                this.content.addView(linearLayoutRow5);
                i12 = i13;
                i = 16;
            }
        }
        if (!this.state.memories.isEmpty()) {
            gap(this.content, 20);
            section("Friends we remember");
            Iterator<String> it = this.state.memories.iterator();
            while (it.hasNext()) {
                this.content.addView(text(it.next(), 13.0f, this.MUTED, false));
                gap(this.content, 8);
            }
        }
        gap(this.content, 22);
        this.content.addView(button("Share my progress", "share_progress", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda65
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.share();
            }
        }, false));
    }

    private void settings() {
        heading("YOUR WALK, YOUR WAY", "Make yourself at home.", "A few little things to make Walking Buddy yours.");
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutRow = row();
        PixelView pixelView = new PixelView(this, this.state.buddy, 0, false);
        pixelView.setBuddy(this.state.buddy, 0, this.state.reduceMotion, this.state.health == 0);
        pixelView.setHat(this.state.hat);
        pixelView.setStick(this.state.stick);
        pixelView.setHealth(this.state.health);
        linearLayoutRow.addView(pixelView, new LinearLayout.LayoutParams(dp(65.0f), dp(65.0f)));
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.setGravity(16);
        linearLayoutColumn.setPadding(dp(13.0f), 0, 0, 0);
        linearLayoutColumn.addView(text(this.state.name, 20.0f, this.INK, true));
        gap(linearLayoutColumn, 5);
        linearLayoutColumn.addView(text(GameState.SPECIES[this.state.buddy] + " · your walking companion", 12.0f, this.MUTED, false));
        linearLayoutRow.addView(linearLayoutColumn, new LinearLayout.LayoutParams(0, dp(65.0f), 1.0f));
        linearLayoutCard.addView(linearLayoutRow);
        this.content.addView(linearLayoutCard);
        gap(this.content, 22);
        section("Daily rhythm");
        option("foot", "Daily step goal", n(this.state.goal) + " steps", "edit_goal", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda17
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.goalDialog();
            }
        });
        option("paw", "Buddy's nickname", this.state.name, "edit_name", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda26
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.renameDialog();
            }
        });
        option("map", "Buddy cosmetics", GameState.HATS[this.state.hat] + " · " + GameState.STICKS[this.state.stick] + " · " + GameState.SCENES[this.state.theme], "edit_scenery", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda27
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$39();
            }
        });
        gap(this.content, 22);
        section("Step tracking");
        option("foot", this.state.tracking ? "Pause automatic tracking" : "Enable automatic tracking", this.state.tracking ? "Counting steps in the background" : StepService.available(this) ? "Use your phone's step counter" : "No step counter on this phone", "toggle_tracking", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda28
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$41();
            }
        });
        option("heart", "Phone activity & Health Connect", this.state.healthConnected ? "Connected · import today's steps" : "Import steps already recorded on your phone", "connect_health", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda29
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.connectHealth();
            }
        });
        if (this.state.healthConnected) {
            option("foot", "Sync recorded activity now", this.state.lastHealthSync == 0 ? "Waiting for the first sync" : "Last synced " + Instant.ofEpochMilli(this.state.lastHealthSync).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("MMM d, h:mm a")), "sync_health", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda30
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$settings$42();
                }
            });
            option("lock", "Disconnect Health Connect", "Stop importing activity and background sync", "disconnect_health", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda31
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$settings$43();
                }
            });
        }
        option("home", "Add home screen widget", "Your buddy, step count, goal, and health", "add_widget", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda32
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.addWidget();
            }
        });
        LinearLayout linearLayoutColumn2 = column();
        linearLayoutColumn2.setPadding(dp(6.0f), dp(12.0f), dp(6.0f), 0);
        linearLayoutColumn2.addView(text("Health Connect imports today’s recorded steps and the last week into your journal. Enable sharing in your activity app first. Its total overlaps your phone counter, so they are never added together. Background sync needs separate permission; otherwise open the app to refresh your widget. Battery settings can delay updates.", 12.0f, this.MUTED, false));
        this.content.addView(linearLayoutColumn2);
        gap(this.content, 22);
        section("Comfort & progress");
        option("moon", "Appearance", new String[]{"Follow phone", "Light", "Dark"}[this.state.appearance], "appearance", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda34
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.appearanceDialog();
            }
        });
        option("moon", "Reduce animation", this.state.reduceMotion ? "On · still sprites" : "Off · animated buddies", "reduce_motion", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda35
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$45();
            }
        });
        option("chart", "Export walking history", "Save a CSV of your recorded days", "export_csv", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda18
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$46();
            }
        });
        option("leaf", "Back up my buddy", "Save all progress to a file", "export_backup", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda19
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$47();
            }
        });
        option("back", "Restore a backup", "Bring back a saved Walking Buddy file", "restore_backup", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda20
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.restore();
            }
        });
        gap(this.content, 22);
        section("Good to know");
        if (store.hasPreviousBackup()) {
            option("back", "Recover previous progress", "Preview the save before your last restore", "recover_previous", this::recoverPrevious);
        }
        option("heart", "How to keep a happy buddy", "Steps, leaves, and little acts of care", "how_to", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$48();
            }
        });
        option("lock", "Privacy policy", "Read how your steps and files are handled", "privacy", this::privacyDialog);
        option("heart", "About Walking Buddy", "Version " + BuildConfig.VERSION_NAME + " · Original pixel art", "about", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda24
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$49();
            }
        });
        option("back", "Reset all progress", "Start fresh on this phone", "reset_progress", new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda25
            @Override // java.lang.Runnable
            public final void run() {
                MainActivity.this.lambda$settings$51();
            }
        });
        gap(this.content, 26);
        TextView textViewText = text("WALKING BUDDY  " + BuildConfig.VERSION_NAME + "\nMade for the little walks that matter.", 11.0f, this.MUTED, false);
        textViewText.setTag("version_footer");
        textViewText.setGravity(17);
        textViewText.setLineSpacing(dp(7.0f), 1.0f);
        this.content.addView(textViewText);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$39() {
        this.tab = 2;
        render();
    }

    static /* synthetic */ void lambda$settings$40(GameState gameState) {
        gameState.tracking = false;
        gameState.lastSensor = -1L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$41() {
        if (!this.state.tracking) {
            enableTracking();
            return;
        }
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda71
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                MainActivity.lambda$settings$40((GameState) obj);
            }
        });
        stopService(new Intent(this, (Class<?>) StepService.class));
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$42() {
        syncHealth(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$43() {
        HealthSteps.disconnect(this);
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$45() {
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda62
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                ((GameState) obj).reduceMotion = !obj.reduceMotion;
            }
        });
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$46() {
        export("csv");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$47() {
        export("backup");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$48() {
        info("A happy little life", "Reach your daily goal to restore 15 health and earn 3 bonus leaves. Every 500 steps earns another leaf, up to 50 in your wallet. Leaves earned at the cap are not saved for later. Miss a daily goal and your buddy loses 20 health. At zero health, that buddy dies. Choose a living buddy, or buy a revive for 50 leaves to bring any dead buddy back with 80 health. You can still track steps and earn leaves when all buddies are dead.\n\nFood costs 1 leaf and restores up to 2 health. Feed up to 3 times per day with no cooldown; the allowance resets at midnight. A potion costs 20 leaves and restores up to 20 health immediately, once every 7 days from each successful purchase. Health stops at 100 and potions cannot revive a buddy. Hats, walking sticks, and backgrounds are permanent purchases. Equip a hat and a walking stick together.\n\nThe first four companions are available immediately. Lifetime steps unlock the frog, panda, penguin, and dragon. Each buddy keeps their own health, nickname, and steps. Every 10,000 steps together adds a level, starting at level 1. Levels give no bonuses and survive death and revival. Switching keeps your cosmetics and does not reset your daily food allowance or weekly potion wait. Unequipped buddies keep their health. Your buddy is energetic at 60–100 health, tired at 30–59, and unwell at 1–29. Steps from before your adventure fill the journal. A delayed sync can correct a missed-goal penalty for the buddy who was equipped that day.");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$49() {
        info("About Walking Buddy", "Version " + BuildConfig.VERSION_NAME + " · Android 8.0 or later.\n\nWalking Buddy is a general wellness and virtual-pet app. Step counts and distance estimates may be incomplete or inaccurate. It is not a medical device and does not diagnose, treat, cure, or prevent any medical condition. Seek a qualified healthcare professional's advice for medical questions. Your buddy's health is a game mechanic, not an assessment of your health.\n\nAll pixel pets, scenery, and icons were created for this app. Walking Buddy is independent and is not affiliated with Step Pals. Art is CC0; source is MIT.");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$50(DialogInterface dialogInterface, int i) {
        stopService(new Intent(this, (Class<?>) StepService.class));
        HealthSteps.disconnect(this);
        this.store.reset();
        this.state = this.store.read();
        this.tab = 0;
        this.setup = 0;
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$settings$51() {
        new AlertDialog.Builder(this).setTitle("Start a new adventure?").setMessage("This erases your steps, buddies, and journal from this phone. Save a backup first if you'd like to keep them.").setNegativeButton("Keep my progress", (DialogInterface.OnClickListener) null).setPositiveButton("Reset progress", new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda14
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.lambda$settings$50(dialogInterface, i);
            }
        }).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void privacyDialog() {
        try {
            InputStream inputStreamOpen = getAssets().open("privacy.txt");
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[4096];
                while (true) {
                    int i = inputStreamOpen.read(bArr);
                    if (i == -1) {
                        break;
                    } else {
                        byteArrayOutputStream.write(bArr, 0, i);
                    }
                }
                String string = byteArrayOutputStream.toString("UTF-8");
                if (inputStreamOpen != null) {
                    inputStreamOpen.close();
                }
                TextView textViewText = text(string, 14.0f, this.INK, false);
                textViewText.setPadding(dp(24.0f), dp(12.0f), dp(24.0f), dp(12.0f));
                textViewText.setTextIsSelectable(true);
                ScrollView scrollView = new ScrollView(this);
                scrollView.addView(textViewText);
                new AlertDialog.Builder(this).setTitle("Privacy policy").setView(scrollView).setNegativeButton("Close", (DialogInterface.OnClickListener) null).setPositiveButton("Read online", new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda57
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i2) {
                        MainActivity.this.lambda$privacyDialog$52(dialogInterface, i2);
                    }
                }).show();
            } finally {
            }
        } catch (IOException unused) {
            info("Privacy policy", "The privacy policy could not be opened. Please reinstall the app from the official Walking Buddy repository.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$privacyDialog$52(DialogInterface dialogInterface, int i) {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://github.com/ChiIIerr/Walking-Buddy/blob/main/docs/PRIVACY.md")));
        } catch (ActivityNotFoundException unused) {
            toast("Install a browser to open the online policy.");
        }
    }

    private void bottomNav() {
        LinearLayout linearLayoutRow = row();
        this.nav = linearLayoutRow;
        linearLayoutRow.setPadding(dp(12.0f), dp(8.0f), dp(12.0f), dp(7.0f));
        this.nav.setBackgroundColor(this.BG);
        String[] strArr = {"Today", "Buddies", "Store", "Journal", "Settings"};
        String[] strArr2 = {"home", "paw", "leaf", "chart", "settings"};
        int i = 0;
        while (i < 5) {
            final int tabIndex = i;
            LinearLayout linearLayoutColumn = column();
            linearLayoutColumn.setGravity(17);
            linearLayoutColumn.setPadding(0, dp(7.0f), 0, dp(7.0f));
            linearLayoutColumn.setBackground(round(i == this.tab ? this.MINT : this.BG, 18, 0));
            linearLayoutColumn.addView(icon(strArr2[i], i == this.tab ? this.GREEN : this.MUTED, 22));
            gap(linearLayoutColumn, 4);
            String str = strArr[i];
            int i2 = this.tab;
            TextView textViewText = text(str, 10.0f, i == i2 ? this.GREEN : this.MUTED, i == i2);
            textViewText.setGravity(17);
            linearLayoutColumn.addView(textViewText);
            linearLayoutColumn.setTag("tab_" + i);
            linearLayoutColumn.setContentDescription(strArr[i] + (i == this.tab ? ", selected" : ""));
            linearLayoutColumn.setSelected(i == this.tab);
            click(linearLayoutColumn, new Runnable() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda66
                @Override // java.lang.Runnable
                public final void run() {
                    MainActivity.this.lambda$bottomNav$53(tabIndex);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, dp(61.0f), 1.0f);
            layoutParams.setMargins(dp(3.0f), 0, dp(3.0f), 0);
            this.nav.addView(linearLayoutColumn, layoutParams);
            i++;
        }
        View view = new View(this);
        view.setBackgroundColor(this.LINE);
        this.root.addView(view, new LinearLayout.LayoutParams(-1, dp(1.0f)));
        this.root.addView(this.nav);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$bottomNav$53(int i) {
        this.tab = i;
        render();
    }

    private void enableTracking() {
        if (!StepService.available(this)) {
            info("Connect your recorded activity", "This phone has no step-counter sensor. Connect Health Connect in Settings to use steps recorded by a supported activity app or watch.");
        } else if (!StepService.allowed(this)) {
            new AlertDialog.Builder(this).setTitle("Count your steps automatically?").setMessage("Walking Buddy needs physical activity permission to read your phone's step counter. Your steps stay on this phone. A quiet notification lets counting continue in the background.").setNegativeButton("Later", (DialogInterface.OnClickListener) null).setPositiveButton("Allow step counting", new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda16
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.lambda$enableTracking$54(dialogInterface, i);
                }
            }).show();
        } else {
            startTracking();
            requestNotification();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$enableTracking$54(DialogInterface dialogInterface, int i) {
        requestPermissions(new String[]{"android.permission.ACTIVITY_RECOGNITION"}, 11);
    }

    static /* synthetic */ void lambda$startTracking$55(GameState gameState) {
        if (!gameState.tracking) {
            gameState.lastSensor = -1L;
        }
        gameState.tracking = true;
    }

    private void startTracking() {
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda69
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                MainActivity.lambda$startTracking$55((GameState) obj);
            }
        });
        startServiceSafely();
        render();
    }

    private void startServiceSafely() {
        try {
            startForegroundService(new Intent(this, (Class<?>) StepService.class));
        } catch (IllegalStateException | SecurityException unused) {
            this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda3
                @Override // java.util.function.Consumer
                public final void accept(GameState obj) {
                    ((GameState) obj).tracking = false;
                }
            });
            toast("Tracking couldn't start. Try enabling it again from Settings.");
        }
    }

    private void requestNotification() {
        if (Build.VERSION.SDK_INT < 33 || checkSelfPermission("android.permission.POST_NOTIFICATIONS") == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            return;
        }
        requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 12);
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 11) {
            if (StepService.allowed(this)) {
                startTracking();
                requestNotification();
            } else {
                toast("Connect Health Connect in Settings to sync recorded steps.");
                render();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    private View editorScroll(LinearLayout body) {
        ScrollView scroller = new ScrollView(this);
        scroller.setFillViewport(false);
        scroller.addView(body);
        return scroller;
    }

    private void trackEditor(String kind, AlertDialog dialog, EditText input) {
        if (editorDialog != null) editorDialog.dismiss();
        editorKind = kind; editorDialog = dialog; editorInput = input;
        editorBuddy = state.buddy; editorLife = state.buddyLives[state.buddy];
        dialog.setOnDismissListener(d -> {
            if (editorDialog == dialog) { editorDialog = null; editorInput = null; editorKind = null; }
        });
    }

    @Override protected void onDestroy() {
        if (editorDialog != null) editorDialog.dismiss();
        super.onDestroy();
    }

    public void goalDialog() { goalDialog(String.valueOf(state.goal)); }
    private void goalDialog(String draft) {
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.setPadding(dp(24.0f), dp(10.0f), dp(24.0f), dp(8.0f));
        linearLayoutColumn.addView(text("Choose 1,000–50,000 steps. This updates today's goal and the goals for future days. Completed days keep their original goal.", 14.0f, this.MUTED, false));
        gap(linearLayoutColumn, 14);
        final EditText editTextInput = input(draft, true);
        editTextInput.setTag("goal_input");
        linearLayoutColumn.addView(editTextInput);
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setTitle("Your daily step goal").setView(editorScroll(linearLayoutColumn)).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save goal", (DialogInterface.OnClickListener) null).create();
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda73
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                MainActivity.this.lambda$goalDialog$59(alertDialogCreate, editTextInput, dialogInterface);
            }
        });
        trackEditor("goal", alertDialogCreate, editTextInput);
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$goalDialog$58(EditText editText, AlertDialog alertDialog, View view) throws NumberFormatException {
        String message;
        try {
            final int i = Integer.parseInt(editText.getText().toString());
            this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda54
                @Override // java.util.function.Consumer
                public final void accept(GameState obj) {
                    ((GameState) obj).setGoal(i);
                }
            });
            alertDialog.dismiss();
            render();
        } catch (NumberFormatException unused) {
            message = "Enter a whole number";
            editText.setError(message);
        } catch (IllegalArgumentException e) {
            message = e.getMessage();
            editText.setError(message);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$goalDialog$59(final AlertDialog alertDialog, final EditText editText, DialogInterface dialogInterface) {
        alertDialog.getButton(-1).setTag("goal_save");
        alertDialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda37
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) throws NumberFormatException {
                MainActivity.this.lambda$goalDialog$58(editText, alertDialog, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void renameDialog() { renameDialog(state.name); }
    private void renameDialog(String draft) {
        final EditText editTextInput = input(draft, false);
        editTextInput.setTag("nickname_input");
        editTextInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.setPadding(dp(24.0f), dp(12.0f), dp(24.0f), dp(10.0f));
        linearLayoutColumn.addView(editTextInput);
        final AlertDialog alertDialogCreate = new AlertDialog.Builder(this).setTitle("Your buddy's nickname").setView(editorScroll(linearLayoutColumn)).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save name", (DialogInterface.OnClickListener) null).create();
        alertDialogCreate.setOnShowListener(new DialogInterface.OnShowListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda52
            @Override // android.content.DialogInterface.OnShowListener
            public final void onShow(DialogInterface dialogInterface) {
                MainActivity.this.lambda$renameDialog$62(alertDialogCreate, editTextInput, dialogInterface);
            }
        });
        trackEditor("nickname", alertDialogCreate, editTextInput);
        alertDialogCreate.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renameDialog$61(EditText editText, AlertDialog alertDialog, View view) {
        final String strTrim = editText.getText().toString().trim();
        GameState active = store.read();
        if (active.buddy != editorBuddy || active.buddyLives[active.buddy] != editorLife) {
            editText.setError("Your buddy changed. Reopen the editor.");
            return;
        }
        if (strTrim.isEmpty()) {
            editText.setError("Give your buddy a name");
            return;
        }
        this.store.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda22
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                ((GameState) obj).name = strTrim;
            }
        });
        alertDialog.dismiss();
        render();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$renameDialog$62(final AlertDialog alertDialog, final EditText editText, DialogInterface dialogInterface) {
        alertDialog.getButton(-1).setOnClickListener(new View.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda60
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                MainActivity.this.lambda$renameDialog$61(editText, alertDialog, view);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void share() {
        Intent intent = new Intent("android.intent.action.SEND");
        intent.setType("text/plain");
        intent.putExtra("android.intent.extra.TEXT", "I walked " + n(this.state.steps()) + " steps today with " + this.state.name + " in Walking Buddy! " + this.state.streak() + " day streak · " + n(this.state.lifetime()) + " lifetime steps.");
        startActivity(Intent.createChooser(intent, "Share your little adventure"));
    }

    private void export(String str) {
        this.exportKind = str;
        Intent intent = new Intent("android.intent.action.CREATE_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType(str.equals("csv") ? "text/csv" : "application/json");
        intent.putExtra("android.intent.extra.TITLE", "walking-buddy-" + this.state.day + (str.equals("csv") ? ".csv" : ".json"));
        try {
            startActivityForResult(intent, 20);
        } catch (ActivityNotFoundException unused) {
            info("File saving unavailable", "This phone doesn't have a document picker. Install or enable a Files app to save your progress.");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    private void recoverPrevious() {
        try {
            GameState previous = store.previousBackup();
            new AlertDialog.Builder(this).setTitle("Recover the previous adventure?")
                .setMessage("Buddy: " + previous.name + "\nLifetime steps: " + n(previous.lifetime())
                    + "\nTracking will be paused. This save will replace the current one.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Recover progress", (d,w) -> lambda$onActivityResult$63(previous,d,w)).show();
        } catch (RuntimeException e) {
            info("Couldn't recover progress", "Your current save has been kept.");
        }
    }

    public void restore() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("application/json");
        try {
            startActivityForResult(intent, 21);
        } catch (ActivityNotFoundException unused) {
            info("File opening unavailable", "Enable a Files app to restore a backup.");
        }
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        String strEncode;
        super.onActivityResult(i, i2, intent);
        if (i2 != -1 || intent == null || intent.getData() == null) {
            return;
        }
        Uri data = intent.getData();
        if (i == 20) {
            if ("csv".equals(this.exportKind)) {
                StringBuilder sb = new StringBuilder("date,automatic_steps,daily_goal,goal_reached\n");
                for (Map.Entry<LocalDate, GameState.Day> entry : this.state.history.entrySet()) {
                    GameState.Day value = entry.getValue();
                    sb.append(entry.getKey()).append(',').append(value.steps()).append(',').append(value.goal).append(',').append(value.hit()).append('\n');
                }
                sb.append(this.state.day).append(',').append(this.state.steps()).append(',').append(this.state.goal).append(',').append(this.state.steps() >= this.state.goal).append('\n');
                strEncode = sb.toString();
            } else {
                strEncode = StateStore.encode(this.state);
            }
            try {
                OutputStream outputStreamOpenOutputStream = getContentResolver().openOutputStream(data);
                try {
                    if (outputStreamOpenOutputStream == null) {
                        throw new IOException("File unavailable");
                    }
                    outputStreamOpenOutputStream.write(strEncode.getBytes(StandardCharsets.UTF_8));
                    toast("Your progress is saved.");
                    if (outputStreamOpenOutputStream != null) {
                        outputStreamOpenOutputStream.close();
                        return;
                    }
                    return;
                } catch (Throwable th) {
                    if (outputStreamOpenOutputStream != null) {
                        try {
                            outputStreamOpenOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (IOException | SecurityException unused) {
                info("Couldn't save the file", "Please choose a different location and try again.");
                return;
            }
        }
        if (i == 21) {
            try {
                InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(data);
                try {
                    if (inputStreamOpenInputStream != null) {
                        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                        byte[] bArr = new byte[4096];
                        do {
                            int i3 = inputStreamOpenInputStream.read(bArr);
                            if (i3 == -1) {
                                String string = byteArrayOutputStream.toString(StandardCharsets.UTF_8.name());
                                if (string.trim().isEmpty()) {
                                    throw new IOException("Empty backup");
                                }
                                final GameState gameStateDecode = StateStore.decode(string);
                                new AlertDialog.Builder(this).setTitle("Restore this adventure?").setMessage("Buddy: " + gameStateDecode.name + "\nLifetime steps: " + n(gameStateDecode.lifetime()) + "\n\nThis replaces your current progress. Automatic tracking will be paused until you enable it again.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Restore progress", new DialogInterface.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda72
                                    @Override // android.content.DialogInterface.OnClickListener
                                    public final void onClick(DialogInterface dialogInterface, int i4) {
                                        MainActivity.this.lambda$onActivityResult$63(gameStateDecode, dialogInterface, i4);
                                    }
                                }).show();
                                if (inputStreamOpenInputStream != null) {
                                    inputStreamOpenInputStream.close();
                                    return;
                                }
                                return;
                            }
                            byteArrayOutputStream.write(bArr, 0, i3);
                        } while (byteArrayOutputStream.size() <= 2000000);
                        throw new IOException("Backup too large");
                    }
                    throw new IOException("File unavailable");
                } catch (Throwable th3) {
                    if (inputStreamOpenInputStream != null) {
                        try {
                            inputStreamOpenInputStream.close();
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                        }
                    }
                    throw th3;
                }
            } catch (IOException | RuntimeException unused2) {
                info("Couldn't read this backup", "Choose a valid Walking Buddy JSON backup. Your current progress has been kept.");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ void lambda$onActivityResult$63(GameState gameState, DialogInterface dialogInterface, int i) {
        stopService(new Intent(this, (Class<?>) StepService.class));
        HealthSteps.disconnect(this);
        this.store.replace(gameState);
        this.state = this.store.read();
        this.setup = 0;
        this.tab = 0;
        render();
        toast("Welcome back, " + this.state.name + "!");
    }

    private LinearLayout statCard(String str, String str2, String str3) {
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(icon(str3, this.GREEN, 22));
        gap(linearLayoutCard, 10);
        linearLayoutCard.addView(text(str, 23.0f, this.INK, true));
        gap(linearLayoutCard, 4);
        linearLayoutCard.addView(text(str2, 12.0f, this.MUTED, false));
        return linearLayoutCard;
    }

    private void option(String str, String str2, String str3, String str4, Runnable runnable) {
        LinearLayout linearLayoutRow = row();
        linearLayoutRow.setGravity(16);
        linearLayoutRow.setPadding(dp(15.0f), dp(16.0f), dp(13.0f), dp(16.0f));
        linearLayoutRow.setBackground(round(this.WHITE, 16, this.LINE));
        linearLayoutRow.addView(icon(str, this.GREEN, 23));
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.setPadding(dp(13.0f), 0, dp(10.0f), 0);
        linearLayoutColumn.addView(text(str2, 14.0f, this.INK, true));
        gap(linearLayoutColumn, 4);
        linearLayoutColumn.addView(text(str3, 11.0f, this.MUTED, false));
        linearLayoutRow.addView(linearLayoutColumn, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutRow.addView(icon("arrow", this.MUTED, 17));
        linearLayoutRow.setTag(str4);
        linearLayoutRow.setContentDescription(str2 + ". " + str3);
        click(linearLayoutRow, runnable);
        this.content.addView(linearLayoutRow);
        gap(this.content, 7);
    }

    private void section(String str) {
        this.content.addView(text(str, 17.0f, this.INK, true));
        gap(this.content, 12);
    }

    private void backButton(Runnable runnable) {
        LinearLayout linearLayoutRow = row();
        linearLayoutRow.setGravity(16);
        linearLayoutRow.addView(icon("back", this.GREEN, 19));
        linearLayoutRow.addView(text("  Back", 13.0f, this.GREEN, true));
        linearLayoutRow.setPadding(0, dp(8.0f), 0, dp(8.0f));
        click(linearLayoutRow, runnable);
        this.content.addView(linearLayoutRow);
    }

    private TextView button(String str, String str2, final Runnable runnable, boolean z) {
        Button button = new Button(this);
        button.setText(str);
        button.setTextSize(14.0f);
        button.setAllCaps(false);
        button.setTextColor(z ? this.WHITE : this.GREEN);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setMinHeight(dp(53.0f));
        button.setPadding(dp(16.0f), dp(12.0f), dp(16.0f), dp(12.0f));
        button.setStateListAnimator(null);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(Color.argb(35, 0, 0, 0)), round(z ? this.GREEN : this.MINT, 16, 0), null));
        button.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        button.setTag(str2);
        button.setOnClickListener(new View.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda11
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                runnable.run();
            }
        });
        return button;
    }

    private EditText input(String str, boolean z) {
        EditText editText = new EditText(this);
        editText.setText(str);
        editText.setTextSize(17.0f);
        editText.setTextColor(this.INK);
        editText.setSingleLine(true);
        editText.setInputType(z ? 2 : 8193);
        editText.setBackground(round(this.WHITE, 14, this.LINE));
        editText.setPadding(dp(16.0f), dp(13.0f), dp(16.0f), dp(13.0f));
        editText.setSelectAllOnFocus(true);
        editText.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(54.0f)));
        return editText;
    }

    private TextView text(String str, float f, int i, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        textView.setIncludeFontPadding(false);
        textView.setTypeface(Typeface.create(z ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        textView.setLineSpacing(dp(2.0f), 1.0f);
        return textView;
    }

    private TextView chip(String str, int i, int i2) {
        TextView textViewText = text(str, 11.0f, i2, true);
        textViewText.setPadding(dp(11.0f), dp(6.0f), dp(11.0f), dp(6.0f));
        textViewText.setGravity(17);
        textViewText.setBackground(round(i, 30, 0));
        return textViewText;
    }

    private LinearLayout column() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.VERTICAL);
        return linearLayout;
    }

    private LinearLayout row() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(LinearLayout.HORIZONTAL);
        return linearLayout;
    }

    private LinearLayout card() {
        LinearLayout linearLayoutColumn = column();
        linearLayoutColumn.setPadding(dp(17.0f), dp(16.0f), dp(17.0f), dp(16.0f));
        linearLayoutColumn.setBackground(round(this.WHITE, 20, this.LINE));
        return linearLayoutColumn;
    }

    private LinearLayout.LayoutParams weighted(int i, int i2) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.setMargins(dp(i), 0, dp(i2), 0);
        return layoutParams;
    }

    private IconView icon(String str, int i, int i2) {
        IconView iconView = new IconView(this, str, i);
        float f = i2;
        iconView.setLayoutParams(new LinearLayout.LayoutParams(dp(f), dp(f)));
        return iconView;
    }

    private ProgressBar bar(int i, int i2) {
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        LayerDrawable layerDrawable = new LayerDrawable(new Drawable[]{round(this.MINT, 10, 0), new ClipDrawable(round(i, 10, 0), GravityCompat.START, 1)});
        layerDrawable.setId(0, android.R.id.background);
        layerDrawable.setId(1, android.R.id.progress);
        progressBar.setProgressDrawable(layerDrawable);
        progressBar.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(i2)));
        return progressBar;
    }

    private GradientDrawable round(int i, int i2, int i3) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(i2));
        if (i3 != 0) {
            gradientDrawable.setStroke(dp(1.0f), i3);
        }
        return gradientDrawable;
    }

    private void click(View view, final Runnable runnable) {
        view.setOnClickListener(new View.OnClickListener() { // from class: com.walkingbuddy.app.MainActivity$$ExternalSyntheticLambda53
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                runnable.run();
            }
        });
        view.setFocusable(true);
    }

    private void gap(LinearLayout linearLayout, int i) {
        linearLayout.addView(new Space(this), new LinearLayout.LayoutParams(1, dp(i)));
    }

    private int dp(float f) {
        return Math.round(f * getResources().getDisplayMetrics().density);
    }

    private String n(long j) {
        return String.format(Locale.getDefault(), "%,d", Long.valueOf(j));
    }

    private void toast(String str) {
        Toast.makeText(this, str, Toast.LENGTH_SHORT).show();
    }

    private void info(String str, String str2) {
        new AlertDialog.Builder(this).setTitle(str).setMessage(str2).setPositiveButton("Got it", (DialogInterface.OnClickListener) null).show();
    }
}
