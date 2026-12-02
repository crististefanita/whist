package atf.tests.governance.configuration;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Checks project ownership without changing the libraries' explicit override rules. */
final class ConfigurationLayout {
    static List<String> inspect(Path root) {
        var findings = new ArrayList<String>();
        Path canonical = root.resolve("config/atf.yaml");
        if (!Files.isRegularFile(canonical, LinkOption.NOFOLLOW_LINKS))
            findings.add("CONFIG-CANONICAL-MISSING config/atf.yaml: restore the canonical project configuration");
        for (String name : List.of("atf.yaml", "atf.yml", "config/atf.yml"))
            if (Files.exists(root.resolve(name), LinkOption.NOFOLLOW_LINKS))
                findings.add("CONFIG-DUPLICATE " + name + ": merge settings into config/atf.yaml and remove the competing file");
        return List.copyOf(findings);
    }

    private ConfigurationLayout() { }
}
