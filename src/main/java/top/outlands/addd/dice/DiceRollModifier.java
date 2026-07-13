package top.outlands.addd.dice;

import top.outlands.diceroller4j.RollCollector;
import top.outlands.diceroller4j.expressions.IExpression;

@FunctionalInterface
public interface DiceRollModifier {
    int roll(IExpression expression, RollCollector collector);

    DiceRollModifier DEFAULT = IExpression::roll;

    DiceRollModifier CRIT = (expr, collector) -> {
        int first = expr.roll(collector);
        int second = expr.roll(collector);
        return first + second;
    };

    DiceRollModifier COOLDOWN_PARTIAL = (expr, collector) -> {
        int first = expr.roll(collector);
        int second = expr.roll(collector);
        return Math.min(first, second);
    };

    DiceRollModifier HARD = (expr, collector) -> {
        int first = expr.roll(collector);
        int second = expr.roll(collector);
        return Math.max(first, second);
    };
}
