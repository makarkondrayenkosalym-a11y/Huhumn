package ru.huhumn.item;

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

import java.util.List;

/** A single-use field dressing pouch: moderate healing and removal of two common combat debuffs. */
public final class FirstAidKitItem extends Item {
    private static final int USE_TICKS = 36;
    private static final float HEAL_AMOUNT = 7.0F;

    public FirstAidKitItem(Properties properties) { super(properties); }

    @Override
    public int getUseDuration(ItemStack stack) { return USE_TICKS; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.BLOCK; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean needsHealing = player.getHealth() < player.getMaxHealth();
        boolean needsTreatment = player.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
                || player.hasEffect(MobEffects.WEAKNESS);
        if (!needsHealing && !needsTreatment) {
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
                player.heal(HEAL_AMOUNT);
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                player.removeEffect(MobEffects.WEAKNESS);
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, true, true));
                if (entity instanceof ServerPlayer serverPlayer) {
                    level.playSound(null, serverPlayer.blockPosition(), SoundEvents.ITEM_PICKUP,
                            SoundSource.PLAYERS, 0.72F, 0.92F);
                }
            }
            player.displayClientMessage(Component.translatable("item.huhumn.first_aid_kit.used"), true);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huhumn.first_aid_kit.tooltip"));
    }
}
