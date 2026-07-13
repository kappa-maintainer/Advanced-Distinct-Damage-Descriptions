package top.outlands.addd.classifier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySlime;
import yeelp.distinctdamagedescriptions.event.classification.DetermineDamageEvent;

import java.util.Collections;
import java.util.List;

public final class SlimeSizeClassifier implements IAttackerClassifier {

    @Override
    public List<String> classify(DetermineDamageEvent event) {
        Entity trueAttacker = event.getTrueAttacker();
        if (trueAttacker == null) {
            return Collections.emptyList();
        }
        if (!(trueAttacker instanceof EntitySlime slime)) {
            return Collections.emptyList();
        }
        var entityKey = EntityList.getKey(trueAttacker);
        if (entityKey == null) {
            return Collections.emptyList();
        }
        String baseKey = "entity:" + entityKey;
        int size = slime.getSlimeSize();
        return List.of(baseKey + "|slime_size=" + size, baseKey);
    }
}
