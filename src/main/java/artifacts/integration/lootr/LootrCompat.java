package artifacts.integration.lootr;

public final class LootrCompat {
    private LootrCompat() {
    }

    public static boolean useVanillaTextures() {
        try {
            return (boolean) Class.forName("noobanidus.mods.lootr.common.api.LootrAPI")
                    .getMethod("isVanillaTextures").invoke(null);
        } catch (ReflectiveOperationException | LinkageError exception) {
            return true;
        }
    }
}
