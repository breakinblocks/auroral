package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.registry.ModEntities;
import com.breakinblocks.auroral.registry.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.entity.EntityEquipmentPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.triggers.KilledTrigger;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.advancements.triggers.StartRidingTrigger;
import net.minecraft.advancements.triggers.TameAnimalTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.Item;

import java.util.Optional;

public class ModAdvancementProvider extends AdvancementSubProvider {
    public ModAdvancementProvider(BootstrapContext<Advancement> output) {
        super(output);
    }

    @Override
    public void generate() {
        var biomes = output.lookup(Registries.BIOME);
        var entities = output.lookup(Registries.ENTITY_TYPE);
        var root = new Advancement.Builder()
            .rootDisplay(ModItems.AURORA_SHARD.get(), text("root", "title"), text("root", "description"),
                Identifier.withDefaultNamespace("block/blue_ice"), AdvancementType.TASK, false, false, false)
            .addCriterion("in_cold_biome", PlayerTrigger.TriggerInstance.located(
                LocationPredicate.Builder.location().setBiomes(biomes.getOrThrow(BiomeTags.IS_OVERWORLD))))
            .save(output, Auroral.id("root").toString());

        collect(root, "aurora_shard", ModItems.AURORA_SHARD.get());
        collect(root, "cold_brewing_stand", ModItems.COLD_BREWING_STAND_ITEM.get());
        var basin = collect(root, "glacial_basin", ModItems.GLACIAL_BASIN_ITEM.get());
        collect(root, "glow_leek", ModItems.GLOW_LEEK.get());
        collect(root, "hearthwood_log", ModItems.HEARTHWOOD_LOG_ITEM.get());
        var lanternAdvancement = collect(basin, "aurora_lantern", ModItems.AURORA_LANTERN_ITEM.get());
        var ingot = collect(basin, "shimmersteel_ingot", ModItems.SHIMMERSTEEL_INGOT.get());
        var fabric = collect(basin, "shimmerweave_fabric", ModItems.SHIMMERWEAVE_FABRIC.get());
        collect(ingot, "shimmer_spear", ModItems.SHIMMER_SPEAR.get());

        child(root, "auroral_snowlette", ModItems.AURORAL_SNOWLETTE_SPAWN_EGG.get(), AdvancementType.TASK)
            .addCriterion("tamed_snowlette", TameAnimalTrigger.TriggerInstance.tamedAnimal(
                EntityPredicate.Builder.entity().of(entities, ModEntities.AURORAL_SNOWLETTE.get())))
            .save(output, Auroral.id("auroral_snowlette").toString());
        child(root, "ride_nautilus", ModItems.AURORAL_NAUTILUS_SPAWN_EGG.get(), AdvancementType.TASK)
            .addCriterion("ride_nautilus", StartRidingTrigger.TriggerInstance.playerStartsRiding(
                EntityPredicate.Builder.entity().vehicle(EntityPredicate.Builder.entity().of(entities, ModEntities.AURORAL_NAUTILUS.get()))))
            .save(output, Auroral.id("ride_nautilus").toString());

        child(ingot, "shimmersteel_tools", ModItems.SHIMMERSTEEL_PICKAXE.get(), AdvancementType.GOAL)
            .addCriterion("has_pickaxe", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERSTEEL_PICKAXE.get()))
            .addCriterion("has_axe", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERSTEEL_AXE.get()))
            .addCriterion("has_shovel", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERSTEEL_SHOVEL.get()))
            .addCriterion("has_hoe", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERSTEEL_HOE.get()))
            .addCriterion("has_sword", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERSTEEL_SWORD.get()))
            .addCriterion("has_bow", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERSTEEL_BOW.get()))
            .save(output, Auroral.id("shimmersteel_tools").toString());
        child(fabric, "shimmerweave_armor", ModItems.SHIMMERWEAVE_TUNIC.get(), AdvancementType.GOAL)
            .addCriterion("has_goggles", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERWEAVE_GOGGLES.get()))
            .addCriterion("has_tunic", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERWEAVE_TUNIC.get()))
            .addCriterion("has_leggings", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERWEAVE_LEGGINGS.get()))
            .addCriterion("has_skates", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SHIMMERWEAVE_SKATES.get()))
            .save(output, Auroral.id("shimmerweave_armor").toString());

        var warden = EntityPredicate.wrap(EntityPredicate.Builder.entity().of(entities, EntityTypes.WARDEN));
        var lantern = ItemPredicate.Builder.item().of(output.lookup(Registries.ITEM), ModItems.AURORA_LANTERN_ITEM.get());
        var challenge = child(lanternAdvancement, "warden_slayer", ModItems.AURORA_LANTERN_ITEM.get(), AdvancementType.CHALLENGE);
        for (boolean mainHand : new boolean[]{true, false}) {
            var equipment = EntityEquipmentPredicate.Builder.equipment();
            var player = EntityPredicate.wrap(EntityPredicate.Builder.entity().equipment(
                mainHand ? equipment.mainhand(lantern) : equipment.offhand(lantern)));
            challenge.addCriterion("kill_warden_with_lantern_" + (mainHand ? "mainhand" : "offhand"),
                CriteriaTriggers.PLAYER_KILLED_ENTITY.createCriterion(new KilledTrigger.TriggerInstance(
                    Optional.of(player), Optional.of(warden), Optional.empty())));
        }
        challenge.requirements(AdvancementRequirements.Strategy.OR).save(output, Auroral.id("warden_slayer").toString());
    }

    private AdvancementHolder collect(AdvancementHolder parent, String name, Item item) {
        return child(parent, name, item, AdvancementType.TASK)
            .addCriterion("has_" + name, InventoryChangeTrigger.TriggerInstance.hasItems(item))
            .save(output, Auroral.id(name).toString());
    }

    private static Advancement.Builder child(AdvancementHolder parent, String name, Item icon, AdvancementType type) {
        return new Advancement.Builder().parent(parent)
            .display(icon, text(name, "title"), text(name, "description"), type, true, true, type == AdvancementType.CHALLENGE);
    }

    private static Component text(String name, String field) {
        return Component.translatable("advancement.auroral." + name + "." + field);
    }
}
