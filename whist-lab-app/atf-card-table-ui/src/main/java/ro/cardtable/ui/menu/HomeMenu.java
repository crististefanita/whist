package ro.cardtable.ui.menu;

import android.app.Activity;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import java.util.List;
import java.util.function.IntConsumer;
import ro.cardtable.ui.screens.ScreenViews;
import static ro.cardtable.ui.screens.ScreenViews.MUTED;
import static ro.cardtable.ui.screens.ScreenViews.PINE;

/** Shared home widgets; the product owns language, routes and profile persistence. */
public final class HomeMenu {
    private final ScreenViews views;
    private final Activity activity;
    public HomeMenu(ScreenViews views) { this.views=views; this.activity=views.activity(); }

    public void home(HomeMenuContent copy, String preferredName, boolean canResume,
            HomeMenuContent.Actions actions, IntConsumer changed) {
        homePage(copy, preferredName, canResume, actions, changed);
    }

    public LinearLayout homePage(HomeMenuContent copy, String preferredName, boolean canResume,
            HomeMenuContent.Actions actions, IntConsumer changed) {
        return homePage(copy, preferredName, canResume, actions, changed, false);
    }

    public LinearLayout homePage(HomeMenuContent copy, String preferredName, boolean canResume,
            HomeMenuContent.Actions actions, IntConsumer changed, boolean compact) {
        LinearLayout page = compact ? views.page(null, null, 12) : views.page(null, copy.title());
        if (compact) {
            page.setPadding(views.dp(12), views.dp(8), views.dp(12), views.dp(4));
            addLanguageRow(page, copy.title(), copy.languageLabel(), copy.selectedLanguage(), changed);
        } else {
            languagePicker(page, copy.languageLabel(), copy.selectedLanguage(), changed);
        }
        for (var control : copy.controls(preferredName, canResume, actions)) {
            if (control.kind() == HomeMenuContent.Kind.QUIET) {
                views.addQuietButton(page, control.label(), control.action());
            } else if (compact) {
                page.addView(views.actionButton(control.label(), control.tag(), control.enabled(), control.action(),
                        control.primary(), MenuTypography.ACTION.logicalPixels()), views.matchWrap());
            } else {
                views.addButton(page, control.label(), control.tag(), control.enabled(), control.action(), control.primary());
            }
        }
        return page;
    }

    public void languagePicker(LinearLayout parent, String languageLabel, int selectedLanguage, IntConsumer changed) {
        addLanguageRow(parent, null, languageLabel, selectedLanguage, changed);
    }

    private void addLanguageRow(LinearLayout parent, String title, String languageLabel, int selectedLanguage,
            IntConsumer changed) {
        LinearLayout row = new LinearLayout(activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        if (title != null) {
            row.addView(views.text(title, MenuTypography.TITLE.logicalPixels(), PINE, true));
        }
        TextView label = views.text(languageLabel, MenuTypography.SECTION.logicalPixels(), MUTED, true);
        if (title != null) {
            label.setGravity(Gravity.CENTER);
        }
        row.addView(label, new LinearLayout.LayoutParams(0, views.dp(48), 1f));

        Spinner language = views.spinner(List.of("English", "Română"), "interface-language");
        language.setSelection(selectedLanguage);
        row.addView(language, new LinearLayout.LayoutParams(views.dp(title == null ? 150 : 102), views.dp(48)));
        LinearLayout.LayoutParams params = views.matchWrap();
        if (title == null) {
            params.topMargin = views.dp(6);
        }
        parent.addView(row, params);
        language.post(() -> language.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> adapter, View view, int position, long id) {
                changed.accept(position);
            }

            public void onNothingSelected(AdapterView<?> adapter) { }
        }));
    }
}
