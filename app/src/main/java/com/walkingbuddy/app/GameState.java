package com.walkingbuddy.app;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/* loaded from: classes.dex */
public final class GameState {
    public static final int DAILY_FOOD_HEALTH = 6;
    public static final int FOOD_HEALTH = 2;
    public static final int MAX_DAILY_FEEDS = 3;
    public static final int MAX_DAILY_STEPS = 200000;
    public static final int MAX_LEAVES = 50;
    public static final int POTION_COST = 20;
    public static final int POTION_HEALTH = 20;
    public static final long POTION_INTERVAL_MS = 604800000;
    public static final int REVIVE_COST = 50;
    public static final int REVIVE_HEALTH = 80;
    public static final int STEPS_PER_LEVEL = 10000;
    public boolean adopted;
    public int appearance;
    public int buddy;
    public final int[] buddyLives;
    public final long[] buddySteps;
    public int careCount;
    public int companionsAdopted;
    public LocalDate day;
    public int feedsToday;
    public int foodHealthToday;
    public boolean goalRewarded;
    public int hat;
    public boolean healthBackground;
    public boolean healthConnected;
    public final TreeMap<LocalDate, Day> history;
    public int lastBoot;
    public long lastHealthSync;
    public long lastPotionAt;
    public long lastSensor;
    public long lastSensorTimestamp = -1L;
    public LocalDate lastSensorDay;
    public final List<String> memories;
    public boolean reduceMotion;
    public int rewardedBlocks;
    public int sensorSteps;
    public int stick;
    public int theme;
    public boolean tracking;
    public static final String[] IDS = {"milo", "maple", "rusty", "mochi", "fern", "bamboo", "pip", "nova"};
    public static final String[] NAMES = {"Milo", "Maple", "Rusty", "Mochi", "Fern", "Bamboo", "Pip", "Nova"};
    public static final String[] SPECIES = {"Tabby cat", "Corgi", "Fox", "Bunny", "Frog", "Panda", "Penguin", "Dragon"};
    public static final String[] TRAITS = {"A curious little explorer", "A very good walking buddy", "Always takes the scenic route", "Small hops. Big adventures.", "Loves a rainy-day stroll", "A gentle trail companion", "Waddles with determination", "Made for magical adventures"};
    public static final int[] UNLOCKS = {0, 0, 0, 0, 20000, 40000, 60000, 100000};
    public static final String[] HATS = {"No hat", "Trail cap", "Flower crown", "Wizard hat"};
    public static final int[] HAT_COSTS = {0, 10, 15, 25};
    public static final String[] STICKS = {"No walking stick", "Trail branch", "Trekking pole", "Forest staff"};
    public static final int[] STICK_COSTS = {0, 10, 15, 25};
    public static final String[] SCENES = {"Meadow days", "Golden hour", "Alpine air"};
    public static final int[] SCENE_COSTS = {0, 15, 20};
    public int ownedHats = 1;
    public int ownedScenes = 1;
    public int ownedSticks = 1;
    public String name = "Milo";
    public int goal = 6000;
    public int health = 80;
    public int leaves = 4;
    public final int[] buddyHealth = {80, 80, 80, 80, 80, 80, 80, 80};
    public final String[] buddyNames = (String[]) NAMES.clone();

    public enum Cosmetic {
        HAT,
        STICK,
        BACKGROUND
    }

    public enum Vitality {
        ENERGETIC,
        TIRED,
        UNWELL,
        RESTING
    }

    public static final class Day {
        public final int goal;
        public final boolean goalRewarded;
        public final int healthPenalty;
        public final int sensor;
        public final int settledBuddy;
        public final int walkedBuddy;

        public Day(int i, int i2) {
            this(i, i2, 0, 0, false);
        }

        public Day(int i, int i2, int i3, int i4, boolean z) {
            this(i, i2, i3, i4, z, -1);
        }

        public Day(int i, int i2, int i3, int i4, boolean z, int i5) {
            this.sensor = i;
            this.goal = i2;
            this.settledBuddy = i3;
            this.healthPenalty = i4;
            this.goalRewarded = z;
            this.walkedBuddy = i5;
        }

        public int steps() {
            return this.sensor;
        }

        public boolean hit() {
            return steps() >= this.goal;
        }
    }

    public GameState(LocalDate localDate, long j) {
        String[] strArr = IDS;
        this.buddySteps = new long[strArr.length];
        this.buddyLives = new int[strArr.length];
        this.lastSensor = -1L;
        this.lastBoot = -1;
        this.history = new TreeMap<>();
        this.memories = new ArrayList();
        this.day = localDate;
    }

    public int steps() {
        return this.sensorSteps;
    }

    public long lifetime() {
        long jSteps = steps();
        for (Day entry : this.history.values()) {
            jSteps += entry.steps();
        }
        return jSteps;
    }

    public int goalDays() {
        int i = steps() >= this.goal ? 1 : 0;
        Iterator<Day> it = this.history.values().iterator();
        while (it.hasNext()) {
            if (it.next().hit()) {
                i++;
            }
        }
        return i;
    }

    public boolean unlocked(int i) {
        return i >= 0 && i < IDS.length && lifetime() >= ((long) UNLOCKS[i]);
    }

    public int unlockedCount() {
        int i = 0;
        for (int i2 = 0; i2 < IDS.length; i2++) {
            if (unlocked(i2)) {
                i++;
            }
        }
        return i;
    }

    public void saveActiveBuddy() {
        if (this.adopted) {
            int[] iArr = this.buddyHealth;
            int i = this.buddy;
            iArr[i] = this.health;
            this.buddyNames[i] = this.name;
        }
    }

    public int healthOf(int i) {
        return (this.adopted && i == this.buddy) ? this.health : this.buddyHealth[i];
    }

    public String nameOf(int i) {
        return (this.adopted && i == this.buddy) ? this.name : this.buddyNames[i];
    }

    public int livingCount() {
        int i = 0;
        for (int i2 = 0; i2 < IDS.length; i2++) {
            if (unlocked(i2) && healthOf(i2) > 0) {
                i++;
            }
        }
        return i;
    }

    public boolean allBuddiesDead() {
        return this.adopted && livingCount() == 0;
    }

    public int levelOf(int i) {
        return (int) ((this.buddySteps[i] / STEPS_PER_LEVEL) + 1);
    }

    public int levelProgress(int i) {
        return (int) (this.buddySteps[i] % STEPS_PER_LEVEL);
    }

    private void creditBuddySteps(int i) {
        if (!this.adopted || this.health <= 0 || i <= 0) {
            return;
        }
        long[] jArr = this.buddySteps;
        int i2 = this.buddy;
        jArr[i2] = jArr[i2] + i;
    }

    public String mood() {
        int i = this.health;
        if (i == 0) {
            return allBuddiesDead() ? "Keep walking. Bring a friend back." : "Their journey can begin again.";
        }
        if (i < 30) {
            return "Needs a little extra love";
        }
        if (i < 60) {
            return "A walk would do me good";
        }
        return steps() >= this.goal ? "So proud of you!" : "Happy to be by your side";
    }

    public Vitality vitality() {
        return vitality(this.health);
    }

    public static Vitality vitality(int i) {
        if (i == 0) {
            return Vitality.RESTING;
        }
        return i < 30 ? Vitality.UNWELL : i < 60 ? Vitality.TIRED : Vitality.ENERGETIC;
    }

    /* renamed from: com.walkingbuddy.app.GameState$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$walkingbuddy$app$GameState$Vitality;

        static {
            int[] iArr = new int[Vitality.values().length];
            $SwitchMap$com$walkingbuddy$app$GameState$Vitality = iArr;
            try {
                iArr[Vitality.RESTING.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$walkingbuddy$app$GameState$Vitality[Vitality.UNWELL.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$walkingbuddy$app$GameState$Vitality[Vitality.TIRED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public static String vitalityLabel(int i) {
        int i2 = AnonymousClass1.$SwitchMap$com$walkingbuddy$app$GameState$Vitality[vitality(i).ordinal()];
        if (i2 == 1) {
            return "Dead";
        }
        if (i2 == 2) {
            return "Unwell";
        }
        if (i2 == 3) {
            return "Tired";
        }
        return "Energetic";
    }

    public int streak() {
        LocalDate localDateMinusDays;
        int i;
        LocalDate localDate = this.day;
        if (steps() >= this.goal) {
            localDateMinusDays = localDate.minusDays(1L);
            i = 1;
        } else {
            localDateMinusDays = localDate.minusDays(1L);
            i = 0;
        }
        while (true) {
            Day day = this.history.get(localDateMinusDays);
            if (day == null || !day.hit()) {
                break;
            }
            i++;
            localDateMinusDays = localDateMinusDays.minusDays(1L);
        }
        return i;
    }

    public int bestStreak() {
        Iterator<Map.Entry<LocalDate, Day>> it = this.history.entrySet().iterator();
        LocalDate key = null;
        int i = 0;
        int iMax = 0;
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Map.Entry<LocalDate, Day> next = it.next();
            if (key != null && !next.getKey().equals(key.plusDays(1L))) {
                i = 0;
            }
            i = next.getValue().hit() ? i + 1 : 0;
            iMax = Math.max(iMax, i);
            key = next.getKey();
        }
        if (steps() >= this.goal) {
            return Math.max(iMax, (key == null || key.equals(this.day.minusDays(1L))) ? 1 + i : 1);
        }
        return iMax;
    }

    public void advance(LocalDate localDate, long j) {
        if (localDate.isAfter(this.day)) {
            long jBetween = ChronoUnit.DAYS.between(this.day, localDate);
            boolean z = this.adopted;
            int i = (!z || this.health <= 0) ? 0 : this.buddyLives[this.buddy];
            int i2 = i > 0 ? this.buddy : -1;
            int iMin = (!z || steps() >= this.goal) ? 0 : Math.min(this.health, 20);
            this.health -= iMin;
            this.history.put(this.day, new Day(this.sensorSteps, this.goal, i, iMin, this.goalRewarded, i2));
            if (iMin > 0 && this.health == 0) {
                rememberDeath(this.day);
            }
            if (this.adopted && jBetween > 1) {
                int i3 = 1;
                while (true) {
                    long j2 = i3;
                    if (j2 >= Math.min(jBetween, 6L)) {
                        break;
                    }
                    int i4 = this.health;
                    int i5 = i4 > 0 ? this.buddyLives[this.buddy] : 0;
                    int iMin2 = Math.min(i4, 20);
                    this.health -= iMin2;
                    this.history.put(this.day.plusDays(j2), new Day(0, this.goal, i5, iMin2, false, i5 > 0 ? this.buddy : -1));
                    if (iMin2 > 0 && this.health == 0) {
                        rememberDeath(this.day.plusDays(j2));
                    }
                    i3++;
                }
            }
            this.day = localDate;
            this.sensorSteps = 0;
            this.rewardedBlocks = 0;
            this.goalRewarded = false;
            this.foodHealthToday = 0;
            this.feedsToday = 0;
            saveActiveBuddy();
        }
    }

    /** Reject samples after pause, from another day, or out of order on the same boot. */
    public void sensor(long value, int boot, LocalDate sampleDay, long timestamp) {
        if (!tracking || value < 0 || timestamp < 0 || !day.equals(sampleDay)) return;
        if (lastSensor >= 0 && boot == lastBoot && timestamp <= lastSensorTimestamp) return;
        if (lastSensor >= 0 && boot == lastBoot && sampleDay.equals(lastSensorDay) && value >= lastSensor) {
            int delta = (int) Math.min(value - lastSensor, MAX_DAILY_STEPS - steps());
            sensorSteps += delta;
            creditBuddySteps(delta);
        }
        lastSensor = value;
        lastBoot = boot;
        lastSensorDay = sampleDay;
        lastSensorTimestamp = timestamp;
        reward();
    }

    public void syncSteps(LocalDate localDate, int i, long j) {
        if (i < 0 || i > 200000) {
            throw new IllegalArgumentException("Invalid activity total");
        }
        if (localDate.equals(this.day)) {
            int i2 = this.sensorSteps;
            if (i > i2) {
                creditBuddySteps(i - i2);
                this.sensorSteps = i;
                this.lastSensor = -1L;
            }
            reward();
        } else if (localDate.isBefore(this.day)) {
            Day day = this.history.get(localDate);
            if (day == null) {
                this.history.put(localDate, new Day(i, this.goal));
            } else if (i > day.sensor) {
                saveActiveBuddy();
                int i3 = -1;
                for (int i4 = 0; i4 < IDS.length; i4++) {
                    if (day.settledBuddy > 0 && this.buddyLives[i4] == day.settledBuddy) {
                        i3 = i4;
                    }
                }
                boolean z = i >= day.goal && !day.goalRewarded && i3 >= 0;
                if (z) {
                    int[] iArr = this.buddyHealth;
                    iArr[i3] = Math.min(100, iArr[i3] + day.healthPenalty + 15);
                    int i5 = this.buddy;
                    if (i3 == i5) {
                        this.health = this.buddyHealth[i5];
                    }
                    this.leaves = Math.min(50, this.leaves + 3);
                }
                if (day.walkedBuddy >= 0) {
                    long[] jArr = this.buddySteps;
                    int i6 = day.walkedBuddy;
                    jArr[i6] = jArr[i6] + (i - day.sensor);
                }
                this.history.put(localDate, new Day(i, day.goal, day.settledBuddy, z ? 0 : day.healthPenalty, day.goalRewarded || z, day.walkedBuddy));
            }
        }
        this.lastHealthSync = j;
    }

    public void setGoal(int i) {
        if (i < 1000 || i > 50000) {
            throw new IllegalArgumentException("Choose a goal from 1,000 to 50,000 steps.");
        }
        this.goal = i;
        reward();
    }

    private void reward() {
        if (this.adopted) {
            int iSteps = steps() / 500;
            int i = this.rewardedBlocks;
            if (iSteps > i) {
                this.leaves = Math.min(50, (this.leaves + iSteps) - i);
                this.rewardedBlocks = iSteps;
            }
            if (steps() < this.goal || this.goalRewarded) {
                return;
            }
            int i2 = this.health;
            if (i2 > 0) {
                this.health = Math.min(100, i2 + 15);
            }
            this.leaves = Math.min(50, this.leaves + 3);
            this.goalRewarded = true;
        }
    }

    public void adopt(int i, String str, long j) {
        if (!unlocked(i)) {
            throw new IllegalArgumentException("Keep walking to unlock this buddy.");
        }
        if (str == null || str.trim().isEmpty() || str.trim().length() > 20) {
            throw new IllegalArgumentException("Give your buddy a name with 1–20 characters.");
        }
        if (healthOf(i) == 0) {
            throw new IllegalArgumentException("Revive this buddy in the store for 50 leaves.");
        }
        saveActiveBuddy();
        this.buddy = i;
        String strTrim = str.trim();
        this.name = strTrim;
        this.adopted = true;
        this.health = this.buddyHealth[i];
        this.buddyNames[i] = strTrim;
        int[] iArr = this.buddyLives;
        if (iArr[i] == 0) {
            int i2 = this.companionsAdopted + 1;
            this.companionsAdopted = i2;
            iArr[i] = i2;
        }
        reward();
    }

    public void choose(int i) {
        if (!unlocked(i)) {
            throw new IllegalArgumentException("Keep walking to unlock this buddy.");
        }
        if (healthOf(i) == 0) {
            throw new IllegalArgumentException("Revive this buddy in the store for 50 leaves.");
        }
        saveActiveBuddy();
        this.buddy = i;
        this.name = this.buddyNames[i];
        this.health = this.buddyHealth[i];
        int[] iArr = this.buddyLives;
        if (iArr[i] == 0) {
            int i2 = this.companionsAdopted + 1;
            this.companionsAdopted = i2;
            iArr[i] = i2;
        }
    }

    private void rememberDeath(LocalDate localDate) {
        this.memories.add(this.name + " · " + SPECIES[this.buddy] + " · " + localDate);
    }

    public String revive(int i) {
        if (!this.adopted || !unlocked(i)) {
            return "Choose an available buddy to revive.";
        }
        if (healthOf(i) > 0) {
            return nameOf(i) + " is already alive.";
        }
        if (this.leaves < 50) {
            return "You need 50 leaves to revive " + nameOf(i) + ". Keep walking to earn leaves.";
        }
        saveActiveBuddy();
        this.leaves -= 50;
        this.buddyHealth[i] = 80;
        int[] iArr = this.buddyLives;
        int i2 = this.companionsAdopted + 1;
        this.companionsAdopted = i2;
        iArr[i] = i2;
        if (i == this.buddy) {
            this.health = 80;
        }
        return nameOf(i) + " is back! 80 health. Your level and steps are saved.";
    }

    public String feed(long j) {
        int i;
        if (!this.adopted || (i = this.health) == 0) {
            return "Revive your buddy in the store for 50 leaves, or walk with a living buddy.";
        }
        if (i == 100) {
            return this.name + " is already at full health.";
        }
        if (this.feedsToday >= 3) {
            return "All 3 meals used today. Your buddy can eat again tomorrow.";
        }
        if (this.leaves < 1) {
            return "Walk 500 steps to earn a leaf for food.";
        }
        int iMin = Math.min(2, 100 - i);
        this.leaves--;
        this.health += iMin;
        this.foodHealthToday += iMin;
        this.feedsToday++;
        this.careCount++;
        return this.name + " enjoyed their food! +" + iMin + " health.";
    }

    public long nextPotionAt() {
        long j = this.lastPotionAt;
        if (j == 0) {
            return 0L;
        }
        return j + POTION_INTERVAL_MS;
    }

    public boolean potionReady(long j) {
        return this.lastPotionAt == 0 || j >= nextPotionAt();
    }

    public String potion(long j) {
        int i;
        if (!this.adopted || (i = this.health) == 0) {
            return "Revive your buddy in the store for 50 leaves, or walk with a living buddy.";
        }
        if (i == 100) {
            return this.name + " is already at full health.";
        }
        if (!potionReady(j)) {
            return "One potion every 7 days. Your next potion is not available yet.";
        }
        if (this.leaves < 20) {
            return "You need 20 leaves for a health potion.";
        }
        int iMin = Math.min(20, 100 - this.health);
        this.leaves -= 20;
        this.health += iMin;
        this.lastPotionAt = j;
        this.careCount++;
        return "Potion used! +" + iMin + " health for " + this.name + ".";
    }

    public boolean ownsHat(int i) {
        if (i < 0 || i >= HATS.length) {
            return false;
        }
        return ((1 << i) & this.ownedHats) != 0;
    }

    public boolean ownsScene(int i) {
        if (i < 0 || i >= SCENES.length) {
            return false;
        }
        return ((1 << i) & this.ownedScenes) != 0;
    }

    public boolean ownsStick(int i) {
        if (i < 0 || i >= STICKS.length) {
            return false;
        }
        return ((1 << i) & this.ownedSticks) != 0;
    }

    public String cosmetic(boolean z, int i) {
        return cosmetic(z ? Cosmetic.HAT : Cosmetic.BACKGROUND, i);
    }

    public String cosmetic(Cosmetic cosmetic, int i) {
        String[] strArr = cosmetic == Cosmetic.HAT ? HATS : cosmetic == Cosmetic.STICK ? STICKS : SCENES;
        int[] iArr = cosmetic == Cosmetic.HAT ? HAT_COSTS : cosmetic == Cosmetic.STICK ? STICK_COSTS : SCENE_COSTS;
        if (i < 0 || i >= strArr.length) {
            throw new IllegalArgumentException("Choose a store item.");
        }
        if (!(cosmetic == Cosmetic.HAT ? ownsHat(i) : cosmetic == Cosmetic.STICK ? ownsStick(i) : ownsScene(i))) {
            int i2 = this.leaves;
            int i3 = iArr[i];
            if (i2 < i3) {
                return "You need " + iArr[i] + " leaves for " + strArr[i] + ".";
            }
            this.leaves = i2 - i3;
            if (cosmetic == Cosmetic.HAT) {
                this.ownedHats |= 1 << i;
            } else if (cosmetic == Cosmetic.STICK) {
                this.ownedSticks |= 1 << i;
            } else {
                this.ownedScenes |= 1 << i;
            }
        }
        if (cosmetic == Cosmetic.HAT) {
            this.hat = i;
        } else if (cosmetic == Cosmetic.STICK) {
            this.stick = i;
        } else {
            this.theme = i;
        }
        return strArr[i] + " equipped!";
    }
}
