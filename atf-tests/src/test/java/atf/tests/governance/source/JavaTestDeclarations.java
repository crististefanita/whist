package atf.tests.governance.source;

import atf.governance.jvm.JavaTestDeclarations.Unit;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Controlled string-fixture bridge; whole-project callers use one shared source context instead. */
final class JavaTestDeclarations {
    static final Set<String> SELECTORS = Set.of("SelectPackages", "SelectClasses", "IncludeTags", "IncludeEngines",
            "IncludeClassNamePatterns", "ExcludeTags", "ExcludePackages", "ExcludeClassNamePatterns");

    private JavaTestDeclarations() { }

    static Unit parse(String source) {
        try (var parser = open()) { return parser.parse(source); }
    }

    static Parser open() { return new Parser(); }

    static final class Parser implements AutoCloseable {
        private final atf.governance.jvm.JavaSourceParser parser = new atf.governance.jvm.JavaSourceParser();
        private final Map<String, Unit> fixtureFacts = new HashMap<>();
        private boolean closed;

        Unit parse(String source) {
            if (closed) throw new IllegalStateException("GOV-JAVA-PARSE: parser is closed");
            return fixtureFacts.computeIfAbsent(source,
                    value -> atf.governance.jvm.JavaTestDeclarations.describe(parser.parse(value), SELECTORS));
        }

        @Override public void close() {
            if (closed) return;
            closed = true;
            fixtureFacts.clear();
            parser.close();
        }
    }
}
