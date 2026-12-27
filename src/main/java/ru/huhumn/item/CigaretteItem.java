package ru.huhumn.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ru.huhumn.Huhumn;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;


/** Brief focus boost followed by a short weakness after-effect. */
@Mod.EventBusSubscriber(modid = Huhumn.MOD_ID)
public final class CigaretteItem extends Item {
    private static final int INHALE_TICKS = 20;
    private static final int EXHALE_TICKS = 20;
    private static final String EXHALING_TAG = "HuhumnExhaling";
    private static final String AFTERTASTE_TICKS_KEY = "HuhumnCigaretteAftertasteTicks";
    private static final int FOCUS_TICKS = 160;
    private static final int WEAKNESS_TICKS = 80;

    public CigaretteItem(Properties properties) { super(properties); }

    @Override
    public int getUseDuration(ItemStack stack) { return INHALE_TICKS + EXHALE_TICKS; }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        // BLOCK holds the cigarette at the mouth without Minecraft's food-chewing animation
        // or floating food particles. The second phase lowers the hand for the exhale.
        return stack.hasTag() && stack.getTag().getBoolean(EXHALING_TAG)
                ? UseAnim.NONE : UseAnim.DRINK;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.hasTag()) stack.removeTagKey(EXHALING_TAG);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        boolean exhaling = remainingUseDuration <= EXHALE_TICKS;
        CompoundTag tag = stack.getOrCreateTag();
        if (exhaling) tag.putBoolean(EXHALING_TAG, true);
        else tag.remove(EXHALING_TAG);

        // First second: keep the hand at the mouth. Second second: move a visible smoke
        // plume progressively forward from the lips instead of emitting it at the face.
        if (!exhaling || (remainingUseDuration & 1) != 0 || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        float progress = (EXHALE_TICKS - remainingUseDuration) / (float) EXHALE_TICKS;
        Vec3 look = entity.getLookAngle().normalize();
        Vec3 mouth = entity.getEyePosition().add(0.0D, -0.13D, 0.0D);
        Vec3 puff = mouth.add(look.scale(0.25D + progress * 0.85D))
                .add(0.0D, 0.015D + progress * 0.025D, 0.0D);

        // One authoritative source keeps the owner and nearby players in sync. The
        // emission point travels outward over the one-second exhale.
        serverLevel.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                puff.x, puff.y, puff.z, 2, 0.018D, 0.015D, 0.018D, 0.002D);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (stack.hasTag()) stack.removeTagKey(EXHALING_TAG);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (stack.hasTag()) stack.removeTagKey(EXHALING_TAG);
        if (entity instanceof Player player) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            if (!level.isClientSide) {
                // A short movement-speed boost is the temporary focus benefit.
                player.addEffect(new MobEffectInstance(
                        MobEffects.MOVEMENT_SPEED, FOCUS_TICKS, 0, false, true, true));
                // Schedule the drawback only after the positive effect finishes.
                player.getPersistentData().putInt(AFTERTASTE_TICKS_KEY, FOCUS_TICKS);
            }
            player.displayClientMessage(Component.translatable("item.huhumn.cigarette.finished"), true);
        }
        return stack;
    }

    @SubscribeEvent
    public static void tickAftertaste(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player player = event.player;
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(AFTERTASTE_TICKS_KEY)) return;

        int remaining = persistent.getInt(AFTERTASTE_TICKS_KEY);
        if (remaining > 1) {
            persistent.putInt(AFTERTASTE_TICKS_KEY, remaining - 1);
        } else {
            persistent.remove(AFTERTASTE_TICKS_KEY);
            player.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS, WEAKNESS_TICKS, 0, false, true, true));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, java.util.List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huhumn.cigarette.tooltip"));
    }
}
