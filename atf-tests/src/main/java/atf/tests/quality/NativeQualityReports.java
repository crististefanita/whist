package atf.tests.quality;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import atf.governance.reports.NativeAnalyzerDocument;
import atf.governance.reports.NativeXmlReports;

/** Local enrollment and presentation policy over the shared native analyzer decoder. */
public final class NativeQualityReports {
    private static final Set<String> TOOLS = Set.of("checkstyle", "pmd", "cpd", "spotbugs");

    private NativeQualityReports() { }

    public static Report inspect(String tool, Path file, Set<Path> expectedSources, Set<Path> expectedBytecode)
            throws IOException {
        require(TOOLS.contains(tool), "QUALITY-TOOL: unknown producer");
        var document = document(tool, file);
        var observed = new LinkedHashSet<Path>();
        var findings = new ArrayList<Finding>();
        if (tool.equals("spotbugs")) {
            var actual = new LinkedHashSet<Path>();
            for (String jar : document.bytecodeFiles()) actual.add(Path.of(jar).toAbsolutePath().normalize());
            require(!expectedBytecode.isEmpty() && actual.equals(expectedBytecode), "QUALITY-COVERAGE: main/test bytecode population differs");
            for (var finding : document.observations())
                findings.add(new Finding(finding.rule(), finding.type(), 0, finding.message().strip()));
        } else {
            for (String input : document.sourceFiles()) {
                require(observed.add(source(input, expectedSources)), "QUALITY-COVERAGE: duplicate source");
            }
            if (tool.equals("cpd")) {
                for (var duplicate : document.duplications()) {
                    require(duplicate.tokens() >= 100, "QUALITY-COVERAGE: CPD token threshold narrowed");
                    for (var occurrence : duplicate.occurrences()) {
                        findings.add(new Finding("CPD_DUPLICATION", source(occurrence.file(), expectedSources).toString(),
                                occurrence.line(), duplicate.tokens() + " duplicated tokens"));
                    }
                }
            } else {
                for (var finding : document.observations()) {
                    findings.add(new Finding(finding.rule(), source(finding.file(), expectedSources).toString(),
                            Integer.parseInt(finding.line()), finding.message()));
                }
            }
        }
        if (tool.equals("checkstyle") || tool.equals("cpd")) {
            require(observed.equals(expectedSources), "QUALITY-COVERAGE: frozen main/test input population differs");
        }
        return new Report(tool, document.engineVersion(), expectedSources.size(), findings, document.suppressedObservations());
    }

    private static NativeAnalyzerDocument document(String tool, Path file) throws IOException {
        try { return NativeAnalyzerDocument.read(tool, file); }
        catch (NativeXmlReports.InvalidReport invalid) {
            String message = invalid.getMessage();
            if (message.equals("REPORT-PROCESSING: incomplete class resolution"))
                throw new IOException("QUALITY-PROCESSING: incomplete class resolution; owner: docs/governance/source/ATF_StaticAnalysis.md", invalid);
            String code = invalid.code().replace("REPORT-", "QUALITY-");
            throw new IOException(code + message.substring(invalid.code().length())
                    + "; owner: docs/governance/source/ATF_StaticAnalysis.md", invalid);
        } catch (IOException invalid) {
            throw new IOException("QUALITY-XML: restore well-formed local XML: " + file.getFileName(), invalid);
        }
    }

    private static Path source(String name, Set<Path> expected) throws IOException {
        require(!name.isBlank(), "QUALITY-XML: missing source path");
        Path path = Path.of(name).toAbsolutePath().normalize();
        require(expected.contains(path), "QUALITY-COVERAGE: foreign source " + path);
        return path;
    }

    private static void require(boolean valid, String message) throws IOException {
        if (!valid) {
            throw new IOException(message + "; owner: docs/governance/source/ATF_StaticAnalysis.md");
        }
    }

    public record Finding(String rule, String location, int line, String message) { }

    public record Report(String tool, String engineVersion, int inputFiles, List<Finding> findings, int suppressed) {
        public Report {
            findings = List.copyOf(findings);
        }
    }
}
