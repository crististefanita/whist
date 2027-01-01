package ro.whistlab.app.screens;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.Test;
import ro.cardtable.ui.screens.GameTitleBar;
import ro.whistlab.app.animation.CollectionFixtures;
import ro.whistlab.app.bidding.HumanBidSelection;
import ro.whistlab.app.lifecycle.AiTurnCoordinator;
import ro.whistlab.app.lifecycle.AiTurnRequest;
import ro.whistlab.app.lifecycle.AutoGameHand;
import ro.whistlab.app.lifecycle.CompletedTrickPause;
import ro.whistlab.app.localization.WhistUiText;
import ro.whistlab.app.presentation.PresentationRefresh;
import ro.whistlab.app.screens.GameScreen.AutoGameHeaderContent;
import ro.whistlab.core.config.AiDifficulty;
import ro.whistlab.core.config.GameConfig;
import ro.whistlab.core.model.Card;
import ro.whistlab.core.model.Suit;
import ro.whistlab.core.model.Trump;
import ro.whistlab.core.rules.GameMode;
import ro.whistlab.core.rules.GameRules;
import ro.whistlab.core.rules.HowToPlay;
import ro.whistlab.core.session.GamePhase;
import ro.whistlab.core.session.GameSession;
import static atf.gradle.audit.assertions.GradleAssertions.*;

/** The opt-in control follows the Rentz header pattern and only exists during an active hand. */
public final class AutoGameHeaderComponentTest extends atf.gradle.audit.GradleAuditedTest {
    @Test public void staleFirstDrawCannotConsumeTheReplacementCallback() {
        var mounted = new java.util.concurrent.atomic.AtomicReference<>("old table");
        var actions = new java.util.ArrayList<String>();
        var old = new GameScreen.CollectionBinding(() -> mounted.get().equals("old table"), () -> actions.add("old"),
                () -> { }, listener -> { }, listener -> { });
        var replacement = new GameScreen.CollectionBinding(() -> mounted.get().equals("replacement"),
                () -> actions.add("replacement"), () -> { }, listener -> { }, listener -> { });
        atf.gradle.audit.GradleInputs.fixture("Retained pre-draw callback delivered after table replacement",
                "initialOwner", mounted.get(), "replacement", "replacement");
        mounted.set("replacement");
        assertTrue("An obsolete draw does not block the frame", old.onPreDraw());
        assertTrue("Obsolete draw never enters the block that unregisters and starts collection", actions.isEmpty());
        assertTrue("The replacement callback still draws", replacement.onPreDraw());
        replacement.onPreDraw();
        assertEquals("Only the replacement starts collection and runs once", java.util.List.of("replacement"), actions);
    }

    @Test public void detachingTheCollectionTablePreservesItsBudgetUntilTheReplacementDraws() {
        for (boolean drewBeforeDetach : List.of(false, true)) {
            var scenario = new CollectionDetachScenario();
            var savedGame = scenario.game.saveState();
            var previous = scenario.mount();
            if (drewBeforeDetach) previous.onPreDraw();
            scenario.now = 400;
            long remaining = drewBeforeDetach ? 1100 : 1500;
            atf.gradle.audit.GradleInputs.fixture("Completed five-seat trick, native listener callbacks on controlled owner time",
                    "game", savedGame, "drew before detach", drewBeforeDetach, "detach uptime", scenario.now,
                    "remaining time", remaining);

            previous.onViewDetachedFromWindow(null);
            assertEquals("Detaching the current table suspends the deadline and queues one refresh", 1, scenario.refreshes.size());
            assertEquals("The old table releases both its pre-draw and attachment listeners", 2, scenario.released.size());
            previous.onViewDetachedFromWindow(null);
            scenario.refresh.request();
            assertEquals("A duplicate detach and a concurrent configuration refresh share one queued render", 1,
                    scenario.refreshes.size());

            scenario.now = 50_000;
            scenario.continueIfDue();
            previous.onPreDraw();
            assertEquals("An abandoned table cannot restart its deadline", 0, scenario.deadline);
            assertEquals("No continuation can run during the detached interval", 0, scenario.continuations);
            Runnable refresh = scenario.refreshes.get(0);
            refresh.run();
            var latest = scenario.binding;
            refresh.run();
            assertSame("Only one new binding is installed by the refresh", latest, scenario.binding);
            assertEquals("Mounting a replacement still waits for the replacement's first draw", 0, scenario.deadline);

            scenario.now = 60_000;
            latest.onPreDraw();
            latest.onPreDraw();
            previous.onViewDetachedFromWindow(null);
            previous.onPreDraw();
            assertEquals("Only the replacement can start the full outstanding visible time", scenario.now + remaining,
                    scenario.deadline);
            assertEquals("Repeated and abandoned draws cannot reschedule the deadline", drewBeforeDetach ? 2 : 1, scenario.starts);
            assertEquals("An abandoned detach leaves the current presentation alone", 1, scenario.refreshes.size());
            scenario.now = scenario.deadline - 1;
            scenario.continueIfDue();
            assertEquals("Continuation waits for the last visible millisecond", 0, scenario.continuations);
            scenario.now++;
            scenario.continueIfDue();
            scenario.continueIfDue();
            assertEquals("Continuation is delivered once at the original visible budget", 1, scenario.continuations);
            assertEquals("Showing the completed trick leaves the session checkpoint intact", savedGame, scenario.game.saveState());
        }
    }

    private static final class CollectionDetachScenario {
        final GameSession game = CollectionFixtures.completed(5, 2, 2, true);
        final CompletedTrickPause pause = new CompletedTrickPause();
        final List<Runnable> refreshes = new ArrayList<>();
        final List<GameScreen.CollectionBinding> released = new ArrayList<>();
        final PresentationRefresh refresh = new PresentationRefresh(this::suspend, this::mount, refreshes::add, () -> true);
        GameScreen.CollectionBinding binding;
        long now, deadline;
        int starts, continuations;

        GameScreen.CollectionBinding mount() {
            var remaining = pause.evaluate(game, now).remainingMillis();
            pause.suspend(now);
            binding = new GameScreen.CollectionBinding(() -> true, () -> {
                pause.resume(now);
                deadline = now + remaining;
                starts++;
            }, refresh::request, released::add, released::add);
            return binding;
        }

        void suspend() {
            pause.suspend(now);
            binding.cancel();
            deadline = 0;
        }

        void continueIfDue() {
            if (deadline == 0 || now < deadline) return;
            deadline = 0;
            assertFalse("Completion consumes the entire outstanding budget", pause.evaluate(game, now).active());
            continuations++;
        }
    }

    @Test public void gameViewportKeepsItsOffsetAcrossPhasesOfTheSameHand() {
        atf.gradle.audit.GradleInputs.fixture("A scrolled game page is redrawn within the same hand",
                "hand", 2, "scrollOffset", 341);
        assertEquals("Bidding and play preserve the visible table", 341, GameScreen.retainedScrollY(2, 2, 341, true));
        assertEquals("The next hand opens at the header", 0, GameScreen.retainedScrollY(2, 3, 341, true));
        assertEquals("Returning from the menu opens at the header", 0, GameScreen.retainedScrollY(2, 2, 341, false));
    }

    @Test public void firstManualViewportRevealsTheWholeHandWithTheSmallestOffset() {
        atf.gradle.audit.GradleInputs.fixture("Five-seat compact content coordinates",
                "viewportHeight", 1167, "handBottom", 1315, "retainedOffset", 180);
        assertEquals("Reveal the 148 clipped pixels", 148, GameScreen.initialManualHandOffset(0, 1167, 1315));
        assertEquals("Retain a player-selected offset", 180, GameScreen.initialManualHandOffset(180, 1167, 1315));
        assertEquals("A fitting hand leaves the header at the top", 0,
                GameScreen.initialManualHandOffset(0, 1400, 1315));

        atf.gradle.audit.GradleInputs.fixture("Compact viewport with a full slot below its first fold",
                "viewportHeight", 791, "handBottom", 1151, "firstSeatTop", 40);
        assertEquals("The initial seat cap remains for bidding and fitting fans", 40,
                GameScreen.initialCompactHandOffset(0, 791, 1151, 40, 76,
                        GameScreen.CompactHandReveal.SEAT_REGIONS));
        assertEquals("First manual play reveals the complete horizontally scrollable hand", 360,
                GameScreen.initialCompactHandOffset(40, 791, 1151, 40, 76,
                        GameScreen.compactHandReveal(false, true, true, false)));
        assertEquals("A horizontally scrollable fan that fits vertically needs no offset", 0,
                GameScreen.initialCompactHandOffset(0, 791, 770, 40, 76,
                        GameScreen.compactHandReveal(false, true, true, false)));

        atf.gradle.audit.GradleInputs.fixture("Five-seat Oh Hell ten-card bidding on compact Android",
                "viewportHeight", 791, "handBottom", 827, "handHeight", 319,
                "firstSeatRegionTop", 0, "firstRenderedSeatTop", 36);
        assertEquals("An initial bot bid keeps the region available for its action badge", 0,
                GameScreen.initialCompactHandOffset(0, 791, 827, 0, 36,
                        GameScreen.compactHandReveal(false, false, false, false)));
        var humanBid = GameScreen.compactHandReveal(true, false, true, false);
        assertEquals("The manual bid consumes only the unused badge space and reveals the full hand", 36,
                GameScreen.initialCompactHandOffset(0, 791, 827, 0, 36, humanBid));
        assertEquals("A visible upper badge still limits the reveal", 0,
                GameScreen.initialCompactHandOffset(0, 791, 827, 0, 0, humanBid));
        assertEquals("An eight-card hand without horizontal overflow keeps the original bidding rule", 0,
                GameScreen.initialCompactHandOffset(0, 791, 827, 0, 36,
                        GameScreen.compactHandReveal(true, false, false, false)));
    }

    @Test public void headerControlIsVisibleAndMirrorsTheHandLeaseDuringBiddingAndPlay() {
        for (GamePhase phase : new GamePhase[]{GamePhase.BIDDING, GamePhase.PLAYING})
            for (boolean active : new boolean[]{false, true})
                for (HowToPlay.Language language : HowToPlay.Language.values()) {
                    var copy = new WhistUiText(language);
                    var control = AutoGameHeaderContent.state(phase, active, copy);
                    atf.gradle.audit.GradleInputs.fixture("Header Auto-play state",
                            "phase", phase, "active", active, "language", language, "control", control);
                    assertTrue("A live hand exposes Auto-play in its header", control.visible());
                    assertEquals("The checkbox mirrors the current hand lease", active, control.checked());
                    assertEquals("The compact caption follows the current language",
                            language == HowToPlay.Language.EN ? "Auto play" : "Automat", control.label());
                    assertEquals("Accessible start action", copy.autoGameHand(), control.startDescription());
                    assertEquals("Accessible stop action", copy.stopAutoGameHand(), control.stopDescription());
                }
    }

    @Test public void headerCanStopAutoGameBeforeAnAlreadyQueuedHumanDecisionIsDelivered() throws Exception {
        for (GamePhase phase : List.of(GamePhase.BIDDING, GamePhase.PLAYING)) {
            for (HowToPlay.Language language : HowToPlay.Language.values()) {
                verifyPendingStop(phase, language);
            }
        }
    }

    private static void verifyPendingStop(GamePhase phase, HowToPlay.Language language) throws Exception {
        var game = humanTurn(phase);
        var before = game.saveState();
        var lease = new AutoGameHand();
        var humanBids = new HumanBidSelection();
        var deliveries = new LinkedBlockingQueue<Runnable>();
        var journal = new ArrayList<AiTurnRequest.Decision>();
        var checkpoints = new ArrayList<GameSession.SaveState>();
        var copy = new WhistUiText(language);
        try (var aiTurns = new AiTurnCoordinator(deliveries::add)) {
            var clicks = new ArrayList<Boolean>();
            Runnable toggle = () -> clicks.add(lease.toggle(game.snapshot(), aiTurns, humanBids));
            atf.gradle.audit.GradleInputs.fixture("Original human turn and controlled owner callback queue",
                    "phase", phase, "language", language, "saved state", before);

            header(game, lease, copy, toggle).changed().accept(true);
            assertTrue("One header action starts the hand lease", lease.activeFor(game.snapshot()));
            assertTrue("The real AI request enters the worker", queue(game, lease, aiTurns, journal, checkpoints));
            Runnable late = deliveries.poll(10, TimeUnit.SECONDS);
            assertNotNull("A computed decision must reach the controlled owner queue", late);
            assertTrue("The decision remains pending until the owner applies it", aiTurns.isPending());

            var stop = header(game, lease, copy, toggle);
            assertTrue("The active header still offers Stop while the AI result is pending",
                    stop.enabled() && stop.checked());
            assertEquals("The pending control exposes the localized Stop action", copy.stopAutoGameHand(), stop.stopDescription());
            stop.changed().accept(false);
            assertEquals("The two header actions perform exactly one start and one stop",
                    List.of(true, true), clicks);
            assertFalse("Stop clears the hand lease", lease.activeFor(game.snapshot()));
            assertEquals("Stop keeps the complete session checkpoint", before, game.saveState());
            late.run();
            assertFalse("No AI request stays pending after the stale delivery", aiTurns.isPending());
            assertEquals("A late result cannot change any game state or accepted bid or trick history", before, game.saveState());
            assertTrue("A late result cannot reach the accepted command or persistence journals",
                    journal.isEmpty() && checkpoints.isEmpty());

            header(game, lease, copy, toggle).changed().accept(true);
            assertTrue("Restart can queue a new decision on the same human turn", queue(game, lease, aiTurns, journal, checkpoints));
            Runnable current = deliveries.poll(10, TimeUnit.SECONDS);
            assertNotNull("The next computed result reaches the owner queue", current);
            current.run();
            assertEquals("A current decision on the same fixture changes the checkpoint exactly once", 1, checkpoints.size());
            assertEquals("Only the current command reaches the journal", 1, journal.size());
            assertFalse("The accepted decision does change the game", before.equals(game.saveState()));
            assertEquals("The saved game is the accepted checkpoint", game.saveState(), checkpoints.get(0));
        }
    }

    private static GameTitleBar.AutoPlay header(GameSession game, AutoGameHand lease, WhistUiText copy, Runnable toggle) {
        var state = game.snapshot();
        var actions = new GameScreen.MenuActions(null, null, null, null, null, toggle, lease.activeFor(state), null);
        return AutoGameHeaderContent.control(state.phase(), copy, actions, 0);
    }

    private static boolean queue(GameSession game, AutoGameHand lease, AiTurnCoordinator aiTurns,
            List<AiTurnRequest.Decision> journal, List<GameSession.SaveState> checkpoints) {
        var request = new AiTurnRequest(game, lease.activeFor(game.snapshot()));
        return aiTurns.submit(request::evaluate, decision -> {
            if (request.applyTo(game, decision)) {
                journal.add(decision);
                checkpoints.add(game.saveState());
            }
        }, error -> { throw new AssertionError(error); });
    }

    private static GameSession humanTurn(GamePhase phase) {
        var game = GameSession.fromDeal(GameConfig.newMatch(4, GameMode.ROMANIAN_WHIST, AiDifficulty.NORMAL, 9081, true, 10),
                List.of(List.of(new Card(Suit.HEARTS, 14)), List.of(new Card(Suit.HEARTS, 13)),
                        List.of(new Card(Suit.HEARTS, 12)), List.of(new Card(Suit.HEARTS, 11))), Trump.NO_TRUMP, 3);
        if (phase == GamePhase.PLAYING) {
            while (game.snapshot().phase() == GamePhase.BIDDING) {
                var state = game.snapshot();
                game.submitBid(state.biddingSeat(), GameRules.allowedBids(1, state.bidTotal(), state.bidsSubmitted() == 3).get(0));
            }
        }
        return game;
    }

    @Test public void completedScoreScreensDoNotShowOrCarryAnActiveHeaderControl() {
        for (HowToPlay.Language language : HowToPlay.Language.values()) {
            var copy = new WhistUiText(language);
            var control = AutoGameHeaderContent.state(GamePhase.SCORE, true, copy);
            atf.gradle.audit.GradleInputs.fixture("Settled-hand Auto-play state",
                    "language", language, "control", control);
            assertFalse("A settled hand does not expose Auto-play", control.visible());
            assertFalse("A settled hand cannot render a checked control", control.checked());
            assertEquals("The header target remains large enough for touch", 48,
                    GameTitleBar.TOUCH_TARGET_DP);
        }
    }

    @Test public void handVisibilityDoesNotDependOnTheHeaderWidth() {
        var copy = new WhistUiText(HowToPlay.Language.EN);
        var bidding = AutoGameHeaderContent.state(GamePhase.BIDDING, false, copy);
        var playing = AutoGameHeaderContent.state(GamePhase.PLAYING, false, copy);
        atf.gradle.audit.GradleInputs.fixture("Same control across an active hand",
                "bidding", bidding, "playing", playing);
        assertEquals("The shared renderer gets the same unchecked control during play", bidding, playing);
    }
}
