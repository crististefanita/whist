package atf.tests.jvm;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceRules;
import atf.tests.jvm.JvmSourceInventory.SourceFile;
import java.util.ArrayList;
import java.util.List;

/** Native diagnostic adapter; Java syntax and lexical algorithms belong to the shared library. */
public final class SourceQualityRules {
    private SourceQualityRules() { }

    public static List<String> duplicateImports(String source) { return JavaSourceRules.duplicateImports(source); }

    public static Observation inspect(SourceFile file, String source, List<String> forbidden) {
        return inspect(file, JavaSourceFacts.parse(source), forbidden);
    }

    public static Observation inspect(SourceFile file, JavaSourceFacts facts, List<String> forbidden) {
        String expected = file.sourceRoot().relativize(file.file().getParent()).toString().replace('\\', '.').replace('/', '.');
        var observed = JavaSourceRules.observe(facts, expected, forbidden);
        var findings = new ArrayList<String>();
        if (!observed.packageMatches()) findings.add("GOV-PACKAGE-PATH: expected " + expected);
        observed.duplicateImports().forEach(value -> findings.add("GOV-IMPORT-DUPLICATE: " + value));
        return new Observation(observed.packageName(), List.copyOf(findings), observed.forbiddenReferences());
    }

    public record Observation(String packageName, List<String> findings, List<String> forbiddenReferences) { }
}
