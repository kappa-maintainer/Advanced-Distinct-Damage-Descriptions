package top.outlands.addd.classifier;

import net.minecraft.entity.EntityLivingBase;
import yeelp.distinctdamagedescriptions.event.classification.DetermineDamageEvent;

import java.util.ArrayList;
import java.util.List;

public final class ClassifierPipeline {

    private final List<IAttackerClassifier> classifiers = new ArrayList<>();

    public ClassifierPipeline add(IAttackerClassifier classifier) {
        classifiers.add(classifier);
        return this;
    }

    public List<String> classify(DetermineDamageEvent event) {
        List<String> keys = new ArrayList<>();
        for (var classifier : classifiers) {
            keys.addAll(classifier.classify(event));
        }
        String diffCond = getDifficultyCondition(event);
        if (diffCond != null) {
            List<String> expanded = new ArrayList<>();
            for (String key : keys) {
                expanded.add(key.contains("|") ? key + "," + diffCond : key + "|" + diffCond);
            }
            expanded.addAll(keys);
            keys = expanded;
        }
        return keys;
    }

    private static String getDifficultyCondition(DetermineDamageEvent event) {
        EntityLivingBase defender = event.getDefender();
        if (defender.world == null) {
            return null;
        }
        int id = defender.world.getDifficulty().getId();
        return switch (id) {
            case 0 -> "difficulty=peaceful";
            case 1 -> "difficulty=easy";
            case 2 -> "difficulty=normal";
            case 3 -> "difficulty=hard";
            default -> null;
        };
    }

    public static ClassifierPipeline create() {
        return new ClassifierPipeline()
                .add(new PlayerItemClassifier())
                .add(new SlimeSizeClassifier())
                .add(new GenericEntityClassifier());
    }
}
