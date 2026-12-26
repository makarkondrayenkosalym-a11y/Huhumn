package ru.huhumn.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** A cosmetic short-use cigarette item. It intentionally grants no combat or health bonus. */
public final class CigaretteItem extends Item {
    private static final int SMOKE_TICKS = 80;

    public CigaretteItem(Properties properties) { super(properties); }

    @Override
    public int getUseDuration(ItemStack stack) { return SMOKE_TICKS; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) { return UseAnim.EAT; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (remainingUseDuration % 12 != 0) return;
        Vec3 mouth = entity.getEyePosition()
                .add(entity.getLookAngle().scale(0.18D))
                .add(0.0D, -0.13D, 0.0D);
        if (level instanceof ServerLevel serverLevel) {
            // One authoritative source keeps the owner and nearby players in sync without
            // double-spawning a local copy of each server packet.
            serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                    mouth.x, mouth.y, mouth.z, 1, 0.012D, 0.012D, 0.012D, 0.001D);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.displayClientMessage(Component.translatable("item.huhumn.cigarette.finished"), true);
        }
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huhumn.cigarette.tooltip"));
    }
}
