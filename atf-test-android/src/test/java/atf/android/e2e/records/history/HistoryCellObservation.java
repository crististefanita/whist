package atf.android.e2e.records.history;

import atf.android.e2e.driver.hierarchy.HierarchyDocument;
import java.util.List;
import java.util.regex.Pattern;

/** Joins an English one-card settlement to the same named history cell in either locale. */
public final class HistoryCellObservation {
    private static final Pattern SCORE_VALUES = Pattern.compile(
            "([01]) \\| Tricks won: ([01]) \\| Hand: ([+-]?[0-9]+) \\| Total: (-?[0-9]+)");

    private HistoryCellObservation() {}

    public record FirstHand(String player, int bid, int tricks, int points, int total) {
        public String expectedCell(boolean romanian) {
            String contract = bid == tricks
                    ? (romanian ? "Contract realizat" : "Contract made")
                    : (romanian ? "Contract ratat" : "Missed contract");
            return prefix(romanian) + (romanian ? "Licitat " : "Bid ") + bid + ", " + contract
                    + (romanian ? ", Puncte " : ", Points ") + (points > 0 ? "+" : "") + points + ", Total " + total;
        }

        public List<String> observedCells(String xml, boolean romanian) throws Exception {
            return describedGroups(xml, prefix(romanian));
        }

        private String prefix(boolean romanian) {
            String name = romanian && player.equals("You") ? "Tu" : player;
            return name + (romanian ? ", Mână 1, " : ", Hand 1, ");
        }
    }

    public static FirstHand firstHand(String xml, String player) throws Exception {
        String prefix = player + " | Bid: ";
        List<String> rows = describedGroups(xml, prefix);
        if (rows.size() != 1) throw new IllegalStateException("Expected one settled score row for " + player + ": " + rows);
        var values = SCORE_VALUES.matcher(rows.getFirst().substring(prefix.length()));
        if (!values.matches()) throw new IllegalStateException("Not a first-hand score row: " + rows.getFirst());
        return new FirstHand(player, Integer.parseInt(values.group(1)), Integer.parseInt(values.group(2)),
                Integer.parseInt(values.group(3)), Integer.parseInt(values.group(4)));
    }

    private static List<String> describedGroups(String xml, String prefix) throws Exception {
        return HierarchyDocument.nodes(xml).stream()
                .filter(node -> node.className().equals("android.widget.LinearLayout"))
                .map(HierarchyDocument.Node::description)
                .filter(description -> description.startsWith(prefix))
                .toList();
    }
}
