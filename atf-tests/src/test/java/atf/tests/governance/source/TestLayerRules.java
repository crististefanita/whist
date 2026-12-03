package atf.tests.governance.source;

import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaTestDeclarations.Definition;
import atf.governance.jvm.JavaTestDeclarations.Type;
import atf.governance.jvm.JavaTestDeclarations.Unit;
import atf.tests.jvm.AtfJavaSourceInventory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Whist marker and suite policy; the shared library owns AST declarations and composed annotation resolution. */
public final class TestLayerRules {
    private static final Set<String> LAYER_ANNOTATIONS = Set.of("@AtfUnitTest", "@AtfComponentTest", "@AtfIntegrationTest", "@AtfE2eTest");
    private static final Set<String> TEST_METHODS = Set.of("Test", "ParameterizedTest", "TestFactory", "TestTemplate", "RepeatedTest");
    private static final Set<String> SUITES = Set.of("Suite", "SelectPackages");

    record Inspection(String type, boolean executable, List<String> layers) { }

    public record ExecutableSource(String module, String name, List<String> layers, boolean suite, String source) { }

    private TestLayerRules() { }

    public static List<ExecutableSource> executableSources(Path root) throws Exception {
        var roots = AtfJavaSourceInventory.roots(root);
        var result = new ArrayList<ExecutableSource>();
        try (var context = JavaSourceContext.analyze(root, AtfJavaSourceInventory.allSources(root))) {
            var units = units(context);
            var annotations = atf.governance.jvm.JavaTestDeclarations.annotations(units.values());
            for (var sourceRoot : roots) if (sourceRoot.test()) {
                for (Path file : AtfJavaSourceInventory.files(sourceRoot.directory())) {
                    var source = context.source(file);
                    var unit = units.get(source.path());
                    for (var type : unit.types()) if (executable(type)) result.add(new ExecutableSource(
                            root.relativize(sourceRoot.module()).toString().replace('\\', '/'), unit.packageName() + "." + type.name(),
                            atf.governance.jvm.JavaTestDeclarations.resolve(type, unit, annotations, LAYER_ANNOTATIONS),
                            !atf.governance.jvm.JavaTestDeclarations.resolve(type, unit, annotations, Set.of("@Suite")).isEmpty(), source.text()));
                }
            }
        }
        return List.copyOf(result);
    }

    private static Map<Path, Unit> units(JavaSourceContext context) {
        var result = new LinkedHashMap<Path, Unit>();
        for (var source : context.sources()) result.put(source.path(),
                atf.governance.jvm.JavaTestDeclarations.describe(source.facts(), JavaTestDeclarations.SELECTORS));
        return Map.copyOf(result);
    }

    public static Map<String, List<String>> suiteSelectors(String source, Map<String, String> knownTypes) {
        var unit = JavaTestDeclarations.parse(source);
        var selectors = new HashMap<>(unit.types().getFirst().selectors());
        if (selectors.containsKey("SelectClasses")) selectors.put("SelectClasses", selectors.get("SelectClasses").stream()
                .map(name -> unit.qualified(name, knownTypes)).toList());
        return Map.copyOf(selectors);
    }

    public static boolean isConcreteExecutable(String source) { return JavaTestDeclarations.parse(source).types().stream().anyMatch(TestLayerRules::executable); }

    public static List<String> declaredLayers(String source, Map<String, String> annotations) {
        return declaredAnnotations(source, annotations, LAYER_ANNOTATIONS);
    }

    static List<Inspection> inspect(String source, Map<String, String> annotations) {
        try (var parser = JavaTestDeclarations.open()) { return inspect(source, annotations, parser); }
    }

    static List<Inspection> inspect(String source, Map<String, String> annotations, JavaTestDeclarations.Parser parser) {
        var unit = parser.parse(source);
        var definitions = definitions(annotations, parser);
        return unit.types().stream().map(type -> new Inspection(type.name(), executable(type),
                atf.governance.jvm.JavaTestDeclarations.resolve(type, unit, definitions, LAYER_ANNOTATIONS))).toList();
    }

    public static List<String> declaredAnnotations(String source, Map<String, String> annotations, Set<String> terminals) {
        try (var parser = JavaTestDeclarations.open()) {
            var unit = parser.parse(source);
            var selected = unit.types().stream().filter(TestLayerRules::executable).findFirst()
                    .orElse(unit.types().isEmpty() ? null : unit.types().getFirst());
            return selected == null ? List.of() : atf.governance.jvm.JavaTestDeclarations.resolve(selected, unit, definitions(annotations, parser), terminals);
        }
    }

    private static Map<String, Definition> definitions(Map<String, String> sources, JavaTestDeclarations.Parser parser) {
        var result = new LinkedHashMap<String, Definition>();
        sources.forEach((name, text) -> {
            var unit = parser.parse(text);
            if (!unit.types().isEmpty()) result.put(name, new Definition(unit, unit.types().getFirst()));
        });
        return Map.copyOf(result);
    }

    private static boolean executable(Type type) {
        return atf.governance.jvm.JavaTestDeclarations.executable(type, SUITES, TEST_METHODS, "Nested");
    }

    public static Map<String, String> annotationSources(Path root) throws Exception {
        try (var context = JavaSourceContext.analyze(root, AtfJavaSourceInventory.allSources(root))) {
            var result = new LinkedHashMap<String, String>();
            atf.governance.jvm.JavaTestDeclarations.annotations(units(context).values()).forEach((name, definition) ->
                    result.put(name, definition.unit().header() + definition.type().annotationSource()));
            return Map.copyOf(result);
        }
    }
}
