package com.breakinblocks.auroral.datagen;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.block.AuroraBloomBlock;
import com.breakinblocks.auroral.block.ColdBrewingStandBlock;
import com.breakinblocks.auroral.block.EnderBloomBlock;
import com.breakinblocks.auroral.block.GlacialBasinBlock;
import com.breakinblocks.auroral.block.GlowLeekBlock;
import com.breakinblocks.auroral.block.HearthwoodLogBlock;
import com.breakinblocks.auroral.registry.ModBlocks;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;

import static net.minecraft.client.data.models.BlockModelGenerators.condition;
import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;

final class ModBlockModels {
    private final BlockModelGenerators models;

    ModBlockModels(BlockModelGenerators models) {
        this.models = models;
    }

    void generate() {
        auroraBlooms();
        crop(ModBlocks.ENDER_BLOOM.get(), EnderBloomBlock.AGE, ModelTemplates.CROSS, TextureSlot.CROSS);
        crop(ModBlocks.GLOW_LEEK.get(), GlowLeekBlock.AGE, ModelTemplates.CROP, TextureSlot.CROP);
        brewingStand();
        basin();
        hearthwood();

        Block lantern = ModBlocks.AURORA_LANTERN.get();
        TextureMapping lanternTexture = TextureMapping.lantern(lantern);
        var standing = model(lantern, "", ModelTemplates.LANTERN, lanternTexture);
        var hanging = model(lantern, "_hanging", ModelTemplates.HANGING_LANTERN, lanternTexture);
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(lantern).with(
            PropertyDispatch.initial(BlockStateProperties.HANGING).select(false, standing).select(true, hanging)));

        Block angel = ModBlocks.SNOW_ANGEL.get();
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(angel,
            model(angel, "", ModelTemplates.CARPET, TextureMapping.wool(angel))).with(BlockModelGenerators.ROTATION_HORIZONTAL_FACING_ALT));

        Block soil = ModBlocks.SHIMMER_SOIL.get();
        TextureMapping dirt = new TextureMapping().put(TextureSlot.SIDE, TextureMapping.getBlockTexture(soil, "_side"))
            .copySlot(TextureSlot.SIDE, TextureSlot.BOTTOM).put(TextureSlot.TOP, TextureMapping.getBlockTexture(soil, "_top"));
        var dry = model(soil, "", ModelTemplates.CUBE_BOTTOM_TOP_INDENTED, dirt);
        var wet = model(soil, "_moist", ModelTemplates.CUBE_BOTTOM_TOP_INDENTED,
            dirt.copyAndUpdate(TextureSlot.TOP, TextureMapping.getBlockTexture(soil, "_top_moist")));
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(soil).with(
            PropertyDispatch.initial(BlockStateProperties.MOISTURE).generate(moisture -> moisture == 0 ? dry : wet)));
    }

    private void auroraBlooms() {
        Block bloom = ModBlocks.AURORA_BLOOM.get();
        var multipart = MultiPartGenerator.multiPart(bloom);
        var raisedCrossId = Auroral.id("block/aurora_bloom_cross_snow_logged");
        ExtendedModelTemplateBuilder.builder().parent(Identifier.withDefaultNamespace("block/cross"))
            .rootTransforms(transform -> transform.translation(new Vector3f(0, 2.0F / 16, 0)))
            .build().create(raisedCrossId, new TextureMapping(), models.modelOutput);
        var raisedCross = parent(raisedCrossId, TextureSlot.CROSS);
        for (int age : AuroraBloomBlock.AGE.getPossibleValues()) {
            String stage = "_stage" + age;
            var texture = TextureMapping.cross(TextureMapping.getBlockTexture(bloom, stage));
            multipart.with(condition().term(AuroraBloomBlock.AGE, age).term(AuroraBloomBlock.SNOW_LOGGED_LAYER, false),
                model(bloom, stage, ModelTemplates.CROSS, texture));
            multipart.with(condition().term(AuroraBloomBlock.AGE, age).term(AuroraBloomBlock.SNOW_LOGGED_LAYER, true),
                model(bloom, stage + "_snow_logged", raisedCross, texture));
        }
        multipart.with(condition().term(AuroraBloomBlock.SNOW_LOGGED_LAYER, true),
            plainVariant(Identifier.withDefaultNamespace("block/snow_height2")));
        models.blockStateOutput.accept(multipart);

        Material flower = TextureMapping.getBlockTexture(bloom, "_stage3");
        Block decorative = ModBlocks.AURORA_BLOOM_DECORATIVE.get();
        Block pot = ModBlocks.POTTED_AURORA_BLOOM_DECORATIVE.get();
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(decorative,
            model(decorative, "", ModelTemplates.CROSS, TextureMapping.cross(flower))));
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(pot,
            model(pot, "", ModelTemplates.FLOWER_POT_CROSS, TextureMapping.plant(flower))));
    }

    private void crop(Block crop, IntegerProperty age, ModelTemplate template, TextureSlot slot) {
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(crop).with(PropertyDispatch.initial(age).generate(stage -> {
            String suffix = "_stage" + stage;
            return model(crop, suffix, template, new TextureMapping().put(slot, TextureMapping.getBlockTexture(crop, suffix)));
        })));
    }

    private void brewingStand() {
        Block block = ModBlocks.COLD_BREWING_STAND.get();
        TextureSlot base = TextureSlot.create("base");
        TextureSlot stand = TextureSlot.create("stand");
        var textures = new TextureMapping().put(base, TextureMapping.getBlockTexture(block, "_base"))
            .put(stand, TextureMapping.getBlockTexture(block));
        var state = MultiPartGenerator.multiPart(block).with(model(block, "", vanillaParent("brewing_stand", base, stand), textures));
        for (int i = 0; i < ColdBrewingStandBlock.HAS_BOTTLE.length; i++) {
            String bottle = "_bottle" + i;
            String empty = "_empty" + i;
            state.with(condition().term(ColdBrewingStandBlock.HAS_BOTTLE[i], true),
                model(block, bottle, vanillaParent("brewing_stand" + bottle, TextureSlot.PARTICLE),
                    textures.copyAndUpdate(TextureSlot.PARTICLE, textures.get(base))));
            state.with(condition().term(ColdBrewingStandBlock.HAS_BOTTLE[i], false),
                model(block, empty, vanillaParent("brewing_stand" + empty, TextureSlot.PARTICLE, stand),
                    textures.copyAndUpdate(TextureSlot.PARTICLE, textures.get(stand))));
        }
        models.blockStateOutput.accept(state);
    }

    private void basin() {
        Block basin = ModBlocks.GLACIAL_BASIN.get();
        var textures = new TextureMapping().put(TextureSlot.BOTTOM, TextureMapping.getBlockTexture(basin, "_bottom"))
            .put(TextureSlot.INSIDE, TextureMapping.getBlockTexture(basin, "_inner"))
            .put(TextureSlot.SIDE, TextureMapping.getBlockTexture(basin, "_side"))
            .put(TextureSlot.TOP, TextureMapping.getBlockTexture(basin, "_top"))
            .copySlot(TextureSlot.SIDE, TextureSlot.PARTICLE).copySlot(TextureSlot.INSIDE, TextureSlot.CONTENT);
        var empty = vanillaParent("cauldron", TextureSlot.BOTTOM, TextureSlot.INSIDE, TextureSlot.SIDE,
            TextureSlot.TOP, TextureSlot.PARTICLE, TextureSlot.CONTENT);
        var levels = PropertyDispatch.initial(GlacialBasinBlock.AURA_LEVEL).select(0, model(basin, "", empty, textures));
        var filled = textures.copyAndUpdate(TextureSlot.CONTENT, new Material(Auroral.id("block/liquid_aura")));
        var templates = List.of(ModelTemplates.CAULDRON_LEVEL1, ModelTemplates.CAULDRON_LEVEL2, ModelTemplates.CAULDRON_FULL);
        for (int level = 1; level <= templates.size(); level++) {
            levels.select(level, model(basin, "_level" + level, templates.get(level - 1), filled));
        }
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(basin).with(levels));
    }

    private void hearthwood() {
        Block log = ModBlocks.HEARTHWOOD_LOG.get();
        var logSlot = TextureSlot.create("log");
        var bark = new TextureMapping().put(logSlot, TextureMapping.getBlockTexture(log)).copySlot(logSlot, TextureSlot.PARTICLE);
        var unlit = model(log, "", vanillaParent("campfire_off", logSlot, TextureSlot.PARTICLE), bark);
        var template = Auroral.id("block/template_hearthwood_log");
        vanillaParent("template_campfire", logSlot, TextureSlot.PARTICLE).create(template, bark, models.modelOutput);
        var lit = model(log, "_lit", parent(template, TextureSlot.FIRE, TextureSlot.LIT_LOG),
            new TextureMapping().put(TextureSlot.FIRE, new Material(Auroral.id("block/hearthwood_fire")))
                .put(TextureSlot.LIT_LOG, TextureMapping.getBlockTexture(log, "_lit")));
        models.blockStateOutput.accept(MultiVariantGenerator.dispatch(log)
            .with(PropertyDispatch.initial(HearthwoodLogBlock.LIT).select(false, unlit).select(true, lit))
            .with(PropertyDispatch.modify(HearthwoodLogBlock.AXIS).select(Direction.Axis.X, BlockModelGenerators.NOP)
                .select(Direction.Axis.Z, BlockModelGenerators.Y_ROT_90)));
    }

    private MultiVariant model(Block block, String suffix, ModelTemplate template, TextureMapping textures) {
        return plainVariant(template.create(ModelLocationUtils.getModelLocation(block, suffix), textures, models.modelOutput));
    }

    private static ModelTemplate vanillaParent(String name, TextureSlot... slots) {
        return parent(Identifier.withDefaultNamespace("block/" + name), slots);
    }

    private static ModelTemplate parent(Identifier id, TextureSlot... slots) {
        return new ModelTemplate(Optional.of(id), Optional.empty(), slots);
    }
}
