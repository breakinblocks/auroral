package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.block.GlacialBasinBlock;
import com.breakinblocks.auroral.recipe.BasinInfusionRecipe;
import com.breakinblocks.auroral.registry.ModBlocks;
import com.breakinblocks.auroral.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

/**
 * Data generator for crafting recipes.
 */
public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // Glacial Basin: Stone + Blue Ice + Iron base
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.GLACIAL_BASIN.get())
            .pattern("S S")
            .pattern("SIS")
            .pattern("NNN")
            .define('S', Blocks.STONE)
            .define('I', Blocks.BLUE_ICE)
            .define('N', Items.IRON_INGOT)
            .unlockedBy("has_blue_ice", has(Blocks.BLUE_ICE))
            .save(output);

        // Woven Leather: Leather + any Wool (shapeless)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.WOVEN_LEATHER.get())
            .requires(Items.LEATHER)
            .requires(ItemTags.WOOL)
            .unlockedBy("has_leather", has(Items.LEATHER))
            .save(output);

        // Unrefined Shimmersteel: Copper + Iron + Coal (shapeless)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.UNREFINED_SHIMMERSTEEL.get())
            .requires(Items.COPPER_INGOT)
            .requires(Items.IRON_INGOT)
            .requires(Items.COAL)
            .unlockedBy("has_copper", has(Items.COPPER_INGOT))
            .save(output);

        // Candied Glow Leek: Glow Leek + Sugar + Honey Bottle
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.CANDIED_GLOW_LEEK.get())
            .requires(ModItems.GLOW_LEEK.get())
            .requires(Items.SUGAR)
            .requires(Items.HONEY_BOTTLE)
            .unlockedBy("has_glow_leek", has(ModItems.GLOW_LEEK.get()))
            .save(output);

        // Frosted Cookies: Cookie + Frozen Petals
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.FROSTED_COOKIES.get(), 4)
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(ModItems.FROZEN_PETALS.get())
            .unlockedBy("has_frozen_petals", has(ModItems.FROZEN_PETALS.get()))
            .save(output);

        // Glow Leek Seeds: Frozen Petals + Wheat Seeds
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GLOW_LEEK_SEEDS.get(), 2)
            .requires(ModItems.FROZEN_PETALS.get())
            .requires(Items.WHEAT_SEEDS)
            .unlockedBy("has_frozen_petals", has(ModItems.FROZEN_PETALS.get()))
            .save(output);

        // Aurora Lantern: Iron Nuggets + Aurora Shard + Glass Pane
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.AURORA_LANTERN.get())
            .pattern("NNN")
            .pattern("GAS")
            .pattern("NNN")
            .define('N', Items.IRON_NUGGET)
            .define('G', Blocks.GLASS_PANE)
            .define('A', ModItems.AURORA_SHARD.get())
            .define('S', ModItems.SHIMMERSTEEL_INGOT.get())
            .unlockedBy("has_aurora_shard", has(ModItems.AURORA_SHARD.get()))
            .save(output);

        // Hot Cocoa: Milk Bucket + Cocoa Beans + Sugar (shapeless)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.HOT_COCOA.get())
            .requires(Items.MILK_BUCKET)
            .requires(Items.COCOA_BEANS)
            .requires(Items.SUGAR)
            .unlockedBy("has_cocoa_beans", has(Items.COCOA_BEANS))
            .save(output);

        // Roasted Snowball: smelt a snowball in a furnace
        SimpleCookingRecipeBuilder.smelting(
                Ingredient.of(Items.SNOWBALL),
                RecipeCategory.FOOD,
                ModItems.ROASTED_SNOWBALL.get(),
                0.1f, 100)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(output, Auroral.id("roasted_snowball_from_smelting"));

        // Roasted Snowball: also cookable over a campfire
        SimpleCookingRecipeBuilder.campfireCooking(
                Ingredient.of(Items.SNOWBALL),
                RecipeCategory.FOOD,
                ModItems.ROASTED_SNOWBALL.get(),
                0.1f, 300)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(output, Auroral.id("roasted_snowball_from_campfire"));

        // Sugared Roasted Snowball: Roasted Snowball + Sugar
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SUGARED_ROASTED_SNOWBALL.get())
            .requires(ModItems.ROASTED_SNOWBALL.get())
            .requires(Items.SUGAR)
            .unlockedBy("has_roasted_snowball", has(ModItems.ROASTED_SNOWBALL.get()))
            .save(output);

        // S'nore: 2 Cookies + Sugared Roasted Snowball
        ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, ModItems.SNORE.get())
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(ModItems.SUGARED_ROASTED_SNOWBALL.get())
            .unlockedBy("has_sugared_roasted_snowball", has(ModItems.SUGARED_ROASTED_SNOWBALL.get()))
            .save(output);

        // Ender Pearl from Aurora Ender Shards
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Items.ENDER_PEARL)
            .requires(ModItems.AURORA_ENDER_SHARD.get())
            .requires(ModItems.AURORA_ENDER_SHARD.get())
            .requires(ModItems.AURORA_ENDER_SHARD.get())
            .requires(ModItems.AURORA_ENDER_SHARD.get())
            .unlockedBy("has_aurora_ender_shard", has(ModItems.AURORA_ENDER_SHARD.get()))
            .save(output, Auroral.id("ender_pearl_from_shards"));

        // Aurora Bloom Decorative: Frozen Petals + Aurora Shard (shapeless)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.DECORATIONS, ModBlocks.AURORA_BLOOM_DECORATIVE.get())
            .requires(ModItems.FROZEN_PETALS.get())
            .requires(ModItems.AURORA_SHARD.get())
            .unlockedBy("has_frozen_petals", has(ModItems.FROZEN_PETALS.get()))
            .save(output);

        // Shimmersteel Tool Smithing Recipes (Iron Tool + Shimmersteel Ingot + Template)

        // Shimmersteel Hoe: Iron Hoe upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_HOE),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_HOE.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmersteel_hoe_smithing"));

        // Shimmersteel Pickaxe: Iron Pickaxe upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_PICKAXE),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_PICKAXE.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmersteel_pickaxe_smithing"));

        // Shimmersteel Axe: Iron Axe upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_AXE),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_AXE.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmersteel_axe_smithing"));

        // Shimmersteel Shovel: Iron Shovel upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_SHOVEL),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_SHOVEL.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmersteel_shovel_smithing"));

        // Shimmersteel Sword: Iron Sword upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_SWORD),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERSTEEL_SWORD.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmersteel_sword_smithing"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SHIMMERSTEEL_NAUTILUS_ARMOR.get())
            .pattern("I I")
            .pattern("INI")
            .pattern("I I")
            .define('I', ModItems.SHIMMERSTEEL_INGOT.get())
            .define('N', Items.NAUTILUS_SHELL)
            .unlockedBy("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmersteel_nautilus_armor"));

        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.SHIMMER_SPEAR.get())
            .pattern("  I")
            .pattern(" S ")
            .pattern("S  ")
            .define('I', ModItems.SHIMMERSTEEL_INGOT.get())
            .define('S', Items.STICK)
            .unlockedBy("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmer_spear"));

        // Shimmersteel Bow: Bow upgraded with Shimmersteel (smithing)
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.BOW),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERSTEEL_BOW.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(output, Auroral.id("shimmersteel_bow_smithing"));

        // Shimmerweave Armor Smithing Recipes (Iron Armor + Shimmerweave Fabric + Template)

        // Shimmerweave Goggles: Iron Helmet upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_HELMET),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_GOGGLES.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(output, Auroral.id("shimmerweave_goggles_smithing"));

        // Shimmerweave Tunic: Iron Chestplate upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_CHESTPLATE),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_TUNIC.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(output, Auroral.id("shimmerweave_tunic_smithing"));

        // Shimmerweave Leggings: Iron Leggings upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_LEGGINGS),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_LEGGINGS.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(output, Auroral.id("shimmerweave_leggings_smithing"));

        // Shimmerweave Skates: Iron Boots upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_BOOTS),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_SKATES.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(output, Auroral.id("shimmerweave_skates_smithing"));

        // Snow Block from Snowballs (ring pattern)
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.SNOW_BLOCK)
            .pattern("SSS")
            .pattern("S S")
            .pattern("SSS")
            .define('S', Items.SNOWBALL)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(output, Auroral.id("snow_block_from_snowballs"));

        // Cold Brewing Stand: Frozen Petal + 3 Shimmersteel Ingots (like Brewing Stand but with frozen petal)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.COLD_BREWING_STAND.get())
            .pattern(" F ")
            .pattern("SSS")
            .define('F', ModItems.FROZEN_PETALS.get())
            .define('S', ModItems.SHIMMERSTEEL_INGOT.get())
            .unlockedBy("has_frozen_petals", has(ModItems.FROZEN_PETALS.get()))
            .save(output);

        // Hearthwood Log: Like campfire but with Aurora Shard instead of coal
        ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, ModBlocks.HEARTHWOOD_LOG.get())
            .pattern(" S ")
            .pattern("SAS")
            .pattern("LLL")
            .define('S', Items.STICK)
            .define('A', ModItems.AURORA_SHARD.get())
            .define('L', ItemTags.LOGS_THAT_BURN)
            .unlockedBy("has_aurora_shard", has(ModItems.AURORA_SHARD.get()))
            .save(output);

        // Shimmersteel Upgrade Smithing Template: Aurora Shard surrounded by Deepslate
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get())
            .pattern("DDD")
            .pattern("DAD")
            .pattern("DDD")
            .define('D', Blocks.DEEPSLATE)
            .define('A', ModItems.AURORA_SHARD.get())
            .unlockedBy("has_aurora_shard", has(ModItems.AURORA_SHARD.get()))
            .save(output);

        // Ice from Snowballs: 8 snowballs around a water bucket
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, Blocks.ICE)
            .pattern("SSS")
            .pattern("SWS")
            .pattern("SSS")
            .define('S', Items.SNOWBALL)
            .define('W', Items.WATER_BUCKET)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(output, Auroral.id("ice_from_snowballs"));

        basinInfusion(output, "shimmersteel_ingot", Ingredient.of(ModItems.UNREFINED_SHIMMERSTEEL.get()),
            new ItemStack(ModItems.SHIMMERSTEEL_INGOT.get()), GlacialBasinBlock.MAX_AURA_LEVEL);
        basinInfusion(output, "shimmerweave_fabric", Ingredient.of(ModItems.WOVEN_LEATHER.get()),
            new ItemStack(ModItems.SHIMMERWEAVE_FABRIC.get()), 1);
        basinInfusion(output, "aurora_shard", Ingredient.of(ModItems.FROZEN_PETALS.get()),
            new ItemStack(ModItems.AURORA_SHARD.get()), 1);
        basinInfusion(output, "shimmering_ice", Ingredient.of(Items.ICE),
            new ItemStack(ModBlocks.SHIMMERING_ICE.get()), 1);
    }

    private static void basinInfusion(RecipeOutput output, String name, Ingredient ingredient, ItemStack result,
                                      int auraCost) {
        output.accept(Auroral.id("basin_infusion/" + name), new BasinInfusionRecipe(ingredient, result, auraCost), null);
    }
}
