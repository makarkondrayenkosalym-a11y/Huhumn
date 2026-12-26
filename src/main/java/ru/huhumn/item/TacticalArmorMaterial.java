package ru.huhumn.item;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;

public enum TacticalArmorMaterial implements ArmorMaterial {
    INSTANCE;
    @Override public int getDurabilityForType(ArmorItem.Type type){
        return switch(type){case HELMET->260;case CHESTPLATE->380;case LEGGINGS->350;case BOOTS->300;};
    }
    @Override public int getDefenseForType(ArmorItem.Type type){
        return switch(type){case HELMET->2;case CHESTPLATE->6;case LEGGINGS->5;case BOOTS->2;};
    }
    @Override public int getEnchantmentValue(){return 12;}
    @Override public SoundEvent getEquipSound(){return SoundEvents.ARMOR_EQUIP_IRON;}
    @Override public Ingredient getRepairIngredient(){return Ingredient.of(Items.IRON_INGOT);}
    @Override public String getName(){return "huhumn:tactical";}
    @Override public float getToughness(){return 0.5F;}
    @Override public float getKnockbackResistance(){return 0.05F;}
}
