package com.walkingbuddy.app;

import android.app.Activity;
import android.app.Instrumentation;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Build;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDate;

/** Device smoke tests for the recovered 1.4.1 UI and 1.5.0 widget. Debug installs only. */
public final class SmokeInstrumentation extends Instrumentation {
    private MainActivity activity;
    private int checks;
    private File output;
    @Override public void onCreate(Bundle args) { super.onCreate(args); start(); }
    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Context context = getTargetContext();
            check(context.getPackageName().equals("com.walkingbuddy.app.debug"), "Debug target");
            output = new File(context.getExternalFilesDir(null), "qa");
            if (!output.exists() && !output.mkdirs()) throw new IllegalStateException("Cannot create QA directory");
            StateStore store = StateStore.get(context);
            runOnMainSync(store::reset);
            activity = (MainActivity) startActivitySync(new Intent(context, MainActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            tag("setup_restore"); capture("01-adoption");
            tap("starter_2"); tap("adopt_continue");
            runOnMainSync(() -> ((EditText) tag("buddy_name")).setText("Scout"));
            tap("setup_adopt"); tap("setup_later");
            check(store.read().adopted && store.read().buddy == 2 && store.read().name.equals("Scout"), "Adoption saves selected buddy");
            runOnMainSync(() -> {
                store.update(s -> s.syncSteps(LocalDate.now(), 2715, System.currentTimeMillis()));
                activity.sendBroadcast(new Intent(StepService.UPDATE).setPackage(context.getPackageName()),
                        context.getPackageName()+".permission.INTERNAL");
            });
            waitForIdleSync();
            check(store.read().steps() == 2715, "Imported step count");
            capture("02-today");
            tap("tab_1"); tag("buddy_0"); capture("03-buddies");
            tap("tab_2"); capture("04-store");
            tap("tab_3"); tag("share_progress"); capture("05-journal");
            tap("tab_4"); tag("edit_goal"); tag("edit_name"); capture("06-settings");
            android.content.pm.PackageInfo installed = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            String installedVersion = installed.versionName;
            check(installedVersion != null && installedVersion.equals(BuildConfig.VERSION_NAME),
                    "Generated version name matches installed APK metadata");
            long installedCode = Build.VERSION.SDK_INT >= 28 ? installed.getLongVersionCode() : installed.versionCode;
            check(installedCode == BuildConfig.VERSION_CODE, "Generated version code matches installed APK metadata");
            runOnMainSync(() -> check(((TextView) tag("version_footer")).getText().toString()
                    .startsWith("WALKING BUDDY  " + installedVersion + "\n"), "Settings footer shows installed version"));
            tap("about");
            android.view.accessibility.AccessibilityNodeInfo about = getUiAutomation().getRootInActiveWindow();
            check(about != null && !about.findAccessibilityNodeInfosByText("Version " + installedVersion).isEmpty(),
                    "About dialog shows installed version");
            capture("06b-about-version");
            check(getUiAutomation().performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK),
                    "Dismiss About dialog");
            waitForIdleSync();
            GameState restored = StateStore.decode(StateStore.encode(store.read()));
            check(restored.steps()==2715 && restored.name.equals("Scout") && restored.buddy==2, "Version 4 save round trip");
            runOnMainSync(() -> {
                restored.health = 84; restored.leaves = 5;
                widget(context, restored, BuddyWidgetSquare.class, 156, 180, "07-square");
                widget(context, restored, BuddyWidgetSquare.class, 156, 172, "07b-pixel-2x2");
                widget(context, restored, BuddyWidgetSquare.class, 216, 216, "08-square-resized");
                widget(context, restored, BuddyWidget.class, 300, 172, "09-large");
                widget(context, restored, BuddyWidgetWide.class, 300, 88, "10-wide");
                GameState limits = StateStore.decode(StateStore.encode(restored));
                limits.name = "A very long nickname";
                limits.sensorSteps = GameState.MAX_DAILY_STEPS;
                limits.goal = 50000;
                limits.health = 100;
                widget(context, limits, BuddyWidgetSquare.class, 110, 140, "11-square-minimum-full");
                widget(context, limits, BuddyWidgetSquare.class, 156, 172, "12-square-large-count");
                limits.health = 84;
                limits.leaves = 0;
                limits.appearance = 2;
                widget(context, limits, BuddyWidgetSquare.class, 110, 140, "13-square-minimum-dark");
                widget(context, limits, BuddyWidgetSquare.class, 300, 300, "14-square-expanded-dark");
                limits.health = 100;
                widget(context, limits, BuddyWidgetSquare.class, 156, 300, "15-square-tall-narrow");
                squareResize(context, restored);
            });
            result.putString("stream", "\nPASS: "+checks+" Walking Buddy integration checks. Screenshots in external files/qa.\n");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable e) {
            try { if (activity!=null && output!=null) capture("failure"); } catch (Throwable ignored) {}
            StringWriter trace = new StringWriter(); e.printStackTrace(new PrintWriter(trace));
            result.putString("stream", "\nFAIL after "+checks+" checks\n"+trace);
            finish(Activity.RESULT_CANCELED, result);
        }
    }
    private View tag(String tag) {
        View view=activity.getWindow().getDecorView().findViewWithTag(tag);
        check(view!=null, "View "+tag); return view;
    }
    private void tap(String name) {
        runOnMainSync(() -> { check(tag(name).performClick(), "Click "+name); });
        waitForIdleSync();
    }
    private void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }
    private void capture(String name) throws Exception {
        Bitmap bitmap=getUiAutomation().takeScreenshot();
        check(bitmap!=null, "Screenshot "+name);
        write(bitmap, name); bitmap.recycle();
    }
    private void write(Bitmap bitmap, String name) throws Exception {
        try (FileOutputStream out = new FileOutputStream(new File(output,name+".png"))) {
            check(bitmap.compress(Bitmap.CompressFormat.PNG,100,out),"Save "+name);
        }
    }
    private void widget(Context context, GameState state, Class<?> provider, int w, int h, String name) {
        try {
            float scale=context.getResources().getDisplayMetrics().density;
            int width=Math.round(w*scale), height=Math.round(h*scale);
            AppWidgetHostView view = host(context, provider);
            view.updateAppWidget(BuddyWidget.createViews(context, provider, 123, state));
            measure(view, width, height);
            ImageView image=view.findViewById(R.id.widget_buddy);
            TextView feed=view.findViewById(R.id.widget_feed_label);
            check(image.getScaleType()==ImageView.ScaleType.CENTER_CROP,"Aspect ratio preserved "+name);
            float[] matrix=new float[9];image.getImageMatrix().getValues(matrix);
            check(Math.abs(matrix[Matrix.MSCALE_X]-matrix[Matrix.MSCALE_Y])<0.001f,"Uniform artwork scale "+name);
            check(image.getWidth()>0 && image.getHeight()>0,"Visible artwork "+name);
            RectF filled=new RectF(0,0,image.getDrawable().getIntrinsicWidth(),image.getDrawable().getIntrinsicHeight());
            image.getImageMatrix().mapRect(filled);
            check(filled.width()>=image.getWidth()-1 && filled.height()>=image.getHeight()-1,
                    "Scene covers the measured slot without letterboxing "+name);
            if (provider==BuddyWidgetSquare.class) {
                check(image.getHeight()>height*(w<120?.20f:.30f),
                        "Scene gets a substantial share of the 2x2 widget "+name);
                check(feed instanceof Button && feed.getWidth() >= 48*scale-1 && feed.getHeight() >= 48*scale-1,
                        "Feed has a native button role and a 48dp touch target " + name);
                check(feed.hasOnClickListeners(), "Feed or open action is wired " + name);
                check(feed.getContentDescription() != null && feed.getContentDescription().length() > 0,
                        "Feed has an accessible action description " + name);
                for (int textId : new int[]{R.id.widget_steps, R.id.widget_goal, R.id.widget_health,
                        R.id.widget_health_caption, R.id.widget_feed_label}) readable(view, textId, name);
                boolean expanded = Build.VERSION.SDK_INT >= 31 && w >= WidgetPresentation.squareExpandedWidth(context.getResources().getConfiguration().fontScale)
                        && h >= WidgetPresentation.squareExpandedHeight(context.getResources().getConfiguration().fontScale);
                check((view.findViewById(R.id.widget_goal).getVisibility() == View.VISIBLE) == expanded,
                        "Host chooses the size-appropriate square layout " + name);
                check(view.findViewById(R.id.widget_progress).getContentDescription().toString()
                        .contains(String.format(java.util.Locale.getDefault(), "%,d", state.goal)),
                        "Goal remains accessible in compact layouts " + name);
                check(image.getContentDescription().toString().contains(state.name),
                        "Full nickname remains accessible " + name);
            }
            check(feed.getWidth()>0 && feed.getHeight()>0
                    && WidgetPresentation.feedLabel(state).contentEquals(feed.getText()),"Visible Feed status "+name);
            check(((TextView)view.findViewById(R.id.widget_steps)).getText().toString().contains("steps"),"Step text "+name);
            Bitmap bitmap=Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
            view.draw(new Canvas(bitmap));write(bitmap,name);bitmap.recycle();
        } catch (Exception e) { throw new AssertionError(name,e); }
    }
    private AppWidgetHostView host(Context context, Class<?> provider) {
        ComponentName component = new ComponentName(context, provider);
        AppWidgetProviderInfo info = null;
        for (AppWidgetProviderInfo candidate : AppWidgetManager.getInstance(context).getInstalledProviders())
            if (component.equals(candidate.provider)) { info = candidate; break; }
        check(info != null, "Registered widget provider " + provider.getSimpleName());
        AppWidgetHostView host = new AppWidgetHostView(context);
        host.setAppWidget(123, info);
        // Width/height in these tests represent the launcher's available content slot.
        host.setPadding(0, 0, 0, 0);
        return host;
    }
    private void measure(View view, int width, int height) {
        // Native responsive-layout selection and text autosizing may request a second pass.
        for (int pass = 0; pass < 3; pass++) {
            view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY));
            view.layout(0, 0, width, height);
        }
    }
    private void readable(View root, int id, String name) {
        TextView text = root.findViewById(id);
        boolean visible = text.getVisibility() == View.VISIBLE;
        android.text.Layout layout = text.getLayout();
        check(!visible || (layout != null && layout.getLineCount() > 0), "Text is laid out " + id + " " + name);
        boolean complete = true, fits = true;
        if (layout != null) for (int line = 0; line < layout.getLineCount(); line++) {
            complete &= layout.getEllipsisCount(line) == 0;
            fits &= layout.getLineWidth(line) <= text.getWidth() - text.getCompoundPaddingLeft()
                    - text.getCompoundPaddingRight() + 1;
        }
        check(!visible || complete, "No truncated essential text " + id + " " + name);
        check(!visible || fits, "Essential text fits its width " + id + " " + name);
        View surface = id == R.id.widget_feed_label ? text : root.findViewById(R.id.widget_root);
        int background = ((GradientDrawable)surface.getBackground()).getColor().getDefaultColor();
        double foregroundLuminance = Color.luminance(text.getCurrentTextColor());
        double backgroundLuminance = Color.luminance(background);
        double contrast = (Math.max(foregroundLuminance, backgroundLuminance) + .05)
                / (Math.min(foregroundLuminance, backgroundLuminance) + .05);
        check(!visible || contrast >= 4.5, "Text contrast " + contrast + " for " + id + " " + name);
    }
    private void squareResize(Context context, GameState state) {
        AppWidgetHostView host = host(context, BuddyWidgetSquare.class);
        host.updateAppWidget(BuddyWidget.createViews(context, BuddyWidgetSquare.class, 123, state));
        float density = context.getResources().getDisplayMetrics().density;
        for (int[] size : new int[][]{{300, 300}, {156, 172}, {300, 300}}) {
            measure(host, Math.round(size[0]*density), Math.round(size[1]*density));
            float fontScale = context.getResources().getConfiguration().fontScale;
            boolean expanded = Build.VERSION.SDK_INT >= 31
                    && size[0] >= WidgetPresentation.squareExpandedWidth(fontScale)
                    && size[1] >= WidgetPresentation.squareExpandedHeight(fontScale);
            check((host.findViewById(R.id.widget_name).getVisibility() == View.VISIBLE) == expanded,
                    "Existing host switches square details after resize");
            readable(host, R.id.widget_steps, "resize");
        }
    }
}
