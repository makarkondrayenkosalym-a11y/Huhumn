package ru.huhumn.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Materials for the undercover coat and cargo trousers. */
public enum StreetGearArmorMaterial implements ArmorMaterial {
    UNDERCOVER_COAT("huhumn:streetgear", 112, 0),
    URBAN_CARGO("huhumn:tactical", 96, 1);

    private final String name;
    private final int durability;
    private final int defense;

    StreetGearArmorMaterial(String name, int durability, int defense) {
        this.name = name;
        this.durability = durability;
        this.defense = defense;
    }

    @Override public int getDurabilityForType(ArmorItem.Type type) { return durability; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return defense; }
    @Override public int getEnchantmentValue() { return 5; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.LEATHER); }
    @Override public String getName() { return name; }
    @Override public float getToughness() { return 0.0F; }
    @Override public float getKnockbackResistance() { return 0.0F; }
}
