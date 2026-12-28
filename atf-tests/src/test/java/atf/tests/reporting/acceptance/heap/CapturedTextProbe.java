package atf.tests.reporting.acceptance.heap;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.jsoup.parser.StreamParser;

/** Checks exact authored values in PRE text, including values split between disclosures. */
final class CapturedTextProbe {
    private final int population;
    private final String body;
    private int matched;
    private String expected;
    private String tail = "";

    private CapturedTextProbe(int population, int characters) {
        this.population = population;
        this.body = "x".repeat(characters);
        this.expected = value(0);
    }

    static void verify(Path report, int population, int characters) throws IOException {
        var probe = new CapturedTextProbe(population, characters);
        try (var reader = Files.newBufferedReader(report); var parser = new StreamParser(Parser.htmlParser())) {
            parser.parse(reader, "");
            Element pre;
            while (probe.matched < population && (pre = parser.selectNext("pre")) != null) {
                probe.accept(pre.wholeText());
                pre.remove();
            }
        }
        if (probe.matched != population) throw new IOException("FULL_VALUE_PARITY: " + probe.matched + " / " + population);
    }

    private void accept(String text) {
        String window = tail + text;
        int start = 0;
        while (matched < population) {
            int found = window.indexOf(expected, start);
            if (found < 0) break;
            start = found + expected.length();
            if (++matched == population) return;
            expected = value(matched);
        }
        // Only a prefix of the next value may continue in another PRE block.
        tail = window.substring(Math.max(start, window.length() - expected.length() + 1));
    }

    private String value(int owner) {
        return "owner=" + owner + "; value=" + body + "; final=" + owner + ";";
    }
}
