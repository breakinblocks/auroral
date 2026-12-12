package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.block.GlacialBasinBlock;
import com.breakinblocks.auroral.recipe.BasinInfusionRecipe;
import com.breakinblocks.auroral.recipe.BrewingCondition;
import com.breakinblocks.auroral.registry.ModBlocks;
import com.breakinblocks.auroral.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SmithingTransformRecipeBuilder;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/**
 * Data generator for crafting recipes.
 */
public class ModRecipeProvider extends RecipeProvider {
    protected ModRecipeProvider(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements, Auroral.MOD_ID);
    }

    @Override
    protected void buildRecipes() {
        var crafting = RecipeBuilder.createCraftingCommonInfo(true);
        var misc = RecipeBuilder.createCraftingBookInfo(RecipeCategory.MISC, "");
        this.output.accept(ResourceKey.create(Registries.RECIPE, Auroral.id("auroral_guide")),
            new ShapelessRecipe(crafting, misc, new ItemStackTemplate(ModItems.GUIDE.get()),
                List.of(Ingredient.of(Items.BOOK), Ingredient.of(Items.SNOWBALL))), null);
        var leek = Ingredient.of(ModItems.GLOW_LEEK.get());
        this.output.accept(ResourceKey.create(Registries.RECIPE, Auroral.id("glowstone_dust_from_glow_leeks")),
            new ShapelessRecipe(crafting, misc, new ItemStackTemplate(Items.GLOWSTONE_DUST),
                List.of(leek, leek, leek, leek)), null);

        for (Item bottle : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION)) {
            brewing(bottle, Potions.WATER, ModItems.FROZEN_PETALS.get(), Potions.AWKWARD, BrewingCondition.FROZEN_PETALS);
            brewing(bottle, Potions.AWKWARD, ModItems.GLOW_LEEK.get(), Potions.NIGHT_VISION, BrewingCondition.GLOW_LEEK);
        }

        // Glacial Basin: Stone + Blue Ice + Iron base
        ShapedRecipeBuilder.shaped(items, RecipeCategory.DECORATIONS, ModBlocks.GLACIAL_BASIN.get())
            .pattern("S S")
            .pattern("SIS")
            .pattern("NNN")
            .define('S', Blocks.STONE)
            .define('I', Blocks.BLUE_ICE)
            .define('N', Items.IRON_INGOT)
            .unlockedBy("has_blue_ice", has(Blocks.BLUE_ICE))
            .save(this.output);

        // Woven Leather: Leather + any Wool (shapeless)
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, ModItems.WOVEN_LEATHER.get())
            .requires(Items.LEATHER)
            .requires(ItemTags.WOOL)
            .unlockedBy("has_leather", has(Items.LEATHER))
            .save(this.output);

        // Unrefined Shimmersteel: Copper + Iron + Coal (shapeless)
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, ModItems.UNREFINED_SHIMMERSTEEL.get())
            .requires(Items.COPPER_INGOT)
            .requires(Items.IRON_INGOT)
            .requires(Items.COAL)
            .unlockedBy("has_copper", has(Items.COPPER_INGOT))
            .save(this.output);

        // Candied Glow Leek: Glow Leek + Sugar + Honey Bottle
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.FOOD, ModItems.CANDIED_GLOW_LEEK.get())
            .requires(ModItems.GLOW_LEEK.get())
            .requires(Items.SUGAR)
            .requires(Items.HONEY_BOTTLE)
            .unlockedBy("has_glow_leek", has(ModItems.GLOW_LEEK.get()))
            .save(this.output);

        // Frosted Cookies: Cookie + Frozen Petals
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.FOOD, ModItems.FROSTED_COOKIES.get(), 4)
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(ModItems.FROZEN_PETALS.get())
            .unlockedBy("has_frozen_petals", has(ModItems.FROZEN_PETALS.get()))
            .save(this.output);

        // Glow Leek Seeds: Frozen Petals + Wheat Seeds
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, ModItems.GLOW_LEEK_SEEDS.get(), 2)
            .requires(ModItems.FROZEN_PETALS.get())
            .requires(Items.WHEAT_SEEDS)
            .unlockedBy("has_frozen_petals", has(ModItems.FROZEN_PETALS.get()))
            .save(this.output);

        // Aurora Lantern: Iron Nuggets + Aurora Shard + Glass Pane
        ShapedRecipeBuilder.shaped(items, RecipeCategory.DECORATIONS, ModBlocks.AURORA_LANTERN.get())
            .pattern("NNN")
            .pattern("GAS")
            .pattern("NNN")
            .define('N', Items.IRON_NUGGET)
            .define('G', Blocks.GLASS_PANE)
            .define('A', ModItems.AURORA_SHARD.get())
            .define('S', ModItems.SHIMMERSTEEL_INGOT.get())
            .unlockedBy("has_aurora_shard", has(ModItems.AURORA_SHARD.get()))
            .save(this.output);

        // Hot Cocoa: Milk Bucket + Cocoa Beans + Sugar (shapeless)
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.FOOD, ModItems.HOT_COCOA.get())
            .requires(Items.MILK_BUCKET)
            .requires(Items.COCOA_BEANS)
            .requires(Items.SUGAR)
            .unlockedBy("has_cocoa_beans", has(Items.COCOA_BEANS))
            .save(this.output);

        // Roasted Snowball: smelt a snowball in a furnace
        SimpleCookingRecipeBuilder.smelting(
                Ingredient.of(Items.SNOWBALL),
                RecipeCategory.FOOD,
                CookingBookCategory.FOOD,
                ModItems.ROASTED_SNOWBALL.get(),
                0.1f, 100)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(this.output, Auroral.id("roasted_snowball_from_smelting").toString());

        // Roasted Snowball: also cookable over a campfire
        SimpleCookingRecipeBuilder.campfireCooking(
                Ingredient.of(Items.SNOWBALL),
                RecipeCategory.FOOD,
                ModItems.ROASTED_SNOWBALL.get(),
                0.1f, 300)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(this.output, Auroral.id("roasted_snowball_from_campfire").toString());

        // Sugared Roasted Snowball: Roasted Snowball + Sugar
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.FOOD, ModItems.SUGARED_ROASTED_SNOWBALL.get())
            .requires(ModItems.ROASTED_SNOWBALL.get())
            .requires(Items.SUGAR)
            .unlockedBy("has_roasted_snowball", has(ModItems.ROASTED_SNOWBALL.get()))
            .save(this.output);

        // S'nore: 2 Cookies + Sugared Roasted Snowball
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.FOOD, ModItems.SNORE.get())
            .requires(Items.COOKIE)
            .requires(Items.COOKIE)
            .requires(ModItems.SUGARED_ROASTED_SNOWBALL.get())
            .unlockedBy("has_sugared_roasted_snowball", has(ModItems.SUGARED_ROASTED_SNOWBALL.get()))
            .save(this.output);

        // Shimmersteel Tool Smithing Recipes (Iron Tool + Shimmersteel Ingot + Template)

        // Shimmersteel Hoe: Iron Hoe upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_HOE),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_HOE.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmersteel_hoe_smithing");

        // Shimmersteel Pickaxe: Iron Pickaxe upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_PICKAXE),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_PICKAXE.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmersteel_pickaxe_smithing");

        // Shimmersteel Axe: Iron Axe upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_AXE),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_AXE.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmersteel_axe_smithing");

        // Shimmersteel Shovel: Iron Shovel upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_SHOVEL),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.TOOLS,
                ModItems.SHIMMERSTEEL_SHOVEL.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmersteel_shovel_smithing");

        // Shimmersteel Sword: Iron Sword upgraded with Shimmersteel
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_SWORD),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERSTEEL_SWORD.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmersteel_sword_smithing");

        // Shimmer Spear: Iron Spear upgraded with Shimmersteel (smithing)
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_SPEAR),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMER_SPEAR.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmer_spear_smithing");

        // Shimmersteel Bow: Bow upgraded with Shimmersteel (smithing)
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.BOW),
                Ingredient.of(ModItems.SHIMMERSTEEL_INGOT.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERSTEEL_BOW.get())
            .unlocks("has_shimmersteel_ingot", has(ModItems.SHIMMERSTEEL_INGOT.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmersteel_bow_smithing");

        // Shimmerweave Armor Smithing Recipes (Iron Armor + Shimmerweave Fabric + Template)

        // Shimmerweave Goggles: Iron Helmet upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_HELMET),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_GOGGLES.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmerweave_goggles_smithing");

        // Shimmerweave Tunic: Iron Chestplate upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_CHESTPLATE),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_TUNIC.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmerweave_tunic_smithing");

        // Shimmerweave Leggings: Iron Leggings upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_LEGGINGS),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_LEGGINGS.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmerweave_leggings_smithing");

        // Shimmerweave Skates: Iron Boots upgraded with Shimmerweave
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get()),
                Ingredient.of(Items.IRON_BOOTS),
                Ingredient.of(ModItems.SHIMMERWEAVE_FABRIC.get()),
                RecipeCategory.COMBAT,
                ModItems.SHIMMERWEAVE_SKATES.get())
            .unlocks("has_shimmerweave_fabric", has(ModItems.SHIMMERWEAVE_FABRIC.get()))
            .save(this.output, Auroral.MOD_ID + ":shimmerweave_skates_smithing");

        // Snow Block from Snowballs (ring pattern)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.BUILDING_BLOCKS, Blocks.SNOW_BLOCK)
            .pattern("SSS")
            .pattern("S S")
            .pattern("SSS")
            .define('S', Items.SNOWBALL)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(this.output, Auroral.MOD_ID + ":snow_block_from_snowballs");

        // Cold Brewing Stand: Frozen Petal + 3 Shimmersteel Ingots (like Brewing Stand but with frozen petal)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModBlocks.COLD_BREWING_STAND.get())
            .pattern(" F ")
            .pattern("SSS")
            .define('F', ModItems.FROZEN_PETALS.get())
            .define('S', ModItems.SHIMMERSTEEL_INGOT.get())
            .unlockedBy("has_frozen_petals", has(ModItems.FROZEN_PETALS.get()))
            .save(this.output);

        // Hearthwood Log: Like campfire but with Aurora Shard instead of coal
        ShapedRecipeBuilder.shaped(items, RecipeCategory.DECORATIONS, ModBlocks.HEARTHWOOD_LOG.get())
            .pattern(" S ")
            .pattern("SAS")
            .pattern("LLL")
            .define('S', Items.STICK)
            .define('A', ModItems.AURORA_SHARD.get())
            .define('L', ItemTags.LOGS_THAT_BURN)
            .unlockedBy("has_aurora_shard", has(ModItems.AURORA_SHARD.get()))
            .save(this.output);

        // Shimmersteel Upgrade Smithing Template: Aurora Shard surrounded by Deepslate
        ShapedRecipeBuilder.shaped(items, RecipeCategory.MISC, ModItems.SHIMMERSTEEL_UPGRADE_SMITHING_TEMPLATE.get())
            .pattern("DDD")
            .pattern("DAD")
            .pattern("DDD")
            .define('D', Blocks.DEEPSLATE)
            .define('A', ModItems.AURORA_SHARD.get())
            .unlockedBy("has_aurora_shard", has(ModItems.AURORA_SHARD.get()))
            .save(this.output);

        // 2 Aurora Ender Shards -> 1 Ender Pearl
        ShapelessRecipeBuilder.shapeless(items, RecipeCategory.MISC, Items.ENDER_PEARL)
            .requires(ModItems.AURORA_ENDER_SHARD.get(), 2)
            .unlockedBy("has_aurora_ender_shard", has(ModItems.AURORA_ENDER_SHARD.get()))
            .save(this.output, Auroral.MOD_ID + ":ender_pearl_from_shards");

        // Ice from Snowballs: 8 snowballs around a water bucket = 8 ice (bucket is returned)
        ShapedRecipeBuilder.shaped(items, RecipeCategory.BUILDING_BLOCKS, Blocks.ICE, 8)
            .pattern("SSS")
            .pattern("SWS")
            .pattern("SSS")
            .define('S', Items.SNOWBALL)
            .define('W', Items.WATER_BUCKET)
            .unlockedBy("has_snowball", has(Items.SNOWBALL))
            .save(this.output, Auroral.MOD_ID + ":ice_from_snowballs");

        basinInfusion("shimmersteel_ingot", Ingredient.of(ModItems.UNREFINED_SHIMMERSTEEL.get()),
            ModItems.SHIMMERSTEEL_INGOT.get(), GlacialBasinBlock.MAX_AURA_LEVEL);
        basinInfusion("shimmerweave_fabric", Ingredient.of(ModItems.WOVEN_LEATHER.get()),
            ModItems.SHIMMERWEAVE_FABRIC.get(), 1);
        basinInfusion("aurora_shard", Ingredient.of(ModItems.FROZEN_PETALS.get()), ModItems.AURORA_SHARD.get(), 1);
        basinInfusion("shimmering_ice", Ingredient.of(Items.ICE), ModBlocks.SHIMMERING_ICE.asItem(), 1);
    }

    private void basinInfusion(String name, Ingredient ingredient, Item result, int auraCost) {
        this.output.accept(ResourceKey.create(Registries.RECIPE, Auroral.id("basin_infusion/" + name)),
            new BasinInfusionRecipe(ingredient, new ItemStackTemplate(result), auraCost), null);
    }

    private void brewing(Item bottle, Holder<Potion> input, Item reagent, Holder<Potion> result, BrewingCondition condition) {
        String name = "brewing/" + BuiltInRegistries.ITEM.getKey(bottle).getPath() + "_"
            + input.unwrapKey().orElseThrow().identifier().getPath() + "_" + BuiltInRegistries.ITEM.getKey(reagent).getPath();
        var recipe = new BrewingRecipe(PotionIngredient.of(bottle, PotionsPredicate.ofPotion(input)), PotionIngredient.of(reagent),
            new ItemStackTemplate(bottle, DataComponentPatch.builder().set(DataComponents.POTION_CONTENTS, new PotionContents(result)).build()));
        this.output.accept(ResourceKey.create(Registries.RECIPE, Auroral.id(name)), recipe, null, condition);
    }
}
