package ro.whistlab.nameprobe;

import android.app.*;
import android.content.*;
import android.os.*;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.ArrayDeque;
import java.util.function.Predicate;

public final class NameProbe extends Instrumentation {
    private Bundle args;
    @Override public void onCreate(Bundle input) {
        super.onCreate(input);
        args = new Bundle(input);
        start();
    }
    @Override public void onStart() {
        Bundle report = new Bundle();
        try {
            Context target = getTargetContext();
            String profile = args.getString("profile");
            check(profile != null && profile.matches("[1-9][0-9]*")
                && target.getApplicationInfo().dataDir.equals("/data/user/" + profile + "/ro.whistlab.app"), "Disposable user required");
            String language = args.getString("language");
            check("EN".equals(language) || "RO".equals(language), "Unsupported locale");
            String prefix = "RO".equals(language) ? "Numele tău: " : "Your name: ";
            UiAutomation ui = getUiAutomation();
            startActivitySync(new Intent().setClassName("ro.whistlab.app", "ro.whistlab.app.MainActivity")
                .putExtra("debug_language", language).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            check(await(ui, n -> string(n.getContentDescription()).startsWith(prefix)).performAction(
                    AccessibilityNodeInfo.ACTION_CLICK), "Profile action unavailable");
            String ten = new String(new int[]{0x1F600,0x1F601,0x1F602,0x1F603,0x1F604,0x1F605,0x1F606,0x1F608,0x1F609,0x1F60A},0,10);
            String eleventh = new String(Character.toChars(0x1F60B));
            var edit = await(ui, NameProbe::field);
            var text = new Bundle();
            text.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE,ten);
            check(edit.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT,text), "Native input unavailable");
            edit=await(ui,n -> field(n) && ten.equals(string(n.getText())));
            check(edit.isFocused() || edit.performAction(AccessibilityNodeInfo.ACTION_FOCUS), "Editor focus unavailable");

            ClipboardManager clipboard=target.getSystemService(ClipboardManager.class);
            runOnMainSync(() -> clipboard.setPrimaryClip(ClipData.newPlainText("Whist acceptance",eleventh)));
            select(ui,await(ui,NameProbe::field),ten.length(),ten.length());
            check(await(ui,NameProbe::field).performAction(AccessibilityNodeInfo.ACTION_PASTE), "Native paste unavailable");
            var overflow=await(ui,n -> field(n) && ten.equals(string(n.getText())));
            check(overflow.isFocused() && overflow.getTextSelectionStart()==ten.length()
                && overflow.getTextSelectionEnd()==ten.length(), "Overflow displaced focus or selection");

            runOnMainSync(() -> clipboard.setPrimaryClip(ClipData.newPlainText("Whist acceptance",ten)));
            select(ui,await(ui,NameProbe::field),0,ten.length());
            check(await(ui,NameProbe::field).performAction(AccessibilityNodeInfo.ACTION_PASTE), "Replacement paste unavailable");
            check(await(ui,n -> field(n) && ten.equals(string(n.getText()))).isFocused(), "Replacement displaced focus");
            check(await(ui,n -> "android:id/button1".equals(n.getViewIdResourceName())).performAction(
                AccessibilityNodeInfo.ACTION_CLICK), "Save action unavailable");
            await(ui,n -> (prefix+ten).equals(string(n.getContentDescription())));
            runOnMainSync(clipboard::clearPrimaryClip);
            report.putString("name",ten);
            report.putString("language",language);
            report.putInt("acceptedCodePoints",ten.codePointCount(0,ten.length()));
            report.putString("selectionAndFocus","PASS");
            finish(Activity.RESULT_OK, report);
        } catch(Throwable failure) {
            report.putString("error",failure.toString());
            finish(Activity.RESULT_CANCELED, report);
        }
    }

    private static void select(UiAutomation ui,AccessibilityNodeInfo node,int start,int end) {
        if(node.getTextSelectionStart()==start && node.getTextSelectionEnd()==end) return;
        Bundle range=new Bundle();
        range.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_START_INT,start);
        range.putInt(AccessibilityNodeInfo.ACTION_ARGUMENT_SELECTION_END_INT,end);
        if(!node.performAction(AccessibilityNodeInfo.ACTION_SET_SELECTION,range)) {
            int key=start==end ? android.view.KeyEvent.KEYCODE_MOVE_END : android.view.KeyEvent.KEYCODE_A;
            int meta=start==end ? 0 : android.view.KeyEvent.META_CTRL_ON;
            long time=SystemClock.uptimeMillis();
            check(ui.injectInputEvent(new android.view.KeyEvent(time,time,android.view.KeyEvent.ACTION_DOWN,key,0,meta),true),
                    "Keyboard selection unavailable");
            ui.injectInputEvent(new android.view.KeyEvent(time,time,android.view.KeyEvent.ACTION_UP,key,0,meta),true);
        }
        await(ui,n -> field(n) && n.getTextSelectionStart()==start && n.getTextSelectionEnd()==end);
    }
    private static AccessibilityNodeInfo await(UiAutomation ui,Predicate<AccessibilityNodeInfo> wanted) {
        long end=SystemClock.elapsedRealtime()+12000;
        do {
            var root=ui.getRootInActiveWindow();
            if(root!=null) {
                var nodes=new ArrayDeque<AccessibilityNodeInfo>();
                nodes.add(root);
                while(!nodes.isEmpty()) {
                    var node=nodes.remove();
                    if(wanted.test(node)) return node;
                    for(int i=0;i<node.getChildCount();i++) {
                        var child=node.getChild(i);
                        if(child!=null) nodes.add(child);
                    }
                }
            }
            SystemClock.sleep(120);
        } while(SystemClock.elapsedRealtime()<end);
        throw new IllegalStateException("Expected accessible native state was not observed");
    }
    private static boolean field(AccessibilityNodeInfo n){ return "android.widget.EditText".equals(string(n.getClassName())); }
    private static String string(CharSequence value){ return value==null ? "" : value.toString(); }
    private static void check(boolean valid,String message){ if(!valid) throw new IllegalStateException(message); }
}
