package atf.android.e2e.display.support;

import static atf.android.e2e.display.support.GameplayGeometry.overlaps;
import static atf.android.e2e.display.support.ResponsiveGeometry.contains;
import static atf.android.e2e.display.support.ScreenGeometry.height;
import static atf.android.e2e.display.support.ScreenGeometry.width;

import atf.android.e2e.driver.AndroidUiDriver;
import atf.android.e2e.driver.AndroidUiDriver.Bounds;
import atf.android.e2e.driver.hierarchy.HierarchyDocument;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** Observes the fixed numbered controls independently from the private hand. */
public record FixedBidGridObservation(List<Integer> bids, List<Bounds> bounds, boolean scrolls) {
    public static FixedBidGridObservation read(AndroidUiDriver ui, String xml, Bounds board) throws Exception {
        List<Integer> bids = ui.numericButtonValues(xml);
        List<Bounds> bounds = new ArrayList<>();
        for (int bid : bids) bounds.add(ui.buttonBounds(xml, Integer.toString(bid)));
        boolean scrolls = HierarchyDocument.nodes(xml).stream().anyMatch(node ->
                node.className().equals("android.widget.HorizontalScrollView") && node.scrollable()
                        && contains(board, HierarchyDocument.toBounds(node.bounds())));
        return new FixedBidGridObservation(bids, List.copyOf(bounds), scrolls);
    }

    public boolean independentTargets(double density) {
        int minimum = (int) Math.round(17 * density * 0.95);
        for (int index = 0; index < bounds.size(); index++) {
            Bounds button = bounds.get(index);
            if (width(button) < minimum || height(button) < minimum) return false;
            for (int other = index + 1; other < bounds.size(); other++) {
                if (overlaps(button, bounds.get(other))) return false;
            }
        }
        return !bounds.isEmpty();
    }

    public static String select(AndroidUiDriver ui, String xml, int bid) throws Exception {
        ui.tapTextIn(xml, Integer.toString(bid));
        return ui.awaitDescriptionContaining("Bid " + bid + ", selected", Duration.ofSeconds(6));
    }
}
