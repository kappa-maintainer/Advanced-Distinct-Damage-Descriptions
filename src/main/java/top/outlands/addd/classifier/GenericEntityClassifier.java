package top.outlands.addd.classifier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.player.EntityPlayer;
import yeelp.distinctdamagedescriptions.event.classification.DetermineDamageEvent;

import java.util.Collections;
import java.util.List;

public final class GenericEntityClassifier implements IAttackerClassifier {

    @Override
    public List<String> classify(DetermineDamageEvent event) {
        Entity trueAttacker = event.getTrueAttacker();
        switch (trueAttacker) {
            case null -> {
                return Collections.emptyList();
            }
            case EntityPlayer _, EntitySlime _ -> {
                return Collections.emptyList();
            }
            default -> {
            }
        }
        var entityKey = EntityList.getKey(trueAttacker);
        if (entityKey == null) {
            return Collections.emptyList();
        }
        return List.of("entity:" + entityKey);
    }
}
