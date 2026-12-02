package atf.tests.jvm;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TreeScanner;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Syntax-only spacing checks share the governed inventory and never resolve application dependencies. */
public final class JavaMethodSpacing {
    private JavaMethodSpacing() { }

    public static List<Finding> inspect(String source) {
        try (var parser = new JavaSourceParser()) {
            return inspect(parser.parseSource(source), source);
        }
    }

    public static Map<Path, List<Finding>> inspectFiles(List<Path> files) throws IOException {
        var result = new LinkedHashMap<Path, List<Finding>>();
        try (var parser = new JavaSourceParser()) {
            for (var parsed : parser.parseSources(files)) {
                var input = parsed.unit().getSourceFile();
                var findings = inspect(parsed, input.getCharContent(true).toString());
                if (!findings.isEmpty()) result.put(Path.of(input.toUri()), findings);
            }
        }
        return Collections.unmodifiableMap(result);
    }

    private static List<Finding> inspect(JavaSourceParser.ParsedSource parsed, String source) {
        var result = new ArrayList<Finding>();
        new TreeScanner<Void, Void>() {
            @Override
            public Void visitClass(ClassTree type, Void unused) {
                Tree previous = null;
                for (Tree member : type.getMembers()) {
                    if (previous instanceof MethodTree && member instanceof MethodTree method) {
                        int end = Math.toIntExact(parsed.positions().getEndPosition(parsed.unit(), previous));
                        int start = Math.toIntExact(parsed.positions().getStartPosition(parsed.unit(), member));
                        if (end < 0 || start < end)
                            throw new IllegalStateException("GOV-METHOD-SPACING: missing declaration positions");
                        if (!hasBlankLine(source.substring(end, start))) {
                            result.add(new Finding(Math.toIntExact(parsed.unit().getLineMap().getLineNumber(start)),
                                    end, method.getName().toString()));
                        }
                    }
                    previous = member;
                }
                return super.visitClass(type, unused);
            }
        }.scan(parsed.unit(), null);
        return List.copyOf(result);
    }

    private static boolean hasBlankLine(String gap) {
        String normalized = gap.replaceAll("(?s)/\\*.*?\\*/", "x").replaceAll("//[^\\r\\n]*", "x")
                .replace("\r\n", "\n").replace('\r', '\n');
        String[] lines = normalized.split("\n", -1);
        for (int line = 1; line < lines.length - 1; line++) {
            if (lines[line].isBlank()) return true;
            return false;
        }
        return false;
    }

    /** Zero-based UTF-16 offset follows the preceding declaration, before the next comments or annotations. */
    public record Finding(int line, int insertionOffset, String method) { }
}
