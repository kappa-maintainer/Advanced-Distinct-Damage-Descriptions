package top.outlands.addd.classifier;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import yeelp.distinctdamagedescriptions.event.classification.DetermineDamageEvent;

import java.util.Collections;
import java.util.List;

public final class PlayerItemClassifier implements IAttackerClassifier {

    @Override
    public List<String> classify(DetermineDamageEvent event) {
        Entity trueAttacker = event.getTrueAttacker();
        if (trueAttacker == null) {
            return Collections.emptyList();
        }
        if (!(trueAttacker instanceof EntityPlayer player)) {
            return Collections.emptyList();
        }
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty()) {
            return Collections.emptyList();
        }
        var registryName = held.getItem().getRegistryName();
        if (registryName == null) {
            return Collections.emptyList();
        }
        return List.of("item:" + registryName);
    }
}
