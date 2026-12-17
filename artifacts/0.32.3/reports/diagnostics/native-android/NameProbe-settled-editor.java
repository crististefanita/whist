package ro.whistlab.nameprobe;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Instrumentation;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class NameProbe extends Instrumentation {
    private Bundle args;
    @Override public void onCreate(Bundle input) {
        super.onCreate(input);
        args=new Bundle(input);
        start();
    }
    @Override public void onStart() {
        Bundle report=new Bundle();
        try {
            Context target=getTargetContext();
            String profile=args.getString("profile");
            require(profile!=null && profile.matches("[1-9][0-9]*")
                && target.getApplicationInfo().dataDir.equals("/data/user/"+profile+"/ro.whistlab.app"),"Disposable profile required");
            String language=args.getString("language");
            require("EN".equals(language)||"RO".equals(language),"Unsupported language");
            Intent intent=new Intent().setClassName("ro.whistlab.app","ro.whistlab.app.MainActivity")
                .putExtra("debug_language",language).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            Activity activity=startActivitySync(intent);
            String ten=new String(new int[]{0x10400,0x10401,0x10402,0x10403,0x10404,0x10405,0x10406,0x10407,0x10408,0x10409},0,10);
            String extra=new String(Character.toChars(0x1040A));
            AtomicReference<Throwable> failure=new AtomicReference<>();
            AtomicReference<Editor> editor=new AtomicReference<>();
            runOnMainSync(()->{
                try { editor.set(openEditor(activity)); }
                catch(Throwable error){ failure.set(error); }
            });
            if(failure.get()!=null) throw failure.get();
            waitForIdleSync();
            runOnMainSync(()->{
                try { verifyEditor(activity,editor.get(),ten,extra); }
                catch(Throwable error){ failure.set(error); }
            });
            if(failure.get()!=null) throw failure.get();
            report.putString("scope","installed PlayerSettingsDialog, input connection, paste, selection, focus and production save");
            report.putString("language",language);
            report.putInt("acceptedCodePoints",ten.codePointCount(0,ten.length()));
            report.putString("selectionAndFocus","PASS");
            finish(Activity.RESULT_OK,report);
        } catch(Throwable failure) {
            report.putString("error",failure.toString());
            finish(Activity.RESULT_CANCELED,report);
        }
    }

    private static final class Editor {
        final AlertDialog dialog;
        final Object preferences;
        Editor(AlertDialog dialog,Object preferences){this.dialog=dialog;this.preferences=preferences;}
    }

    private static Editor openEditor(Activity activity) throws Exception {
        ClassLoader loader=activity.getClassLoader();
        Class<?> dialogType=loader.loadClass("ro.whistlab.app.profile.PlayerSettingsDialog");
        Class<?> editType=loader.loadClass("ro.whistlab.app.profile.PlayerProfileEdit");
        Field copyField=activity.getClass().getDeclaredField("copy");
        Field prefsField=activity.getClass().getDeclaredField("playerPreferences");
        copyField.setAccessible(true);
        prefsField.setAccessible(true);
        Object copy=copyField.get(activity),prefs=prefsField.get(activity);
        Method afterSave=activity.getClass().getDeclaredMethod("afterProfileSave");
        afterSave.setAccessible(true);
        Object edit=editType.getConstructor(prefs.getClass(),Supplier.class,Runnable.class)
            .newInstance(prefs,(Supplier<Object>)()->null,(Runnable)()->invoke(afterSave,activity));
        String current=(String)editType.getMethod("currentName").invoke(edit);
        Method save=editType.getMethod("save",String.class);
        Consumer<String> callback=value->invoke(save,edit,value);
        AlertDialog dialog=(AlertDialog)dialogType.getMethod("show",Context.class,copy.getClass(),String.class,Consumer.class)
            .invoke(null,activity,copy,current,callback);
        return new Editor(dialog,prefs);
    }

    private static void verifyEditor(Activity activity,Editor editor,String ten,String extra) throws Exception {
        AlertDialog dialog=editor.dialog;
        Object prefs=editor.preferences;
        EditText input=dialog.getWindow().getDecorView().findViewWithTag("player-name");
        require(input!=null && input.requestFocus(),"Native editor did not take focus");
        ClipboardManager clipboard=activity.getSystemService(ClipboardManager.class);
        try {
            input.setText("");
            require(input.onCreateInputConnection(new EditorInfo()).commitText(ten,1),"IME input connection rejected text");
            require(ten.contentEquals(input.getText()),"Ten supplementary characters changed during typing");
            input.setSelection(ten.length());
            clipboard.setPrimaryClip(ClipData.newPlainText("Whist acceptance",extra));
            require(input.onTextContextMenuItem(android.R.id.paste),"Native paste did not dispatch");
            require(ten.contentEquals(input.getText()) && input.getSelectionStart()==ten.length()
                && input.getSelectionEnd()==ten.length() && input.hasFocus(),"Eleventh character, selection or focus changed");
            input.setSelection(0,ten.length());
            clipboard.setPrimaryClip(ClipData.newPlainText("Whist acceptance",ten));
            require(input.onTextContextMenuItem(android.R.id.paste) && ten.contentEquals(input.getText()) && input.hasFocus(),
                "Replacing a selection changed the name or focus");
            require(dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick(),"Production save did not dispatch");
            require(ten.equals(prefs.getClass().getMethod("name").invoke(prefs)),"Name was not stored by the production callback: "+input.getError());
        } finally {
            clipboard.clearPrimaryClip();
            if(dialog.isShowing()) dialog.dismiss();
        }
    }

    private static void invoke(Method method,Object object,Object... arguments){
        try { method.invoke(object,arguments); }
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }
    private static void require(boolean valid,String message){if(!valid) throw new IllegalStateException(message);}
}
