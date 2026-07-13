package top.outlands.addd;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import top.outlands.addd.classifier.ClassifierPipeline;
import top.outlands.addd.dice.DiceProfileRegistry;
import top.outlands.addd.dice.DiceRollModifier;
import top.outlands.diceroller4j.RollCollector;
import yeelp.distinctdamagedescriptions.api.impl.DDDBuiltInDamageType;
import yeelp.distinctdamagedescriptions.event.classification.DetermineDamageEvent;

public class DamageEventHandler {

    private static final float COOLDOWN_THRESHOLD = 0.9F;
    private static final ThreadLocal<Boolean> isCrit = new ThreadLocal<>();
    private static final ThreadLocal<RollCollector> collector = ThreadLocal.withInitial(RollCollector::new);

    private final ClassifierPipeline pipeline;
    private final DiceProfileRegistry registry;

    public DamageEventHandler(ClassifierPipeline pipeline, DiceProfileRegistry registry) {
        this.pipeline = pipeline;
        this.registry = registry;
    }

    @SubscribeEvent
    public void onCrit(CriticalHitEvent event) {
        if (event.isVanillaCritical() || event.getDamageModifier() > 1.0F) {
            isCrit.set(true);
        }
    }

    @SubscribeEvent
    public void onDamage(DetermineDamageEvent event) {
        var keys = pipeline.classify(event);
        if (keys.isEmpty()) {
            return;
        }
        var result = registry.lookup(keys);
        if (result.isEmpty()) {
            return;
        }
        var lookupResult = result.get();
        var profile = lookupResult.profile();

        for (var type : DDDBuiltInDamageType.BUILT_IN_TYPES) {
            event.setDamage(type, 0);
        }

        boolean hasDifficultyOverride = lookupResult.key().contains("difficulty=");
        DiceRollModifier modifier = selectModifier(event, hasDifficultyOverride);

        RollCollector col = collector.get();
        col.clear();

        for (var entry : profile.entries()) {
            int resultValue = modifier.roll(entry.expression(), col);
            if (resultValue > 0) {
                event.setDamage(entry.type(), event.getDamage(entry.type()) + resultValue);
            }
        }

        isCrit.set(false);
    }

    private DiceRollModifier selectModifier(DetermineDamageEvent event, boolean hasDifficultyOverride) {
        if (Boolean.TRUE.equals(isCrit.get())) {
            return DiceRollModifier.CRIT;
        }
        Entity attacker = event.getTrueAttacker();
        if (attacker instanceof EntityPlayer player) {
            float cooldown = player.getCooledAttackStrength(0.0F);
            if (cooldown < COOLDOWN_THRESHOLD) {
                return DiceRollModifier.COOLDOWN_PARTIAL;
            }
        }
        if (hasDifficultyOverride) {
            return DiceRollModifier.DEFAULT;
        }
        var defender = event.getDefender();
        if (defender.world != null) {
            int diffId = defender.world.getDifficulty().getId();
            if (diffId <= 1) {
                return DiceRollModifier.COOLDOWN_PARTIAL;
            }
            if (diffId >= 3) {
                return DiceRollModifier.HARD;
            }
        }
        return DiceRollModifier.DEFAULT;
    }
}
