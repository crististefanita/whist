package atf.tests.jvm;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.util.SourcePositions;
import java.nio.file.Path;
import java.util.List;

/** Stable fixture API; syntax parsing is owned and qualified by the shared library. */
public final class JavaSourceParser implements AutoCloseable {
    private final atf.governance.jvm.JavaSourceParser delegate = new atf.governance.jvm.JavaSourceParser();

    public CompilationUnitTree parse(String source) { return parseSource(source).unit(); }

    public ParsedSource parseSource(String source) {
        var unit = delegate.parse(source);
        return new ParsedSource(unit, delegate.positions());
    }

    public List<CompilationUnitTree> parseFiles(List<Path> files) {
        return parseSources(files).stream().map(ParsedSource::unit).toList();
    }

    public List<ParsedSource> parseSources(List<Path> files) {
        if (files.isEmpty()) return List.of();
        var units = delegate.parseFiles(files);
        var positions = delegate.positions();
        return units.stream().map(unit -> new ParsedSource(unit, positions)).toList();
    }

    @Override public void close() { delegate.close(); }

    public record ParsedSource(CompilationUnitTree unit, SourcePositions positions) { }
}
