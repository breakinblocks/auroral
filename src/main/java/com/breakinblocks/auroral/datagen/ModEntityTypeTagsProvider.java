package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.registry.ModEntities;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;

import java.util.concurrent.CompletableFuture;

public class ModEntityTypeTagsProvider extends EntityTypeTagsProvider {
    public ModEntityTypeTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void addTags(HolderLookup.Provider registries) {
        tag(EntityTypeTags.ARROWS).add(ModEntities.STAR_SHOT_KEY);
        tag(EntityTypeTags.CAN_WEAR_NAUTILUS_ARMOR).add(ModEntities.AURORAL_NAUTILUS_KEY);
    }
}
