package com.breakinblocks.auroral.integration.jei;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.registry.ModBlocks;
import com.breakinblocks.auroral.registry.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * JEI plugin for Auroral.
 * Registers basin infusion recipes and categories.
 */
@JeiPlugin
public class AuroralJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_ID = Auroral.id("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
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
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        registration.addRecipes(
            BasinInfusionRecipeCategory.RECIPE_TYPE,
            level.getRecipeManager().getAllRecipesFor(ModRecipes.BASIN_INFUSION_TYPE.get())
        );
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // Register the Glacial Basin as a crafting station for basin infusion recipes
        registration.addRecipeCatalyst(
            new ItemStack(ModBlocks.GLACIAL_BASIN.get()),
            BasinInfusionRecipeCategory.RECIPE_TYPE
        );

        // Register the Cold Brewing Stand as a catalyst for brewing recipes
        // This allows JEI to show brewing recipes when pressing U on the Cold Brewing Stand
        registration.addRecipeCatalyst(
            new ItemStack(ModBlocks.COLD_BREWING_STAND.get()),
            RecipeTypes.BREWING
        );
    }
}
