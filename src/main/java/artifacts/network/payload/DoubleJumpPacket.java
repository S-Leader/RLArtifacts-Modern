package artifacts.network.payload;

import artifacts.Artifacts;
import artifacts.component.ability.DoubleJump;
import artifacts.equipment.EquipmentSlotManager;
import artifacts.network.PayloadContext;
import artifacts.registry.ModDataComponents;
import artifacts.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record DoubleJumpPacket() implements CustomPacketPayload {

    private static final ParticleOptions FART_PARTICLE = new DustParticleOptions(0xC2D183, 1.0F);

    public static final Type<DoubleJumpPacket> TYPE = new Type<>(Artifacts.id("double_jump"));

    public static final StreamCodec<FriendlyByteBuf, DoubleJumpPacket> CODEC = StreamCodec.unit(new DoubleJumpPacket());

    public void apply(PayloadContext context) {
        if (context.player() instanceof ServerPlayer player) {
            context.queue(() -> {
                if (!ModDataComponents.DOUBLE_JUMP.on(player).findAny()) return;
                boolean fart = !EquipmentSlotManager.findEquipped(player, ModItems.BOTTLED_FART).isEmpty();
                DoubleJump.jump(player);

                ParticleOptions particleType = player.isInWater() ? ParticleTypes.BUBBLE : fart ? FART_PARTICLE : ParticleTypes.POOF;
                // Preserve the supplied project's nine-point footprint at the player's feet.
                for (int x = -1; x <= 1; ++x) {
                    for (int z = -1; z <= 1; ++z) {
                        boolean corner = x != 0 && z != 0;
                        player.level().sendParticles(particleType, player.getX() + (corner ? x / 1.5D : x),
                                player.getY(), player.getZ() + (corner ? z / 1.5D : z), 1, 0, 0, 0, 0);
                    }
                }
            });
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
