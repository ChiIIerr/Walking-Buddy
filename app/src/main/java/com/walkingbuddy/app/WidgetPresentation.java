package com.walkingbuddy.app;

/** Device-independent decisions, unit-tested without a launcher. */
final class WidgetPresentation {
    static final int SQUARE = 0, LARGE = 1, WIDE = 2;
    private WidgetPresentation() {}
    static int[] artSize(int type, int widthDp, int heightDp) {
        int w = Math.max(1, widthDp - 18);
        int h = Math.max(1, heightDp - 18);
        if (type == SQUARE) h = Math.max(30, h - 90);
        else if (type == LARGE) w = Math.max(32, (int)((w - 10) * .425f));
        else w = Math.max(32, (int)((w - 6) * .30f));
        double scale = Math.min(3.0, 640.0 / Math.max(w, h));
        return new int[]{Math.max(1, (int)Math.round(w * scale)),
                         Math.max(1, (int)Math.round(h * scale))};
    }
    static int goalPercent(int steps, int goal) {
        return goal <= 0 ? 0 : (int)Math.min(100L, Math.max(0L, steps * 100L / goal));
    }
    static boolean canFeed(GameState s) {
        return s.adopted && s.health > 0 && s.health < 100 && s.leaves > 0 && s.feedsToday < GameState.MAX_DAILY_FEEDS;
    }
    static String feedLabel(GameState s) {
        if (!s.adopted) return "Start";
        if (s.health == 0) return "Revive";
        if (s.health == 100) return "Full";
        if (s.feedsToday >= GameState.MAX_DAILY_FEEDS) return "Fed";
        if (s.leaves <= 0) return "No leaves";
        return "Feed";
    }
}
