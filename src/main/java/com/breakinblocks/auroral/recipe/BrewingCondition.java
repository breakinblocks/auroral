package com.breakinblocks.auroral.recipe;

import com.breakinblocks.auroral.config.AuroralConfig;
import com.mojang.serialization.MapCodec;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.function.BooleanSupplier;

public enum BrewingCondition implements ICondition {
    FROZEN_PETALS(() -> AuroralConfig.STARTUP.frozenPetalsAwkwardPotion.get()),
    GLOW_LEEK(() -> AuroralConfig.STARTUP.glowLeekNightVisionPotion.get());

    private final BooleanSupplier enabled;
    private final MapCodec<BrewingCondition> codec = MapCodec.unit(this);

    BrewingCondition(BooleanSupplier enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean test(IContext context) {
        return enabled.getAsBoolean();
    }

    @Override
    public MapCodec<BrewingCondition> codec() {
        return codec;
    }
}
