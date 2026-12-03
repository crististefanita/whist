package atf.tests.jvm;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** JSON and diagnostic policy adapter; exact membership and stale-review checks are shared. */
public final class PackageCohesionRules {
    private PackageCohesionRules() { }

    public static List<String> check(Map<String, List<String>> inventory, int limit, JsonNode reviewed) {
        if (limit != 8) throw new IllegalArgumentException("GOV-SOURCE-CONFIG: cohesion limit must be eight");
        if (!reviewed.isObject()) throw new IllegalArgumentException("GOV-SOURCE-CONFIG: reviewedPackages must be an object");
        var profiles = new LinkedHashMap<String, atf.governance.packages.PackageCohesionRules.Review>();
        reviewed.properties().forEach(entry -> {
            var members = new ArrayList<String>();
            var declared = entry.getValue().path("files");
            boolean validMembers = declared.isArray();
            for (var member : declared) validMembers &= member.isTextual();
            if (validMembers) declared.forEach(member -> members.add(member.textValue()));
            profiles.put(entry.getKey(), new atf.governance.packages.PackageCohesionRules.Review(members,
                    explanation(entry.getValue(), "reason") ? entry.getValue().path("reason").textValue() : "",
                    explanation(entry.getValue(), "action") ? entry.getValue().path("action").textValue() : ""));
        });
        return atf.governance.packages.PackageCohesionRules.check(inventory, limit, profiles).stream().map(item ->
                item.kind() == atf.governance.packages.PackageCohesionRules.Kind.STALE ? "GOV-COHESION-STALE: " + item.scope()
                        : "GOV-COHESION: review " + item.scope() + " " + item.files()).toList();
    }

    static boolean explanation(JsonNode entry, String field) {
        JsonNode value = entry.path(field);
        return value.isTextual() && !value.textValue().isBlank();
    }
}
