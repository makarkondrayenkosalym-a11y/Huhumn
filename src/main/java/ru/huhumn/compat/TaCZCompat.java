package ru.huhumn.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import ru.huhumn.combat.GunfireReactionManager;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** Optional TaCZ bridge, resolved only when the gun mod is installed. */
public final class TaCZCompat {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FIRE_POST_EVENT =
            "com.tacz.guns.api.event.common.GunFirePostEvent";
    private static Method shooterGetter;
    private static boolean registered;

    private TaCZCompat() {
    }

    public static void register() {
        if (registered || !ModList.get().isLoaded("tacz")) return;
        try {
            Class<?> rawEventClass = Class.forName(
                    FIRE_POST_EVENT, false, TaCZCompat.class.getClassLoader());
            if (!Event.class.isAssignableFrom(rawEventClass)) {
                LOGGER.warn("TaCZ is present, but its gunfire notification is not a Forge event.");
                return;
            }
            shooterGetter = rawEventClass.getMethod("getShooter");
            registerListener(rawEventClass);
            registered = true;
            LOGGER.info("Huhumn TaCZ gunfire awareness enabled.");
        } catch (ReflectiveOperationException | LinkageError exception) {
            LOGGER.warn("TaCZ was detected, but Huhumn could not attach its optional gunfire listener.",
                    exception);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerListener(Class<?> rawEventClass) {
        Class<? extends Event> eventClass = (Class<? extends Event>) rawEventClass;
        MinecraftForge.EVENT_BUS.addListener(
                EventPriority.NORMAL, false, (Class) eventClass, TaCZCompat::onGunFire);
    }

    private static void onGunFire(Event event) {
        Method getter = shooterGetter;
        if (getter == null) return;
        try {
            Object value = getter.invoke(event);
            if (value instanceof LivingEntity shooter && !shooter.level().isClientSide) {
                GunfireReactionManager.onSuccessfulShot(shooter);
            }
        } catch (IllegalAccessException | InvocationTargetException exception) {
            LOGGER.warn("Could not read the shooter from a TaCZ gunfire event.", exception);
        }
    }
}
