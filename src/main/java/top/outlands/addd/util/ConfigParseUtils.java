package top.outlands.addd.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class ConfigParseUtils {

    private ConfigParseUtils() {}

    public static String[] parseBracketList(String s) {
        s = s.strip();
        if (s.startsWith("[") && s.endsWith("]")) {
            s = s.substring(1, s.length() - 1);
        }
        return Arrays.stream(s.split(","))
                .map(String::strip)
                .toArray(String[]::new);
    }

    public static List<String> splitSpecs(String specs) {
        List<String> result = new ArrayList<>();
        int depth = 0;
        StringBuilder current = new StringBuilder();
        for (char c : specs.strip().toCharArray()) {
            if (c == '[') depth++;
            else if (c == ']') depth--;
            if (c == ',' && depth == 0) {
                result.add(current.toString().strip());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        String last = current.toString().strip();
        if (!last.isEmpty()) result.add(last);
        return result;
    }

    public static int productOfLengths(String[][] arrays) {
        int product = 1;
        for (String[] arr : arrays) {
            product *= arr.length;
        }
        return product;
    }

    public static int findIndex(String[] array, String value) {
        for (int i = 0; i < array.length; i++) {
            if (array[i].equals(value)) return i;
        }
        return -1;
    }
}
