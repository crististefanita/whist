package ro.whistlab.qualification;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.text.Layout;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import org.json.JSONObject;

public final class ControlledProbe extends Instrumentation {
    private static final String APP = "ro.whistlab.app";
    private Bundle args;
    private ClassLoader app;
    private final JSONObject evidence = new JSONObject();

    @Override public void onCreate(Bundle parameters) {
        super.onCreate(parameters);
        args = parameters;
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Context target = getTargetContext();
            check(APP.equals(target.getPackageName()), "TARGET_PACKAGE");
            check(android.os.Process.myUid() >= 100000, "DISPOSABLE_PROFILE_REQUIRED");
            app = target.getClassLoader();
            if ("seed-score".equals(args.getString("mode"))) {
                seedScore(target);
            } else if ("verify-notice".equals(args.getString("mode"))) {
                verifyNotice(target);
            } else if ("redraw".equals(args.getString("mode"))) {
                observeRedraw();
            } else {
                throw new IllegalArgumentException("Expected seed-score or redraw");
            }
            evidence.put("result", "PASS");
            result.putString("stream", "\n" + evidence + "\n");
            finish(Activity.RESULT_OK, result);
        } catch (Throwable failure) {
            result.putString("stream", "\n" + android.util.Log.getStackTraceString(failure) + "\n");
            finish(Activity.RESULT_CANCELED, result);
        }
    }

    private Object fixture(boolean finishHand) throws Exception {
        Class<?> gameType = type("ro.whistlab.core.session.GameSession");
        Class<?> configType = type("ro.whistlab.core.config.GameConfig");
        Class<?> rulesType = type("ro.whistlab.core.rules.GameRules");
        Class<?> cardType = type("ro.whistlab.core.model.Card");
        Class<?> suitType = type("ro.whistlab.core.model.Suit");
        Class<?> trumpType = type("ro.whistlab.core.model.Trump");
        Class<?> modeType = type("ro.whistlab.core.rules.GameMode");
        Object config = configType.getMethod("defaults", long.class).invoke(null, 2718L);
        Object game = gameType.getMethod("newGame", configType).invoke(null, config);
        do {
            Object state = call(game, "snapshot");
            String phase = call(state, "phase").toString();
            if ("SCORE".equals(phase) && finishHand || "PLAYING".equals(phase) && !finishHand) return game;
            List<?> players = (List<?>) call(state, "players");
            if ("BIDDING".equals(phase)) {
                int seat = (Integer) call(state, "biddingSeat");
                List<?> legal = (List<?>) rulesType.getMethod("allowedBids", int.class, int.class, boolean.class)
                        .invoke(null, call(state, "handSize"), call(state, "bidTotal"),
                                (Integer) call(state, "bidsSubmitted") == players.size() - 1);
                gameType.getMethod("submitBid", int.class, int.class).invoke(game, seat, legal.get(0));
            } else if ("PLAYING".equals(phase)) {
                int seat = (Integer) call(state, "currentSeat");
                List<?> trick = (List<?>) call(state, "currentTrick");
                Object led = trick.isEmpty() ? null : call(call(trick.get(0), "card"), "suit");
                List<?> legal = (List<?>) rulesType.getMethod("legalCards", List.class, suitType, trumpType, modeType)
                        .invoke(null, call(players.get(seat), "hand"), led, call(state, "trump"), call(state, "mode"));
                gameType.getMethod("playCard", int.class, cardType).invoke(game, seat, legal.get(0));
            } else {
                throw new IllegalStateException("Unexpected game phase " + phase);
            }
        } while (true);
    }

    private void seedScore(Context context) throws Exception {
        Object game = fixture(true);
        type("ro.whistlab.app.persistence.GameSessionStore")
                .getMethod("save", Context.class, game.getClass(), boolean.class, String.class)
                .invoke(null, context, game, false, "controlled-native-achievement-2718");
        Class<?> storageType = type("ro.whistlab.app.achievements.AndroidWhistAchievementStorage");
        Object storage = storageType.getConstructor(Context.class).newInstance(context);
        String json = "{\"version\":2,\"progress\":{\"first_exact\":1},\"processedMatches\":[],"
                + "\"processedHands\":[],\"pendingNotifications\":[\"first_exact\"]}";
        storageType.getMethod("write", String.class).invoke(storage, json);
        check(json.equals(call(storage, "read")), "FIXTURE_WRITE");
        evidence.put("fixture", "SCORE");
        evidence.put("hand", call(call(game, "snapshot"), "handNumber"));
        evidence.put("queuedObjective", "first_exact");
    }

    private void verifyNotice(Context context) throws Exception {
        Class<?> storageType = type("ro.whistlab.app.achievements.AndroidWhistAchievementStorage");
        Object storage = storageType.getConstructor(Context.class).newInstance(context);
        JSONObject progress = new JSONObject((String) call(storage, "read"));
        check(progress.getJSONObject("progress").getInt("first_exact") == 1, "ACKNOWLEDGEMENT_CHANGED_PROGRESS");
        check(progress.getJSONArray("pendingNotifications").length() == 0, "ACKNOWLEDGEMENT_DID_NOT_EMPTY_QUEUE");
        evidence.put("progress", progress.getJSONObject("progress"));
        evidence.put("pendingNotifications", progress.getJSONArray("pendingNotifications"));
    }

    private void observeRedraw() throws Exception {
        Object state = call(fixture(false), "snapshot");
        Class<?> activityType = type("ro.whistlab.app.MainActivity");
        Activity activity = startActivitySync(new Intent(getTargetContext(), activityType)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        check(activity.getResources().getConfiguration().fontScale >= 1.29f, "NATIVE_FONT_SCALE");
        Object screen = field(activity, "gameScreen");
        Object copy = field(activity, "copy");
        Method menu = activityType.getDeclaredMethod("gameMenuActions");
        menu.setAccessible(true);
        AtomicInteger oldStarts = new AtomicInteger();
        AtomicInteger newStarts = new AtomicInteger();
        AtomicReference<Object> oldObservation = new AtomicReference<>();
        AtomicReference<View> newTable = new AtomicReference<>();
        Class<?> actionsType = type("ro.whistlab.app.screens.GameScreen$MenuActions");
        Method playing = screen.getClass().getMethod("playing", copy.getClass(), state.getClass(), List.class,
                boolean.class, boolean.class, LongSupplier.class, Runnable.class, Consumer.class, actionsType);
        onUi(() -> {
            Object actions = menu.invoke(activity);
            LongSupplier oldStart = () -> { oldStarts.incrementAndGet(); return 0L; };
            LongSupplier newStart = () -> { newStarts.incrementAndGet(); return 0L; };
            playing.invoke(screen, copy, state, Collections.emptyList(), true, false,
                    oldStart, (Runnable) () -> {}, (Consumer<Object>) ignored -> {}, actions);
            View oldTable = (View) field(screen, "currentTable");
            oldObservation.set(field(screen, "observation"));
            ViewTreeObserver.OnPreDrawListener stale = capturedDraw(field(screen, "cancelFirstDraw"));
            playing.invoke(screen, copy, state, Collections.emptyList(), true, false,
                    newStart, (Runnable) () -> {}, (Consumer<Object>) ignored -> {}, actions);
            newTable.set((View) field(screen, "currentTable"));
            check(oldTable != newTable.get(), "DISTINCT_TABLE_OWNERS");
            stale.onPreDraw();
            check(oldStarts.get() == 0 && newStarts.get() == 0, "STALE_CALLBACK_STARTED_COLLECTION");
        });
        waitForIdleSync();
        onUi(() -> {
            check(newTable.get().isAttachedToWindow() && newTable.get().isShown(), "REPLACEMENT_NOT_MOUNTED");
            check(newStarts.get() == 1 && oldStarts.get() == 0, "REPLACEMENT_DRAW_COUNT");
            try {
                call(oldObservation.get(), "capture");
                throw new AssertionError("OLD_OBSERVATION_STILL_READABLE");
            } catch (InvocationTargetException failure) {
                check("STALE_RENDER_OWNER".equals(failure.getCause().getMessage()), "WRONG_STALE_REJECTION");
            }
            Object surface = call(screen, "observeTable");
            List<?> regions = (List<?>) call(surface, "regions");
            check(regions.size() >= 6, "MOUNTED_BINDINGS");
            List<Object> labels = new ArrayList<>();
            for (String id : new String[]{"game-title", "game-progress", "game-bid-summary", "trump-heading", "trump-value"}) {
                View bound = activity.getWindow().getDecorView().findViewWithTag(id);
                check(bound instanceof TextView, "MISSING_NATIVE_TEXT " + id);
                TextView text = (TextView) bound;
                Layout layout = text.getLayout();
                Rect visible = new Rect();
                check(layout != null && fontFits(text, layout) && text.getGlobalVisibleRect(visible)
                        && visible.width() == text.getWidth() && visible.height() == text.getHeight(), "NATIVE_FONT_CLIP " + id);
                labels.add(new JSONObject().put("tag", id).put("text", text.getText().toString())
                        .put("bounds", visible.flattenToString()).put("lineCount", layout.getLineCount()));
            }
            evidence.put("fontScale", activity.getResources().getConfiguration().fontScale);
            evidence.put("regionCount", regions.size());
            evidence.put("owner", call(surface, "owner"));
            evidence.put("staleCallbackStarts", oldStarts.get());
            evidence.put("replacementStarts", newStarts.get());
            evidence.put("labels", new org.json.JSONArray(labels));
        });
        onUi(activity::finish);
    }

    private static boolean fontFits(TextView text, Layout layout) {
        if (layout.getLineCount() == 0 || text.length() == 0
                || layout.getHeight() > text.getHeight() - text.getCompoundPaddingTop() - text.getCompoundPaddingBottom()) return false;
        int available = text.getWidth() - text.getCompoundPaddingLeft() - text.getCompoundPaddingRight();
        for (int line = 0; line < layout.getLineCount(); line++) {
            if (layout.getEllipsisCount(line) != 0 || layout.getLineWidth(line) > available + 0.5f) return false;
        }
        return layout.getLineEnd(layout.getLineCount() - 1) == text.length();
    }

    private static ViewTreeObserver.OnPreDrawListener capturedDraw(Object runnable) throws Exception {
        for (Field field : runnable.getClass().getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(runnable);
            if (value instanceof ViewTreeObserver.OnPreDrawListener)
                return (ViewTreeObserver.OnPreDrawListener) value;
        }
        throw new IllegalStateException("NO_NATIVE_DRAW_LISTENER");
    }

    private Class<?> type(String name) throws Exception { return Class.forName(name, true, app); }

    private static Object call(Object object, String method) throws Exception {
        return object.getClass().getMethod(method).invoke(object);
    }

    private static Object field(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    private interface UiCheck { void run() throws Exception; }

    private void onUi(UiCheck check) throws Exception {
        AtomicReference<Throwable> failure = new AtomicReference<>();
        runOnMainSync(() -> {
            try { check.run(); } catch (Throwable error) { failure.set(error); }
        });
        if (failure.get() != null) throw new Exception(failure.get());
    }

    private static void check(boolean passed, String issue) {
        if (!passed) throw new AssertionError(issue);
    }
}