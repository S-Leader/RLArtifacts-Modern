package artifacts.integration;

import com.kettle.pml.core.PMLDamageTypes;
import net.minecraft.world.damagesource.DamageSource;

public class PMLCompat {

    private static final String PML_MOD_ID = "pml";

    public static boolean isPMLMeleeAttack(DamageSource source) {
        return PMLDamageTypes.isMeleeAttack(source);
    }
}
