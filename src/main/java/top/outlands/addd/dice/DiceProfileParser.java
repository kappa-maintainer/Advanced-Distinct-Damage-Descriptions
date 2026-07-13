package top.outlands.addd.dice;

import top.outlands.addd.ADDD;
import top.outlands.diceroller4j.DiceExpressionCompiler;
import top.outlands.diceroller4j.InvalidExpressionException;
import top.outlands.diceroller4j.expressions.IExpression;
import yeelp.distinctdamagedescriptions.api.DDDDamageType;
import yeelp.distinctdamagedescriptions.api.impl.DDDBuiltInDamageType;
import yeelp.distinctdamagedescriptions.registries.DDDRegistries;

import java.util.ArrayList;
import java.util.List;

public final class DiceProfileParser {

    private DiceProfileParser() {}

    public static DiceProfile parse(String specification) {
        if (specification == null || specification.isBlank()) {
            ADDD.LOGGER.warn("Empty dice profile specification");
            return new DiceProfile(List.of());
        }
        String inner = specification.strip();
        if (!inner.startsWith("[") || !inner.endsWith("]")) {
            ADDD.LOGGER.warn("Invalid dice profile format (missing brackets): {}", specification);
            return new DiceProfile(List.of());
        }
        inner = inner.substring(1, inner.length() - 1).strip();
        if (inner.isEmpty()) {
            return new DiceProfile(List.of());
        }

        List<DiceProfile.Entry> entries = new ArrayList<>();
        String[] tuples = inner.split("\\)\\s*,\\s*\\(");

        for (String tuple : tuples) {
            String cleaned = tuple.strip();
            if (cleaned.startsWith("(")) {
                cleaned = cleaned.substring(1);
            }
            if (cleaned.endsWith(")")) {
                cleaned = cleaned.substring(0, cleaned.length() - 1);
            }

            int commaIdx = cleaned.indexOf(',');
            if (commaIdx < 0) {
                ADDD.LOGGER.warn("Invalid dice entry (missing comma): {}", cleaned);
                continue;
            }

            String typeStr = cleaned.substring(0, commaIdx).strip();
            String exprStr = cleaned.substring(commaIdx + 1).strip();

            DDDDamageType type = parseDamageType(typeStr);
            if (type == null) {
                ADDD.LOGGER.warn("Unknown damage type: {}", typeStr);
                continue;
            }

            if (exprStr.isEmpty()) {
                ADDD.LOGGER.warn("Empty dice expression for type: {}", typeStr);
                continue;
            }

            try {
                IExpression expr = DiceExpressionCompiler.compile(exprStr);
                entries.add(new DiceProfile.Entry(type, expr));
            } catch (InvalidExpressionException e) {
                ADDD.LOGGER.warn("Invalid dice expression '{}' for type {}: {}", exprStr, typeStr, e.getMessage());
            }
        }

        return new DiceProfile(entries);
    }

    static DDDDamageType parseDamageType(String s) {
        return switch (s) {
            case "s" -> DDDBuiltInDamageType.SLASHING;
            case "p" -> DDDBuiltInDamageType.PIERCING;
            case "b" -> DDDBuiltInDamageType.BLUDGEONING;
            default -> DDDRegistries.damageTypes.get(s);
        };
    }
}
