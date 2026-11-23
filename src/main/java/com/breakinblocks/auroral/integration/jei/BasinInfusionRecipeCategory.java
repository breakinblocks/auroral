package com.breakinblocks.auroral.integration.jei;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.recipe.BasinInfusionRecipe;
import com.breakinblocks.auroral.registry.ModRecipes;
import com.breakinblocks.auroral.registry.ModBlocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

public class BasinInfusionRecipeCategory implements IRecipeCategory<RecipeHolder<BasinInfusionRecipe>> {
    public static final Identifier UID = Auroral.id("basin_infusion");
    public static final IRecipeHolderType<BasinInfusionRecipe> RECIPE_TYPE =
        IRecipeType.create(ModRecipes.BASIN_INFUSION_TYPE.get());

    private final IDrawable icon;
    private final Component title;
    private final int width = 120;
    private final int height = 46;

    public BasinInfusionRecipeCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK,
            new ItemStack(ModBlocks.GLACIAL_BASIN.get()));
        this.title = Component.translatable("auroral.jei.category.basin_infusion");
    }

    @Override
    public IRecipeType<RecipeHolder<BasinInfusionRecipe>> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<BasinInfusionRecipe> holder, IFocusGroup focuses) {
        BasinInfusionRecipe recipe = holder.value();
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 12)
            .add(recipe.ingredient());

        builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 52, 12)
            .add(new ItemStack(ModBlocks.GLACIAL_BASIN.get()))
            .addRichTooltipCallback((recipeSlotView, tooltip) -> {
                tooltip.add(Component.translatable("auroral.jei.basin_infusion.tooltip"));
            });

        builder.addSlot(RecipeIngredientRole.OUTPUT, 94, 12)
            .add(recipe.result().create());
    }

    @Override
    public void draw(RecipeHolder<BasinInfusionRecipe> holder, IRecipeSlotsView recipeSlotsView,
                     GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        Component text = Component.translatable("auroral.jei.basin_infusion.aura_cost", holder.value().auraCost());
        Font font = Minecraft.getInstance().font;
        graphics.text(font, text, (width - font.width(text)) / 2, 34, 0xFF808080, false);
    }
}
