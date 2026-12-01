package artifacts.item.wearable.belt;

import artifacts.item.wearable.WearableArtifactItem;
import artifacts.mixins.accessors.MobEffectInstanceAccessor;
import artifacts.registry.ModGameRules;
import artifacts.registry.ModItems;
import artifacts.registry.ModTags;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class AntidoteVesselItem extends WearableArtifactItem {

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.BOTTLE_FILL;
    }

    @Override
    protected boolean hasNonCosmeticEffects() {
        return ModGameRules.ANTIDOTE_VESSEL_ENABLED.get();
    }

    public static void onEffectAdded(LivingEntity entity, @Nullable MobEffectInstance previous, MobEffectInstance instance) {
        if (entity.level().isClientSide() || !ModGameRules.ANTIDOTE_VESSEL_ENABLED.get() || !ModTags.isInTag(instance.getEffect(), ModTags.ANTIDOTE_VESSEL_CANCELLABLE) || !ModItems.ANTIDOTE_VESSEL.get().isEquippedBy(entity)) {
            return;
        }
        int maxDuration = ModGameRules.ANTIDOTE_VESSEL_MAX_EFFECT_DURATION.get();
        int duration = instance.isInfiniteDuration() ? maxDuration : Math.min(instance.getDuration(), maxDuration);
        if (previous != null && !previous.isInfiniteDuration()) {
            duration = Math.min(duration, previous.getDuration());
        }
        MobEffectInstanceAccessor accessor = (MobEffectInstanceAccessor) instance;
        accessor.setDuration(duration);
        accessor.setAmplifier(Math.min(instance.getAmplifier(), ModGameRules.ANTIDOTE_VESSEL_MAX_EFFECT_AMPLIFIER.get()));
    }

    @Override
    public void wornTick(LivingEntity entity, ItemStack stack) {
        if (entity.level().isClientSide()) {
            return;
        }
        if (!ModGameRules.ANTIDOTE_VESSEL_ENABLED.get()) {
            return;
        }
        Map<MobEffect, MobEffectInstance> effects = new HashMap<>();

        int maxEffectDuration = ModGameRules.ANTIDOTE_VESSEL_MAX_EFFECT_DURATION.get();
        int maxEffectAmplifier = ModGameRules.ANTIDOTE_VESSEL_MAX_EFFECT_AMPLIFIER.get();
        entity.getActiveEffectsMap().forEach((effect, instance) -> {
            if (ModTags.isInTag(effect, ModTags.ANTIDOTE_VESSEL_CANCELLABLE) && (instance.isInfiniteDuration() || instance.getDuration() > maxEffectDuration || instance.getAmplifier() > maxEffectAmplifier)) {
                effects.put(effect, instance);
            }
        });

        effects.forEach((effect, instance) -> {
            if (!entity.removeEffect(effect)) {
                return;
            }
            int duration = instance.isInfiniteDuration() ? maxEffectDuration : Math.min(instance.getDuration(), maxEffectDuration);
            if (duration > 0) {
                MobEffectInstance replacement = new MobEffectInstance(effect, duration, Math.min(instance.getAmplifier(), maxEffectAmplifier), instance.isAmbient(), instance.isVisible(), instance.showIcon());
                replacement.setCurativeItems(instance.getCurativeItems());
                entity.addEffect(replacement);
            }
        });
    }

    @Override
    public boolean makesPiglinsNeutral() {
        return true;
    }
}
