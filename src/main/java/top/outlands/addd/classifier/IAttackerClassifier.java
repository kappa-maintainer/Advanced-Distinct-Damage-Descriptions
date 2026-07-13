package top.outlands.addd.classifier;

import yeelp.distinctdamagedescriptions.event.classification.DetermineDamageEvent;

import java.util.List;

@FunctionalInterface
public interface IAttackerClassifier {
    List<String> classify(DetermineDamageEvent event);
}
