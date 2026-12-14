package artifacts.util;

import artifacts.Artifacts;
import artifacts.component.ability.EquipmentAttributeModifier;
import artifacts.config.ItemConfigs;
import artifacts.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

import static net.minecraft.world.item.component.ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT;

public class TooltipHelper {

    public static void addAttributeTooltips(Consumer<Component> tooltip, ItemStack stack, TooltipDisplay display) {
        if (!display.shows(DataComponents.ATTRIBUTE_MODIFIERS) || !display.shows(ModDataComponents.ATTRIBUTE_MODIFIERS.get())) {
            return;
        }
        boolean hasHeader = false;
        for (EquipmentAttributeModifier entry : ModDataComponents.ATTRIBUTE_MODIFIERS.getEntries(stack)) {
            if (!entry.isNonCosmetic()) continue;
            if (!hasHeader) {
                tooltip.accept(Component.empty());
                tooltip.accept(Component.translatable("item.modifiers.body").withStyle(ChatFormatting.GRAY));
                hasHeader = true;
            }
            double amount = entry.amount().get();
            if (entry.operation() != AttributeModifier.Operation.ADD_VALUE) {
                amount *= 100;
            } else if (entry.attribute().is(Attributes.KNOCKBACK_RESISTANCE)) {
                amount *= 10;
            }
            tooltip.accept(Component.translatable("attribute.modifier." + (amount > 0 ? "plus." : "take.") + entry.operation().id(),
                            ATTRIBUTE_MODIFIER_FORMAT.format(Math.abs(amount)), Component.translatable(entry.attribute().value().getDescriptionId()))
                    .withStyle(entry.attribute().value().getStyle(amount > 0)));
        }
    }

    public static void addAbilityDescriptions(Consumer<Component> tooltip, ItemStack stack, Item.TooltipContext context,
                                              TooltipDisplay display, TooltipFlag flag, @Nullable Player player) {
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!id.getNamespace().equals(Artifacts.MOD_ID) || id.getPath().equals("mimic_spawn_egg")
                || !Artifacts.CONFIG.client.showTooltips.get()) {
            return;
        }
        String name = id.getPath();
        ItemConfigs config = Artifacts.CONFIG.items;
        if (isCosmetic(name, config)) {
            tooltip.accept(Component.translatable("artifacts.tooltip.cosmetic").withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
            return;
        }

        // Match ArtifactItem and each item's addEffectsTooltip in the supplied
        // 1.20.1 project. Component descriptions are not the item's tooltip.
        Consumer<String> line = suffix -> tooltip.accept(tooltipLine(name + suffix).withStyle(ChatFormatting.GRAY));
        switch (name) {
            case "plastic_drinking_hat" -> {
                if (hasDrinkingHatEffect(config.plasticDrinkingHat.drinkingSpeedBonus.get())) {
                    tooltip.accept(tooltipLine("drinking_hat.drinking").withStyle(ChatFormatting.GRAY));
                }
                if (hasDrinkingHatEffect(config.plasticDrinkingHat.eatingSpeedBonus.get())) {
                    tooltip.accept(tooltipLine("drinking_hat.eating").withStyle(ChatFormatting.GRAY));
                }
            }
            case "shock_pendant" -> {
                if (config.shockPendant.strikeChance.get() > 0) line.accept(".strike_chance");
                if (config.shockPendant.cancelLightningDamage.get()) line.accept(".lightning_damage");
            }
            case "flame_pendant" -> {
                line.accept(".strike_chance");
                if (config.flamePendant.grantFireResistance.get()) line.accept(".fire_resistance");
            }
            case "ultimate_pendant" -> line.accept(".description");
            case "sacrificial_amulet" -> {
                line.accept(".description");
                // ArtifactItem applies GRAY to every finished line in 1.20.1.
                tooltip.accept(tooltipLine(name + ".charge", stack.getOrDefault(ModDataComponents.AMULET_CHARGE.get(), 0),
                        config.sacrificialAmulet.requiredKills.get()).withStyle(ChatFormatting.GRAY));
            }
            case "vampiric_glove", "electric_shock_glove" ->
                    line.accept(Math.abs(config.vampiricGlove.absorptionChance.get() - 1) < 1.0E-10 ? ".constant" : ".chance");
            case "umbrella" -> {
                if (config.umbrella.isGlider.get()) line.accept(".glider");
                if (config.umbrella.isShield.get()) line.accept(".shield");
            }
            default -> line.accept("");
        }
    }

    private static MutableComponent tooltipLine(String name, Object... args) {
        return Component.translatable("artifacts.tooltip.item." + name, args);
    }

    private static boolean hasDrinkingHatEffect(double speedBonus) {
        return Math.abs(1D / (1D + speedBonus) - 1D) >= 1.0E-10;
    }

    private static boolean isCosmetic(String name, ItemConfigs c) {
        boolean combatAttributes = c.powerGlove.attackDamageBonus.get() != 0 || c.feralClaws.attackSpeedBonus.get() != 0;
        return switch (name) {
            case "plastic_drinking_hat" ->
                    !hasDrinkingHatEffect(c.plasticDrinkingHat.drinkingSpeedBonus.get()) && !hasDrinkingHatEffect(c.plasticDrinkingHat.eatingSpeedBonus.get());
            case "panic_necklace" -> c.panicNecklace.speedDuration.get() <= 0 || c.panicNecklace.speedLevel.get() <= 0;
            case "shock_pendant" ->
                    c.shockPendant.strikeChance.get() <= 0 && !c.shockPendant.cancelLightningDamage.get();
            case "flame_pendant" -> c.flamePendant.strikeChance.get() <= 0 || c.flamePendant.fireDuration.get() <= 0;
            case "thorn_pendant" -> c.thornPendant.strikeChance.get() <= 0 || c.thornPendant.maxDamage.get() <= 0;
            case "ultimate_pendant" -> c.thornPendant.strikeChance.get() <= 0 && c.flamePendant.strikeChance.get() <= 0
                    && c.shockPendant.strikeChance.get() <= 0 && !c.shockPendant.cancelLightningDamage.get();
            case "sacrificial_amulet" -> c.sacrificialAmulet.requiredKills.get() <= 0;
            case "cloud_in_a_bottle", "bottled_fart" -> !c.cloudInABottle.enabled.get();
            case "bubble_wrap", "whoopee_cushion", "electric_shock_glove" -> false;
            case "antidote_vessel" -> !c.antidoteVessel.enabled.get();
            case "feral_claws" -> c.feralClaws.attackSpeedBonus.get() == 0;
            case "power_glove" -> c.powerGlove.attackDamageBonus.get() == 0;
            case "mechanical_glove" -> !combatAttributes;
            case "fire_gauntlet" -> !combatAttributes && c.fireGauntlet.fireDuration.get() <= 0;
            case "pocket_piston" -> c.pocketPiston.attackKnockbackBonus.get() <= 0;
            case "vampiric_glove" ->
                    c.vampiricGlove.absorptionRatio.get() <= 0 || c.vampiricGlove.maxHealingPerHit.get() <= 0 || c.vampiricGlove.absorptionChance.get() <= 0;
            case "magma_stone" -> c.magmaStone.fireDuration.get() <= 0;
            case "lucky_clover" -> c.luckyClover.luckBonus.get() == 0;
            case "star_cloak" -> c.starCloak.maximumStars.get() <= 0 || c.starCloak.starDamage.get() <= 0;
            case "umbrella" -> !c.umbrella.isGlider.get() && !c.umbrella.isShield.get();
            default -> false;
        };
    }
}
