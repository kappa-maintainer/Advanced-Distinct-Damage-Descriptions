package top.outlands.addd.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConfigParseUtilsTest {

    @Test
    void parseBracketList_stripsBracketsAndSplits() {
        String[] result = ConfigParseUtils.parseBracketList("[1,2,4]");
        assertArrayEquals(new String[]{"1", "2", "4"}, result);
    }

    @Test
    void parseBracketList_handlesWhitespace() {
        String[] result = ConfigParseUtils.parseBracketList("[ easy , normal , hard ]");
        assertArrayEquals(new String[]{"easy", "normal", "hard"}, result);
    }

    @Test
    void parseBracketList_noBrackets() {
        String[] result = ConfigParseUtils.parseBracketList("a,b,c");
        assertArrayEquals(new String[]{"a", "b", "c"}, result);
    }

    @Test
    void parseBracketList_singleElement() {
        String[] result = ConfigParseUtils.parseBracketList("[1]");
        assertArrayEquals(new String[]{"1"}, result);
    }

    @Test
    void splitSpecs_oneSpec() {
        List<String> result = ConfigParseUtils.splitSpecs("[(b,d2)]");
        assertEquals(1, result.size());
        assertEquals("[(b,d2)]", result.getFirst());
    }

    @Test
    void splitSpecs_twoSpecs() {
        List<String> result = ConfigParseUtils.splitSpecs("[(b,d2)],[(s,1d8)]");
        assertEquals(2, result.size());
        assertEquals("[(b,d2)]", result.get(0));
        assertEquals("[(s,1d8)]", result.get(1));
    }

    @Test
    void splitSpecs_threeSpecsWithMultiType() {
        List<String> result = ConfigParseUtils.splitSpecs("[(b,d2)],[(b,1d4)],[(b,1d6),(ddd_fire,d4)]");
        assertEquals(3, result.size());
        assertEquals("[(b,d2)]", result.get(0));
        assertEquals("[(b,1d4)]", result.get(1));
        assertEquals("[(b,1d6),(ddd_fire,d4)]", result.get(2));
    }

    @Test
    void splitSpecs_whitespaceHandling() {
        List<String> result = ConfigParseUtils.splitSpecs("[(b, d2)] , [(s,1d8)]");
        assertEquals(2, result.size());
        assertEquals("[(b, d2)]", result.get(0));
        assertEquals("[(s,1d8)]", result.get(1));
    }

    @Test
    void productOfLengths_singleAxis() {
        String[][] axes = {{"1", "2", "4"}};
        assertEquals(3, ConfigParseUtils.productOfLengths(axes));
    }

    @Test
    void productOfLengths_twoAxes() {
        String[][] axes = {{"1", "2", "4"}, {"easy", "normal", "hard"}};
        assertEquals(9, ConfigParseUtils.productOfLengths(axes));
    }

    @Test
    void productOfLengths_empty() {
        assertEquals(1, ConfigParseUtils.productOfLengths(new String[0][0]));
    }

    @Test
    void findIndex_present() {
        assertEquals(1, ConfigParseUtils.findIndex(new String[]{"1", "2", "4"}, "2"));
    }

    @Test
    void findIndex_absent() {
        assertEquals(-1, ConfigParseUtils.findIndex(new String[]{"1", "2", "4"}, "5"));
    }

    @Test
    void findIndex_first() {
        assertEquals(0, ConfigParseUtils.findIndex(new String[]{"1", "2", "4"}, "1"));
    }

    @Test
    void findIndex_last() {
        assertEquals(2, ConfigParseUtils.findIndex(new String[]{"1", "2", "4"}, "4"));
    }

    @Test
    void matrixIndex_rowMajor_firstSlowest() {
        String[][] values = {{"1", "2", "4"}, {"easy", "normal", "hard"}};

        // slime_size=1, difficulty=easy → index 0
        assertEquals(0, computeMatrixIndex(values, new String[]{"1", "easy"}));
        // slime_size=1, difficulty=normal → index 1
        assertEquals(1, computeMatrixIndex(values, new String[]{"1", "normal"}));
        // slime_size=1, difficulty=hard → index 2
        assertEquals(2, computeMatrixIndex(values, new String[]{"1", "hard"}));

        // slime_size=2 → index 3,4,5
        assertEquals(3, computeMatrixIndex(values, new String[]{"2", "easy"}));
        assertEquals(4, computeMatrixIndex(values, new String[]{"2", "normal"}));
        assertEquals(5, computeMatrixIndex(values, new String[]{"2", "hard"}));

        // slime_size=4 → index 6,7,8
        assertEquals(6, computeMatrixIndex(values, new String[]{"4", "easy"}));
        assertEquals(7, computeMatrixIndex(values, new String[]{"4", "normal"}));
        assertEquals(8, computeMatrixIndex(values, new String[]{"4", "hard"}));
    }

    @Test
    void matrixIndex_singleAxis() {
        String[][] values = {{"1", "2", "4"}};
        assertEquals(0, computeMatrixIndex(values, new String[]{"1"}));
        assertEquals(1, computeMatrixIndex(values, new String[]{"2"}));
        assertEquals(2, computeMatrixIndex(values, new String[]{"4"}));
    }

    @Test
    void matrixIndex_threeAxes_rowMajor() {
        String[][] values = {{"x", "y"}, {"1", "2"}, {"a", "b", "c"}};
        // 2×2×3=12; first slowest, last fastest
        // (x,1,a)=0, (x,1,b)=1, (x,1,c)=2, (x,2,a)=3, (x,2,b)=4, (x,2,c)=5
        // (y,1,a)=6, (y,1,b)=7, (y,1,c)=8, (y,2,a)=9, (y,2,b)=10,(y,2,c)=11

        assertEquals(0, computeMatrixIndex(values, new String[]{"x", "1", "a"}));
        assertEquals(1, computeMatrixIndex(values, new String[]{"x", "1", "b"}));
        assertEquals(2, computeMatrixIndex(values, new String[]{"x", "1", "c"}));
        assertEquals(3, computeMatrixIndex(values, new String[]{"x", "2", "a"}));
        assertEquals(4, computeMatrixIndex(values, new String[]{"x", "2", "b"}));
        assertEquals(5, computeMatrixIndex(values, new String[]{"x", "2", "c"}));
        assertEquals(6, computeMatrixIndex(values, new String[]{"y", "1", "a"}));
        assertEquals(7, computeMatrixIndex(values, new String[]{"y", "1", "b"}));
        assertEquals(8, computeMatrixIndex(values, new String[]{"y", "1", "c"}));
        assertEquals(9, computeMatrixIndex(values, new String[]{"y", "2", "a"}));
        assertEquals(10, computeMatrixIndex(values, new String[]{"y", "2", "b"}));
        assertEquals(11, computeMatrixIndex(values, new String[]{"y", "2", "c"}));
    }

    @Test
    void matrixKeyFormat_twoClassifiers() {
        String key = buildMatrixKey("entity:minecraft:slime",
                new String[]{"slime_size", "difficulty"},
                new String[]{"2", "hard"});
        assertEquals("entity:minecraft:slime|slime_size=2,difficulty=hard", key);
    }

    @Test
    void matrixKeyFormat_singleClassifier() {
        String key = buildMatrixKey("entity:minecraft:slime",
                new String[]{"slime_size"},
                new String[]{"1"});
        assertEquals("entity:minecraft:slime|slime_size=1", key);
    }

    private static int computeMatrixIndex(String[][] values, String[] current) {
        int index = 0;
        int stride = 1;
        for (int i = values.length - 1; i >= 0; i--) {
            int valIdx = ConfigParseUtils.findIndex(values[i], current[i]);
            index += valIdx * stride;
            stride *= values[i].length;
        }
        return index;
    }

    private static String buildMatrixKey(String baseKey, String[] names, String[] currentValues) {
        StringBuilder keyBuilder = new StringBuilder(baseKey);
        for (int i = 0; i < names.length; i++) {
            keyBuilder.append(i == 0 ? '|' : ',');
            keyBuilder.append(names[i]).append('=').append(currentValues[i]);
        }
        return keyBuilder.toString();
    }
}
