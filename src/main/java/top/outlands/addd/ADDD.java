package top.outlands.addd;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import top.outlands.addd.classifier.ClassifierPipeline;
import top.outlands.addd.config.ModConfig;
import top.outlands.addd.dice.DiceProfile;
import top.outlands.addd.dice.DiceProfileParser;
import top.outlands.addd.dice.DiceProfileRegistry;
import top.outlands.addd.util.ConfigParseUtils;
import yeelp.distinctdamagedescriptions.ModConsts;

import java.util.List;

@Mod(modid = Reference.MOD_ID, name = Reference.MOD_NAME, version = Reference.VERSION, dependencies = "required-after:" + ModConsts.MODID + "@[1.9.0,)")
public class ADDD {

    public static final Logger LOGGER = LogManager.getLogger(Reference.MOD_NAME);

    public static final DiceProfileRegistry DICE_REGISTRY = new DiceProfileRegistry();
    public static final ClassifierPipeline CLASSIFIER_PIPELINE = ClassifierPipeline.create();

    @Mod.EventHandler
    public void init(FMLPostInitializationEvent event) {
        loadConfigEntries(ModConfig.itemDiceDamage, "item:");
        loadConfigEntries(ModConfig.entityDiceDamage, "entity:");

        LOGGER.info("Loaded {} dice profiles", DICE_REGISTRY.size());

        MinecraftForge.EVENT_BUS.register(new DamageEventHandler(CLASSIFIER_PIPELINE, DICE_REGISTRY));
    }

    private static void loadConfigEntries(String[] entries, String prefix) {
        for (String entry : entries) {
            if (entry.startsWith("@")) {
                loadMatrixEntry(entry.substring(1), prefix);
                continue;
            }
            int sepIdx = entry.indexOf(';');
            if (sepIdx < 0) {
                LOGGER.warn("Invalid dice config entry (missing ';'): {}", entry);
                continue;
            }
            String key = prefix + entry.substring(0, sepIdx).strip();
            String spec = entry.substring(sepIdx + 1).strip();

            var profile = DiceProfileParser.parse(spec);
            DICE_REGISTRY.register(key, profile);
        }
    }

    private static void loadMatrixEntry(String matrixStr, String prefix) {
        String[] parts = matrixStr.split(";");
        if (parts.length < 2) {
            LOGGER.warn("Invalid matrix entry (missing classifiers or specs): {}", matrixStr);
            return;
        }

        int firstColon = parts[0].indexOf(':');
        int secondColon = parts[0].indexOf(':', firstColon + 1);
        if (secondColon < 0) {
            LOGGER.warn("Invalid matrix entry (bad registry format): {}", matrixStr);
            return;
        }
        String registry = parts[0].substring(0, secondColon);

        int numClassifiers = parts.length - 1;
        String[] classifierNames = new String[numClassifiers];
        String[][] classifierValues = new String[numClassifiers][];

        String firstDef = parts[0].substring(secondColon + 1);
        int eqIdx = firstDef.indexOf('=');
        classifierNames[0] = firstDef.substring(0, eqIdx);
        classifierValues[0] = ConfigParseUtils.parseBracketList(firstDef.substring(eqIdx + 1));

        for (int i = 1; i < numClassifiers; i++) {
            eqIdx = parts[i].indexOf('=');
            classifierNames[i] = parts[i].substring(0, eqIdx);
            classifierValues[i] = ConfigParseUtils.parseBracketList(parts[i].substring(eqIdx + 1));
        }

        List<String> specList = ConfigParseUtils.splitSpecs(parts[parts.length - 1]);
        int expected = ConfigParseUtils.productOfLengths(classifierValues);
        if (specList.size() != expected) {
            LOGGER.warn("Invalid matrix entry: expected {} specs but got {}: {}", expected, specList.size(), matrixStr);
            return;
        }

        DiceProfile[] profiles = new DiceProfile[specList.size()];
        for (int i = 0; i < specList.size(); i++) {
            profiles[i] = DiceProfileParser.parse(specList.get(i));
        }

        expandAndRegister(prefix + registry, classifierNames, classifierValues, profiles, new String[numClassifiers], 0);
    }

    private static void expandAndRegister(String baseKey, String[] names, String[][] values,
            DiceProfile[] profiles, String[] currentValues, int depth) {
        if (depth == names.length) {
            int index = 0;
            int stride = 1;
            for (int i = names.length - 1; i >= 0; i--) {
                int valIdx = ConfigParseUtils.findIndex(values[i], currentValues[i]);
                index += valIdx * stride;
                stride *= values[i].length;
            }
            StringBuilder keyBuilder = new StringBuilder(baseKey);
            for (int i = 0; i < names.length; i++) {
                keyBuilder.append(i == 0 ? '|' : ',');
                keyBuilder.append(names[i]).append('=').append(currentValues[i]);
            }
            DICE_REGISTRY.register(keyBuilder.toString(), profiles[index]);
            return;
        }
        for (String val : values[depth]) {
            currentValues[depth] = val;
            expandAndRegister(baseKey, names, values, profiles, currentValues, depth + 1);
        }
    }
}
