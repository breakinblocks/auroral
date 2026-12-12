package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.registry.ModParticles;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.data.ParticleDescriptionProvider;

public class ModParticleProvider extends ParticleDescriptionProvider {
    public ModParticleProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void addDescriptions() {
        for (var particle : ModParticles.PARTICLES.getEntries()) {
            spriteSet(particle.get(), particle.getId());
        }
    }
}
