package atf.tests.jvm;

import atf.governance.jvm.JavaDeclarationSpacing;
import atf.governance.jvm.JavaSourceFacts;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Whist selects a blank before leading comments; the shared library owns declaration and gap analysis. */
public final class JavaMethodSpacing {
    private JavaMethodSpacing() { }

    public static List<Finding> inspect(String source) { return inspect(JavaSourceFacts.parse(source), source); }

    public static List<Finding> inspect(JavaSourceFacts facts, String source) {
        return JavaDeclarationSpacing.inspect(facts, source, JavaDeclarationSpacing.GapPolicy.BEFORE_LEADING_COMMENTS).stream()
                .map(item -> new Finding(item.line(), item.insertionOffset(), item.method())).toList();
    }

    public static Map<Path, List<Finding>> inspectFiles(List<Path> files) throws IOException {
        var result = new LinkedHashMap<Path, List<Finding>>();
        try (var parser = new atf.governance.jvm.JavaSourceParser()) {
            var trees = parser.parseFiles(files);
            if (trees.isEmpty()) return Map.of();
            var positions = parser.positions();
            for (var tree : trees) {
                String text = tree.getSourceFile().getCharContent(true).toString();
                var findings = inspect(JavaSourceFacts.fromParsed(text, tree, positions), text);
                if (!findings.isEmpty()) result.put(Path.of(tree.getSourceFile().toUri()), findings);
            }
        }
        return Collections.unmodifiableMap(result);
    }

    /** Zero-based UTF-16 offset follows the preceding declaration, before the next comments or annotations. */
    public record Finding(int line, int insertionOffset, String method) { }
}
