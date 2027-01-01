package ro.whistlab.app.screens;

import ro.whistlab.app.localization.WhistUiText;
import ro.whistlab.app.table.GameTablePanel;
import ro.whistlab.app.table.TableLayoutMetrics;
import ro.whistlab.app.table.content.WhistTableContent;
import ro.whistlab.app.theme.GameHeaderTypography;
import ro.whistlab.app.table.TrumpIndicatorView;
import ro.whistlab.app.window.WindowContent;
import ro.cardtable.ui.screens.GameTitleBar;
import ro.cardtable.ui.table.TableViewportPolicy;
import android.app.Activity;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Collections;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.LongSupplier;
import ro.whistlab.core.model.Card;
import ro.whistlab.core.session.GamePhase;
import ro.whistlab.core.rules.GameRules;
import ro.whistlab.core.session.GameSession;
import ro.whistlab.core.model.PlayedCard;
import ro.whistlab.core.model.Suit;

/** Game table and header composition; decisions and navigation stay with their owners. */
public final class GameScreen {
    static final class AutoGameHeaderContent {
        record State(boolean visible, boolean checked, String label, String startDescription, String stopDescription) { }

        static State state(GamePhase phase, boolean active, WhistUiText copy) {
            java.util.Objects.requireNonNull(phase);
            java.util.Objects.requireNonNull(copy);
            boolean visible = phase == GamePhase.BIDDING || phase == GamePhase.PLAYING;
            return new State(visible, visible && active, copy.autoGameToggle(),
                    copy.autoGameHand(), copy.stopAutoGameHand());
        }

        static GameTitleBar.AutoPlay control(GamePhase phase, WhistUiText copy, MenuActions actions, int color) {
            var state = state(phase, actions.autoGameActive(), copy);
            return state.visible() ? new GameTitleBar.AutoPlay(state.label(), state.startDescription(),
                    state.stopDescription(), state.checked(), true, color,
                    ignored -> { if (actions.autoGame() != null) actions.autoGame().run(); }) : null;
        }

        private AutoGameHeaderContent() { }
    }

    private GameTablePanel currentTable;
    private ScrollView tableViewport;
    private int viewportHand;
    private boolean initialHandRevealed;
    private boolean compactBidHandPositioned;
    private boolean compactPlayHandPositioned;
    private CollectionBinding collectionBinding;
    private ro.whistlab.app.observation.WhistSurfaceObservation observation;

    public ro.cardtable.ui.observation.RenderedSurface observeTable() {
        if (observation == null) throw new IllegalStateException("NO_CURRENT_WHIST_SURFACE");
        return observation.capture();
    }

    public void cancelCollection() {
        if (observation != null) { observation.dispose(); observation = null; }
        if (collectionBinding != null) { collectionBinding.cancel(); collectionBinding = null; }
        if (currentTable != null) { currentTable.cancelCollection(); currentTable = null; }
    }
    private final ScreenViews views;
    private final Activity activity;
    public GameScreen(ScreenViews views) { this.views = views; this.activity = views.activity(); }
    public record MenuActions(Runnable scoreboard, Runnable history, Runnable settings, Runnable scores, Runnable home,
                              Runnable autoGame, boolean autoGameActive,
                              java.util.function.Supplier<Runnable> opened) { }
    private record TablePage(LinearLayout root, LinearLayout content, ScrollView viewport, boolean compact,
                             TableLayoutMetrics.HorizontalFrame frame) {
        View observationRoot() { return compact ? root : content; }
    }

    enum CompactHandReveal { SEAT_REGIONS, VISIBLE_SEATS, FULL_HAND }

    public void bidding(WhistUiText copy, GameSession.Snapshot state, List<Integer> choices, int selectedBid,
            boolean autoGame, java.util.function.IntConsumer selected, Runnable submitted, MenuActions actions) {
        cancelCollection();
        views.applyTableWindowChrome();
        TablePage page = tablePage(state, copy, actions);
        var turn = WhistTableContent.turn(state, false, autoGame);
        GameTablePanel table = GameTablePanel.bidding(activity, state, choices, selectedBid, selected, submitted,
                turn, copy, page.frame());
        mountTable(page, table, GamePhase.BIDDING, turn.manual());
        observe(page.observationRoot(), state);
    }

    public void playing(WhistUiText copy, GameSession.Snapshot state, List<PlayedCard> completedTrick,
            boolean pauseActive, boolean autoGame, LongSupplier startCollection, Runnable resized,
            java.util.function.Consumer<Card> selected, MenuActions actions) {
        cancelCollection();
        views.applyTableWindowChrome();
        TablePage page = tablePage(state, copy, actions);
        var turn = WhistTableContent.turn(state, pauseActive, autoGame);
        boolean humanTurn = turn.manual();
        Suit ledSuit = state.currentTrick().isEmpty() ? null : state.currentTrick().get(0).card().suit();
        List<Card> legal = GameRules.legalCards(state.players().get(0).hand(), ledSuit, state.trump(), state.mode());
        String instruction = humanTurn ? copy.playHint(state) : null;
        GameTablePanel table = GameTablePanel.playing(activity, state,
                humanTurn ? legal : Collections.emptyList(),
                selected, instruction, completedTrick, turn, pauseActive, copy, page.frame());
        mountTable(page, table, GamePhase.PLAYING, humanTurn);
        if (pauseActive && startCollection != null) attachAtFirstDraw(page, table, startCollection, resized);
        observe(page.observationRoot(), state);
    }

    private void mountTable(TablePage page, GameTablePanel table, GamePhase phase, boolean manualTurn) {
        currentTable = table;
        page.content().addView(table, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        boolean manualPlay = manualTurn && phase == GamePhase.PLAYING;
        boolean firstCompactBid = page.compact() && manualTurn && phase == GamePhase.BIDDING && !compactBidHandPositioned;
        boolean firstCompactPlay = page.compact() && manualPlay && !compactPlayHandPositioned;
        if (firstCompactBid || firstCompactPlay || (!initialHandRevealed && (page.compact() || manualPlay))) {
            revealInitialHand(page, table, firstCompactBid, firstCompactPlay);
        }
    }

    private void observe(View page, GameSession.Snapshot state) {
        observation = new ro.whistlab.app.observation.WhistSurfaceObservation(page,
                "hand:" + state.handNumber() + "/" + state.phase());
    }

    private TablePage tablePage(GameSession.Snapshot state, WhistUiText copy, MenuActions actions) {
        int handNumber = state.handNumber();
        boolean attached = tableViewport != null && tableViewport.isAttachedToWindow();
        int scrollY = attached ? retainedScrollY(viewportHand, handNumber, tableViewport.getScrollY(), true) : 0;
        if (!attached || viewportHand != handNumber) {
            initialHandRevealed = false;
            compactBidHandPositioned = false;
            compactPlayHandPositioned = false;
        }
        boolean compact = new TableViewportPolicy(WindowContent.heightDp(activity),
                activity.getResources().getConfiguration().fontScale).isCompact();
        var frame = TableLayoutMetrics.horizontalFrame(WindowContent.widthDp(activity));
        LinearLayout root = views.gamePage(frame.pageGutterDp());
        var scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        var page = new LinearLayout(activity);
        page.setOrientation(LinearLayout.VERTICAL);
        LinearLayout header = compact ? root : page;
        header.addView(gameTitleBar(state, copy, actions), views.matchWrap());
        addGameDetails(header, state, copy);
        scroll.addView(page, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(scroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        tableViewport = scroll;
        viewportHand = handNumber;
        if (scrollY > 0) {
            scroll.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View view, int left, int top, int right, int bottom,
                        int oldLeft, int oldTop, int oldRight, int oldBottom) {
                    view.removeOnLayoutChangeListener(this);
                    scroll.scrollTo(0, scrollY);
                }
            });
        }
        return new TablePage(root, page, scroll, compact, frame);
    }

    static int retainedScrollY(int previousHand, int currentHand, int offset, boolean viewportAttached) {
        return viewportAttached && previousHand == currentHand ? offset : 0;
    }

    private void revealInitialHand(TablePage page, GameTablePanel table, boolean firstCompactBid,
            boolean firstCompactPlay) {
        ScrollView viewport = page.viewport();
        var observer = viewport.getViewTreeObserver();
        observer.addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
            @Override public boolean onPreDraw() {
                if (tableViewport == viewport && currentTable == table) {
                    boolean handOverflows = (firstCompactBid || firstCompactPlay) && table.privateHandCanScrollHorizontally();
                    CompactHandReveal reveal = compactHandReveal(firstCompactBid, firstCompactPlay, handOverflows,
                            table.usesCompactSixSeatLayout());
                    if (!initialHandRevealed || reveal != CompactHandReveal.SEAT_REGIONS) {
                        int visibleHeight = viewport.getHeight() - viewport.getPaddingTop() - viewport.getPaddingBottom();
                        int handBottom = table.getTop() + table.privateHandBottom();
                        int scrollY = viewport.getScrollY();
                        int offset = page.compact()
                                ? initialCompactHandOffset(scrollY, visibleHeight, handBottom,
                                        table.getTop() + table.firstSeatTop(false),
                                        table.getTop() + table.firstSeatTop(true), reveal)
                                : initialManualHandOffset(scrollY, visibleHeight, handBottom);
                        viewport.scrollTo(0, offset);
                        initialHandRevealed = true;
                    }
                    if (firstCompactBid) compactBidHandPositioned = true;
                    if (firstCompactPlay) compactPlayHandPositioned = true;
                }
                (observer.isAlive() ? observer : viewport.getViewTreeObserver()).removeOnPreDrawListener(this);
                return true;
            }
        });
    }

    static int initialManualHandOffset(int offset, int visibleHeight, int handBottom) {
        return Math.max(offset, handBottom - visibleHeight);
    }

    static CompactHandReveal compactHandReveal(boolean firstCompactBid, boolean firstCompactPlay,
            boolean handOverflows, boolean compactSixSeatLayout) {
        if ((firstCompactBid && handOverflows) || (firstCompactPlay && compactSixSeatLayout)) {
            return CompactHandReveal.VISIBLE_SEATS;
        }
        return firstCompactPlay && handOverflows ? CompactHandReveal.FULL_HAND : CompactHandReveal.SEAT_REGIONS;
    }

    static int initialCompactHandOffset(int offset, int visibleHeight, int handBottom, int firstSeat,
            int firstVisibleSeat, CompactHandReveal reveal) {
        int revealOffset = initialManualHandOffset(offset, visibleHeight, handBottom);
        return switch (reveal) {
            case SEAT_REGIONS -> Math.min(revealOffset, firstSeat);
            case VISIBLE_SEATS -> Math.min(revealOffset, firstVisibleSeat);
            case FULL_HAND -> revealOffset;
        };
    }

    private void attachAtFirstDraw(TablePage page, GameTablePanel table, LongSupplier startCollection, Runnable resized) {
        var observer = table.getViewTreeObserver();
        collectionBinding = new CollectionBinding(
                () -> currentTable == table && table.isAttachedToWindow() && (!page.compact() || initialHandRevealed),
                () -> {
                    long deadline = startCollection.getAsLong();
                    if (deadline > 0) table.collectCompletedTrick(deadline - SystemClock.uptimeMillis(), resized);
                }, resized,
                listener -> (observer.isAlive() ? observer : table.getViewTreeObserver()).removeOnPreDrawListener(listener),
                table::removeOnAttachStateChangeListener);
        table.addOnAttachStateChangeListener(collectionBinding);
        observer.addOnPreDrawListener(collectionBinding);
    }

    /** Keeps Android detachment tied to the visible-time budget even without a running animator. */
    static final class CollectionBinding implements ViewTreeObserver.OnPreDrawListener, View.OnAttachStateChangeListener {
        private final BooleanSupplier ready;
        private final Runnable draw;
        private final Runnable detached;
        private final Consumer<CollectionBinding> removePreDraw;
        private final Consumer<CollectionBinding> removeAttachment;
        private boolean pending = true;
        private boolean cancelled;

        CollectionBinding(BooleanSupplier ready, Runnable draw, Runnable detached,
                          Consumer<CollectionBinding> removePreDraw, Consumer<CollectionBinding> removeAttachment) {
            this.ready = ready;
            this.draw = draw;
            this.detached = detached;
            this.removePreDraw = removePreDraw;
            this.removeAttachment = removeAttachment;
        }

        @Override public boolean onPreDraw() {
            if (pending && ready.getAsBoolean()) {
                stopPreDraw();
                draw.run();
            }
            return true;
        }

        @Override public void onViewAttachedToWindow(View ignored) { }

        @Override public void onViewDetachedFromWindow(View ignored) {
            if (cancelled) return;
            cancel();
            detached.run();
        }

        void cancel() {
            if (cancelled) return;
            cancelled = true;
            stopPreDraw();
            removeAttachment.accept(this);
        }

        private void stopPreDraw() {
            if (!pending) return;
            pending = false;
            removePreDraw.accept(this);
        }
    }

    private GameTitleBar gameTitleBar(GameSession.Snapshot state,
            WhistUiText copy, MenuActions actions) {
        FrameLayout menuButton = new FrameLayout(activity);
        menuButton.setTag("btn_game_menu");
        menuButton.setContentDescription(copy.gameMenu());
        menuButton.setClickable(true);
        menuButton.setFocusable(true);
        menuButton.setBackground(views.roundedBackground(Color.TRANSPARENT, Color.TRANSPARENT, 24));
        menuButton.setOnClickListener(ignored -> showMenu(menuButton, copy, actions));
        for (int offset : new int[]{-6, 0, 6}) {
            View line = new View(activity);
            line.setBackground(views.roundedBackground(Color.rgb(225, 239, 228),
                    Color.rgb(225, 239, 228), 2));
            line.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            FrameLayout.LayoutParams lineParams = new FrameLayout.LayoutParams(views.dp(20), views.dp(2), Gravity.CENTER);
            lineParams.topMargin = views.dp(offset);
            menuButton.addView(line, lineParams);
        }
        int titleColor = Color.rgb(245, 248, 240);
        TextView title = views.text(copy.gameTitle(state.mode()), GameHeaderTypography.TITLE_SP, titleColor, true);
        title.setSingleLine(false);
        title.setContentDescription(copy.gameTitle(state.mode()));
        title.setTag("game-title");
        var control = AutoGameHeaderContent.control(state.phase(), copy, actions, titleColor);
        GameTitleBar titleBar = new GameTitleBar(activity, menuButton, title, control);
        titleBar.setTag("game-header");
        return titleBar;
    }

    private void addGameDetails(LinearLayout page, GameSession.Snapshot state, WhistUiText copy) {
        LinearLayout details = new LinearLayout(activity);
        details.setOrientation(LinearLayout.HORIZONTAL);
        details.setGravity(Gravity.CENTER_VERTICAL);
        details.setTag("game-header-details");
        LinearLayout status = new LinearLayout(activity);
        status.setOrientation(LinearLayout.VERTICAL);
        status.setPadding(views.dp(GameTitleBar.TOUCH_TARGET_DP + 8), 0, 0, 0);
        TextView progress = views.text(copy.progress(state), GameHeaderTypography.PROGRESS_SP, Color.rgb(229, 239, 230), true);
        TextView summary = views.text(copy.bidSummary(state), GameHeaderTypography.BID_SUMMARY_SP, Color.rgb(194, 216, 199), false);
        progress.setTag("game-progress");
        summary.setTag("game-bid-summary");
        summary.setSingleLine(false);
        status.addView(progress, views.matchWrap());
        status.addView(summary, views.matchWrap());
        details.addView(status, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams trumpParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        trumpParams.leftMargin = views.dp(8);
        details.addView(new TrumpIndicatorView(activity, state, copy), trumpParams);
        LinearLayout.LayoutParams params = views.matchWrap();
        params.bottomMargin = views.dp(4);
        page.addView(details, params);
    }

    private void showMenu(View anchor, WhistUiText copy, MenuActions actions) {
        PopupMenu menu = new PopupMenu(activity, anchor);
        for (var entry : GameMenuContent.items(copy, actions)) {
            menu.getMenu().add(entry.label()).setOnMenuItemClickListener(item -> {
                entry.action().run();
                return true;
            });
        }
        Runnable dismissed = actions.opened().get();
        menu.setOnDismissListener(ignored -> dismissed.run());
        menu.show();
    }
}
