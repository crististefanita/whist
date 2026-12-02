package atf.tests.documentation.links;

import atf.tests.documentation.DocumentationGovernanceSupport.Violation;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Stable fixture API; the complete link algorithm belongs to the shared library. */
public final class DocumentationLocalLinks {
    public static void validate(Path file, Path root, List<String> lines, List<Violation> violations) {
        var shared = new ArrayList<atf.governance.documentation.DocumentationGovernanceSupport.Violation>();
        atf.governance.documentation.links.DocumentationLocalLinks.validate(file, root, lines, shared);
        shared.stream().map(item -> new Violation(item.code(), item.file(), item.line(), item.finding(), item.rule(), item.fix()))
            .forEach(violations::add);
    }

    private DocumentationLocalLinks() { }
}