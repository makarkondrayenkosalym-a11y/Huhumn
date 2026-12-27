package ru.huhumn.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import ru.huhumn.client.renderer.CityCapArmorModel;

import java.util.function.Consumer;

/** Cosmetic street cap with a dedicated low-profile 3D armor model. */
public final class CityCapArmorItem extends ArmorItem {
    public CityCapArmorItem(ArmorMaterial material, Properties properties) {
        super(material, Type.HELMET, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CityCapArmorModel model;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity livingEntity, ItemStack stack,
                                                          EquipmentSlot slot, HumanoidModel<?> original) {
                if (slot != EquipmentSlot.HEAD) {
                    return original;
                }
                if (model == null) {
                    ModelPart baked = Minecraft.getInstance().getEntityModels()
                            .bakeLayer(CityCapArmorModel.LAYER_LOCATION);
                    model = new CityCapArmorModel(baked);
                }
                return model;
            }
        });
    }
}
