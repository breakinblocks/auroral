package com.breakinblocks.auroral.registry;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.recipe.BasinInfusionRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, Auroral.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Auroral.MOD_ID);

    public static final DeferredHolder<RecipeType<?>, RecipeType<BasinInfusionRecipe>> BASIN_INFUSION_TYPE =
            RECIPE_TYPES.register("basin_infusion", () -> RecipeType.simple(Auroral.id("basin_infusion")));

    public static final DeferredHolder<RecipeSerializer<?>, BasinInfusionRecipe.Serializer> BASIN_INFUSION_SERIALIZER =
            RECIPE_SERIALIZERS.register("basin_infusion", BasinInfusionRecipe.Serializer::new);

    public static void register(IEventBus eventBus) {
        RECIPE_TYPES.register(eventBus);
        RECIPE_SERIALIZERS.register(eventBus);
    }
}
