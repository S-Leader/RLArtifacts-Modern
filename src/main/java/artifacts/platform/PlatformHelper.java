package artifacts.platform;

import artifacts.registry.Register;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.nio.file.Path;

public interface PlatformHelper {

    boolean isDedicatedServer();

    Path getConfigDir();

    <R> Register<R> createRegister(ResourceKey<Registry<R>> registry);
}
