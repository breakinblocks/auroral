package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.registry.ModBlocks;
import com.breakinblocks.auroral.registry.ModItems;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;

/**
 * Data generator for block states, block models, and item models.
 */
public class ModModelProvider extends ModelProvider {

    public ModModelProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        new ModBlockModels(blockModels).generate();
        blockModels.createTrivialCube(ModBlocks.SHIMMERING_ICE.get());

        // === ITEMS - using generateFlatItem ===

        // Basic Materials - flat items
        itemModels.generateFlatItem(ModItems.UNREFINED_SHIMMERSTEEL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERSTEEL_INGOT.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERWEAVE_FABRIC.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.WOVEN_LEATHER.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.AURORA_SHARD.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.FROZEN_PETALS.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.AURORA_ENDER_SHARD.get(), ModelTemplates.FLAT_ITEM);

        // Food items
        itemModels.generateFlatItem(ModItems.GLOW_LEEK.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.CANDIED_GLOW_LEEK.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HOT_COCOA.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.FROSTED_COOKIES.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.ROASTED_SNOWBALL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SUGARED_ROASTED_SNOWBALL.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SNORE.get(), ModelTemplates.FLAT_ITEM);

        // Seeds
        itemModels.generateFlatItem(ModItems.GLOW_LEEK_SEEDS.get(), ModelTemplates.FLAT_ITEM);

        // Tools - handheld items
        itemModels.generateFlatItem(ModItems.SHIMMERSTEEL_PICKAXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERSTEEL_AXE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERSTEEL_SHOVEL.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERSTEEL_HOE.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERSTEEL_SWORD.get(), ModelTemplates.FLAT_HANDHELD_ITEM);
        Item bow = ModItems.SHIMMERSTEEL_BOW.get();
        itemModels.createFlatItemModel(bow, ModelTemplates.BOW);
        itemModels.generateBow(bow);
        Item spear = ModItems.SHIMMER_SPEAR.get();
        var flat = itemModels.createFlatItemModel(spear, ModelTemplates.FLAT_ITEM);
        var inHand = ModelTemplates.SPEAR_IN_HAND.create(spear, TextureMapping.layer0(TextureMapping.getItemTexture(spear)), itemModels.modelOutput);
        itemModels.itemModelOutput.accept(spear, ItemModelGenerators.createFlatModelDispatch(
            ItemModelUtils.plainModel(flat), ItemModelUtils.plainModel(inHand)), new ClientItem.Properties(true, false, 1.95F));

        // Armor - flat items
        itemModels.generateFlatItem(ModItems.SHIMMERWEAVE_GOGGLES.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERWEAVE_TUNIC.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERWEAVE_LEGGINGS.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.SHIMMERWEAVE_SKATES.get(), ModelTemplates.FLAT_ITEM);

        // Smithing template
        itemModels.generateFlatItem(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get(), ModelTemplates.FLAT_ITEM);

        itemModels.generateFlatItem(ModItems.AURORAL_NAUTILUS_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.AURORAL_SNOWLETTE_SPAWN_EGG.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.GUIDE.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.GLACIAL_BASIN_ITEM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.COLD_BREWING_STAND_ITEM.get(), ModelTemplates.FLAT_ITEM);
        itemModels.generateFlatItem(ModItems.HEARTHWOOD_LOG_ITEM.get(), ModelTemplates.FLAT_ITEM);

        // Block items with flat models
        // Both aurora_bloom and aurora_bloom_decorative share the stage3 texture
        blockModels.registerSimpleFlatItemModel(ModBlocks.AURORA_BLOOM.get(), "_stage3");
        Item decorativeBloomItem = ModBlocks.AURORA_BLOOM_DECORATIVE.get().asItem();
        blockModels.registerSimpleItemModel(decorativeBloomItem,
            blockModels.createFlatItemModelWithBlockTexture(decorativeBloomItem, ModBlocks.AURORA_BLOOM.get(), "_stage3"));
        blockModels.registerSimpleFlatItemModel(ModBlocks.ENDER_BLOOM.get(), "_stage3");
        blockModels.registerSimpleFlatItemModel(ModBlocks.SNOW_ANGEL.get());

        var ice = ExtendedModelTemplateBuilder.builder().parent(ModelLocationUtils.getModelLocation(ModBlocks.SHIMMERING_ICE.get())).build();
        blockModels.registerSimpleItemModel(ModItems.SHIMMERING_ICE_ITEM.get(),
            ice.create(ModItems.SHIMMERING_ICE_ITEM.get(), new TextureMapping(), itemModels.modelOutput));
        var lantern = ExtendedModelTemplateBuilder.builder().parent(ModelLocationUtils.getModelLocation(ModBlocks.AURORA_LANTERN.get()))
            .transform(ItemDisplayContext.GUI, t -> t.rotation(30, 225, 0).translation(0, 2.5F, 0).scale(1.08F))
            .transform(ItemDisplayContext.GROUND, t -> t.translation(0, 3, 0).scale(0.75F))
            .transform(ItemDisplayContext.FIXED, t -> t.scale(1))
            .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, t -> t.rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.75F))
            .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND, t -> t.rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.75F))
            .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND, t -> t.rotation(0, 45, 0).translation(0, 4, 0).scale(0.8F))
            .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND, t -> t.rotation(0, 225, 0).translation(0, 4, 0).scale(0.8F))
            .build();
        blockModels.registerSimpleItemModel(ModItems.AURORA_LANTERN_ITEM.get(),
            lantern.create(ModItems.AURORA_LANTERN_ITEM.get(), new TextureMapping(), itemModels.modelOutput));
    }
}
