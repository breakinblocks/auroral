package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class ModTextureAnimationProvider implements DataProvider {
    private final PackOutput.PathProvider textures;

    public ModTextureAnimationProvider(PackOutput output) {
        textures = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        var animations = Map.ofEntries(
            Map.entry("block/aurora_bloom_stage3", animation(2, false)),
            Map.entry("block/aurora_lantern", animation(8, false)),
            Map.entry("block/ender_bloom_stage3", animation(10, false)),
            Map.entry("block/hearthwood_fire", animation(2, false)),
            Map.entry("block/hearthwood_log_lit", animation(20, true)),
            Map.entry("block/liquid_aura", animation(2, false)),
            Map.entry("particle/aurora_sparkle", animation(3, true)),
            Map.entry("particle/basin_infuse", animation(2, true)),
            Map.entry("particle/frost", animation(3, true)),
            Map.entry("particle/shimmer", animation(2, true)),
            Map.entry("particle/star_trail", animation(2, true)));
        return DataProvider.saveAll(cache, AnimationMetadataSection.CODEC.fieldOf(AnimationMetadataSection.TYPE.name()).codec(),
            path -> textures.file(Auroral.id(path), "png.mcmeta"), animations);
    }

    private static AnimationMetadataSection animation(int ticks, boolean interpolate) {
        return new AnimationMetadataSection(Optional.empty(), Optional.empty(), Optional.empty(), ticks, interpolate);
    }

    @Override
    public String getName() {
        return "Auroral texture animations";
    }
}
