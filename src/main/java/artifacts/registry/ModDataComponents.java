package artifacts.registry;

import artifacts.component.ComponentType;
import artifacts.component.CompositeComponent;
import artifacts.component.Equipable;
import artifacts.component.ability.*;
import artifacts.component.ability.mobeffect.PostDamageEffect;
import artifacts.component.ability.retaliation.RetaliationEffects;
import artifacts.component.itemdamage.DamageOnAttack;
import artifacts.component.itemdamage.DamageOnHurt;
import artifacts.component.itemdamage.DamageOverTime;
import artifacts.component.itemdamage.StoredComponents;
import artifacts.config.value.Value;
import artifacts.config.value.ValueTypes;
import com.mojang.serialization.Codec;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class ModDataComponents {

    public static final Register<DataComponentType<?>> DATA_COMPONENT_TYPES = Register.create(Registries.DATA_COMPONENT_TYPE);

    public static final Set<TickingAbility<?, ?>> TICKING_ABILITIES = new LinkedHashSet<>();
    private static final Set<ComponentType<?, ?>> APPLIES_COOLDOWN = new LinkedHashSet<>();

    public static final RegistryHolder<DataComponentType<?>, DataComponentType<Integer>> AMULET_CHARGE = DATA_COMPONENT_TYPES.register("sacrificial_amulet_charge", () -> DataComponentType.<Integer>builder().persistent(Codec.intRange(0, Integer.MAX_VALUE)).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final RegistryHolder<DataComponentType<?>, DataComponentType<Boolean>> BUBBLE_COMPRESSED = DATA_COMPONENT_TYPES.register("bubble_compressed", () -> DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    // Miscellaneous components

    /**
     * Adds the *Cosmetic* tooltip when the item has no (enabled) abilities
     */
    public static final ComponentType.Singleton<Unit> COSMETIC_TOOLTIP = registerSynced("cosmetic_tooltip", Unit.CODEC, Unit.STREAM_CODEC);
    // TODO: probably should rename this to `equippable` to match vanilla
    /**
     * Allows the item to be equipped from use
     */
    public static final ComponentType.Singleton<Equipable> EQUIPABLE = registerSynced("equipable", Equipable.CODEC, Equipable.STREAM_CODEC);
    /**
     * Item lore tooltip that displays above other ability tooltips
     */
    public static final ComponentType.Singleton<ItemLore> ABILITY_LORE = registerCached("ability_lore", ItemLore.CODEC, ItemLore.STREAM_CODEC);
    // TODO: do I still need this?
    /**
     * Pacifies piglins when the item is worn (a tag might be better for this)
     */
    public static final ComponentType.Singleton<Unit> PIGLIN_LOVED = registerSynced("piglin_loved", Unit.CODEC, StreamCodec.unit(Unit.INSTANCE));

    /**
     * Hides the item's model when the entity wearing it is invisible
     */
    public static final ComponentType.Singleton<Value<Boolean>> HIDE_WHEN_INVISIBLE = registerSynced("hide_when_invisible", ValueTypes.enabledField().codec(), ValueTypes.BOOLEAN.streamCodec());
    /**
     * Prevents the item from being destroyed when durability reaches 0
     */
    public static final ComponentType.Singleton<Value<Boolean>> INDESTRUCTIBLE = registerSynced("indestructible", ValueTypes.enabledField().codec(), ValueTypes.BOOLEAN.streamCodec());
    /**
     * Stores components that have been disabled when the item was broken, such that they can be reinstated when the item is repaired
     */
    public static final ComponentType.Singleton<StoredComponents> BROKEN_COMPONENTS = registerSynced("broken_components", StoredComponents.CODEC, StoredComponents.STREAM_CODEC);

    // Equipment damage rules
    /**
     * Damage applied to the item when hurt, while worn and not on cooldown
     */
    public static final ComponentType.Singleton<DamageOnHurt> DAMAGE_ON_HURT = registerSynced("damage_on_hurt", DamageOnHurt.CODEC, DamageOnHurt.STREAM_CODEC);
    /**
     * Damage applied to the item when attacking an entity, while worn and not on cooldown
     */
    public static final ComponentType.Composite<DamageOnAttack> DAMAGE_ON_ATTACK = registerComposite("damage_on_attack", DamageOnAttack.CODEC, DamageOnAttack.STREAM_CODEC);
    /**
     * Damage applied to the item when farting, while worn and not on cooldown
     */
    public static final ComponentType.Singleton<Value<Integer>> DAMAGE_ON_FART = registerSynced("damage_on_fart", ValueTypes.NON_NEGATIVE_INT.codec(), ValueTypes.NON_NEGATIVE_INT.streamCodec());

    // TODO: allow multiple entries
    /**
     * Damage applied to the item every second, while worn and not on cooldown
     */
    public static final ComponentType.Singleton<DamageOverTime> DAMAGE_OVER_TIME = registerSynced("damage_over_time", DamageOverTime.CODEC, DamageOverTime.STREAM_CODEC);

    /**
     * Damage applied to the item after jumping, while worn and not on cooldown
     */
    public static final ComponentType.Singleton<Value<Integer>> DAMAGE_ON_JUMP = registerSynced("damage_on_jump", ValueTypes.NON_NEGATIVE_INT.codec(), ValueTypes.NON_NEGATIVE_INT.streamCodec());
    /**
     * Damage applied to the item after falling more than 3 blocks without taking damage, while worn and not on cooldown
     */
    public static final ComponentType.Singleton<Value<Integer>> DAMAGE_ON_FALL = registerSynced("damage_on_fall", ValueTypes.NON_NEGATIVE_INT.codec(), ValueTypes.NON_NEGATIVE_INT.streamCodec());

    // Abilities (= components that prevent the 'cosmetic' tooltip from showing up when EquipmentAbility#isNonCosmetic returns true)
    /**
     * Cooldown applied to the item after receiving damage, possibly filtered by damage type tag
     */
    public static final ComponentType.Singleton<PostDamageCooldown> POST_DAMAGE_COOLDOWN = registerSynced("post_damage_cooldown", PostDamageCooldown.CODEC, PostDamageCooldown.STREAM_CODEC);
    /**
     * Effects applied to the entity with the ability after receiving damage, possibly filtered by damage type tag
     */
    public static final ComponentType.Composite<PostDamageEffect> POST_DAMAGE_EFFECTS = registerComposite("post_damage_effects", PostDamageEffect.CODEC, PostDamageEffect.STREAM_CODEC);

    /**
     * Damage absorbed from melee attacks
     */
    public static final ComponentType.Singleton<DamageAbsorption> DAMAGE_ABSORPTION = registerSynced("damage_absorption", DamageAbsorption.CODEC, DamageAbsorption.STREAM_CODEC);

    /**
     * Attribute modifiers applied to the entity with the ability
     */
    public static final ComponentType.Composite<EquipmentAttributeModifier> ATTRIBUTE_MODIFIERS = registerComposite("attribute_modifiers", EquipmentAttributeModifier.CODEC, EquipmentAttributeModifier.STREAM_CODEC);
    /**
     * Damage types the entity with the ability is immune to
     */
    public static final ComponentType.Singleton<DamageImmunity> DAMAGE_IMMUNITY = registerSynced("damage_immunity", DamageImmunity.CODEC, DamageImmunity.STREAM_CODEC);
    /**
     * Allows the entity with the ability to double jump
     */
    public static final ComponentType.Singleton<DoubleJump> DOUBLE_JUMP = registerSynced("double_jump", DoubleJump.CODEC, DoubleJump.STREAM_CODEC);

    /**
     * Sets a maximum duration on negative effects applied to the entity with the ability
     */
    public static final ComponentType.Singleton<CureEffects> CURE_EFFECTS = registerSynced("cure_effects", CureEffects.CODEC, CureEffects.STREAM_CODEC);

    // TODO: probably should rename this to `equippable_totem` to match vanilla

    /**
     * Effects applied to attacking entities when the entity with the ability is attacked
     */
    public static final ComponentType.Singleton<RetaliationEffects> RETALIATION_EFFECTS = registerSynced("retaliation_effects", RetaliationEffects.CODEC, RetaliationEffects.STREAM_CODEC);

    /**
     * Adds the 'Can be used as a shield' tooltip, and prevents the 'cosmetic' tooltip from showing up when enabled.
     * The vanilla blocks_attacks component should be used for the actual blocking logic.
     */
    public static final ComponentType.Singleton<SimpleAbility> BLOCKS_ATTACKS = registerSimpleAbility("blocks_attacks");
    /**
     * Prevents fall damage and slows the fall of entities holding the item.
     * When this component is present but not enabled, the item still behaves like an umbrella visually.
     */
    public static final ComponentType.Singleton<SimpleAbility> HANDHELD_GLIDER = registerSimpleAbility("handheld_glider");

    static {
        TICKING_ABILITIES.addAll(List.of(new TickingAbility<>(ATTRIBUTE_MODIFIERS, new EquipmentAttributeModifier.Ticker()),

                new TickingAbility<>(CURE_EFFECTS, new CureEffects.Ticker())

        ));
        APPLIES_COOLDOWN.addAll(Set.of(POST_DAMAGE_COOLDOWN, RETALIATION_EFFECTS,

                CURE_EFFECTS));
    }

    // TODO: use a component or tag to mark items with cooldowns
    public static boolean hasAbilityWithCooldown(ItemStack stack) {
        for (Supplier<? extends DataComponentType<?>> componentType : APPLIES_COOLDOWN) {
            if (stack.has(componentType.get())) {
                return true;
            }
        }
        return false;
    }

    private static ComponentType.Singleton<SimpleAbility> registerSimpleAbility(String name) {
        return new ComponentType.Singleton<>(synced(name, SimpleAbility.CODEC, SimpleAbility.STREAM_CODEC));
    }

    private static <T> ComponentType.Singleton<T> registerSynced(String name, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        return new ComponentType.Singleton<>(synced(name, codec, streamCodec));
    }

    private static <T> ComponentType.Composite<T> registerComposite(String name, Codec<T> codec, StreamCodec<RegistryFriendlyByteBuf, T> streamCodec) {
        return new ComponentType.Composite<>(synced(name, CompositeComponent.codec(codec), CompositeComponent.streamCodec(streamCodec)));
    }

    private static <T> ComponentType.Singleton<T> registerCached(String name, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        return new ComponentType.Singleton<>(register(name, builder -> builder.persistent(codec).networkSynchronized(streamCodec).cacheEncoding()));
    }

    private static <T> Supplier<DataComponentType<T>> synced(String name, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        return register(name, builder -> builder.persistent(codec).networkSynchronized(streamCodec));
    }

    private static <T> Supplier<DataComponentType<T>> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return DATA_COMPONENT_TYPES.register(name, () -> builder.apply(DataComponentType.builder()).build());
    }

    public record TickingAbility<C, T extends EquipmentAbility>(ComponentType<C, T> type, AbilityTicker<T> ticker) {
    }
}
