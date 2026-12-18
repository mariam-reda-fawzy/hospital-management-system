package util;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class IdGenerator {

    private final Map<String , Integer> id = new HashMap<>();

    public String nextId(String prefix) {
        Validations.validateNotBlank(prefix, "Prefix of the ID");
        String key = prefix.trim();

        int next = id.getOrDefault(key, 0) + 1;
        id.put(key, next);

        return key + "-" + String.format("%04d", next);
    }

    /**
     * After loading saved records, continue numbering after the highest saved ID,
     * e.g. saved "INV-0005" makes the next invoice "INV-0006" instead of a duplicate "INV-0001".
     */
    public void continueAfter(String prefix, Collection<String> existingIds) {
        Validations.validateNotBlank(prefix, "Prefix of the ID");
        String key = prefix.trim();
        int highest = id.getOrDefault(key, 0);
        for (String existing : existingIds) {
            if (existing != null && existing.startsWith(key + "-")) {
                try {
                    highest = Math.max(highest, Integer.parseInt(existing.substring(key.length() + 1)));
                } catch (NumberFormatException ignored) {
                    // Not one of ours; skip it.
                }
            }
        }
        id.put(key, highest);
    }
}
