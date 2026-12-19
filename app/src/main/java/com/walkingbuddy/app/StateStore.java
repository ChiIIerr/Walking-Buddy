package com.walkingbuddy.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;
import com.walkingbuddy.app.GameState;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collection;
import java.util.Map;
import java.util.function.Consumer;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class StateStore {
    private static StateStore instance;
    private final Context context;
    private final SharedPreferences prefs;
    private GameState state;

    private StateStore(Context context) {
        this.context = context.getApplicationContext();
        SharedPreferences sharedPreferences = context.getSharedPreferences("walking_buddy", 0);
        this.prefs = sharedPreferences;
        String string = sharedPreferences.getString("state", "");
        try {
            this.state = decode(string);
        } catch (IllegalStateException unused) {
            this.prefs.edit().putString("unreadable_backup", string).apply();
            this.state = new GameState(LocalDate.now(), System.currentTimeMillis());
            Toast.makeText(context, "Saved progress could not be read. A recovery copy was preserved.", Toast.LENGTH_LONG).show();
        }
    }

    public static synchronized StateStore get(Context context) {
        if (instance == null) {
            instance = new StateStore(context.getApplicationContext());
        }
        return instance;
    }

    public synchronized GameState read() {
        this.state.advance(LocalDate.now(), System.currentTimeMillis());
        return this.state;
    }

    public synchronized GameState update(Consumer<GameState> consumer) {
        this.state.advance(LocalDate.now(), System.currentTimeMillis());
        consumer.accept(this.state);
        save();
        return this.state;
    }

    public synchronized void save() {
        this.prefs.edit().putString("state", encode(this.state)).apply();
        BuddyWidget.updateAll(this.context, this.state);
    }

    public synchronized void reset() {
        this.state = new GameState(LocalDate.now(), System.currentTimeMillis());
        this.prefs.edit().clear().putString("state", encode(this.state)).apply();
        BuddyWidget.updateAll(this.context, this.state);
    }

    public synchronized void replace(GameState gameState) {
        String previous = encode(this.state);
        gameState.healthConnected = false;
        gameState.healthBackground = false;
        gameState.tracking = false;
        gameState.lastSensor = -1L;
        gameState.lastSensorTimestamp = -1L;
        gameState.lastBoot = -1;
        gameState.lastSensorDay = null;
        this.state = gameState;
        gameState.advance(LocalDate.now(), System.currentTimeMillis());
        this.prefs.edit().putString("previous_backup", previous).putString("state", encode(gameState)).apply();
        BuddyWidget.updateAll(context, gameState);
    }

    synchronized boolean hasPreviousBackup() {
        return prefs.contains("previous_backup");
    }

    synchronized GameState previousBackup() {
        String previous = prefs.getString("previous_backup", "");
        if (previous.isEmpty()) throw new IllegalStateException("No previous progress");
        return decode(previous);
    }

    static String encode(GameState gameState) {
        try {
            gameState.saveActiveBuddy();
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("version", 4);
            jSONObject.put("adopted", gameState.adopted);
            jSONObject.put("tracking", gameState.tracking);
            jSONObject.put("reduceMotion", gameState.reduceMotion);
            jSONObject.put("name", gameState.name);
            jSONObject.put("buddy", gameState.buddy);
            jSONObject.put("theme", gameState.theme);
            jSONObject.put("goal", gameState.goal);
            jSONObject.put("day", gameState.day);
            jSONObject.put("sensorSteps", gameState.sensorSteps);
            jSONObject.put("health", gameState.health);
            jSONObject.put("leaves", gameState.leaves);
            jSONObject.put("rewardedBlocks", gameState.rewardedBlocks);
            jSONObject.put("goalRewarded", gameState.goalRewarded);
            jSONObject.put("careCount", gameState.careCount);
            jSONObject.put("companionsAdopted", gameState.companionsAdopted);
            JSONArray jSONArray = new JSONArray();
            for (int i = 0; i < GameState.IDS.length; i++) {
                jSONArray.put(new JSONObject().put("name", gameState.buddyNames[i]).put("health", gameState.buddyHealth[i]).put("steps", gameState.buddySteps[i]).put("life", gameState.buddyLives[i]));
            }
            jSONObject.put("buddies", jSONArray);
            jSONObject.put("foodHealthToday", gameState.foodHealthToday);
            jSONObject.put("feedsToday", gameState.feedsToday);
            jSONObject.put("lastPotionAt", gameState.lastPotionAt);
            jSONObject.put("appearance", gameState.appearance);
            jSONObject.put("stick", gameState.stick);
            jSONObject.put("ownedSticks", gameState.ownedSticks);
            jSONObject.put("hat", gameState.hat);
            jSONObject.put("ownedHats", gameState.ownedHats);
            jSONObject.put("ownedScenes", gameState.ownedScenes);
            jSONObject.put("healthConnected", gameState.healthConnected);
            jSONObject.put("healthBackground", gameState.healthBackground);
            jSONObject.put("lastHealthSync", gameState.lastHealthSync);
            jSONObject.put("lastSensor", gameState.lastSensor);
            jSONObject.put("lastSensorTimestamp", gameState.lastSensorTimestamp);
            jSONObject.put("lastBoot", gameState.lastBoot);
            jSONObject.put("lastSensorDay", gameState.lastSensorDay == null ? "" : gameState.lastSensorDay.toString());
            JSONArray jSONArray2 = new JSONArray();
            for (Map.Entry<LocalDate, GameState.Day> entry : gameState.history.entrySet()) {
                jSONArray2.put(new JSONObject().put("date", entry.getKey()).put("sensor", entry.getValue().sensor).put("goal", entry.getValue().goal).put("settledBuddy", entry.getValue().settledBuddy).put("healthPenalty", entry.getValue().healthPenalty).put("goalRewarded", entry.getValue().goalRewarded).put("walkedBuddy", entry.getValue().walkedBuddy));
            }
            jSONObject.put("history", jSONArray2);
            jSONObject.put("memories", new JSONArray((Collection) gameState.memories));
            return jSONObject.toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Unable to save progress", e);
        }
    }

    static GameState decode(String str) {
        GameState gameState = new GameState(LocalDate.now(), System.currentTimeMillis());
        if (!str.isEmpty()) {
            try {
                JSONObject jSONObject = new JSONObject(str);
                int i = jSONObject.getInt("version");
                if (i < 1 || i > 4) {
                    throw new JSONException("Unsupported backup version");
                }
                gameState.day = LocalDate.parse(jSONObject.getString("day"));
                gameState.adopted = jSONObject.optBoolean("adopted");
                gameState.tracking = jSONObject.optBoolean("tracking");
                gameState.reduceMotion = jSONObject.optBoolean("reduceMotion");
                gameState.name = jSONObject.optString("name", "Milo");
                gameState.buddy = Math.max(0, Math.min(7, jSONObject.optInt("buddy")));
                gameState.theme = Math.max(0, Math.min(2, jSONObject.optInt("theme")));
                gameState.goal = Math.max(1000, Math.min(50000, jSONObject.optInt("goal", 6000)));
                gameState.sensorSteps = jSONObject.optInt("sensorSteps");
                gameState.health = jSONObject.optInt("health", 80);
                gameState.leaves = Math.min(50, jSONObject.optInt("leaves", 4));
                gameState.rewardedBlocks = jSONObject.optInt("rewardedBlocks");
                gameState.goalRewarded = jSONObject.optBoolean("goalRewarded");
                gameState.careCount = jSONObject.optInt("careCount");
                gameState.companionsAdopted = jSONObject.optInt("companionsAdopted");
                if (i >= 4) {
                    JSONArray jSONArray = jSONObject.getJSONArray("buddies");
                    if (jSONArray.length() != GameState.IDS.length) {
                        throw new JSONException("Invalid buddy collection");
                    }
                    for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                        JSONObject jSONObject2 = jSONArray.getJSONObject(i2);
                        gameState.buddyNames[i2] = jSONObject2.getString("name");
                        gameState.buddyHealth[i2] = jSONObject2.getInt("health");
                        gameState.buddySteps[i2] = jSONObject2.getLong("steps");
                        gameState.buddyLives[i2] = jSONObject2.getInt("life");
                    }
                    if (gameState.adopted && (gameState.health != gameState.buddyHealth[gameState.buddy] || !gameState.name.equals(gameState.buddyNames[gameState.buddy]) || gameState.buddyLives[gameState.buddy] == 0)) {
                        throw new JSONException("Invalid active buddy");
                    }
                } else if (gameState.adopted) {
                    gameState.saveActiveBuddy();
                    gameState.companionsAdopted = Math.max(1, gameState.companionsAdopted);
                    gameState.buddyLives[gameState.buddy] = gameState.companionsAdopted;
                }
                gameState.foodHealthToday = jSONObject.optInt("foodHealthToday");
                gameState.feedsToday = i < 3 ? (gameState.foodHealthToday + 1) / 2 : jSONObject.optInt("feedsToday");
                gameState.lastPotionAt = jSONObject.optLong("lastPotionAt");
                gameState.appearance = jSONObject.optInt("appearance");
                gameState.stick = jSONObject.optInt("stick");
                gameState.ownedSticks = jSONObject.optInt("ownedSticks", 1);
                gameState.hat = jSONObject.optInt("hat");
                gameState.ownedHats = jSONObject.optInt("ownedHats", 1);
                gameState.ownedScenes = jSONObject.optInt("ownedScenes", i == 1 ? 7 : 1);
                gameState.healthConnected = jSONObject.optBoolean("healthConnected");
                gameState.healthBackground = jSONObject.optBoolean("healthBackground");
                gameState.lastHealthSync = jSONObject.optLong("lastHealthSync");
                gameState.lastSensor = jSONObject.optLong("lastSensor", -1L);
                gameState.lastSensorTimestamp = jSONObject.optLong("lastSensorTimestamp", -1L);
                gameState.lastBoot = jSONObject.optInt("lastBoot", -1);
                if (gameState.lastSensor < -1 || gameState.lastBoot < -1 || gameState.lastSensorTimestamp < -1) throw new JSONException("Invalid sensor baseline");
                String strOptString = jSONObject.optString("lastSensorDay");
                if (!strOptString.isEmpty()) {
                    gameState.lastSensorDay = LocalDate.parse(strOptString);
                }
                JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("history");
                if (jSONArrayOptJSONArray != null) {
                    for (int i3 = 0; i3 < jSONArrayOptJSONArray.length(); i3++) {
                        JSONObject jSONObject3 = jSONArrayOptJSONArray.getJSONObject(i3);
                        LocalDate recordDate = LocalDate.parse(jSONObject3.getString("date"));
                        if (!recordDate.isBefore(gameState.day) || gameState.history.containsKey(recordDate)) throw new JSONException("Duplicate or overlapping history date");
                        gameState.history.put(recordDate, new GameState.Day(jSONObject3.getInt("sensor"), jSONObject3.getInt("goal"), jSONObject3.optInt("settledBuddy"), jSONObject3.optInt("healthPenalty"), jSONObject3.optBoolean("goalRewarded"), i >= 4 ? jSONObject3.optInt("walkedBuddy", -1) : -1));
                    }
                }
                JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("memories");
                if (jSONArrayOptJSONArray2 != null) {
                    for (int i4 = 0; i4 < jSONArrayOptJSONArray2.length(); i4++) {
                        gameState.memories.add(jSONArrayOptJSONArray2.getString(i4));
                    }
                }
                if (gameState.name.trim().isEmpty() || gameState.name.length() > 20 || gameState.sensorSteps < 0 || gameState.sensorSteps > 200000 || gameState.steps() > 200000 || gameState.health < 0 || gameState.health > 100 || gameState.foodHealthToday < 0 || gameState.foodHealthToday > 6 || gameState.feedsToday < 0 || gameState.feedsToday > 3 || gameState.lastPotionAt < 0 || gameState.lastPotionAt > 9223372036249975807L || gameState.appearance < 0 || gameState.appearance > 2 || gameState.stick < 0 || gameState.stick > 3 || gameState.ownedSticks < 1 || gameState.ownedSticks > 15 || !gameState.ownsStick(gameState.stick) || gameState.hat < 0 || gameState.hat > 3 || gameState.ownedHats < 1 || gameState.ownedHats > 15 || gameState.ownedScenes < 1 || gameState.ownedScenes > 7 || !gameState.ownsHat(gameState.hat) || !gameState.ownsScene(gameState.theme) || gameState.leaves < 0 || gameState.rewardedBlocks < 0 || gameState.rewardedBlocks > 400 || gameState.careCount < 0 || gameState.history.size() > 36500) {
                    throw new IllegalStateException("Invalid Walking Buddy progress");
                }
                if (gameState.companionsAdopted < 0 || gameState.companionsAdopted == Integer.MAX_VALUE) {
                    throw new IllegalStateException("Invalid buddy lives");
                }
                for (int i5 = 0; i5 < GameState.IDS.length; i5++) {
                    if (gameState.buddyNames[i5].trim().isEmpty() || gameState.buddyNames[i5].length() > 20 || gameState.buddyHealth[i5] < 0 || gameState.buddyHealth[i5] > 100 || gameState.buddySteps[i5] < 0 || gameState.buddySteps[i5] > 7300200000L || gameState.buddyLives[i5] < 0 || gameState.buddyLives[i5] > gameState.companionsAdopted) {
                        throw new IllegalStateException("Invalid buddy progress");
                    }
                    for (int i6 = 0; i6 < i5; i6++) {
                        if (gameState.buddyLives[i5] > 0 && gameState.buddyLives[i5] == gameState.buddyLives[i6]) {
                            throw new IllegalStateException("Duplicate buddy life");
                        }
                    }
                }
                for (GameState.Day day : gameState.history.values()) {
                    if (day.sensor < 0 || day.sensor > 200000 || day.steps() > 200000 || day.settledBuddy < 0 || day.walkedBuddy < -1 || day.walkedBuddy >= GameState.IDS.length || day.healthPenalty < 0 || day.healthPenalty > 20 || day.goal < 1000 || day.goal > 50000) {
                        throw new IllegalStateException("Invalid walking history");
                    }
                }
            } catch (DateTimeParseException | JSONException e) {
                Log.e("WalkingBuddy", "Saved progress could not be read", e);
                throw new IllegalStateException("Saved progress could not be read", e);
            }
        }
        return gameState;
    }
}
