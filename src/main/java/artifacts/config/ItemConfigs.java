package artifacts.config;

import artifacts.component.ability.retaliation.RetaliationEffect;
import artifacts.config.display.SharedConfigLang;
import artifacts.config.value.ConfigValue;
import artifacts.config.value.Value;
import artifacts.config.value.ValueTypes;
import artifacts.lang.LangEntry;
import artifacts.registry.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;

// TODO: max damage default values
public final class ItemConfigs extends ConfigManager {

    public final AntidoteVessel antidoteVessel = new AntidoteVessel();
    public final CloudInABottle cloudInABottle = new CloudInABottle();
    public final FeralClaws feralClaws = new FeralClaws();
    public final FireGauntlet fireGauntlet = new FireGauntlet();
    public final FlamePendant flamePendant = new FlamePendant();
    public final PanicNecklace panicNecklace = new PanicNecklace();
    public final DrinkingHat plasticDrinkingHat = new DrinkingHat(ModItems.PLASTIC_DRINKING_HAT, "Plastic Drinking Hat");
    public final PocketPiston pocketPiston = new PocketPiston();
    public final PowerGlove powerGlove = new PowerGlove();
    public final ShockPendant shockPendant = new ShockPendant();
    public final ThornPendant thornPendant = new ThornPendant();
    public final Umbrella umbrella = new Umbrella();
    public final VampiricGlove vampiricGlove = new VampiricGlove();
    public final WhoopeeCushion whoopeeCushion = new WhoopeeCushion();

    public final LuckyClover luckyClover = new LuckyClover();
    public final MagmaStone magmaStone = new MagmaStone();
    public final StarCloak starCloak = new StarCloak();
    public final SacrificialAmulet sacrificialAmulet = new SacrificialAmulet();
    public final ElectricShockGlove electricShockGlove = new ElectricShockGlove();

    ItemConfigs() {
        super("items");
    }

    public final class AntidoteVessel extends ItemSubCategory {

        public final ConfigValue<Boolean> enabled = defineEnabled(true)
                .descriptionLine("Whether the Antidote Vessel reduces the duration of negative effects")
                .syncToClients().build();

        public final ConfigValue<Integer> maxEffectDuration = define("maxEffectDuration", ValueTypes.DURATION, 5)
                .descriptionLine("The maximum duration in seconds negative mob effects can last when wearing the Antidote Vessel")
                .syncToClients().build();

        public final ConfigValue<Integer> maxEffectAmplifier = define("maxEffectAmplifier", ValueTypes.NON_NEGATIVE_INT, 1)
                .descriptionLine("Maximum zero-based amplifier of negative effects while wearing the Antidote Vessel")
                .syncToClients().build();

        private AntidoteVessel() {
            super(ModItems.ANTIDOTE_VESSEL);
        }
    }

    public final class CloudInABottle extends ItemSubCategory {

        public final ConfigValue<Boolean> enabled = defineEnabled(true)
                .descriptionLine("Whether the Cloud in a Bottle allows the wearer to double jump")
                .syncToClients().build();

        public final ConfigValue<Double> sprintJumpVerticalVelocity
                = define("sprintJumpVerticalVelocity", ValueTypes.NON_NEGATIVE_DOUBLE, 0.50)
                .descriptionLine("The amount of extra vertical velocity that is applied to players that double jump while sprinting using the Cloud in a Bottle")
                .syncToClients().build();

        public final ConfigValue<Double> sprintJumpHorizontalVelocity
                = define("sprintJumpHorizontalVelocity", ValueTypes.NON_NEGATIVE_DOUBLE, 0.50)
                .descriptionLine("The amount of extra horizontal velocity that is applied to players that double jump while sprinting using the Cloud in a Bottle")
                .syncToClients().build();

        public final ConfigValue<Double> safeFallDistanceBonus = define("safeFallDistanceBonus", ValueTypes.ATTRIBUTE_MODIFIER, 3D)
                .descriptionLine("The amount of extra safe fall distance in blocks that is granted by the Cloud in a Bottle")
                .syncToClients().build();

        public final ConfigValue<Double> fallDamageMultiplier = define("fallDamageMultiplier", ValueTypes.FRACTION, 0D)
                .descriptionLine("How much fall damage is dealt when double jumping with the Cloud in a Bottle")
                .syncToClients().build();


        private CloudInABottle() {
            super(ModItems.CLOUD_IN_A_BOTTLE);
        }


    }

    public final class DrinkingHat extends ItemSubCategory {

        public final ConfigValue<Double> drinkingSpeedBonus;
        public final ConfigValue<Double> eatingSpeedBonus;

        private DrinkingHat(Holder<Item> item, String itemName) {
            super(item);
            this.drinkingSpeedBonus = define("drinkingSpeedBonus", ValueTypes.ATTRIBUTE_MODIFIER, 7D / 3D)
                    .descriptionLine("How much the %s increases the wearer's drinking speed".formatted(itemName))
                    .syncToClients().build();
            this.eatingSpeedBonus = define("eatingSpeedBonus", ValueTypes.ATTRIBUTE_MODIFIER, 2D / 3D)
                    .descriptionLine("How much the %s increases the wearer's eating speed".formatted(itemName))
                    .syncToClients().build();
        }

    }

    public final class FeralClaws extends ItemSubCategory {

        public final ConfigValue<Double> attackSpeedBonus = define("attackSpeedBonus", ValueTypes.ATTRIBUTE_MODIFIER, 0.40)
                .descriptionLine("How much the Feral Claws increase the wearer's attack speed")
                .syncToClients().build();

        private FeralClaws() {
            super(ModItems.FERAL_CLAWS);
        }
    }

    public final class FireGauntlet extends ItemSubCategory {

        public final ConfigValue<Double> fireDuration = define("fireDuration", ValueTypes.ATTRIBUTE_MODIFIER, 8D)
                .descriptionLine("How long an entity is set on fire for after being attacked by an entity wearing the Fire Gauntlet")
                .syncToClients().build();

        private FireGauntlet() {
            super(ModItems.FIRE_GAUNTLET);
        }
    }

    public final class FlamePendant extends ItemSubCategory {

        public final ConfigValue<Double> strikeChance = define("strikeChance", ValueTypes.FRACTION, 0.40)
                .descriptionLine("The probability that the Flame Pendant lights an attacker on fire")
                .syncToClients().build();

        public final ConfigValue<Integer> fireDuration = define("fireDuration", ValueTypes.DURATION, 10)
                .descriptionLine("How long an attacking entity is set on fire for when the Flame Pendant activates")
                .syncToClients().build();

        public final ConfigValue<Boolean> grantFireResistance = define("grantFireResistance", true)
                .descriptionLine("Whether the Flame Pendant grants Fire Resistance after igniting an entity")
                .syncToClients().build();

        public final ConfigValue<Integer> cooldown = defineCooldown(0)
                .descriptionLine("The duration in seconds the Flame Pendant goes on cooldown for after setting an entity on fire")
                .syncToClients().build();

        private FlamePendant() {
            super(ModItems.FLAME_PENDANT);
        }

        public RetaliationEffect.ActivationParams activationParams() {
            return new RetaliationEffect.ActivationParams(strikeChance, cooldown, Value.of(0));
        }
    }

    public final class PanicNecklace extends ItemSubCategory {

        public final ConfigValue<Integer> speedLevel = define("speedLevel", ValueTypes.MOB_EFFECT_LEVEL, 1)
                .descriptionLine("The level of the speed effect that is applied by the Panic Necklace")
                .syncToClients().build();

        public final ConfigValue<Integer> speedDuration = define("speedDuration", ValueTypes.DURATION, 8)
                .descriptionLine("The duration in seconds of the speed effect that is applied when taking damage while wearing the Panic Necklace")
                .syncToClients().build();

        public final ConfigValue<Integer> cooldown = defineCooldown(0)
                .descriptionLine("The duration in seconds the Panic Necklace goes on cooldown for after taking damage")
                .syncToClients().build();

        private PanicNecklace() {
            super(ModItems.PANIC_NECKLACE);
        }
    }

    public final class PocketPiston extends ItemSubCategory {

        public final ConfigValue<Double> attackKnockbackBonus = define("attackKnockbackBonus", ValueTypes.ATTRIBUTE_MODIFIER, 1.5)
                .descriptionLine("The amount of extra knockback that is granted by the Pocket Piston")
                .syncToClients().build();

        private PocketPiston() {
            super(ModItems.POCKET_PISTON);
        }
    }

    public final class PowerGlove extends ItemSubCategory {

        public final ConfigValue<Double> attackDamageBonus = define("attackDamageBonus", ValueTypes.ATTRIBUTE_MODIFIER, 4D)
                .descriptionLine("The amount of extra damage that is dealt by melee attacks from players wearing the Power Glove")
                .syncToClients().build();

        private PowerGlove() {
            super(ModItems.POWER_GLOVE);
        }
    }

    public final class ShockPendant extends ItemSubCategory {

        public final ConfigValue<Double> strikeChance = define("strikeChance", ValueTypes.FRACTION, 0.25)
                .descriptionLine("The probability that the Shock Pendant strikes an attacking entity with lightning")
                .syncToClients().build();

        public final ConfigValue<Boolean> cancelLightningDamage = define("cancelLightningDamage", true)
                .descriptionLine("Whether the Shock Pendant cancels damage from lightning")
                .syncToClients().build();

        public final ConfigValue<Integer> cooldown = defineCooldown(0)
                .descriptionLine("The amount of time in seconds the Shock Pendant goes on cooldown for after striking an attacker with lightning")
                .syncToClients().build();

        private ShockPendant() {
            super(ModItems.SHOCK_PENDANT);
        }

        public RetaliationEffect.ActivationParams activationParams() {
            return new RetaliationEffect.ActivationParams(strikeChance, cooldown, Value.of(0));
        }
    }

    public final class ThornPendant extends ItemSubCategory {

        public final ConfigValue<Double> strikeChance = define("strikeChance", ValueTypes.FRACTION, 0.50)
                .descriptionLine("The probability that the Thorn Pendant damages an attacking entity")
                .syncToClients().build();

        public final ConfigValue<Integer> maxDamage = define("maxDamage", ValueTypes.NON_NEGATIVE_INT, 6)
                .descriptionLine("The maximum amount of damage that is dealt when the Thorn Pendant activates")
                .syncToClients().build();

        public final ConfigValue<Integer> minDamage = define("minDamage", ValueTypes.NON_NEGATIVE_INT, 2)
                .descriptionLine("The minimum amount of damage that is dealt when the Thorn Pendant activates")
                .syncToClients().build();

        public final ConfigValue<Integer> cooldown = defineCooldown(0)
                .descriptionLine("The duration in seconds the Thorn Pendant goes on cooldown for after activating")
                .syncToClients().build();

        private ThornPendant() {
            super(ModItems.THORN_PENDANT);
        }

        public RetaliationEffect.ActivationParams activationParams() {
            return new RetaliationEffect.ActivationParams(strikeChance, cooldown, Value.of(0));
        }
    }

    public final class Umbrella extends ItemSubCategory {

        public final ConfigValue<Boolean> isShield = define("isShield", true)
                .descriptionLine("Whether the Umbrella can be used as a shield")
                .syncToClients()
                .requiresRestart().build();

        public final ConfigValue<Boolean> isGlider = define("isGlider", true)
                .descriptionLine("Whether the Umbrella slows the player's falling speed when held")
                .syncToClients().build();

        private Umbrella() {
            super(ModItems.UMBRELLA);
        }

    }

    public final class VampiricGlove extends ItemSubCategory {

        public final ConfigValue<Integer> cooldownTicks = define("cooldownTicks", ValueTypes.NON_NEGATIVE_INT, 20)
                .descriptionLine("Vampiric Glove cooldown, in ticks").syncToClients().build();

        public final ConfigValue<Double> absorptionRatio = define("absorptionRatio", ValueTypes.NON_NEGATIVE_DOUBLE, 0.20)
                .descriptionLine("The proportion of melee damage dealt that is absorbed by the Vampiric Gloves")
                .syncToClients().build();

        public final ConfigValue<Double> absorptionChance = define("absorptionChance", ValueTypes.FRACTION, 1D)
                .descriptionLine("The probability that damage is absorbed when attacking an entity with the Vampiric Gloves")
                .syncToClients().build();

        public final ConfigValue<Integer> maxHealingPerHit = define("maxHealingPerHit", ValueTypes.NON_NEGATIVE_INT, 6)
                .descriptionLine("The maximum amount of healing that can be absorbed in a single hit when attacking an entity while wearing the Vampiric Glove")
                .syncToClients().build();

        private VampiricGlove() {
            super(ModItems.VAMPIRIC_GLOVE);
        }
    }

    public final class WhoopeeCushion extends ItemSubCategory {

        public final ConfigValue<Double> fartChance = define("fartChance", ValueTypes.ATTRIBUTE_MODIFIER, 0.12)
                .descriptionLine("The probability that a fart sound plays when sneaking or double jumping while wearing the Whoopee Cushion")
                .syncToClients().build();

        private WhoopeeCushion() {
            super(ModItems.WHOOPEE_CUSHION);
        }
    }

    public final class LuckyClover extends ItemSubCategory {

        public final ConfigValue<Double> luckBonus = define("luckBonus", ValueTypes.ATTRIBUTE_MODIFIER, 2D)
                .descriptionLine("Luck granted by the Lucky Clover").syncToClients().build();

        private LuckyClover() {
            super(ModItems.LUCKY_CLOVER);
        }
    }

    public final class MagmaStone extends ItemSubCategory {

        public final ConfigValue<Double> fireDuration = define("fireDuration", ValueTypes.NON_NEGATIVE_DOUBLE, 4D)
                .descriptionLine("Seconds of fire inflicted by melee attacks while wearing the Magma Stone").syncToClients().build();

        private MagmaStone() {
            super(ModItems.MAGMA_STONE);
        }
    }

    public final class StarCloak extends ItemSubCategory {

        public final ConfigValue<Integer> cooldownTicks = define("cooldownTicks", ValueTypes.NON_NEGATIVE_INT, 20)
                .descriptionLine("Star Cloak cooldown, in ticks").syncToClients().build();

        public final ConfigValue<Integer> minimumStars = define("minimumStars", ValueTypes.NON_NEGATIVE_INT, 2)
                .descriptionLine("Minimum stars summoned by a successful activation").syncToClients().build();

        public final ConfigValue<Integer> maximumStars = define("maximumStars", ValueTypes.NON_NEGATIVE_INT, 6)
                .descriptionLine("Maximum stars summoned per activation, limited to 64").syncToClients().build();

        public final ConfigValue<Integer> starDamage = define("starDamage", ValueTypes.NON_NEGATIVE_INT, 8)
                .descriptionLine("Magic damage dealt by each Hallow Star").syncToClients().build();

        public final ConfigValue<Boolean> allowIndirectAttacks = define("allowIndirectAttacks", true)
                .descriptionLine("Allow mob projectile attacks to trigger the cloak without an open sky").syncToClients().build();

        private StarCloak() {
            super(ModItems.STAR_CLOAK);
        }
    }

    public final class SacrificialAmulet extends ItemSubCategory {

        public final ConfigValue<Integer> requiredKills = define("requiredKills", ValueTypes.NON_NEGATIVE_INT, 99)
                .descriptionLine("Kills required to consume the amulet and roll artifacts:sacrificial_reward; zero disables charging")
                .syncToClients().build();

        private SacrificialAmulet() {
            super(ModItems.SACRIFICIAL_AMULET);
        }
    }

    public final class ElectricShockGlove extends ItemSubCategory {

        public final ConfigValue<Integer> cooldownTicks = define("cooldownTicks", ValueTypes.NON_NEGATIVE_INT, 20)
                .descriptionLine("Electric Shock Glove cooldown, in ticks").syncToClients().build();

        public final ConfigValue<Integer> minimumSparks = define("minimumSparks", ValueTypes.NON_NEGATIVE_INT, 0)
                .descriptionLine("Minimum sparks released per hit").syncToClients().build();

        public final ConfigValue<Integer> maximumSparks = define("maximumSparks", ValueTypes.NON_NEGATIVE_INT, 5)
                .descriptionLine("Maximum sparks released per hit, limited to 64").syncToClients().build();

        public final ConfigValue<Integer> damagePerSpark = define("damagePerSpark", ValueTypes.NON_NEGATIVE_INT, 3)
                .descriptionLine("Melee damage required to create one spark").syncToClients().build();

        private ElectricShockGlove() {
            super(ModItems.ELECTRIC_SHOCK_GLOVE);
        }
    }

    private abstract class ItemSubCategory extends SubCategory {

        public ItemSubCategory(Holder<Item> holder) {
            super(holder.unwrapKey().orElseThrow().identifier().getPath());
            setTitle(new LangEntry(getKey().joinedPath()).withPrefix("item.artifacts"));
            // shouldn't really do this from a constructor but whatever
        }

        protected ConfigValueBuilder<Boolean> defineEnabled(boolean defaultValue) {
            return define("enabled", defaultValue)
                    .displayPriority(-1)
                    .title(SharedConfigLang.ENABLED);
        }

        protected ConfigValueBuilder<Integer> defineCooldown(int defaultValue) {
            return define("cooldown", ValueTypes.DURATION, defaultValue)
                    .title(SharedConfigLang.COOLDOWN);
        }

    }
}
