package com.walkingbuddy.app;

import android.app.*;
import android.content.*;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.*;
import android.view.*;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.text.NumberFormat;

/** Dependency-free device integration checks, isolated to the .debug app. */
public final class SmokeInstrumentation extends Instrumentation {
    private MainActivity activity;
    private int checks;
    @Override public void onCreate(Bundle args){super.onCreate(args);start();}
    @Override public void onStart(){
        Bundle result=new Bundle();
        try{
            check(getTargetContext().getPackageName().equals("com.walkingbuddy.app.debug"),
                    "Device checks target the debug app");
            StateStore store=StateStore.get(getTargetContext());
            android.content.SharedPreferences prefs=getTargetContext().getSharedPreferences("walking_buddy",Context.MODE_PRIVATE);
            prefs.edit().putString("previous_backup","old private progress").putString("unreadable_backup","damaged private progress").commit();
            runOnMainSync(store::reset);
            check(!prefs.contains("previous_backup")&&!prefs.contains("unreadable_backup"),"Reset deletes recovery copies");
            activity=(MainActivity)startActivitySync(new Intent(getTargetContext(),MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
            assertTag("starter_0");capture("01-adoption");tap("starter_2");tap("adopt_continue");assertTag("buddy_name");
            runOnMainSync(()->((EditText)find(activity.getWindow().getDecorView(),"buddy_name")).setText("Scout"));tap("setup_adopt");assertTag("setup_manual");tap("setup_manual");
            check(store.read().adopted,"Buddy adopted");check(store.read().buddy==2,"Selected fox adopted");check(store.read().name.equals("Scout"),"Nickname saved");
            tap("manual_steps");setActiveInput("6500");tapText("Save steps");
            check(store.read().manualSteps==6500,"Manual dialog saves totals");check(store.read().goalRewarded,"Goal reward credited");check(store.read().streak()==1,"Streak displayed");
            tap("care_feed");check(store.read().food==100,"Feeding restores food");check(store.read().careCount==1,"Care counted");
            SystemClock.sleep(2200);capture("02-today");tap("tab_1");assertTag("buddy_7");capture("03-buddies");tap("buddy_4");tapText("Close");
            tap("tab_2");assertTag("share_progress");capture("04-journal");tap("tab_3");assertTag("edit_goal");capture("05-settings");
            tap("edit_goal");setActiveInput("0");tapText("Save goal");check(store.read().goal==6000,"Invalid goal rejected");setActiveInput("8000");tapText("Save goal");check(store.read().goal==8000,"Goal edited");
            tap("reduce_motion");check(store.read().reduceMotion,"Reduced animation toggled");
            tap("privacy");check(node(getUiAutomation().getRootInActiveWindow(),false,"Read online")!=null,"Offline privacy policy includes online link");tapText("Close");
            tap("about");tapText("Got it");
            GameState s=store.read();String raw=StateStore.encode(s);GameState copy=StateStore.decode(raw);
            check(copy.steps()==6500&&copy.name.equals("Scout")&&copy.buddy==2,"Saved state round trip");
            relaunch();
            check(StateStore.get(getTargetContext()).read().steps()==6500,"Progress survives activity restart");assertTag("tab_0");
            checkBackupRecovery(store);
            checkJournalGoals(store);
            checkManualEntry(store);
            checkSettingsEditors(store);
            result.putString("stream","\nPASS: "+checks+" Walking Buddy integration checks. Screenshots in external files/qa.\n");result.putInt("checks",checks);finish(Activity.RESULT_OK,result);
        } catch (Throwable e) {
            StringWriter trace = new StringWriter();
            e.printStackTrace(new PrintWriter(trace));
            result.putString("stream", "\nFAIL after " + checks + " checks\n" + trace);
            finish(Activity.RESULT_CANCELED, result);
        }
    }
    private void checkSettingsEditors(StateStore store) throws Exception {
        GameState original = StateStore.decode(StateStore.encode(store.read()));
        try {
            tap("tab_3");
            tap("edit_goal");
            setActiveInput("9000");
            recreate();
            check(awaitText("9000") != null, "The goal draft survives activity recreation");
            assertTag("edit_goal");
            check(store.read().goal == original.goal && store.read().leaves == original.leaves,
                    "Restoring a goal draft leaves the saved goal and rewards alone");
            capture("10-restored-goal");
            tapText("Save goal");
            check(store.read().goal == 9000, "A restored goal can be saved explicitly");
            recreate();
            check(node(getUiAutomation().getRootInActiveWindow(), false, "Save goal") == null,
                    "A saved goal editor stays closed after recreation");

            tap("edit_goal");
            setActiveInput("0");
            tapText("Save goal");
            recreate();
            check(awaitText("0") != null, "An invalid goal draft survives activity recreation");
            tapText("Save goal");
            check(store.read().goal == 9000, "A restored invalid goal is still rejected");
            tapText("Cancel");
            recreate();
            check(node(getUiAutomation().getRootInActiveWindow(), false, "Save goal") == null,
                    "A canceled goal draft stays closed after recreation");

            tap("edit_name");
            setActiveInput("Willow");
            recreate();
            check(awaitText("Willow") != null, "The nickname draft survives activity recreation");
            assertTag("edit_name");
            check(store.read().name.equals(original.name), "Restoring a nickname draft keeps the saved name");
            capture("11-restored-nickname");
            tapText("Save name");
            check(store.read().name.equals("Willow"), "A restored nickname can be saved explicitly");
            recreate();
            check(node(getUiAutomation().getRootInActiveWindow(), false, "Save name") == null,
                    "A saved nickname editor stays closed after recreation");

            tap("edit_name");
            setActiveInput("");
            tapText("Save name");
            recreate();
            check(awaitText("Your buddy's nickname") != null, "The empty nickname editor reopens after recreation");
            AccessibilityNodeInfo input = node(getUiAutomation().getRootInActiveWindow(), true, null);
            check(input != null && input.refresh() && (input.getText() == null || input.getText().length() == 0),
                    "An empty nickname draft is not replaced with the saved name");
            tapText("Save name");
            check(store.read().name.equals("Willow"), "A restored empty nickname is still rejected");
            tapText("Cancel");
            recreate();
            check(node(getUiAutomation().getRootInActiveWindow(), false, "Save name") == null,
                    "A canceled nickname draft stays closed after recreation");
        } catch (Exception | AssertionError failure) {
            try { capture("12-settings-failure"); } catch (IOException | RuntimeException ignored) { }
            throw failure;
        } finally {
            AccessibilityNodeInfo cancel = node(getUiAutomation().getRootInActiveWindow(), false, "Cancel");
            if (cancel != null) {
                cancel.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                waitForIdleSync();
            }
            runOnMainSync(() -> store.replace(original));
            relaunch();
        }
    }
    private void checkManualEntry(StateStore store) throws Exception {
        GameState original = StateStore.decode(StateStore.encode(store.read()));
        try {
            runOnMainSync(() -> store.update(s -> {
                s.sensorSteps = 500;
                s.setManual(1000);
            }));
            tap("tab_0");
            tap("manual_steps");
            setActiveInput("2000");
            check(awaitText("Today's total: " + NumberFormat.getIntegerInstance().format(2500) + " steps") != null,
                    "Manual preview combines the draft with phone steps");
            // Simulate phone progress: the emulator has no hardware step counter.
            runOnMainSync(() -> {
                store.update(s -> s.sensorSteps = 800);
                activity.sendBroadcast(new Intent(StepService.UPDATE).setPackage(getTargetContext().getPackageName()));
            });
            waitForIdleSync();
            check(awaitText("Phone sensor: " + NumberFormat.getIntegerInstance().format(800) + " steps") != null,
                    "Open manual editor refreshes the phone count");
            check(awaitText("Today's total: " + NumberFormat.getIntegerInstance().format(2800) + " steps") != null,
                    "Manual preview follows automatic progress without changing the draft");
            int leaves = store.read().leaves;
            recreate();
            check(awaitText("2000") != null, "Activity recreation retains the unsaved manual draft");
            check(awaitText("Today's total: " + NumberFormat.getIntegerInstance().format(2800) + " steps") != null,
                    "Restored editor combines its draft with the latest phone count");
            check(store.read().manualSteps == 1000 && store.read().sensorSteps == 800 && store.read().leaves == leaves,
                    "Restoring an editor does not save its draft or award rewards");
            capture("07-manual-preview");
            setActiveInput("200000");
            tapText("Save steps");
            check(store.read().manualSteps == 1000 && store.read().sensorSteps == 800,
                    "Over-limit manual entry preserves both contributions");
            recreate();
            check(awaitText("200000") != null, "An invalid manual draft survives activity recreation");
            check(awaitText("Enter a whole number from 0 to " + NumberFormat.getIntegerInstance().format(199200)
                    + " manual steps.") != null, "Restored invalid draft still shows the current limit");
            setActiveInput("0");
            tapText("Save steps");
            check(store.read().steps() == 800 && store.read().manualSteps == 0,
                    "Clearing manual entry keeps the phone contribution");
            recreate();
            check(node(getUiAutomation().getRootInActiveWindow(), false, "Save steps") == null,
                    "A saved manual editor does not reopen after recreation");

            tap("manual_steps");
            setActiveInput("1500");
            LocalDate entryDay = store.read().day;
            runOnMainSync(() -> {
                store.update(s -> s.advance(entryDay.plusDays(1), System.currentTimeMillis()));
                activity.sendBroadcast(new Intent(StepService.UPDATE).setPackage(getTargetContext().getPackageName()));
            });
            waitForIdleSync();
            recreate();
            check(awaitText("1500") != null, "An overnight draft survives activity recreation");
            check(awaitText("The day changed. Cancel and reopen to enter today's steps.") != null,
                    "The old editor explains how to enter the new day's steps");
            AccessibilityNodeInfo save = awaitText("Save steps", false);
            check(save != null && !save.isEnabled(), "A changed day disables the old editor's save button");
            capture("09-overnight-draft");
            tapText("Cancel");
            check(store.read().steps() == 0 && store.read().history.get(entryDay).steps() == 800,
                    "An overnight draft cannot rewrite either day's progress");
            recreate();
            check(node(getUiAutomation().getRootInActiveWindow(), false, "Save steps") == null,
                    "A canceled manual draft does not reopen after recreation");
        } catch (Exception | AssertionError failure) {
            try { capture("08-manual-failure"); } catch (IOException | RuntimeException ignored) { }
            throw failure;
        } finally {
            AccessibilityNodeInfo cancel = node(getUiAutomation().getRootInActiveWindow(), false, "Cancel");
            if (cancel != null) {
                cancel.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                waitForIdleSync();
            }
            runOnMainSync(() -> store.replace(original));
            relaunch();
        }
    }
    private void checkJournalGoals(StateStore store) throws Exception {
        runOnMainSync(() -> store.update(s -> {
            s.history.put(s.day.minusDays(1), new GameState.Day(4500, 0, 4000));
            s.setGoal(8000);
            s.setManual(4500);
        }));
        tap("tab_2");
        View chart = find(activity.getWindow().getDecorView(), "week_chart");
        check(chart != null, "Weekly chart is present");
        String description = chart.getContentDescription().toString();
        NumberFormat numbers = NumberFormat.getIntegerInstance();
        String steps = numbers.format(4500) + " steps, goal ";
        check(description.contains(steps + numbers.format(4000) + ". Goal reached."),
                "Chart accessibility retains yesterday's successful goal");
        check(description.contains(steps + numbers.format(8000) + ". Goal not reached."),
                "Chart accessibility uses today's higher goal");
        check(description.contains("No record."), "Skipped dates have an accessibility label");
        capture("06-journal-goals");
    }
    private void checkBackupRecovery(StateStore store) throws Exception {
        String original = StateStore.encode(store.read());
        GameState incoming = new GameState(LocalDate.now(), System.currentTimeMillis());
        incoming.adopt(1, "Maple", System.currentTimeMillis());
        incoming.setManual(1234);
        incoming.tracking = true;
        incoming.lastSensor = 4000;
        incoming.lastSensorTimestamp = 2000;
        String backup = StateStore.encode(incoming);

        tap("tab_3");
        pickBackup("restore_backup", "invalid backup");
        tapText("Got it");
        check(store.read().steps() == 6500 && !store.hasPreviousProgress(), "Invalid backup keeps progress and recovery slot");
        pickBackup("restore_backup", backup);
        tapText("Cancel");
        check(store.read().steps() == 6500 && !store.hasPreviousProgress(), "Canceling file restore leaves progress alone");
        pickBackup("restore_backup", backup);
        tapText("Restore progress");
        GameState restored = store.read();
        check(restored.steps() == 1234 && restored.name.equals("Maple"), "Selected file restores the buddy and steps");
        check(!restored.tracking && restored.lastSensor == -1 && restored.lastSensorTimestamp == -1,
                "Restore pauses tracking and clears the previous sensor baseline");
        check(store.previousProgress().steps() == 6500, "Restore preserves the previous save");

        relaunch();
        tap("tab_3");
        tap("recover_previous");
        tapText("Cancel");
        check(store.read().steps() == 1234 && store.previousProgress().steps() == 6500,
                "Canceling recovery keeps both saves");
        tap("recover_previous");
        tapText("Recover progress");
        check(store.read().steps() == 6500 && store.read().name.equals("Scout"), "Recovery returns to the previous buddy");
        check(store.previousProgress().steps() == 1234, "Recovery retains the replaced save");

        runOnMainSync(store::reset);
        relaunch();
        pickBackup("setup_restore", original);
        tapText("Restore progress");
        assertTag("tab_0");
        check(store.read().steps() == 6500 && store.read().adopted, "Setup can restore an adventure before adopting a buddy");
    }
    private void pickBackup(String button, String contents) throws Exception {
        File file = File.createTempFile("walking-buddy-test-", ".json", getTargetContext().getCacheDir());
        try {
            try (OutputStream out = new FileOutputStream(file)) {
                out.write(contents.getBytes(StandardCharsets.UTF_8));
            }
            IntentFilter filter = new IntentFilter(Intent.ACTION_OPEN_DOCUMENT);
            filter.addCategory(Intent.CATEGORY_OPENABLE);
            filter.addDataType("application/json");
            Intent data = new Intent().setData(Uri.fromFile(file));
            ActivityMonitor picker = addMonitor(filter, new ActivityResult(Activity.RESULT_OK, data), true);
            try {
                tap(button);
                check(picker.getHits() == 1, "Opened the backup file picker from " + button);
            } finally {
                removeMonitor(picker);
            }
        } finally {
            file.delete();
        }
    }
    private void relaunch() {
        runOnMainSync(activity::finish);
        waitForIdleSync();
        activity = (MainActivity) startActivitySync(new Intent(getTargetContext(), MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        waitForIdleSync();
    }
    private void recreate() {
        MainActivity previous = activity;
        ActivityMonitor monitor = addMonitor(MainActivity.class.getName(), null, false);
        try {
            runOnMainSync(previous::recreate);
            Activity next = waitForMonitorWithTimeout(monitor, 5000);
            check(next instanceof MainActivity && next != previous, "Android recreates the activity");
            activity = (MainActivity) next;
            waitForIdleSync();
        } finally {
            removeMonitor(monitor);
        }
    }
    private void check(boolean condition,String label){if(!condition)throw new AssertionError(label);checks++;}
    private View find(View view,String tag){if(tag.equals(view.getTag()))return view;if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){View found=find(group.getChildAt(i),tag);if(found!=null)return found;}}return null;}
    private void assertTag(String tag){check(find(activity.getWindow().getDecorView(),tag)!=null,"View present: "+tag);}
    private void tap(String tag){runOnMainSync(()->{View v=find(activity.getWindow().getDecorView(),tag);if(v==null)throw new AssertionError("Missing "+tag);v.performClick();});waitForIdleSync();SystemClock.sleep(180);}
    private AccessibilityNodeInfo node(AccessibilityNodeInfo root,boolean editable,String text){
        if(root==null)return null;if(editable&&root.isEditable())return root;if(!editable&&root.getText()!=null&&root.getText().toString().equalsIgnoreCase(text))return root;
        for(int i=0;i<root.getChildCount();i++){AccessibilityNodeInfo n=node(root.getChild(i),editable,text);if(n!=null)return n;}return null;
    }
    private AccessibilityNodeInfo awaitText(String text) {
        return awaitText(text, null);
    }
    private AccessibilityNodeInfo awaitText(String text, Boolean enabled) {
        // Broadcast delivery and accessibility-tree updates can arrive after the main loop first idles.
        long deadline = SystemClock.uptimeMillis() + 4000;
        do {
            AccessibilityNodeInfo found = node(getUiAutomation().getRootInActiveWindow(), false, text);
            if (found != null && found.refresh() && (enabled == null || found.isEnabled() == enabled)) return found;
            SystemClock.sleep(50);
            waitForIdleSync();
        } while (SystemClock.uptimeMillis() < deadline);
        return null;
    }
    private void setActiveInput(String value){
        AccessibilityNodeInfo field=node(getUiAutomation().getRootInActiveWindow(),true,null);if(field==null)throw new AssertionError("No active edit field");
        Bundle args=new Bundle();args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,value);check(field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,args),"Input edited");waitForIdleSync();
    }
    private void tapText(String text){AccessibilityNodeInfo n=node(getUiAutomation().getRootInActiveWindow(),false,text);if(n==null)throw new AssertionError("No active button "+text);check(n.performAction(AccessibilityNodeInfo.ACTION_CLICK),"Clicked "+text);waitForIdleSync();SystemClock.sleep(250);}
    private void capture(String name)throws IOException{
        SystemClock.sleep(250);Bitmap bitmap=getUiAutomation().takeScreenshot();File dir=new File(getTargetContext().getExternalFilesDir(null),"qa");dir.mkdirs();try(OutputStream out=new FileOutputStream(new File(dir,name+".png"))){bitmap.compress(Bitmap.CompressFormat.PNG,100,out);}bitmap.recycle();
    }
}
