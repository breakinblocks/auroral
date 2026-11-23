package com.breakinblocks.auroral.client;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.recipe.BasinInfusionRecipe;
import com.breakinblocks.auroral.registry.ModRecipes;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

import java.util.List;

@EventBusSubscriber(modid = Auroral.MOD_ID, value = Dist.CLIENT)
public class ClientRecipeCache {
    private static List<RecipeHolder<BasinInfusionRecipe>> basinInfusions = List.of();

    public static List<RecipeHolder<BasinInfusionRecipe>> getBasinInfusions() {
        return basinInfusions;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRecipesReceived(RecipesReceivedEvent event) {
        if (event.getRecipeTypes().contains(ModRecipes.BASIN_INFUSION_TYPE.get())) {
            basinInfusions = List.copyOf(event.getRecipeMap().byType(ModRecipes.BASIN_INFUSION_TYPE.get()));
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        basinInfusions = List.of();
    }
}
