package com.breakinblocks.auroral.integration.jei;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.client.ClientRecipeCache;
import com.breakinblocks.auroral.registry.ModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.resources.Identifier;

@JeiPlugin
public class AuroralJeiPlugin implements IModPlugin {
    private static final Identifier PLUGIN_ID = Auroral.id("jei_plugin");

    @Override
    public Identifier getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
            new BasinInfusionRecipeCategory(registration.getJeiHelpers().getGuiHelper())
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(BasinInfusionRecipeCategory.RECIPE_TYPE, ClientRecipeCache.getBasinInfusions());
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(
            BasinInfusionRecipeCategory.RECIPE_TYPE,
            ModBlocks.GLACIAL_BASIN.get()
        );

        registration.addCraftingStation(
            RecipeTypes.BREWING,
            ModBlocks.COLD_BREWING_STAND.get()
        );
    }
}
