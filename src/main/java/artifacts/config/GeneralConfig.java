package artifacts.config;

import artifacts.config.value.ConfigValue;
import artifacts.config.value.ValueTypes;

import java.util.function.Supplier;

public final class GeneralConfig extends ConfigManager {

    public final ConfigValue<Double> unlootedChestMimicChance = define("unlootedChestMimicChance", ValueTypes.FRACTION, 0.05D)
            .descriptionLine("Chance for a previously unlooted Overworld chest to become a mimic on its first opening or break")
            .build();

    public final Supplier<Double> artifactRarity
            = define("artifactRarity", ValueTypes.NON_NEGATIVE_DOUBLE, 1.0)
            .descriptionLine("Affects how common artifacts are in chests")
            .descriptionLine("Values above 1 will make artifacts rarer, values between 0 and 1 will make artifacts more common")
            .descriptionLine("Doubling this value will make artifacts approximately twice as hard to find, and vice versa")
            .descriptionLine("To prevent artifacts from appearing as chest loot, set this to 10000.")
            .build();

    public final Supplier<Double> entityEquipmentChance
            = define("entityEquipmentChance", ValueTypes.FRACTION, 0.001D)
            .descriptionLine("The chance that a skeleton, zombie or piglin spawns with an artifact equipped")
            .build();

    public final Supplier<Double> archaeologyChance
            = define("archaeologyChance", ValueTypes.FRACTION, 1 / 16D)
            .descriptionLine("The chance that an artifact generates in suspicious sand or gravel")
            .build();

    public final Campsite campsite = new Campsite();

    GeneralConfig() {
        super("general");
    }

    public final class Campsite extends SubCategory {

        public final ConfigValue<Integer> count
                = define("campsiteCount", ValueTypes.NON_NEGATIVE_INT, 4)
                .descriptionLine("How many times a campsite will attempt to generate per chunk")
                .descriptionLine("Set this to 0 to prevent campsites from generating")
                .build();

        public final ConfigValue<Integer> minY
                = define("minY", ValueTypes.INT, -60)
                .descriptionLine("The minimum height campsites can spawn at")
                .build();

        public final ConfigValue<Integer> maxY
                = define("maxY", ValueTypes.INT, 40)
                .descriptionLine("The maximum height campsites can spawn at")
                .build();

        public final ConfigValue<Double> mimicChance
                = define("mimicChance", ValueTypes.FRACTION, 0.3)
                .descriptionLine("The probability that a campsite has a mimic instead of a chest")
                .build();

        public final ConfigValue<Boolean> useModdedChests
                = define("useModdedChests", true)
                .descriptionLine("Whether to use wooden chests from other mods when generating campsites")
                .build();

        public final ConfigValue<Boolean> allowLightSources
                = define("allowLightSources", true)
                .descriptionLine("Whether campsites can contain blocks that emit light")
                .build();

        private Campsite() {
            super("campsite");
            setTitle("Campsite");
        }

    }

    // TODO: Add config options to spawn items in a damaged state from chests/mimics/etc.
    // TODO: Add config options to spawn items with curse of vanishing & curse of binding

}
