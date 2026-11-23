package com.breakinblocks.auroral.recipe;

import com.breakinblocks.auroral.block.GlacialBasinBlock;
import com.breakinblocks.auroral.registry.ModBlocks;
import com.breakinblocks.auroral.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

public record BasinInfusionRecipe(Ingredient ingredient, ItemStack result, int auraCost)
        implements Recipe<SingleRecipeInput> {

    public static final MapCodec<BasinInfusionRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(BasinInfusionRecipe::ingredient),
            ItemStack.STRICT_CODEC.fieldOf("result").forGetter(BasinInfusionRecipe::result),
            Codec.intRange(1, GlacialBasinBlock.MAX_AURA_LEVEL)
                    .optionalFieldOf("aura_cost", 1)
                    .forGetter(BasinInfusionRecipe::auraCost))
            .apply(instance, BasinInfusionRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, BasinInfusionRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, BasinInfusionRecipe::ingredient,
            ItemStack.STREAM_CODEC, BasinInfusionRecipe::result,
            ByteBufCodecs.VAR_INT, BasinInfusionRecipe::auraCost,
            BasinInfusionRecipe::new);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return NonNullList.of(Ingredient.EMPTY, ingredient);
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ModBlocks.GLACIAL_BASIN.get());
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BASIN_INFUSION_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.BASIN_INFUSION_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<BasinInfusionRecipe> {
        @Override
        public MapCodec<BasinInfusionRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BasinInfusionRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
