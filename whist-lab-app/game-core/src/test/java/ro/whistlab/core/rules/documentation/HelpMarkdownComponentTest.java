package ro.whistlab.core.rules.documentation;

import atf.gradle.audit.GradleAuditedTest;
import atf.gradle.audit.GradleInputs;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import ro.whistlab.core.rules.HowToPlay;

import static atf.gradle.audit.assertions.GradleAssertions.assertEquals;

@RunWith(Parameterized.class)
public class HelpMarkdownComponentTest extends GradleAuditedTest {
    private static final Path GAME_DOCS = Path.of("..", "..", "docs", "game");
    private static final Path HELP_FIXTURES = Path.of("src", "test", "resources", "app-help");
    private static final String EN_OVERVIEW = "## Overview";
    private static final String RO_OVERVIEW = "## Pe scurt";
    // Frozen LF bytes of docs/game/ATF_RulesEn.md on main at 7552f8a860ded5a5163248ed4a0d69f8b2a9041c.
    private static final String EN_FIXTURE_SHA256 = "0ff82779b64a699339df9173504440c1ea198917115c4b6db5e74f44006dc15f";
    // Frozen LF bytes of docs/game/ATF_RulesRo.md on main_RO at ca9875a414c65f0e8f65a46de8b17b1a5bf1a7bf.
    private static final String RO_FIXTURE_SHA256 = "e20927ae0a0893ff77f0aa9b9d28755ee8addb38648aba3fbe881a1c604f9e9b";

    @Parameterized.Parameters(name = "language={0}")
    public static HowToPlay.Language[] languages() {
        return HowToPlay.Language.values();
    }

    private final HowToPlay.Language language;

    public HelpMarkdownComponentTest(HowToPlay.Language language) {
        this.language = language;
    }

    @Test public void thePublishedGuideMatchesEveryRuleInTheAppHelp() throws Exception {
        var guide = guide();
        var canonical = appHelp();
        GradleInputs.fixture("Edition guide or frozen opposite-language guide and app help", "document", guide.path().toString(),
                "edition", guide.edition(), "language", language, "expected lines", guide.lines());
        assertEquals("No rule, heading or example differs from the app help", List.of(),
                differences(canonical, guide.lines()));
    }

    @Test public void independentChangesToTheTrumpObligationAndZeroAwardAreIdentified() throws Exception {
        var guide = guide();
        var canonical = appHelp();
        var altered = new ArrayList<>(guide.lines());
        String trump = language == HowToPlay.Language.RO ? "trebuie să pui atu" : "you must play trump";
        String optional = language == HowToPlay.Language.RO ? "poți arunca" : "you may discard";
        int trumpLine = change(altered, trump, optional);
        int awardLine = change(altered, "500", "50");
        GradleInputs.fixture("Two changes in the guide's rule text", "document", guide.path().toString(),
                "language", language, "trump line", altered.get(trumpLine - 1), "award line", altered.get(awardLine - 1));
        var differences = differences(canonical, altered);
        assertEquals("Both altered lines are reported independently", List.of(trumpLine, awardLine),
                differences.stream().map(Difference::line).toList());
        assertEquals("The diagnostic preserves the changed trump and award claims",
                List.of(altered.get(trumpLine - 1), altered.get(awardLine - 1)),
                differences.stream().map(Difference::published).toList());
    }

    private Guide guide() throws Exception {
        var headings = Files.readAllLines(GAME_DOCS.resolve("README.md")).stream()
                .filter(line -> EN_OVERVIEW.equals(line) || RO_OVERVIEW.equals(line)).toList();
        if (headings.size() != 1) {
            throw new AssertionError("Expected exactly one edition overview heading in docs/game/README.md: " + headings);
        }
        var edition = EN_OVERVIEW.equals(headings.get(0)) ? HowToPlay.Language.EN : HowToPlay.Language.RO;
        boolean english = language == HowToPlay.Language.EN;
        if (language == edition) {
            var path = GAME_DOCS.resolve(english ? "ATF_RulesEn.md" : "ATF_RulesRo.md");
            return new Guide(path, edition, Files.readAllLines(path));
        }
        var path = HELP_FIXTURES.resolve(english ? "english.txt" : "romanian.txt");
        var contents = Files.readString(path).replace("\r\n", "\n");
        String actualDigest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(contents.getBytes(StandardCharsets.UTF_8)));
        String expectedDigest = english ? EN_FIXTURE_SHA256 : RO_FIXTURE_SHA256;
        if (!expectedDigest.equals(actualDigest)) {
            throw new AssertionError("Frozen help fixture does not match its published snapshot: " + path);
        }
        return new Guide(path, edition, contents.lines().toList());
    }

    private List<String> appHelp() {
        return HowToPlay.markdown(language).lines()
                .map(line -> language == HowToPlay.Language.EN && line.equals("## Pe scurt / Overview") ? EN_OVERVIEW : line)
                .toList();
    }

    private static int change(List<String> lines, String before, String after) {
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.contains(before)) {
                lines.set(index, line.replace(before, after));
                return index + 1;
            }
        }
        throw new AssertionError("The guide is missing the claim to mutate: " + before);
    }

    private static List<Difference> differences(List<String> canonical, List<String> published) {
        var differences = new ArrayList<Difference>();
        for (int index = 0; index < Math.max(canonical.size(), published.size()); index++) {
            String expected = index < canonical.size() ? canonical.get(index) : null;
            String actual = index < published.size() ? published.get(index) : null;
            if (!java.util.Objects.equals(expected, actual)) {
                differences.add(new Difference(index + 1, expected, actual));
            }
        }
        return differences;
    }

    private record Guide(Path path, HowToPlay.Language edition, List<String> lines) { }
    private record Difference(int line, String appHelp, String published) { }
}
