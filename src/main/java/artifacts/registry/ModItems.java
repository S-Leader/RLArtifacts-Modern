package artifacts.registry;

import artifacts.Artifacts;
import artifacts.component.ability.*;
import artifacts.component.ability.mobeffect.MobEffectProvider;
import artifacts.component.ability.mobeffect.PostDamageEffect;
import artifacts.component.ability.retaliation.FireEffect;
import artifacts.component.ability.retaliation.LightningEffect;
import artifacts.component.ability.retaliation.RetaliationEffects;
import artifacts.component.ability.retaliation.ThornsEffect;
import artifacts.config.value.Value;
import artifacts.item.ArtifactProperties;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.equipment.Equippable;

import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

public class ModItems {

    public static final Register<Item> ITEMS = Register.create(Registries.ITEM);
    public static final Register<CreativeModeTab> CREATIVE_MODE_TABS = Register.create(Registries.CREATIVE_MODE_TAB);

    @SuppressWarnings({"DataFlowIssue", "unused"})
    public static final Holder<CreativeModeTab> CREATIVE_MODE_TAB = ModItems.CREATIVE_MODE_TABS.register("main", () -> CreativeModeTab.builder(null, 0).title(Component.translatable("%s.creative_tab".formatted(Artifacts.MOD_ID))).icon(() -> new ItemStack(ModItems.STAR_CLOAK.value())).displayItems((itemDisplayParameters, output) -> ITEMS.forEach(output::accept)).build());
    public static final Holder<Item> MIMIC_SPAWN_EGG = register("mimic_spawn_egg", SpawnEggItem::new, () -> new Item.Properties().spawnEgg(ModEntityTypes.MIMIC.get()));

    // handheld
    public static final Holder<Item> UMBRELLA = register("umbrella", () -> Artifacts.CONFIG.items.umbrella, (builder, config) -> builder.component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.OFFHAND).setSwappable(false).build()).breakSound(SoundEvents.SHIELD_BREAK).component(ModDataComponents.HANDHELD_GLIDER.get(), config.isGlider).component(ModDataComponents.BLOCKS_ATTACKS.get(), config.isShield).delayedComponent(DataComponents.BLOCKS_ATTACKS, config.isShield, context -> new BlocksAttacks(0.25F, 1, List.of(new BlocksAttacks.DamageReduction(90, Optional.empty(), 0, 1)), new BlocksAttacks.ItemDamageFunction(3, 1, 1F), Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)), Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)))

    );

    // head
    public static final Holder<Item> PLASTIC_DRINKING_HAT = register("plastic_drinking_hat", () -> Artifacts.CONFIG.items.plasticDrinkingHat, (builder, config) -> builder.equipable(SoundEvents.BOTTLE_FILL).modifiesAttributeBase(ModAttributes.DRINKING_SPEED, config.drinkingSpeedBonus).modifiesAttributeBase(ModAttributes.EATING_SPEED, config.eatingSpeedBonus));

    // necklace

    public static final Holder<Item> PANIC_NECKLACE = register("panic_necklace", () -> Artifacts.CONFIG.items.panicNecklace, (builder, config) -> builder.equipable(SoundEvents.ARMOR_EQUIP_DIAMOND).damageOnHurt(Value.of(0)).cooldownOnHurt(config.cooldown).compositeComponent(ModDataComponents.POST_DAMAGE_EFFECTS.get(), _ -> new PostDamageEffect(new MobEffectProvider(MobEffects.SPEED, config.speedLevel, config.speedDuration, Value.of(true), Value.of(true), EntityCondition.ALWAYS), Optional.empty())));
    public static final Holder<Item> SHOCK_PENDANT = register("shock_pendant", () -> Artifacts.CONFIG.items.shockPendant, (builder, config) -> builder.equipable().component(ModDataComponents.RETALIATION_EFFECTS.get(), new RetaliationEffects(Optional.empty(), Optional.empty(), Optional.of(new LightningEffect(config.activationParams())))).component(ModDataComponents.DAMAGE_IMMUNITY.get(), new DamageImmunity(config.cancelLightningDamage, DamageTypeTags.IS_LIGHTNING, EntityCondition.ALWAYS)));
    public static final Holder<Item> FLAME_PENDANT = register("flame_pendant", () -> Artifacts.CONFIG.items.flamePendant, (builder, config) -> builder.equipable().component(ModDataComponents.RETALIATION_EFFECTS.get(), new RetaliationEffects(Optional.empty(), Optional.of(new FireEffect(config.activationParams(), config.fireDuration, config.grantFireResistance)), Optional.empty())));
    public static final Holder<Item> THORN_PENDANT = register("thorn_pendant", () -> Artifacts.CONFIG.items.thornPendant, (builder, config) -> builder.equipable().component(ModDataComponents.RETALIATION_EFFECTS.get(), new RetaliationEffects(Optional.of(new ThornsEffect(config.activationParams(), config.minDamage, config.maxDamage)), Optional.empty(), Optional.empty())));

    // belt
    public static final Holder<Item> CLOUD_IN_A_BOTTLE = register("cloud_in_a_bottle", () -> Artifacts.CONFIG.items.cloudInABottle, (builder, config) -> builder.equipable(SoundEvents.BOTTLE_FILL_DRAGONBREATH).component(ModDataComponents.DOUBLE_JUMP.get(), new DoubleJump(config.enabled, config.fallDamageMultiplier, config.sprintJumpHorizontalVelocity, config.sprintJumpVerticalVelocity, Value.of(0))).increasesAttribute(Attributes.SAFE_FALL_DISTANCE, config.safeFallDistanceBonus));

    public static final Holder<Item> ANTIDOTE_VESSEL = register("antidote_vessel", () -> Artifacts.CONFIG.items.antidoteVessel, (builder, config) -> builder.equipable(SoundEvents.BOTTLE_FILL).piglinLoved().component(ModDataComponents.CURE_EFFECTS.get(), new CureEffects(config.enabled, config.maxEffectDuration, config.maxEffectAmplifier, Value.of(0))));

    // hands

    public static final Holder<Item> FERAL_CLAWS = register("feral_claws", () -> Artifacts.CONFIG.items.feralClaws, (builder, config) -> builder.equipable(SoundEvents.ARMOR_EQUIP_NETHERITE).increasesAttribute(Attributes.ATTACK_SPEED, config.attackSpeedBonus));
    public static final Holder<Item> POWER_GLOVE = register("power_glove", () -> Artifacts.CONFIG.items.powerGlove, (builder, config) -> builder.equipable().increasesAttribute(Attributes.ATTACK_DAMAGE, config.attackDamageBonus));
    public static final Holder<Item> FIRE_GAUNTLET = register("fire_gauntlet", () -> Artifacts.CONFIG.items.fireGauntlet, (builder, config) -> builder.equipable(SoundEvents.ARMOR_EQUIP_IRON).increasesAttribute(Attributes.ATTACK_DAMAGE, Artifacts.CONFIG.items.powerGlove.attackDamageBonus).increasesAttribute(Attributes.ATTACK_SPEED, Artifacts.CONFIG.items.feralClaws.attackSpeedBonus).increasesAttribute(ModAttributes.ATTACK_BURNING_DURATION, config.fireDuration));
    public static final Holder<Item> POCKET_PISTON = register("pocket_piston", () -> Artifacts.CONFIG.items.pocketPiston, (builder, config) -> builder.equipable(SoundEvents.PISTON_EXTEND));
    public static final Holder<Item> VAMPIRIC_GLOVE = register("vampiric_glove", () -> Artifacts.CONFIG.items.vampiricGlove, (builder, config) -> builder.equipable().component(ModDataComponents.DAMAGE_ABSORPTION.get(), new DamageAbsorption(config.absorptionRatio, config.absorptionChance, config.maxHealingPerHit, Value.of(0))));

    // feet

    // curio
    public static final Holder<Item> WHOOPEE_CUSHION = register("whoopee_cushion", () -> Artifacts.CONFIG.items.whoopeeCushion, (builder, config) -> builder.equipable(ModSoundEvents.FART).increasesAttribute(ModAttributes.FLATULENCE, config.fartChance));

    public static final Holder<Item> BUBBLE_WRAP = register("bubble_wrap", () -> Artifacts.CONFIG.items, (builder, config) -> builder.equipable(ModSoundEvents.BUBBLE_WRAP));
    public static final Holder<Item> LUCKY_CLOVER = register("lucky_clover", () -> Artifacts.CONFIG.items.luckyClover, (builder, config) -> builder.equipable().increasesAttribute(Attributes.LUCK, config.luckBonus));
    public static final Holder<Item> MAGMA_STONE = register("magma_stone", () -> Artifacts.CONFIG.items.magmaStone, (builder, config) -> builder.equipable().increasesAttribute(ModAttributes.ATTACK_BURNING_DURATION, config.fireDuration));
    public static final Holder<Item> STAR_CLOAK = register("star_cloak", () -> Artifacts.CONFIG.items.starCloak, (builder, config) -> builder.equipable(SoundEvents.ARMOR_EQUIP_LEATHER));
    public static final Holder<Item> SACRIFICIAL_AMULET = register("sacrificial_amulet", () -> Artifacts.CONFIG.items.sacrificialAmulet, (builder, config) -> builder.equipable(SoundEvents.ARMOR_EQUIP_CHAIN).component(ModDataComponents.AMULET_CHARGE.get(), 0));
    public static final Holder<Item> MECHANICAL_GLOVE = register("mechanical_glove", () -> Artifacts.CONFIG.items, (builder, config) -> builder.equipable(SoundEvents.ARMOR_EQUIP_IRON).increasesAttribute(Attributes.ATTACK_DAMAGE, config.powerGlove.attackDamageBonus).increasesAttribute(Attributes.ATTACK_SPEED, config.feralClaws.attackSpeedBonus));
    public static final Holder<Item> ELECTRIC_SHOCK_GLOVE = register("electric_shock_glove", () -> Artifacts.CONFIG.items, (builder, config) -> builder.equipable());
    public static final Holder<Item> BOTTLED_FART = register("bottled_fart", () -> Artifacts.CONFIG.items.cloudInABottle, (builder, config) -> builder.equipable(ModSoundEvents.FART).component(ModDataComponents.DOUBLE_JUMP.get(), new DoubleJump(config.enabled, config.fallDamageMultiplier, config.sprintJumpHorizontalVelocity, config.sprintJumpVerticalVelocity, Value.of(0))).increasesAttribute(Attributes.SAFE_FALL_DISTANCE, config.safeFallDistanceBonus).increasesAttribute(ModAttributes.FLATULENCE, Artifacts.CONFIG.items.whoopeeCushion.fartChance));
    public static final Holder<Item> ULTIMATE_PENDANT = register("ultimate_pendant", () -> Artifacts.CONFIG.items, (builder, config) -> builder.equipable(SoundEvents.ARMOR_EQUIP_CHAIN).component(ModDataComponents.RETALIATION_EFFECTS.get(), new RetaliationEffects(Optional.of(new ThornsEffect(config.thornPendant.activationParams(), config.thornPendant.minDamage, config.thornPendant.maxDamage)), Optional.of(new FireEffect(config.flamePendant.activationParams(), config.flamePendant.fireDuration, config.flamePendant.grantFireResistance)), Optional.of(new LightningEffect(config.shockPendant.activationParams())))).component(ModDataComponents.DAMAGE_IMMUNITY.get(), new DamageImmunity(config.shockPendant.cancelLightningDamage, DamageTypeTags.IS_LIGHTNING, EntityCondition.ALWAYS)));

    private static <CONFIG> Holder<Item> register(String name, Supplier<CONFIG> configSupplier, BiConsumer<ArtifactProperties, CONFIG> consumer) {
        return register(name, Item::new, () -> {
            ArtifactProperties builder = new ArtifactProperties(name);
            consumer.accept(builder, configSupplier.get());
            return builder.build();
        });
    }

    private static Holder<Item> register(String name, Function<Item.Properties, ? extends Item> factory, Supplier<Item.Properties> properties) {
        return ITEMS.register(name, () -> factory.apply(properties.get().setId(Artifacts.key(Registries.ITEM, name))));
    }
}
