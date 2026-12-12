package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

/**
 * Main data generation entry point.
 * Registers all data providers for recipes, loot tables, tags, models, and language files.
 */
@EventBusSubscriber(modid = Auroral.MOD_ID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.TRIM_MATERIAL, context -> context.register(ModItems.SHIMMERSTEEL_TRIM_MATERIAL,
            new TrimMaterial(Auroral.id("trim/shimmersteel"), Component.translatable("trim_material.auroral.shimmersteel").withColor(0x8CBAD2))));
        event.advancement(ModAdvancementProvider::new);
        event.recipe(ModRecipeProvider::new);
        event.lootTable(new LootTableProvider.SubProviderEntry(ModLootTableProvider::new, LootContextParamSets.BLOCK));
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        event.addProvider(ModModelProvider::new);
        event.addProvider(ModLanguageProvider::new);
        event.addProvider(PortugueseLanguageProvider::new);
        event.addProvider(ModParticleProvider::new);
        event.addProvider(ModTextureAnimationProvider::new);
        event.addProvider(ModSoundProvider::new);
        event.addProvider(ModEquipmentProvider::new);
        event.addProvider(ModAtlasProvider::new);
        event.addProvider(ModEntityTypeTagsProvider::new);
        event.addProvider(ModBlockTagsProvider::new);
        event.addProvider(ModItemTagsProvider::new);
    }
}
