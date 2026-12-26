package ru.huhumn.entity;

import net.minecraft.util.RandomSource;
import ru.huhumn.Huhumn;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Bounded, server-side reward table for successful civilian robberies. */
public final class StreetRobberyRewards {
    public record Reward(int credits, ItemStack item) {
        public static Reward credits(int amount) {
            return new Reward(Math.max(0, amount), ItemStack.EMPTY);
        }
        public static Reward item(ItemStack stack) {
            return new Reward(0, stack == null ? ItemStack.EMPTY : stack);
        }
    }

    private static final Item[] COMMON_LOOT = {
            Items.BREAD, Items.APPLE, Items.IRON_NUGGET,
            Items.ARROW, Items.STRING, Items.LEATHER, Huhumn.CIGARETTE.get()
    };

    private StreetRobberyRewards() {}

    /**
     * 40% career cash, 25% emeralds, 30% everyday items and 5% rare gold.
     * Each roll returns one tangible reward and is resolved by the server.
     */
    public static Reward roll(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 40) return Reward.credits(6 + random.nextInt(13));
        if (roll < 65) return Reward.item(new ItemStack(Items.EMERALD, 1 + random.nextInt(3)));
        if (roll < 95) {
            Item item = COMMON_LOOT[random.nextInt(COMMON_LOOT.length)];
            int count = item == Items.ARROW || item == Items.IRON_NUGGET
                    ? 2 + random.nextInt(4) : 1 + random.nextInt(2);
            return Reward.item(new ItemStack(item, count));
        }
        return Reward.item(new ItemStack(Items.GOLD_INGOT, 1));
    }
}
