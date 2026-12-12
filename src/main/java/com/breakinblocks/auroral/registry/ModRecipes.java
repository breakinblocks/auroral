package com.breakinblocks.auroral.registry;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.recipe.BasinInfusionRecipe;
import com.breakinblocks.auroral.recipe.BrewingCondition;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, Auroral.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Auroral.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<BasinInfusionRecipe>> BASIN_INFUSION_TYPE =
            RECIPE_TYPES.register("basin_infusion", RecipeType::simple);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BasinInfusionRecipe>>
            BASIN_INFUSION_SERIALIZER = RECIPE_SERIALIZERS.register("basin_infusion", () -> BasinInfusionRecipe.SERIALIZER);

    public static void register(IEventBus eventBus) {
        DeferredRegister<MapCodec<? extends ICondition>> conditions =
                DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, Auroral.MOD_ID);
        conditions.register("frozen_petals_brewing", BrewingCondition.FROZEN_PETALS::codec);
        conditions.register("glow_leek_brewing", BrewingCondition.GLOW_LEEK::codec);
        conditions.register(eventBus);
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
