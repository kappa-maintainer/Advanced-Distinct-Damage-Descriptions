package top.outlands.addd.dice;

import top.outlands.diceroller4j.expressions.IExpression;
import yeelp.distinctdamagedescriptions.api.DDDDamageType;

import java.util.List;

public record DiceProfile(List<Entry> entries) {

    public record Entry(DDDDamageType type, IExpression expression) {}
}
