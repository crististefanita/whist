package atf.tests.governance.source.quality;

import atf.tests.quality.NativeQualityReports;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

final class QualityReportFixture {
    final Path root;
    final Path main;
    final Path test;
    final Set<Path> sources;
    final Set<Path> bytecode;

    QualityReportFixture(Path root) {
        this.root = root;
        main = root.resolve("src/main/java/example/Card.java");
        test = root.resolve("src/test/java/example/CardTest.java");
        sources = Set.of(main, test);
        bytecode = Set.of(root.resolve("target/classes"), root.resolve("target/test-classes"));
    }

    Path report(String tool, String content) throws IOException {
        Path file = root.resolve(tool + ".xml");
        Files.writeString(file, content);
        return file;
    }

    NativeQualityReports.Report inspect(String tool, Path report) throws IOException {
        return NativeQualityReports.inspect(tool, report, sources, bytecode);
    }

    String checkstyle() {
        return "<checkstyle version=\"14.5.0\"><file name=\"" + path(main) + "\">"
                + "<error line=\"7\" severity=\"error\" message=\"Empty statement\" source=\"EmptyStatementCheck\"/>"
                + "</file><file name=\"" + path(test) + "\"/></checkstyle>";
    }

    String pmd() {
        return "<pmd xmlns=\"http://pmd.sourceforge.net/report/2.0.0\" version=\"7.17.0\" timestamp=\"2026-12-02T00:00:00Z\">"
                + "<file name=\"" + path(main) + "\"><violation rule=\"UnusedPrivateField\" beginline=\"4\">Unused field</violation></file></pmd>";
    }

    String cpd() {
        return "<pmd-cpd xmlns=\"https://pmd-code.org/schema/cpd-report\" pmdVersion=\"7.17.0\">"
                + "<file path=\"" + path(main) + "\"/><file path=\"" + path(test) + "\"/>"
                + "<duplication tokens=\"100\"><file path=\"" + path(main) + "\" line=\"1\"/>"
                + "<file path=\"" + path(test) + "\" line=\"3\"/></duplication></pmd-cpd>";
    }

    String spotbugs() {
        return spotbugs(0);
    }

    String spotbugs(int missingClasses) {
        return "<BugCollection version=\"4.10.5\"><Project><Jar>" + path(root.resolve("target/classes"))
                + "</Jar><Jar>" + path(root.resolve("target/test-classes")) + "</Jar></Project>"
                + "<BugInstance type=\"NP_NULL_ON_SOME_PATH\"><Class classname=\"example.Card\"/>"
                + "<LongMessage>Possible null dereference</LongMessage></BugInstance>"
                + "<Errors errors=\"0\" missingClasses=\"" + missingClasses + "\"/>"
                + "<FindBugsSummary total_bugs=\"1\"/></BugCollection>";
    }

    private static String path(Path path) {
        return path.toString().replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;");
    }
}
