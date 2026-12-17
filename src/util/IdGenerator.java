package util;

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




}
