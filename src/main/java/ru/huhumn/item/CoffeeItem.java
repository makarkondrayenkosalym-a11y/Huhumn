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
import ru.huhumn.Huhumn;
import java.util.List;

/** Takeaway coffee: a short movement boost and an empty paper cup as a by-product. */
public final class CoffeeItem extends Item {
    private static final int DRINK_TICKS=32;
    private static final int SPEED_TICKS=20*25;
    public CoffeeItem(Properties properties){super(properties);}
    @Override public int getUseDuration(ItemStack stack){return DRINK_TICKS;}
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.DRINK;}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack stack=player.getItemInHand(hand);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity entity) {
        if(entity instanceof Player player&&!player.getAbilities().instabuild)stack.shrink(1);
        if(entity instanceof ServerPlayer player) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,SPEED_TICKS,0));
            player.level().playSound(null,player.blockPosition(),SoundEvents.GENERIC_DRINK,SoundSource.PLAYERS,.7F,1.05F);
            player.displayClientMessage(Component.translatable("item.huhumn.coffee.finished"),true);
            if(!player.getAbilities().instabuild) {
                ItemStack cup=new ItemStack(Huhumn.PAPER_CUP.get());
                if(!player.getInventory().add(cup))player.drop(cup,false);
            }
        }
        return stack;
    }
    @Override public void appendHoverText(ItemStack stack,Level level,List<Component> tooltip,TooltipFlag flag) {
        tooltip.add(Component.translatable("item.huhumn.coffee.tooltip"));
    }
}
