package ru.huhumn.item;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import ru.huhumn.entity.HumanNpcEntity;

import java.util.List;

/** A single-use social tool for calming a civilian who only heard a murder rumour. */
public final class WitnessEnvelopeItem extends Item {
    public WitnessEnvelopeItem(Properties properties) { super(properties); }

    public static InteractionResult interactWithResident(ItemStack stack, Player player,
                                                          HumanNpcEntity resident) {
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        if (resident.acceptWitnessEnvelope(player)) {
            if (!player.getAbilities().instabuild) stack.shrink(1);
            player.displayClientMessage(
                    Component.translatable("interaction.huhumn.witness_envelope_accepted"), true);
            player.level().playSound(null, resident.blockPosition(), SoundEvents.VILLAGER_TRADE,
                    SoundSource.NEUTRAL, 0.55F, 0.92F);
            return InteractionResult.CONSUME;
        }
        player.displayClientMessage(
                Component.translatable("interaction.huhumn.witness_envelope_refused"), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
                                                   LivingEntity target, InteractionHand hand) {
        if (!(target instanceof HumanNpcEntity resident)) return InteractionResult.PASS;
        return interactWithResident(stack, player, resident);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huhumn.witness_envelope.tooltip"));
    }
}
