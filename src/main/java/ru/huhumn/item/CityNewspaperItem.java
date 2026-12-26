package ru.huhumn.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

/** Reusable local newspaper with one deterministic city bulletin per Minecraft day. */
public final class CityNewspaperItem extends Item {
    private static final int READ_COOLDOWN_TICKS=60;
    private static final int HEADLINE_COUNT=8;
    public CityNewspaperItem(Properties properties){super(properties);}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        if(player.getCooldowns().isOnCooldown(this))return InteractionResultHolder.fail(stack);
        player.getCooldowns().addCooldown(this,READ_COOLDOWN_TICKS);
        if(player instanceof ServerPlayer serverPlayer&&!level.isClientSide) {
            long day=Math.max(0L,level.getDayTime()/24_000L);
            int headline=Math.floorMod((int)day,HEADLINE_COUNT);
            serverPlayer.displayClientMessage(Component.translatable("item.huhumn.newspaper.edition",day+1L)
                    .withStyle(ChatFormatting.GOLD),false);
            serverPlayer.displayClientMessage(Component.translatable("item.huhumn.newspaper.headline."+headline)
                    .withStyle(ChatFormatting.WHITE),false);
            serverPlayer.displayClientMessage(Component.translatable("item.huhumn.newspaper.story."+headline)
                    .withStyle(ChatFormatting.GRAY),false);
        }
        return InteractionResultHolder.sidedSuccess(stack,level.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huhumn.newspaper.tooltip"));
    }
}
