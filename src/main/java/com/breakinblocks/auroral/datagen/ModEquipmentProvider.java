package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.item.ModArmorMaterials;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.EquipmentAsset;

import java.util.function.BiConsumer;

public class ModEquipmentProvider extends EquipmentAssetProvider {
    public ModEquipmentProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BiConsumer<ResourceKey<EquipmentAsset>, EquipmentClientInfo> output) {
        var layer = new EquipmentClientInfo.Layer(ModArmorMaterials.SHIMMERWEAVE_ASSET.identifier());
        output.accept(ModArmorMaterials.SHIMMERWEAVE_ASSET, EquipmentClientInfo.builder()
            .addLayers(EquipmentClientInfo.LayerType.HUMANOID, layer)
            .addLayers(EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS, layer)
            .build());
    }
}
