package atf.tests.quality;

import atf.tests.jvm.AtfJavaSourceInventory;
import atf.tests.jvm.JvmSourceInventory;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Projects the literal Maven build-helper bridge without changing canonical source ownership. */
public final class MavenQualitySources {
    private MavenQualitySources() { }

    public static List<Root> inspect(Path project, String module) throws IOException {
        Path root = project.toRealPath();
        var policy = JvmSourceInventory.readPolicy(root);
        boolean declared = false;
        for (var entry : policy.path("mavenModules")) {
            declared |= module.equals(entry.asText());
        }
        if (!declared) {
            throw new IOException("QUALITY-SOURCE-OWNER: undeclared Maven module " + module);
        }
        JvmSourceInventory.scan(root, policy);
        Path owner = JvmSourceInventory.safeDirectory(root, module);
        var allowed = new HashSet<Path>();
        var result = new ArrayList<Root>();
        for (var source : AtfJavaSourceInventory.roots(root)) {
            allowed.add(source.directory());
            if (source.module().equals(owner)) {
                result.add(new Root(source.directory(), source.test() ? "test" : "main", "MAVEN_SOURCE_ROOT"));
            }
        }
        for (var source : policy.path("additionalSourceRoots")) {
            allowed.add(JvmSourceInventory.safeDirectory(root, source.path("path").asText()));
        }
        var pom = QualityXml.read(owner.resolve("pom.xml"), false);
        var plugins = QualityXml.children(QualityXml.child(QualityXml.child(pom, "build"), "plugins"), "plugin");
        for (var plugin : plugins) {
            if (!"org.codehaus.mojo".equals(QualityXml.text(plugin, "groupId"))
                    || !"build-helper-maven-plugin".equals(QualityXml.text(plugin, "artifactId"))) {
                continue;
            }
            for (var execution : QualityXml.children(QualityXml.child(plugin, "executions"), "execution")) {
                var goals = QualityXml.children(QualityXml.child(execution, "goals"), "goal");
                var role = goals.stream().map(goal -> goal.getTextContent().strip())
                        .filter(goal -> Set.of("add-source", "add-test-source").contains(goal)).toList();
                if (role.isEmpty()) {
                    continue;
                }
                String phase = QualityXml.text(execution, "phase");
                if (role.size() != 1 || !Set.of("validate", "initialize", "generate-sources", "generate-test-sources").contains(phase)) {
                    throw new IOException("QUALITY-SOURCE-PHASE: unsupported or ambiguous source bridge");
                }
                var configuration = QualityXml.child(execution, "configuration");
                if (!QualityXml.children(configuration, "skipAddSource").isEmpty()
                        || !QualityXml.children(configuration, "skipAddTestSource").isEmpty()) {
                    throw new IOException("QUALITY-SOURCE-SCOPE: unreviewed conditional source bridge");
                }
                var sources = QualityXml.children(QualityXml.child(configuration, "sources"), "source");
                if (sources.isEmpty()) {
                    throw new IOException("QUALITY-SOURCE-SCOPE: a source bridge must declare its inputs");
                }
                for (var source : sources) {
                    String literal = source.getTextContent().strip();
                    String relative = literal.startsWith("${project.basedir}/") ? literal.substring("${project.basedir}/".length()) : literal;
                    Path path = owner.resolve(relative).normalize();
                    if (relative.isBlank() || relative.contains("${") || Path.of(relative).isAbsolute()
                            || !path.startsWith(root) || !allowed.contains(path)) {
                        throw new IOException("QUALITY-SOURCE-ROOT: undeclared, indirect or escaping source bridge " + literal);
                    }
                    try {
                        path = atf.governance.sources.SourceRoot.resolveDirectory(root, root.relativize(path).toString().replace('\\', '/'));
                    } catch (IOException invalid) { throw new IOException("QUALITY-SOURCE-ROOT: undeclared, indirect or escaping source bridge " + literal, invalid); }
                    result.add(new Root(path, role.getFirst().equals("add-test-source") ? "test" : "main", "DECLARED_BUILD_HELPER_BRIDGE"));
                }
            }
        }
        var unique = new HashSet<Path>();
        for (var source : result) {
            if (!unique.add(source.path())) {
                throw new IOException("QUALITY-SOURCE-OVERLAP: duplicate source root " + source.path());
            }
        }
        return List.copyOf(result);
    }

    public record Root(Path path, String sourceSet, String declaration) { }
}
