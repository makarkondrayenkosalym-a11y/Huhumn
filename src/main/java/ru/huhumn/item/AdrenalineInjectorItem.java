package ru.huhumn.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.huhumn.Huhumn;

import java.util.List;

/** A short, strong burst of speed followed by a controlled fatigue after-effect. */
@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID)
public final class AdrenalineInjectorItem extends Item {
    private static final int USE_TICKS = 24;
    private static final int BOOST_TICKS = 180;
    private static final int AFTEREFFECT_TICKS = 80;
    private static final String AFTEREFFECT_TIMER = "HuhumnAdrenalineAftereffectTicks";

    public AdrenalineInjectorItem(Properties properties) { super(properties); }

    @Override
    public int getUseDuration(ItemStack stack) { return USE_TICKS; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BLOCK; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            if (!level.isClientSide) {
                player.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SPEED, BOOST_TICKS, 1, false, true, true));
                player.addEffect(new MobEffectInstance(
                        MobEffects.JUMP, BOOST_TICKS, 0, false, true, true));
                player.addEffect(new MobEffectInstance(
                        MobEffects.DIG_SPEED, BOOST_TICKS, 0, false, true, true));
                player.getPersistentData().putInt(AFTEREFFECT_TIMER, BOOST_TICKS);
                player.getCooldowns().addCooldown(this, 240);
                if (entity instanceof ServerPlayer serverPlayer) {
                    level.playSound(null, serverPlayer.blockPosition(), SoundEvents.GENERIC_DRINK,
                            SoundSource.PLAYERS, 0.8F, 1.28F);
                }
            }
            player.displayClientMessage(Component.translatable("item.huhumn.adrenaline_injector.used"), true);
        }
        return stack;
    }

    @SubscribeEvent
    public static void tickAftereffect(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player player = event.player;
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(AFTEREFFECT_TIMER)) return;

        int remaining = persistent.getInt(AFTEREFFECT_TIMER);
        if (remaining > 1) {
            persistent.putInt(AFTEREFFECT_TIMER, remaining - 1);
        } else {
            persistent.remove(AFTEREFFECT_TIMER);
            player.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS, AFTEREFFECT_TICKS, 0, false, true, true));
            player.displayClientMessage(
                    Component.translatable("item.huhumn.adrenaline_injector.aftereffect"), true);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huhumn.adrenaline_injector.tooltip"));
    }
}
