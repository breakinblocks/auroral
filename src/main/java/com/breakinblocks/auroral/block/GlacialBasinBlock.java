package com.breakinblocks.auroral.block;

import com.mojang.serialization.MapCodec;
import com.breakinblocks.auroral.registry.ModBlockEntities;
import com.breakinblocks.auroral.recipe.BasinInfusionRecipe;
import com.breakinblocks.auroral.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * The Glacial Basin is the primary workstation for Auroral.
 * It collects Liquid Aura during Aurora events and allows infusion of materials.
 */
public class GlacialBasinBlock extends BaseEntityBlock {
    public static final MapCodec<GlacialBasinBlock> CODEC = simpleCodec(GlacialBasinBlock::new);

    // Aura level: 0 = empty, 1-3 = filled
    public static final int MAX_AURA_LEVEL = 3;
    public static final IntegerProperty AURA_LEVEL = IntegerProperty.create("aura_level", 0, MAX_AURA_LEVEL);

    // Cauldron-like shape
    private static final VoxelShape INSIDE = box(2.0, 4.0, 2.0, 14.0, 16.0, 14.0);
    private static final VoxelShape SHAPE = Shapes.join(
        Shapes.block(),
        Shapes.or(
            box(0.0, 0.0, 4.0, 16.0, 3.0, 12.0),
            box(4.0, 0.0, 0.0, 12.0, 3.0, 16.0),
            box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
            INSIDE
        ),
        BooleanOp.ONLY_FIRST
    );

    public GlacialBasinBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AURA_LEVEL, 0));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AURA_LEVEL);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide()
                && level.getBlockEntity(pos) instanceof GlacialBasinBlockEntity basin) {
            basin.dropContents(level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GlacialBasinBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.GLACIAL_BASIN.get(), GlacialBasinBlockEntity::serverTick);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof GlacialBasinBlockEntity basin)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        int auraLevel = state.getValue(AURA_LEVEL);

        // Try infusion based on item type and aura requirements
        Optional<RecipeHolder<BasinInfusionRecipe>> match = findInfusion(level, stack);
        if (match.isPresent()) {
            BasinInfusionRecipe recipe = match.get().value();
            if (auraLevel >= recipe.auraCost()) {
                ItemStack result = recipe.assemble(new SingleRecipeInput(stack), level.registryAccess());

                // Perform infusion
                stack.shrink(1);

                // Give result to player
                if (!player.getInventory().add(result)) {
                    player.drop(result, false);
                }

                // Consume the required aura
                int newAuraLevel = auraLevel - recipe.auraCost();
                level.setBlock(pos, state.setValue(AURA_LEVEL, newAuraLevel), 3);
                basin.setAuraLevel(newAuraLevel);

                // Effects
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.0F);

                return ItemInteractionResult.SUCCESS;
            } else {
                // Not enough aura - show message
                player.displayClientMessage(
                    Component.translatable("block.auroral.glacial_basin.not_enough_aura", recipe.auraCost()),
                    true
                );
                return ItemInteractionResult.CONSUME;
            }
        }

        // Empty hand - show status
        if (stack.isEmpty()) {
            if (player.isShiftKeyDown() && basin.hasOutput()) {
                ItemStack pulled = basin.takeOutput();
                if (!player.getInventory().add(pulled)) {
                    player.drop(pulled, false);
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.5F);
                return ItemInteractionResult.SUCCESS;
            }
            player.displayClientMessage(
                Component.translatable("block.auroral.glacial_basin.aura_level", auraLevel, 3),
                true
            );
            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    public static Optional<RecipeHolder<BasinInfusionRecipe>> findInfusion(Level level, ItemStack input) {
        if (input.isEmpty()) {
            return Optional.empty();
        }
        return level.getRecipeManager()
            .getRecipeFor(ModRecipes.BASIN_INFUSION_TYPE.get(), new SingleRecipeInput(input), level);
    }

    public static boolean canInfuse(Level level, ItemStack input) {
        return findInfusion(level, input).isPresent();
    }
}
