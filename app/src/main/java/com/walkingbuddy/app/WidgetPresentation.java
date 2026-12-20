package com.walkingbuddy.app;

/** Layout-specific artwork dimensions and widget status, independent of launcher orientation. */
final class WidgetPresentation {
    static final int SQUARE = 0, LARGE = 1, WIDE = 2;
    private WidgetPresentation() {}

    /**
     * The legacy launcher min-width and min-height options can come from different
     * orientations. Combining them produced a panoramic strip on a portrait 2x2.
     * Render a well-composed scene for the layout instead. The ImageView uniformly
     * center-crops the scene to its actual measured bounds, never stretching it.
     */
    static int[] artSize(int type) {
        if (type == SQUARE) return new int[]{480, 300};
        if (type == LARGE) return new int[]{324, 384};
        return new int[]{288, 240};
    }

    static int goalPercent(int steps, int goal) {
        return goal <= 0 ? 0 : (int)Math.min(100L, Math.max(0L, steps * 100L / goal));
    }
    static int squareExpandedHeight(float fontScale) {
        // Keep room for the scene when the host uses enlarged system text.
        return 200 + Math.round(80 * Math.max(0, fontScale - 1));
    }
    static int squareExpandedWidth(float fontScale) {
        // The health text shares its row with a fixed-size accessible button.
        return 156 + Math.round(88 * Math.max(0, fontScale - 1));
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
