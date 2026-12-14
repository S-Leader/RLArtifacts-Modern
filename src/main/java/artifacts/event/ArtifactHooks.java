package artifacts.event;

import artifacts.Artifacts;
import artifacts.attribute.DynamicAttributeModifier;
import artifacts.component.ability.EquipmentAbility;
import artifacts.component.ability.PostDamageCooldown;
import artifacts.component.ability.mobeffect.PostDamageEffect;
import artifacts.component.itemdamage.DamageOnHurt;
import artifacts.component.itemdamage.DamageOverTime;
import artifacts.entity.ElectricSparkEntity;
import artifacts.entity.HallowStarEntity;
import artifacts.entity.MimicEntity;
import artifacts.equipment.EquipmentSlotManager;
import artifacts.extensions.ability.LivingEntityExtensions;
import artifacts.item.UmbrellaHelper;
import artifacts.mixin.accessors.MobEffectInstanceAccessor;
import artifacts.registry.*;
import artifacts.util.DamageSourceHelper;
import artifacts.util.ItemDamageUtil;
import artifacts.util.TooltipHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import top.theillusivec4.curios.api.CuriosApi;

public class ArtifactHooks {

    public static void livingUpdate(LivingEntity entity) {
        onItemTick(entity);
        DynamicAttributeModifier.tickModifiers(entity);
        if (!entity.onGround()) UmbrellaHelper.onLivingUpdate(entity);
        DamageOverTime.onLivingUpdate(entity);
    }

    // Called just before the entity's health is modified
    public static void beforeLivingDamaged(LivingEntity entity, DamageSource source, float newHealth) {
        // clamp the entity's new health in case the damage dealt exceeds the remaining hp
        float damageDealt = entity.getHealth() - Math.max(0, newHealth);
        boolean isKillingBlow = newHealth <= 0;

        // abilities & effects
        absorbDamage(entity, source, damageDealt);
        PostDamageEffect.onLivingDamaged(entity, source);
        // item damage
        DamageOnHurt.onLivingDamaged(entity, source);
        damageItemsWhenAttacking(entity, source, isKillingBlow);
        // cooldowns
        PostDamageCooldown.onLivingDamaged(entity, source);
    }

    public static void onItemChanged(LivingEntity entity, ItemStack oldStack, ItemStack newStack) {
        if (entity.level().isClientSide() || ItemStack.matches(oldStack, newStack)) {
            return;
        }

        boolean wasToggledOff = !ItemDamageUtil.isDisabledOrBroken(oldStack) && ItemDamageUtil.isDisabledOrBroken(newStack);
        for (ModDataComponents.TickingAbility<?, ?> entry : ModDataComponents.TICKING_ABILITIES) {
            handleUnequip(entry, entity, oldStack, newStack, wasToggledOff);
        }

        updateHasTickingAbilities(entity);
    }

    private static <C, T extends EquipmentAbility> void handleUnequip(ModDataComponents.TickingAbility<C, T> tickingAbility, LivingEntity entity, ItemStack oldStack, ItemStack newStack, boolean wasToggledOff) {
        C oldComponent = oldStack.get(tickingAbility.type().get());
        // Item was toggled off, does not have the ability, or the new ability is different
        if (oldComponent != null && (wasToggledOff || !oldComponent.equals(newStack.get(tickingAbility.type().get())))) {
            for (T oldAbility : tickingAbility.type().getEntries(oldComponent)) {
                if (oldAbility.isNonCosmetic()) {
                    tickingAbility.ticker().onUnequip(oldAbility, entity);
                }
            }
        }
    }

    public static void updateHasTickingAbilities(LivingEntity entity) {
        boolean shouldTick = EquipmentSlotManager.reduceEquipment(entity, false, false, false, (hasTickingAbilities, slotAccess) -> {
            for (ModDataComponents.TickingAbility<?, ?> entry : ModDataComponents.TICKING_ABILITIES) {
                // abilities are tracked as ticking even when they're cosmetic,
                // since updating the config does not trigger onItemChanged
                if (slotAccess.get().has(entry.type().get())) {
                    return true;
                }
            }
            return hasTickingAbilities;
        });
        ((LivingEntityExtensions) entity).artifacts$setTickingAbilities(shouldTick);
    }

    public static void onItemTick(LivingEntity entity) {
        // tick players both server- and clientside
        if (!(entity instanceof Player) && !((LivingEntityExtensions) entity).artifacts$hasTickingAbilities()) {
            return;
        }
        for (ModDataComponents.TickingAbility<?, ?> entry : ModDataComponents.TICKING_ABILITIES) {
            onAbilityTick(entry, entity);
        }
    }

    private static <T extends EquipmentAbility> void onAbilityTick(ModDataComponents.TickingAbility<?, T> entry, LivingEntity entity) {
        entry.type().on(entity).includeInactive().iterate((ability, slot) -> entry.ticker().wornTick(ability, slot, entity, slot.isOnCooldown(entity), slot.isDisabledOrBroken()));
    }

    public static void onAttackBurningLivingHurt(LivingEntity entity, DamageSource damageSource) {
        LivingEntity attacker = DamageSourceHelper.getAttacker(damageSource);
        if (attacker != null && DamageSourceHelper.isMeleeAttack(damageSource) && !entity.fireImmune()) {
            int duration = (int) attacker.getAttributeValue(ModAttributes.ATTACK_BURNING_DURATION);
            entity.igniteForSeconds(duration);
        }
    }

    public static void doPostAttackEffects(LivingEntity entity, DamageSource source) {
        onAttackBurningLivingHurt(entity, source);
    }

    public static int modifyUseDuration(int originalDuration, ItemStack item, LivingEntity entity) {
        if (originalDuration <= 0) {
            return originalDuration;
        }
        if (item.getUseAnimation() == ItemUseAnimation.EAT) {
            return (int) Math.max(1, Math.round(originalDuration / entity.getAttributeValue(ModAttributes.EATING_SPEED)));
        } else if (item.getUseAnimation() == ItemUseAnimation.DRINK) {
            return (int) Math.max(1, Math.round(originalDuration / entity.getAttributeValue(ModAttributes.DRINKING_SPEED)));
        }
        return originalDuration;
    }

    public static void absorbDamage(LivingEntity target, DamageSource source, float amount) {
        LivingEntity attacker = DamageSourceHelper.getAttacker(source);
        if (attacker == null || !(target.level() instanceof ServerLevel level) || amount <= 0 || !DamageSourceHelper.isMeleeAttack(source))
            return;
        ItemStack electric = EquipmentSlotManager.findEquipped(attacker, ModItems.ELECTRIC_SHOCK_GLOVE);
        ItemStack glove = electric.isEmpty() ? EquipmentSlotManager.findEquipped(attacker, ModItems.VAMPIRIC_GLOVE) : electric;
        if (glove.isEmpty()) {
            ModDataComponents.DAMAGE_ABSORPTION.on(attacker).iterate((ability, slot) -> {
                double absorptionRatio = ability.absorptionRatio().get();
                double maxHealthAbsorbed = ability.maxDamageAbsorbed().get();

                float damageDealt = Math.min(amount, target.getHealth());
                float damageAbsorbed = (float) Math.min(maxHealthAbsorbed, absorptionRatio * damageDealt);

                if (damageAbsorbed > 0 && ability.absorptionChance().get() > target.getRandom().nextDouble()) {
                    attacker.heal(damageAbsorbed);
                    slot.hurtAndBreak(ability.itemDamage().get());
                }
            });
            return;
        }
        if (attacker instanceof Player player && player.getCooldowns().isOnCooldown(glove)) return;
        var config = Artifacts.CONFIG.items.vampiricGlove;
        float healing = (float) Math.min(config.maxHealingPerHit.get(), config.absorptionRatio.get() * Math.min(amount, target.getHealth()));
        boolean activated = healing > 0 && attacker.getRandom().nextDouble() < config.absorptionChance.get();
        if (activated) attacker.heal(healing);
        if (!electric.isEmpty()) {
            var electricConfig = Artifacts.CONFIG.items.electricShockGlove;
            int minimum = Mth.clamp(electricConfig.minimumSparks.get(), 0, 64);
            int maximum = Mth.clamp(electricConfig.maximumSparks.get(), minimum, 64);
            int sparks = Mth.clamp((int) Math.floor(amount / Math.max(1, electricConfig.damagePerSpark.get())), minimum, maximum);
            Vec3 look = attacker.getLookAngle().normalize();
            Vec3 origin = attacker.position().add(0, attacker.getBbHeight() * 0.62, 0).add(look.scale(0.55));
            for (int index = 0; index < sparks; index++) {
                ElectricSparkEntity spark = new ElectricSparkEntity(level, attacker);
                spark.setPos(origin);
                spark.setDeltaMovement(look.x * 0.72 + attacker.getRandom().nextGaussian() * 0.12, look.y * 0.38 + 0.18 + attacker.getRandom().nextDouble() * 0.10, look.z * 0.72 + attacker.getRandom().nextGaussian() * 0.12);
                level.addFreshEntity(spark);
            }
            activated |= sparks > 0;
        }
        if (activated && attacker instanceof Player player) {
            player.getCooldowns().addCooldown(glove, electric.isEmpty() ? config.cooldownTicks.get() : Artifacts.CONFIG.items.electricShockGlove.cooldownTicks.get());
        }
    }

    public static void damageItemsWhenAttacking(LivingEntity target, DamageSource damageSource, boolean isKillingBlow) {
        LivingEntity attacker = DamageSourceHelper.getAttacker(damageSource);
        if (attacker == null) {
            return;
        }
        ModDataComponents.DAMAGE_ON_ATTACK.on(attacker).filter(component -> !component.requireMelee() || DamageSourceHelper.isMeleeAttack(damageSource)).filter(component -> !component.requireKill() || isKillingBlow).filter(component -> component.entity().isEmpty() || component.entity().get().contains(target.typeHolder())).iterate((component, slot) -> slot.hurtAndBreak(component.itemDamage().get()));
    }

    public static boolean fart(LivingEntity entity) {
        double chance = entity.getAttributeValue(ModAttributes.FLATULENCE);
        if (!entity.level().isClientSide() && entity.getRandom().nextFloat() < chance) {
            entity.gameEvent(ModGameEvents.FART);
            entity.level().playSound(null, entity, ModSoundEvents.FART.value(), SoundSource.PLAYERS, 1, 0.9F + entity.getRandom().nextFloat() * 0.2F);
            ModDataComponents.DAMAGE_ON_FART.on(entity).iterate((component, slot) -> slot.hurtAndBreak(component.get()));
            return true;
        }
        return false;
    }

    public static void onJump(LivingEntity entity) {
        ModDataComponents.DAMAGE_ON_JUMP.on(entity).iterate((component, slot) -> slot.hurtAndBreak(component.get()));
    }

    public static void onFall(LivingEntity entity, int damage, double effectiveFallDistance) {
        if (!entity.is(EntityTypeTags.FALL_DAMAGE_IMMUNE) && damage <= 0 && effectiveFallDistance > 3) {
            ModDataComponents.DAMAGE_ON_FALL.on(entity).iterate((component, slot) -> slot.hurtAndBreak(component.get()));
        }
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ArtifactHooks::addAttributeTooltips);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, ArtifactHooks::bubbleWrapDamage);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, ArtifactHooks::starCloakDamage);
        NeoForge.EVENT_BUS.addListener(ArtifactHooks::chargeAmulet);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ArtifactHooks::openChest);
        NeoForge.EVENT_BUS.addListener(ArtifactHooks::onEffectAdded);
        NeoForge.EVENT_BUS.addListener(ArtifactHooks::onPocketPistonDamage);

        NeoForge.EVENT_BUS.addListener(ArtifactHooks::onLivingUpdate);
        NeoForge.EVENT_BUS.addListener(ArtifactHooks::onDrinkingHatItemUse);
        NeoForge.EVENT_BUS.addListener(ArtifactHooks::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, ArtifactHooks::onHappyGhastInteract);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, ArtifactHooks::onBreakBlock);
    }

    private static void addAttributeTooltips(AddAttributeTooltipsEvent event) {
        TooltipHelper.addAttributeTooltips(event::addTooltipLines, event.getStack(), event.getContext().tooltipDisplay());
    }

    private static void onLivingUpdate(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof LivingEntity entity) {
            ArtifactHooks.livingUpdate(entity);
            tickBubbleWrap(entity);
        }
    }

    private static void onDrinkingHatItemUse(LivingEntityUseItemEvent.Start event) {
        event.setDuration(ArtifactHooks.modifyUseDuration(event.getDuration(), event.getItem(), event.getEntity()));
    }

    private static void onBreakBlock(BreakBlockEvent event) {
        if (!event.getPlayer().isSpectator() && tryReplaceUnlootedChest(event.getPlayer(), event.getPos())) {
            event.setCanceled(true);
        }

    }

    private static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        InteractionResult result = EquipmentSlotManager.tryEquipFromUse(event.getEntity(), event.getHand());
        if (result != InteractionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    private static void onHappyGhastInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof HappyGhast ghast) || event.getEntity().isSpectator()) {
            return;
        }
        var body = CuriosApi.getCuriosInventory(ghast)
                .map(inventory -> inventory.getCurios().get("body")).orElse(null);
        if (body == null || body.getStacks().getSlots() == 0) {
            return;
        }

        Player player = event.getEntity();
        ItemStack held = player.getItemInHand(event.getHand());
        ItemStack worn = body.getStacks().getStackInSlot(0);
        boolean equip = held.is(ModItems.STAR_CLOAK);
        boolean shear = held.is(Items.SHEARS) && worn.is(ModItems.STAR_CLOAK);
        if (!equip && !shear) {
            return;
        }

        if (ghast.level() instanceof ServerLevel level) {
            if (equip && worn.isEmpty()) {
                body.getStacks().setStackInSlot(0, held.copyWithCount(1));
                held.consume(1, player);
                level.playSound(null, ghast, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 1, 1);
            } else if (shear) {
                body.getStacks().setStackInSlot(0, ItemStack.EMPTY);
                ghast.spawnAtLocation(level, worn.copy(), ghast.getBbHeight() / 2);
                held.hurtAndBreak(1, player, event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
                level.playSound(null, ghast, SoundEvents.SHEEP_SHEAR, SoundSource.NEUTRAL, 1, 1);
            }
        }
        // Also consume a click with a second cloak so it cannot replace the
        // existing item or fall through to equipping the player's own slot.
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static void bubbleWrapDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.FLY_INTO_WALL) && !EquipmentSlotManager.findEquipped(event.getEntity(), ModItems.BUBBLE_WRAP).isEmpty()) {
            event.setCanceled(true);
        }
    }

    private static void onEffectAdded(MobEffectEvent.Added event) {
        LivingEntity entity = event.getEntity();
        var instance = event.getEffectInstance();
        if (entity.level().isClientSide() || !instance.getEffect().is(ModTags.ANTIDOTE_VESSEL_CANCELLABLE)) return;
        ModDataComponents.CURE_EFFECTS.on(entity).includeItemsOnCooldown().iterate((ability, slot) -> {
            int duration = ability.maxEffectDuration().get() * 20;
            if (!instance.isInfiniteDuration()) duration = Math.min(duration, instance.getDuration());
            var previous = event.getOldEffectInstance();
            if (previous != null && !previous.isInfiniteDuration())
                duration = Math.min(duration, previous.getDuration());
            var accessor = (MobEffectInstanceAccessor) instance;
            accessor.setDuration(duration);
            accessor.setAmplifier(Math.min(instance.getAmplifier(), ability.maxEffectAmplifier().get()));
        });
    }

    private static void onPocketPistonDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        LivingEntity attacker = DamageSourceHelper.getAttacker(event.getSource());
        if (target.level().isClientSide() || attacker == null || EquipmentSlotManager.findEquipped(attacker, ModItems.POCKET_PISTON).isEmpty())
            return;
        double strength = Artifacts.CONFIG.items.pocketPiston.attackKnockbackBonus.get();
        if (strength > 0) {
            float rotation = attacker.getYRot() * Mth.DEG_TO_RAD;
            target.knockback(strength, Mth.sin(rotation), -Mth.cos(rotation));
        }
    }

    private static void tickBubbleWrap(LivingEntity entity) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        ItemStack stack = EquipmentSlotManager.findEquipped(entity, ModItems.BUBBLE_WRAP);
        if (stack.isEmpty()) return;
        boolean compressed = stack.getOrDefault(ModDataComponents.BUBBLE_COMPRESSED.get(), false);
        if (compressed != entity.isShiftKeyDown()) {
            stack.set(ModDataComponents.BUBBLE_COMPRESSED.get(), entity.isShiftKeyDown());
            if (!compressed && entity.getRandom().nextInt(3) == 0) {
                level.playSound(null, entity.blockPosition(), ModSoundEvents.BUBBLE_WRAP.value(), SoundSource.PLAYERS, 1F, 0.9F + entity.getRandom().nextFloat() * 0.2F);
            }
        }
    }

    private static void starCloakDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel level) || !(event.getSource().getEntity() instanceof Mob) || event.getAmount() <= 0)
            return;
        ItemStack cloak = EquipmentSlotManager.findEquipped(player, ModItems.STAR_CLOAK);
        if (cloak.isEmpty() || player.getCooldowns().isOnCooldown(cloak)) return;
        var config = Artifacts.CONFIG.items.starCloak;
        if (!config.allowIndirectAttacks.get() && !(DamageSourceHelper.isMeleeAttack(event.getSource()) && level.canSeeSky(player.blockPosition().above())))
            return;
        if (config.starDamage.get() <= 0) return;
        int minimum = Mth.clamp(config.minimumStars.get(), 0, 64);
        int maximum = Mth.clamp(config.maximumStars.get(), minimum, 64);
        int count = minimum + player.getRandom().nextInt(maximum - minimum + 1);
        for (int index = 0; index < count; index++) level.addFreshEntity(new HallowStarEntity(level, player));
        if (count > 0) player.getCooldowns().addCooldown(cloak, config.cooldownTicks.get());
    }

    /**
     * Suppress the upstream no-cooldown heal when either RL glove is equipped.
     */

    private static void chargeAmulet(LivingDeathEvent event) {
        if (!(DamageSourceHelper.getAttacker(event.getSource()) instanceof Player player) || !(player.level() instanceof ServerLevel level))
            return;
        int required = Artifacts.CONFIG.items.sacrificialAmulet.requiredKills.get();
        if (required <= 0) return;
        ItemStack amulet = EquipmentSlotManager.findEquipped(player, ModItems.SACRIFICIAL_AMULET);
        if (amulet.isEmpty()) return;
        int charge = amulet.getOrDefault(ModDataComponents.AMULET_CHARGE.get(), 0);
        if (charge < required - 1) {
            amulet.set(ModDataComponents.AMULET_CHARGE.get(), charge + 1);
            return;
        }
        amulet.shrink(1);
        level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.5F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        var table = level.getServer().reloadableRegistries().getLootTable(Artifacts.key(Registries.LOOT_TABLE, "sacrificial_reward"));
        var params = new LootParams.Builder(level).withLuck(player.getLuck()).create(LootContextParamSets.EMPTY);
        table.getRandomItems(params, player.getRandom().nextLong(), stack -> player.spawnAtLocation(level, stack, 0.5F));
    }

    private static void openChest(PlayerInteractEvent.RightClickBlock event) {
        if (event.getUseBlock() != TriState.FALSE && event.getLevel() instanceof ServerLevel level && !event.getEntity().isSpectator() && !ChestBlock.isChestBlockedAt(level, event.getPos()) && tryReplaceUnlootedChest(event.getEntity(), event.getPos())) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    public static boolean tryReplaceUnlootedChest(Player player, BlockPos pos) {
        if (!(player.level() instanceof ServerLevel level) || !level.dimension().equals(Level.OVERWORLD)) return false;
        double chance = Artifacts.CONFIG.general.unlootedChestMimicChance.get();
        if (chance <= 0 || !(level.getBlockState(pos).getBlock() instanceof ChestBlock) || !(level.getBlockEntity(pos) instanceof ChestBlockEntity chest) || chest.getLootTable() == null)
            return false;
        // Resolve the table once before rolling, so reopening cannot reroll a chest.
        chest.unpackLootTable(player);
        if (level.getRandom().nextDouble() >= chance) return false;
        MimicEntity mimic = ModEntityTypes.MIMIC.get().create(level, net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (mimic == null) return false;
        BlockState state = level.getBlockState(pos);
        mimic.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        mimic.setFacing(state.getValue(ChestBlock.FACING));
        mimic.setPersistenceRequired();
        mimic.setTarget(player);
        if (!level.addFreshEntity(mimic)) return false;
        level.removeBlock(pos, false);
        return true;
    }

}
