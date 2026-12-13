package ro.cardtable.ui.achievements;

import atf.gradle.audit.GradleAuditedTest;
import atf.gradle.audit.GradleInputs;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static atf.gradle.audit.assertions.GradleAssertions.assertEquals;
import static atf.gradle.audit.assertions.GradleAssertions.assertNull;
import static atf.gradle.audit.assertions.GradleAssertions.assertThrows;

public class AchievementScreenRowsTest extends GradleAuditedTest {
    @Test public void keepsCatalogOrderAndDefersEligibilityUntilOpened() {
        var reads = new AtomicInteger();
        var heading = AchievementScreen.Row.heading(-1, "Getting started");
        var goal = new AchievementScreen.Row(6, "first", "First match", "0/1", false, () -> {
            reads.incrementAndGet();
            return new AchievementScreen.Detail("0/1", List.of());
        });
        var source = new ArrayList<>(List.of(heading, goal));
        GradleInputs.fixture("Ordered public rows", "heading", heading.title(), "goal ID", goal.key());
        var rows = AchievementScreen.checkedRows(source);
        source.clear();
        assertEquals("Snapshot preserves row order", List.of(heading, goal), rows);
        assertEquals("List construction does not evaluate eligibility", 0, reads.get());
        assertEquals("Opening the row exposes its progress", "0/1", rows.get(1).detail().get().progress());
        assertEquals("Only the opened row evaluates its detail", 1, reads.get());
    }

    @Test public void rejectsAmbiguousRowsBeforeListRecyclingOrRestoration() {
        var first = goal(0, "first");
        GradleInputs.fixture("Ambiguous row identities", "duplicate numeric ID", 0, "duplicate key", "first");
        assertThrows("Reject duplicate adapter IDs", IllegalArgumentException.class,
                () -> AchievementScreen.checkedRows(List.of(first, goal(0, "second"))));
        assertThrows("Reject duplicate restoration keys", IllegalArgumentException.class,
                () -> AchievementScreen.checkedRows(List.of(first, goal(1, "first"))));
        assertThrows("Reject Android's invalid ID sentinel", IllegalArgumentException.class,
                () -> AchievementScreen.checkedRows(List.of(goal(Long.MIN_VALUE, "invalid"))));
    }

    @Test public void restoresPositionAndStableSelectionAcrossLocalizedCatalogRebuild() {
        var saved = new AchievementScreen.State();
        saved.restore(new AchievementScreen.State.Snapshot(48, "exact_small_rate"));
        saved.rememberViewport(48, -50);
        var reopened = new AchievementScreen.State();
        reopened.restore(saved.snapshot());

        var english = localizedRows("Exact contracts", "Five small-hand contracts");
        var romanian = localizedRows("Contracte exacte", "Cinci contracte cu puține cărți");
        GradleInputs.fixture("Achievement screen recreation", "saved position", 48, "leading row offset", -50,
                "stable selected key", "exact_small_rate", "catalog labels", "RO and EN");

        assertEquals("Scroll position survives state recreation", 48, reopened.positionFor(english.size()));
        assertEquals("The leading row remains partially visible at its saved offset", -50,
                reopened.snapshot().topOffsetPx());
        assertEquals("Selection resolves by stable key in English", "Five small-hand contracts",
                reopened.selectedRow(english).title());
        assertEquals("Selection resolves by the same stable key in Romanian", "Cinci contracte cu puține cărți",
                reopened.selectedRow(romanian).title());
        assertEquals("Localization does not rewrite persisted identity", "exact_small_rate",
                reopened.snapshot().selectedKey());
    }

    @Test public void clearsMissingSelectionAndBoundsRestoredPosition() {
        var state = new AchievementScreen.State();
        state.restore(new AchievementScreen.State.Snapshot(-4, "removed_goal"));
        var currentRows = localizedRows("Exact contracts", "Five small-hand contracts");
        GradleInputs.fixture("Stale achievement checkpoint", "negative position", -4,
                "missing stable key", "removed_goal", "current catalog size", currentRows.size());

        assertEquals("Negative saved positions normalize to the first row", 0,
                state.positionFor(currentRows.size()));
        assertNull("Removed objectives cannot reopen stale detail", state.selectedRow(currentRows));
        assertNull("Missing selection is cleared from future snapshots", state.snapshot().selectedKey());
        state.restore(new AchievementScreen.State.Snapshot(99, -50, null));
        assertEquals("Saved positions clamp to the rebuilt catalog", currentRows.size() - 1,
                state.positionFor(currentRows.size()));
        assertEquals("The missing leading row's offset is discarded", 0, state.snapshot().topOffsetPx());
        assertEquals("Empty catalogs retain a safe zero position", 0, state.positionFor(0));
        assertEquals("Older snapshots reopen at the row boundary", 0,
                new AchievementScreen.State.Snapshot(48, "exact_small_rate").topOffsetPx());
    }

    private static List<AchievementScreen.Row> localizedRows(String heading, String title) {
        var rows = new ArrayList<AchievementScreen.Row>();
        rows.add(AchievementScreen.Row.heading(-1, heading));
        for (int index = 0; index < 47; index++) rows.add(goal(100 + index, "filler_" + index));
        rows.add(new AchievementScreen.Row(7, "exact_small_rate", title, "2/5", false,
                () -> new AchievementScreen.Detail("2/5", List.of())));
        return AchievementScreen.checkedRows(rows);
    }

    private static AchievementScreen.Row goal(long id, String key) {
        return new AchievementScreen.Row(id, key, key, "", false,
                () -> new AchievementScreen.Detail("", List.of()));
    }
}
