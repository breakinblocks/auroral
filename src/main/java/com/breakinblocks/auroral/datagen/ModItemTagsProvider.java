package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.registry.ModItems;
import com.breakinblocks.auroral.registry.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ItemTagsProvider;

import java.util.concurrent.CompletableFuture;

/**
 * Data generator for item tags.
 * NeoForge 21.11 uses simplified ItemTagsProvider from NeoForge.
 */
public class ModItemTagsProvider extends ItemTagsProvider {

    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider, Auroral.MOD_ID);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Items.SHIMMERSTEEL_REPAIR).add(ModItems.SHIMMERSTEEL_INGOT.key());
        tag(ModTags.Items.SHIMMERWEAVE_REPAIR).add(ModItems.SHIMMERWEAVE_FABRIC.key());

        // Add shimmersteel ingot to common ingots tag
        tag(Tags.Items.INGOTS)
            .add(ModItems.SHIMMERSTEEL_INGOT.key());

        tag(ItemTags.TRIM_MATERIALS)
            .add(ModItems.SHIMMERSTEEL_INGOT.key());

        // Aurora self-repair tag - items that repair during aurora events
        tag(ModTags.Items.AURORA_SELF_REPAIR)
            // Shimmersteel tools
            .add(ModItems.SHIMMERSTEEL_PICKAXE.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMERSTEEL_SHOVEL.key())
            .add(ModItems.SHIMMERSTEEL_SWORD.key())
            .add(ModItems.SHIMMERSTEEL_HOE.key())
            .add(ModItems.SHIMMERSTEEL_BOW.key())
            .add(ModItems.SHIMMER_SPEAR.key())
            // Shimmerweave armor
            .add(ModItems.SHIMMERWEAVE_GOGGLES.key())
            .add(ModItems.SHIMMERWEAVE_TUNIC.key())
            .add(ModItems.SHIMMERWEAVE_LEGGINGS.key())
            .add(ModItems.SHIMMERWEAVE_SKATES.key());

        // Tool-type tags so vanilla/mod mechanics treat our tools correctly
        tag(ItemTags.SWORDS).add(ModItems.SHIMMERSTEEL_SWORD.key());
        tag(ItemTags.AXES).add(ModItems.SHIMMERSTEEL_AXE.key());
        tag(ItemTags.PICKAXES).add(ModItems.SHIMMERSTEEL_PICKAXE.key());
        tag(ItemTags.SHOVELS).add(ModItems.SHIMMERSTEEL_SHOVEL.key());
        tag(ItemTags.HOES).add(ModItems.SHIMMERSTEEL_HOE.key());
        tag(ItemTags.SPEARS).add(ModItems.SHIMMER_SPEAR.key());

        // Enchantability tags (mirror vanilla tool enchantability)
        tag(ItemTags.DURABILITY_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_SWORD.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMERSTEEL_PICKAXE.key())
            .add(ModItems.SHIMMERSTEEL_SHOVEL.key())
            .add(ModItems.SHIMMERSTEEL_HOE.key())
            .add(ModItems.SHIMMERSTEEL_BOW.key())
            .add(ModItems.SHIMMER_SPEAR.key())
            .add(ModItems.SHIMMERWEAVE_GOGGLES.key())
            .add(ModItems.SHIMMERWEAVE_TUNIC.key())
            .add(ModItems.SHIMMERWEAVE_LEGGINGS.key())
            .add(ModItems.SHIMMERWEAVE_SKATES.key());

        tag(ItemTags.VANISHING_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_SWORD.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMERSTEEL_PICKAXE.key())
            .add(ModItems.SHIMMERSTEEL_SHOVEL.key())
            .add(ModItems.SHIMMERSTEEL_HOE.key())
            .add(ModItems.SHIMMERSTEEL_BOW.key())
            .add(ModItems.SHIMMER_SPEAR.key())
            .add(ModItems.SHIMMERWEAVE_GOGGLES.key())
            .add(ModItems.SHIMMERWEAVE_TUNIC.key())
            .add(ModItems.SHIMMERWEAVE_LEGGINGS.key())
            .add(ModItems.SHIMMERWEAVE_SKATES.key());

        // Melee weapon enchantability (sword + axe + spear can use sharpness, etc.)
        tag(ItemTags.MELEE_WEAPON_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_SWORD.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMER_SPEAR.key());
        tag(ItemTags.SWEEPING_ENCHANTABLE).add(ModItems.SHIMMERSTEEL_SWORD.key());
        tag(ItemTags.SHARP_WEAPON_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_SWORD.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMER_SPEAR.key());
        tag(ItemTags.WEAPON_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_SWORD.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMER_SPEAR.key());
        tag(ItemTags.FIRE_ASPECT_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_SWORD.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key());

        // Mining enchantability - pickaxe, axe, shovel, hoe
        tag(ItemTags.MINING_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_PICKAXE.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMERSTEEL_SHOVEL.key())
            .add(ModItems.SHIMMERSTEEL_HOE.key());
        tag(ItemTags.MINING_LOOT_ENCHANTABLE)
            .add(ModItems.SHIMMERSTEEL_PICKAXE.key())
            .add(ModItems.SHIMMERSTEEL_AXE.key())
            .add(ModItems.SHIMMERSTEEL_SHOVEL.key());

        // Bow enchantability
        tag(ItemTags.BOW_ENCHANTABLE).add(ModItems.SHIMMERSTEEL_BOW.key());

        // Armor enchantability
        tag(ItemTags.ARMOR_ENCHANTABLE)
            .add(ModItems.SHIMMERWEAVE_GOGGLES.key())
            .add(ModItems.SHIMMERWEAVE_TUNIC.key())
            .add(ModItems.SHIMMERWEAVE_LEGGINGS.key())
            .add(ModItems.SHIMMERWEAVE_SKATES.key());
        tag(ItemTags.HEAD_ARMOR_ENCHANTABLE).add(ModItems.SHIMMERWEAVE_GOGGLES.key());
        tag(ItemTags.CHEST_ARMOR_ENCHANTABLE).add(ModItems.SHIMMERWEAVE_TUNIC.key());
        tag(ItemTags.LEG_ARMOR_ENCHANTABLE).add(ModItems.SHIMMERWEAVE_LEGGINGS.key());
        tag(ItemTags.FOOT_ARMOR_ENCHANTABLE).add(ModItems.SHIMMERWEAVE_SKATES.key());
        tag(ItemTags.EQUIPPABLE_ENCHANTABLE)
            .add(ModItems.SHIMMERWEAVE_GOGGLES.key())
            .add(ModItems.SHIMMERWEAVE_TUNIC.key())
            .add(ModItems.SHIMMERWEAVE_LEGGINGS.key())
            .add(ModItems.SHIMMERWEAVE_SKATES.key());

    }
}
