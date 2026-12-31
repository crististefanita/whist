package ro.cardtable.ui.menu;

/** Logical constraints for a home header that shares a row with the language picker. */
public final class HomeMenuLayout {
    private HomeMenuLayout() { }

    public static boolean useCompactHeader(int widthDp, int heightDp, float fontScale) {
        return widthDp >= 260 && heightDp > 0 && heightDp < 420 && fontScale <= 1f;
    }
}
