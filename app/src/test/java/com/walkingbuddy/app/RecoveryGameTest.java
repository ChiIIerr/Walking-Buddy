package com.walkingbuddy.app;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;

public class RecoveryGameTest {
    static final LocalDate DAY = LocalDate.of(2026,12,19);
    private GameState buddy() {
        GameState s = new GameState(DAY, 1);
        s.adopt(0,"Milo",1);
        s.tracking = true;
        return s;
    }
    @Test public void sensorRejectsOldPausedAndDuplicateSamples() {
        GameState s = buddy();
        s.sensor(100,1,DAY,1000);
        s.sensor(500,1,DAY,2000);
        s.sensor(700,1,DAY.minusDays(1),3000);
        s.sensor(900,1,DAY,1500);
        s.sensor(900,1,DAY,2000);
        s.sensor(600,1,DAY,3000);
        assertEquals(500,s.steps());
        assertEquals(500,s.buddySteps[0]);
        s.tracking = false;
        s.sensor(1000,1,DAY,4000);
        assertEquals(500,s.steps()); assertEquals(600,s.lastSensor);
    }
    @Test public void rebootAndHealthImportDoNotDoubleCount() {
        GameState s = buddy();
        s.sensor(500,1,DAY,1000);
        s.sensor(800,1,DAY,2000);
        s.sensor(20,2,DAY,50);
        s.sensor(70,2,DAY,100);
        assertEquals(350,s.steps());
        s.syncSteps(DAY,2715,1000);
        assertEquals(2715,s.steps()); assertEquals(2715,s.buddySteps[0]);
        s.syncSteps(DAY,2000,2000);
        assertEquals(2715,s.steps());
    }
    @Test public void lateHealthImportUsesHistoricalGoalAndOriginalBuddy() {
        GameState s = buddy();
        s.goal=1000;
        s.syncSteps(DAY,900,1);
        s.advance(DAY.plusDays(1),2);
        s.choose(1);
        s.goal=6000;
        s.syncSteps(DAY,1100,3);
        assertEquals(1100,s.history.get(DAY).steps());
        assertEquals(1000,s.history.get(DAY).goal);
        assertEquals(1100,s.buddySteps[0]); assertEquals(0,s.buddySteps[1]);
    }
    @Test public void journalUsesEachDaysGoalAndBlankDays() {
        GameState s=buddy();s.goal=2000;
        s.history.put(DAY.minusDays(2),new GameState.Day(3000,2500));
        s.history.put(DAY.minusDays(1),new GameState.Day(3000,5000));
        WeekProgress week=new WeekProgress(s);
        assertNull(week.days.get(0).progress);
        assertTrue(week.days.get(4).progress.hit());assertFalse(week.days.get(5).progress.hit());
        assertEquals(6000,week.totalSteps);assertEquals(5000,week.scaleMax);
    }
    @Test public void progressionAndCosmeticsAreRetained() {
        GameState s=buddy();s.syncSteps(DAY,22000,1);
        assertEquals(3,s.levelOf(0));assertEquals(2000,s.levelProgress(0));
        assertTrue(s.unlocked(4));s.leaves=50;
        assertTrue(s.cosmetic(GameState.Cosmetic.HAT,1).contains("equipped"));
        s.choose(1);assertEquals(0,s.buddySteps[1]);assertEquals(22000,s.buddySteps[0]);
        s.choose(0);assertEquals("Milo",s.name);
    }
    @Test public void feedingWidgetReflectsLimits() {
        GameState s=buddy();assertTrue(WidgetPresentation.canFeed(s));
        s.health=100;assertEquals("Full",WidgetPresentation.feedLabel(s));
        s.health=90;s.feedsToday=3;assertFalse(WidgetPresentation.canFeed(s));
        assertEquals("Fed",WidgetPresentation.feedLabel(s));s.feedsToday=0;s.leaves=0;
        assertEquals("No leaves",WidgetPresentation.feedLabel(s));s.health=0;assertEquals("Revive",WidgetPresentation.feedLabel(s));
    }
    @Test public void v4BackupPreservesBuddyAndHistory() {
        GameState s=buddy();s.syncSteps(DAY,21000,1);
        s.leaves=50;s.cosmetic(GameState.Cosmetic.HAT,1);
        s.advance(DAY.plusDays(1),2);s.choose(1);s.goal=8000;
        s.syncSteps(DAY.plusDays(1),2715,3);
        GameState restored=StateStore.decode(StateStore.encode(s));
        assertEquals(1,restored.buddy);assertEquals(2715,restored.steps());
        assertEquals(21000,restored.buddySteps[0]);
        assertEquals(2715,restored.buddySteps[1]);
        assertEquals(6000,restored.history.get(DAY).goal);
        assertEquals(8000,restored.goal);
        assertEquals(3,restored.levelOf(0));assertEquals("Milo",restored.nameOf(0));
    }
    @Test public void widgetScenesHaveStableLayoutSpecificComposition() {
        for(int type=0;type<3;type++) {
            int[] dims=WidgetPresentation.artSize(type);
            assertTrue(dims[0]>=240 && dims[0]<=640);
            assertTrue(dims[1]>=240 && dims[1]<=640);
            double ratio=(double)dims[0]/dims[1];
            assertTrue("No panoramic strips or extreme portrait crops",ratio>=0.75 && ratio<=1.8);
        }
        // Reproduce a portrait 2x2 whose legacy Android options may report
        // a much smaller landscape min-height. Artwork must not use those
        // unrelated measurements, which previously yielded a ~5:1 image.
        assertArrayEquals(new int[]{480,300},WidgetPresentation.artSize(WidgetPresentation.SQUARE));
        assertEquals(1.6,(double)WidgetPresentation.artSize(WidgetPresentation.SQUARE)[0]
                / WidgetPresentation.artSize(WidgetPresentation.SQUARE)[1],0.001);
        assertEquals(45,WidgetPresentation.goalPercent(2715,6000));
        assertEquals(100,WidgetPresentation.goalPercent(9000,6000));
    }
}
