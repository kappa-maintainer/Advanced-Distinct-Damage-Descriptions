package top.outlands.addd.dice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DiceProfileRegistry {

    public record LookupResult(String key, DiceProfile profile) {}

    private final Map<String, DiceProfile> map = new HashMap<>();

    public void register(String key, DiceProfile profile) {
        map.put(key, profile);
    }

    public Optional<LookupResult> lookup(List<String> keys) {
        for (String key : keys) {
            DiceProfile profile = map.get(key);
            if (profile != null) {
                return Optional.of(new LookupResult(key, profile));
            }
        }
        return Optional.empty();
    }

    public int size() {
        return map.size();
    }
}
