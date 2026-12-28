package ru.huhumn.compat;

import net.minecraftforge.fml.ModList;

/**
 * Optional bridge to Visceral: Ragdoll & Gore.
 *
 * The compatibility path deliberately uses only Forge's mod list: Huhumn does not
 * compile against Visceral classes and remains usable when that optional mod is absent.
 */
public final class VisceralCompat {
    private static final String MOD_ID = "visceral";

    private VisceralCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static boolean shouldDelegateNpcBodies() {
        return isLoaded();
    }
}
