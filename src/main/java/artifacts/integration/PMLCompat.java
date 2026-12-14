package artifacts.integration;

import net.minecraft.world.damagesource.DamageSource;
import net.neoforged.fml.ModList;

/**
 * Optional API lookup: a matching PML port is supported without requiring its jar.
 */
public final class PMLCompat {
    private PMLCompat() {
    }

    public static boolean isMeleeAttack(DamageSource source) {
        if (!ModList.get().isLoaded("pml")) return false;
        try {
            return (boolean) Class.forName("com.kettle.pml.core.PMLDamageTypes")
                    .getMethod("isMeleeAttack", DamageSource.class).invoke(null, source);
        } catch (ReflectiveOperationException | LinkageError exception) {
            return false;
        }
    }
}
