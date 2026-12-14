package artifacts.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModAttributes {

    public static final Register<Attribute> ATTRIBUTES = Register.create(Registries.ATTRIBUTE);

    public static final List<Holder<Attribute>> PLAYER_ATTRIBUTES = new ArrayList<>();
    public static final List<Holder<Attribute>> GENERIC_ATTRIBUTES = new ArrayList<>();

    public static final Holder<Attribute> ATTACK_BURNING_DURATION = createAttribute("attack_burning_duration", 0, 0, 60);
    public static final Holder<Attribute> DRINKING_SPEED = createAttribute("drinking_speed", 1, 1, Double.MAX_VALUE);
    public static final Holder<Attribute> EATING_SPEED = createAttribute("eating_speed", 1, 1, Double.MAX_VALUE);
    public static final Holder<Attribute> FLATULENCE = createAttribute("flatulence", 0, 0, 1);

    public static Holder<Attribute> createPlayerAttribute(String name, double d, double min, double max) {
        Holder<Attribute> attribute = register(name, d, min, max);
        PLAYER_ATTRIBUTES.add(attribute);
        return attribute;
    }

    public static Holder<Attribute> createAttribute(String name, double d, double min, double max) {
        Holder<Attribute> attribute = register(name, d, min, max);
        GENERIC_ATTRIBUTES.add(attribute);
        return attribute;
    }

    private static Holder<Attribute> register(String name, double d, double min, double max) {
        return register(name, () -> new RangedAttribute("attribute.artifacts.%s".formatted(name), d, min, max).setSyncable(true));
    }

    private static Holder<Attribute> register(String name, Supplier<? extends Attribute> supplier) {
        return ATTRIBUTES.register(name, supplier).holder();
    }
}
