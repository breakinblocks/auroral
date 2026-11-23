package com.breakinblocks.auroral.recipe;

import com.breakinblocks.auroral.block.GlacialBasinBlock;
import com.breakinblocks.auroral.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public record BasinInfusionRecipe(Ingredient ingredient, ItemStackTemplate result, int auraCost)
        implements Recipe<SingleRecipeInput> {

    public static final MapCodec<BasinInfusionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(BasinInfusionRecipe::ingredient),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(BasinInfusionRecipe::result),
            Codec.intRange(1, GlacialBasinBlock.MAX_AURA_LEVEL)
                    .optionalFieldOf("aura_cost", 1)
                    .forGetter(BasinInfusionRecipe::auraCost))
            .apply(instance, BasinInfusionRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BasinInfusionRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, BasinInfusionRecipe::ingredient,
            ItemStackTemplate.STREAM_CODEC, BasinInfusionRecipe::result,
            ByteBufCodecs.VAR_INT, BasinInfusionRecipe::auraCost,
            BasinInfusionRecipe::new);

    public static final RecipeSerializer<BasinInfusionRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return result.create();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<BasinInfusionRecipe> getSerializer() {
        return ModRecipes.BASIN_INFUSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<BasinInfusionRecipe> getType() {
        return ModRecipes.BASIN_INFUSION_TYPE.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
