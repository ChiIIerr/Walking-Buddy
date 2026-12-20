package com.walkingbuddy.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.RelativeSizeSpan;
import android.util.SizeF;
import android.view.View;
import android.widget.RemoteViews;
import android.widget.Toast;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Each widget uses a composed scene that uniformly fills its measured artwork slot. */
public class BuddyWidget extends AppWidgetProvider {
    static final String FEED = "com.walkingbuddy.app.FEED_BUDDY";
    static final Class<?>[] PROVIDERS = {BuddyWidget.class, BuddyWidgetWide.class, BuddyWidgetSquare.class};

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        StateStore store = StateStore.get(context);
        store.read();
        store.save();
    }
    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager,
                                                   int id, Bundle options) {
        render(context, manager, id, getClass(), StateStore.get(context).read());
    }
    @Override public void onReceive(Context context, Intent intent) {
        if (FEED.equals(intent.getAction())) {
            final String[] result = {""};
            StateStore.get(context).update(state -> {
                if (!state.adopted) result[0] = "Choose a buddy first.";
                else if (intent.getIntExtra("buddy", -1) != state.buddy ||
                         intent.getIntExtra("life", -1) != state.buddyLives[state.buddy])
                    result[0] = "Your buddy changed. Try Feed again.";
                else result[0] = state.feed(System.currentTimeMillis());
            });
            Toast.makeText(context, result[0], Toast.LENGTH_SHORT).show();
            context.sendBroadcast(new Intent(StepService.UPDATE).setPackage(context.getPackageName()),
                                  context.getPackageName() + ".permission.INTERNAL");
            return;
        }
        super.onReceive(context, intent);
        if (Intent.ACTION_CONFIGURATION_CHANGED.equals(intent.getAction())) StateStore.get(context).save();
    }
    private static PendingIntent feedIntent(Context context, Class<?> provider, int widgetId, GameState s) {
        int life = s.buddyLives[s.buddy];
        Intent intent = new Intent(context, provider).setAction(FEED)
            .setData(Uri.parse("walkingbuddy://feed/" + widgetId + "/" + s.buddy + "/" + life))
            .putExtra("buddy", s.buddy).putExtra("life", life);
        return PendingIntent.getBroadcast(context, widgetId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
    static void updateAll(Context context, GameState state) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        for (Class<?> provider : PROVIDERS)
            for (int id : manager.getAppWidgetIds(new ComponentName(context, provider)))
                render(context, manager, id, provider, state);
    }
    private static void render(Context context, AppWidgetManager manager, int id,
                               Class<?> provider, GameState state) {
        // The host measures the actual view in each orientation. Do not combine
        // independent minimum size options into an artwork aspect ratio.
        manager.updateAppWidget(id, createViews(context, provider, id, state));
    }

    // Shared by launcher rendering and device tests.
    static RemoteViews createViews(Context context, Class<?> provider, int id, GameState state) {
        int type = provider == BuddyWidgetSquare.class ? WidgetPresentation.SQUARE
                 : provider == BuddyWidgetWide.class ? WidgetPresentation.WIDE : WidgetPresentation.LARGE;
        int[] dims = WidgetPresentation.artSize(type);
        Bitmap portrait = BuddyArt.widgetScene(context, state, dims[0], dims[1]);
        if (type == WidgetPresentation.SQUARE && Build.VERSION.SDK_INT >= 31) {
            Map<SizeF, RemoteViews> sizes = new LinkedHashMap<>();
            sizes.put(new SizeF(110, 140), createLayout(context, provider, id, state, portrait, true));
            sizes.put(new SizeF(WidgetPresentation.squareExpandedWidth(context.getResources().getConfiguration().fontScale),
                    WidgetPresentation.squareExpandedHeight(context.getResources().getConfiguration().fontScale)),
                    createLayout(context, provider, id, state, portrait, false));
            return new RemoteViews(sizes);
        }
        // Older hosts do not supply an exact orientation-specific size. The
        // compact square fits their minimum slot without guessing an aspect ratio.
        return createLayout(context, provider, id, state, portrait, type == WidgetPresentation.SQUARE);
    }

    private static RemoteViews createLayout(Context context, Class<?> provider, int id,
                                           GameState state, Bitmap portrait, boolean compact) {
        int type = provider == BuddyWidgetSquare.class ? WidgetPresentation.SQUARE
                 : provider == BuddyWidgetWide.class ? WidgetPresentation.WIDE : WidgetPresentation.LARGE;
        int layout = type == WidgetPresentation.SQUARE ? R.layout.buddy_widget_square
                   : type == WidgetPresentation.WIDE ? R.layout.buddy_widget_wide : R.layout.buddy_widget;
        RemoteViews views = new RemoteViews(context.getPackageName(), layout);
        AppColors.Palette palette = AppColors.get(context, state.appearance);
        views.setInt(R.id.widget_root, "setBackgroundResource",
            palette.dark ? R.drawable.widget_background_dark : R.drawable.widget_background_light);
        views.setTextColor(R.id.widget_name, palette.green);
        views.setTextColor(R.id.widget_steps, palette.ink);
        views.setTextColor(R.id.widget_goal, palette.muted);
        views.setTextColor(R.id.widget_health, palette.muted);
        String name = state.adopted ? state.name : "Choose a buddy";
        views.setTextViewText(R.id.widget_name, name);
        String count = String.format(Locale.getDefault(), "%,d", state.steps());
        String steps = context.getString(R.string.widget_steps_value, count);
        if (type == WidgetPresentation.SQUARE) {
            SpannableString styled = new SpannableString(steps);
            styled.setSpan(new RelativeSizeSpan(.7f), count.length(), styled.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            views.setTextViewText(R.id.widget_steps, styled);
        } else views.setTextViewText(R.id.widget_steps, steps);
        views.setContentDescription(R.id.widget_steps, steps);
        int percent = WidgetPresentation.goalPercent(state.steps(), state.goal);
        views.setTextViewText(R.id.widget_goal, String.format(Locale.getDefault(), "%,d goal · %d%%", state.goal, percent));
        views.setTextViewText(R.id.widget_health, !state.adopted ? "Tap to start"
                : state.health == 0 ? "Needs revival" : "Health " + state.health + "/100");
        views.setContentDescription(R.id.widget_health, state.adopted ? "Buddy health " + state.health + " out of 100" : "Choose your first buddy");
        if (type == WidgetPresentation.SQUARE) {
            views.setViewVisibility(R.id.widget_name, compact ? View.GONE : View.VISIBLE);
            views.setViewVisibility(R.id.widget_goal, compact ? View.GONE : View.VISIBLE);
            views.setViewVisibility(R.id.widget_health_caption, compact ? View.VISIBLE : View.GONE);
            views.setTextColor(R.id.widget_health_caption, palette.muted);
            views.setTextViewText(R.id.widget_health_caption, context.getString(state.adopted
                    ? R.string.widget_health_caption : R.string.widget_buddy_caption));
            if (compact) views.setTextViewText(R.id.widget_health,
                    state.adopted ? state.health + "%" : context.getString(R.string.widget_choose));
        }
        views.setProgressBar(R.id.widget_progress, Math.max(1, state.goal), Math.min(state.goal, state.steps()), false);
        views.setContentDescription(R.id.widget_progress, context.getString(R.string.widget_goal_description,
                String.format(Locale.getDefault(), "%,d", state.goal), percent));
        if (Build.VERSION.SDK_INT >= 31) {
            views.setColorStateList(R.id.widget_progress, "setProgressTintList", ColorStateList.valueOf(palette.green));
            views.setColorStateList(R.id.widget_progress, "setProgressBackgroundTintList", ColorStateList.valueOf(palette.line));
        }
        views.setImageViewBitmap(R.id.widget_buddy, portrait);
        views.setContentDescription(R.id.widget_buddy, state.adopted
             ? name + ", " + GameState.SPECIES[state.buddy] + ", " + GameState.vitalityLabel(state.health)
             : "Choose a walking buddy");
        boolean canFeed = WidgetPresentation.canFeed(state);
        String label = WidgetPresentation.feedLabel(state);
        views.setTextViewText(R.id.widget_feed_label, label);
        views.setTextColor(R.id.widget_feed_label, canFeed
             ? (palette.dark ? Color.parseColor("#111C18") : Color.WHITE) : palette.muted);
        views.setInt(R.id.widget_feed_label, "setBackgroundResource", canFeed
             ? (palette.dark ? R.drawable.widget_feed_dark : R.drawable.widget_feed_light)
             : (palette.dark ? R.drawable.widget_feed_disabled_dark : R.drawable.widget_feed_disabled_light));
        PendingIntent open = PendingIntent.getActivity(context, 40, new Intent(context, MainActivity.class),
             PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        views.setContentDescription(R.id.widget_feed_label, canFeed
            ? context.getString(R.string.widget_feed_description, name, state.leaves, GameState.MAX_DAILY_FEEDS - state.feedsToday)
            : label + ". Open Walking Buddy.");
        views.setOnClickPendingIntent(R.id.widget_feed_label, canFeed ? feedIntent(context, provider, id, state) : open);
        views.setOnClickPendingIntent(R.id.widget_root, open);
        views.setOnClickPendingIntent(R.id.widget_buddy, open);
        return views;
    }
}
