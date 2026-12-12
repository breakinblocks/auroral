package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.renderer.texture.atlas.sources.PalettedPermutations;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.AtlasIds;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.data.SpriteSourceProvider;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModAtlasProvider extends SpriteSourceProvider {
    public ModAtlasProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void gather() {
        atlas(AtlasIds.ITEMS).addSource(new PalettedPermutations(
            List.of(ItemModelGenerators.TRIM_PREFIX_HELMET, ItemModelGenerators.TRIM_PREFIX_CHESTPLATE,
                ItemModelGenerators.TRIM_PREFIX_LEGGINGS, ItemModelGenerators.TRIM_PREFIX_BOOTS),
            Identifier.withDefaultNamespace("trim_base"), Map.of("shimmersteel", Auroral.id("trim/shimmersteel"))));
    }
}
