package ro.whistlab.app.bidding;

import java.util.Optional;

/** Pure layout policy for selectable bids and the controls that submit them. */
public final class BidGridMetrics {
    public static final int COMPACT_COLUMNS = 3;
    public static final int DENSE_COLUMNS = 5;
    public static final int WIDE_COLUMNS = 6;
    public static final int CHOICE_TARGET_DP = 48;
    public static final int CHOICE_ROW_DP = 50;
    public static final int CHOICE_FACE_INSET_DP = 7;
    public static final int SUBMIT_TARGET_DP = 48;
    public static final int SUBMIT_WIDTH_DP = 119;
    public static final int SUBMIT_TEXT_SP = 13;
    private static final int LEGACY_SUBMIT_VERTICAL_INSET_DP = 2;
    private static final float SUBMIT_FACE_SCALE = .85f;
    public static final int COMPACT_GRID_GAP_DP = 2;
    private static final int MIN_COMPACT_CHOICE_DP = 17;
    private static final int PREFERRED_COMPACT_CHOICE_DP = 28;
    private static final int STACKED_CHOICE_HEIGHT_DP = 26;
    private static final int MIN_STACKED_CHOICE_WIDTH_DP = 24;
    private static final int MAX_STACKED_CHOICE_WIDTH_DP = 30;
    public static final int DENSE_MIN_WIDTH_DP = DENSE_COLUMNS * (CHOICE_TARGET_DP + 4);
    public static final int DENSE_MAX_WIDTH_DP = 400;

    public record ActionLayout(int centerWidthDp, int centerHeightDp) { }
    public record SubmitInsets(int horizontalPx, int verticalPx) { }

    public record CompactGrid(int columns, int rows, int choiceWidthDp, int choiceHeightDp,
            boolean submitBelow) {
        public int rowHeightDp() { return choiceHeightDp + COMPACT_GRID_GAP_DP; }

        public int heightDp() {
            int choicesHeight = rows * rowHeightDp();
            return submitBelow ? choicesHeight + SUBMIT_TARGET_DP : Math.max(choicesHeight, SUBMIT_TARGET_DP);
        }
    }

    private BidGridMetrics() { }

    public static int rowCount(int optionCount, int availableWidthDp) {
        if (optionCount < 0) {
            throw new IllegalArgumentException("Bid option count cannot be negative");
        }
        int columns = columnCount(optionCount, availableWidthDp);
        return columns == 0 ? 0 : (optionCount + columns - 1) / columns;
    }

    public static int columnCount(int optionCount, int availableWidthDp) {
        if (optionCount <= 0) return 0;
        if (optionCount > COMPACT_COLUMNS
                && optionCount <= 9
                && availableWidthDp >= DENSE_MIN_WIDTH_DP
                && availableWidthDp < DENSE_MAX_WIDTH_DP) {
            return DENSE_COLUMNS;
        }
        return optionCount > COMPACT_COLUMNS * COMPACT_COLUMNS
                ? Math.max(1, Math.min(WIDE_COLUMNS, availableWidthDp / (CHOICE_TARGET_DP + 4)))
                : COMPACT_COLUMNS;
    }

    /** Uses two centered rows when the full table admits comfortably spaced numeric choices. */
    public static Optional<CompactGrid> stackedGrid(int optionCount, int widthDp, float fontScale) {
        requireCompactSpace(optionCount, widthDp, fontScale);
        int columns = (optionCount + 1) / 2;
        int width = Math.min(MAX_STACKED_CHOICE_WIDTH_DP, widthDp / columns - COMPACT_GRID_GAP_DP);
        int minimumWidth = Math.max(MIN_STACKED_CHOICE_WIDTH_DP, minimumChoiceWidth(fontScale));
        if (width < minimumWidth) return Optional.empty();
        int rows = (optionCount + columns - 1) / columns;
        int height = Math.max(STACKED_CHOICE_HEIGHT_DP, (int) Math.ceil(17 * fontScale));
        return Optional.of(new CompactGrid(columns, rows, width, height, true));
    }

    /** Fixed Android grid beside the confirmation, sized for the largest hand of the match. */
    public static CompactGrid compactGrid(int optionCount, int widthDp, int preferredHeightDp, float fontScale) {
        requireCompactSpace(optionCount, widthDp, fontScale);
        if (preferredHeightDp < 1) throw new IllegalArgumentException("Bid rows need a positive height");
        int minimumChoiceWidth = minimumChoiceWidth(fontScale);
        int preferredChoiceWidth = Math.max(PREFERRED_COMPACT_CHOICE_DP, minimumChoiceWidth);
        int maxColumns = Math.max(1, widthDp / (minimumChoiceWidth + COMPACT_GRID_GAP_DP));
        int preferredColumns = widthDp / (preferredChoiceWidth + COMPACT_GRID_GAP_DP);
        int desiredRows = optionCount <= 2 * WIDE_COLUMNS ? 2 : 3;
        int desiredColumns = (optionCount + desiredRows - 1) / desiredRows;
        int columns = Math.min(optionCount, Math.min(maxColumns, Math.max(preferredColumns, desiredColumns)));
        int rows = (optionCount + columns - 1) / columns;
        int width = Math.min(CHOICE_TARGET_DP, widthDp / columns - COMPACT_GRID_GAP_DP);
        int preferredChoiceHeight = rows <= 2 ? 26 : 20;
        int height = Math.max((int) Math.ceil(17 * fontScale),
                Math.min(preferredChoiceHeight, preferredHeightDp / rows - COMPACT_GRID_GAP_DP));
        return new CompactGrid(columns, rows, width, height, false);
    }

    private static int minimumChoiceWidth(float fontScale) {
        return Math.max(MIN_COMPACT_CHOICE_DP, 2 + (int) Math.ceil(15 * fontScale));
    }

    private static void requireCompactSpace(int optionCount, int widthDp, float fontScale) {
        if (optionCount < 1 || widthDp <= COMPACT_GRID_GAP_DP || !Float.isFinite(fontScale) || fontScale <= 0) {
            throw new IllegalArgumentException("Compact bid choices need a valid size and font scale");
        }
    }

    /** Keeps bid choices and submission inside the center band; hand automation belongs in the header. */
    public static ActionLayout actionLayout(int optionCount, int tableWidthDp, float fontScale) {
        return actionLayout(optionCount, tableWidthDp, fontScale, false);
    }

    public static ActionLayout actionLayout(int optionCount, int tableWidthDp, float fontScale, boolean useStrip) {
        if (optionCount < 0 || tableWidthDp < 1 || !Float.isFinite(fontScale) || fontScale <= 0) {
            throw new IllegalArgumentException("Bid controls need a valid viewport and font scale");
        }

        if (useStrip) {
            int choiceHeight = optionCount == 0 ? 0 : CHOICE_ROW_DP;
            return new ActionLayout(tableWidthDp, choiceHeight + SUBMIT_TARGET_DP);
        }
        int columns = columnCount(optionCount, tableWidthDp);
        int gridWidth = Math.max(132, Math.min(optionCount, columns) * 52);
        int centerWidth = Math.max(gridWidth, SUBMIT_WIDTH_DP);
        int centerHeight = rowCount(optionCount, tableWidthDp) * CHOICE_ROW_DP + SUBMIT_TARGET_DP;
        return new ActionLayout(centerWidth, centerHeight);
    }

    /** Shrinks the frame inside the touch target while leaving room for the measured label. */
    public static SubmitInsets submitInsets(float density, int textWidthPx, int textHeightPx) {
        int width = Math.round(SUBMIT_WIDTH_DP * density);
        int height = Math.round(SUBMIT_TARGET_DP * density);
        int legacyHeight = height - 2 * Math.round(LEGACY_SUBMIT_VERTICAL_INSET_DP * density);
        return new SubmitInsets(
                visualInset(width, width, textWidthPx + 2 * Math.round(6 * density)),
                visualInset(height, legacyHeight, textHeightPx + 2 * Math.round(3 * density)));
    }

    private static int visualInset(int target, int legacyFace, int minimumFace) {
        int desiredInset = Math.round((target - legacyFace * SUBMIT_FACE_SCALE) / 2);
        return Math.max(0, Math.min(desiredInset, (target - minimumFace) / 2));
    }
}
