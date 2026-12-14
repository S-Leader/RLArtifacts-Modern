package artifacts.component.ability;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;

public enum EntityCondition implements StringRepresentable {
    ALWAYS, NEVER;

    public static final Codec<EntityCondition> CODEC = StringRepresentable.fromValues(EntityCondition::values);
    public static final StreamCodec<ByteBuf, EntityCondition> STREAM_CODEC = ByteBufCodecs.idMapper(i -> values()[i], EntityCondition::ordinal);

    public boolean test(LivingEntity entity) {
        return this == ALWAYS;
    }

    @Override
    public String getSerializedName() {
        return this == ALWAYS ? "always" : "never";
    }

    @Override
    public String toString() {
        return getSerializedName();
    }
}
