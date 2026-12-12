package com.breakinblocks.auroral.block;

import com.breakinblocks.auroral.inventory.ColdBrewingStandMenu;
import com.breakinblocks.auroral.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.event.EventHooks;

public class ColdBrewingStandBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {

    private static final int INGREDIENT_SLOT = 3;
    private static final int FUEL_SLOT = 4;
    private static final int[] SLOTS_FOR_UP = new int[]{INGREDIENT_SLOT};
    private static final int[] SLOTS_FOR_DOWN = new int[]{0, 1, 2, INGREDIENT_SLOT};
    private static final int[] SLOTS_FOR_SIDES = new int[]{0, 1, 2, FUEL_SLOT};
    public static final int FUEL_PER_SNOWBALL = 10;
    public static final int BREW_TIME = 400;

    private final RecipeManager.CachedCheck<BrewingInput, BrewingRecipe> recipes = RecipeManager.createCheck(RecipeType.BREWING);
    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int brewTime;
    private int fuel;
    private Item ingredient;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> brewTime;
                case 1 -> fuel;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> brewTime = value;
                case 1 -> fuel = value;
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    public ColdBrewingStandBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COLD_BREWING_STAND.get(), pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.auroral.cold_brewing_stand");
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory playerInventory) {
        return new ColdBrewingStandMenu(containerId, playerInventory, this, this.dataAccess);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(5, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.ingredient = null;
        this.brewTime = input.getIntOr("BrewTime", 0);
        this.fuel = input.getIntOr("Fuel", 0);

        String ingredientId = input.getStringOr("Ingredient", "");
        if (!ingredientId.isEmpty()) {
            Identifier itemId = Identifier.tryParse(ingredientId);
            if (itemId != null) {
                this.ingredient = BuiltInRegistries.ITEM.getValue(itemId);
            }
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("BrewTime", this.brewTime);
        output.putInt("Fuel", this.fuel);

        if (this.ingredient != null) {
            Identifier itemId = BuiltInRegistries.ITEM.getKey(this.ingredient);
            output.putString("Ingredient", itemId.toString());
        }
    }

    public static boolean isValidFuel(ItemStack stack) {
        return stack.is(Items.SNOWBALL);
    }

    public static void serverTick(Level tickingLevel, BlockPos pos, BlockState state, ColdBrewingStandBlockEntity blockEntity) {
        if (!(tickingLevel instanceof ServerLevel level)) {
            return;
        }
        ItemStack fuelStack = blockEntity.items.get(FUEL_SLOT);

        if (blockEntity.fuel <= 0 && isValidFuel(fuelStack)) {
            blockEntity.fuel = FUEL_PER_SNOWBALL;
            fuelStack.shrink(1);
            setChanged(level, pos, state);
        }

        boolean canBrew = blockEntity.canBrew(level);
        boolean isBrewing = blockEntity.brewTime > 0;
        ItemStack ingredientStack = blockEntity.items.get(INGREDIENT_SLOT);

        if (isBrewing) {
            blockEntity.brewTime--;
            boolean brewingComplete = blockEntity.brewTime == 0;

            if (brewingComplete && canBrew) {
                blockEntity.doBrew(level, pos);
            } else if (!canBrew || !ingredientStack.is(blockEntity.ingredient)) {
                blockEntity.brewTime = 0;
            }

            setChanged(level, pos, state);
        } else if (canBrew && blockEntity.fuel > 0) {
            blockEntity.fuel--;
            blockEntity.brewTime = BREW_TIME;
            blockEntity.ingredient = ingredientStack.getItem();
            setChanged(level, pos, state);
        }

        boolean[] hasBottle = new boolean[3];
        for (int i = 0; i < 3; i++) {
            hasBottle[i] = !blockEntity.items.get(i).isEmpty();
        }

        BlockState currentState = state;
        for (int i = 0; i < 3; i++) {
            if (state.getValue(ColdBrewingStandBlock.HAS_BOTTLE[i]) != hasBottle[i]) {
                currentState = currentState.setValue(ColdBrewingStandBlock.HAS_BOTTLE[i], hasBottle[i]);
            }
        }

        if (currentState != state) {
            level.setBlock(pos, currentState, 2);
        }
    }

    private boolean canBrew(ServerLevel level) {
        ItemStack ingredient = items.get(INGREDIENT_SLOT);
        if (ingredient.isEmpty()) {
            return false;
        }

        for (int i = 0; i < 3; i++) {
            ItemStack bottle = items.get(i);
            if (!bottle.isEmpty() && recipes.getRecipeFor(new BrewingInput(bottle, ingredient), level).isPresent()) {
                return true;
            }
        }

        return false;
    }

    private void doBrew(ServerLevel level, BlockPos pos) {
        if (EventHooks.onPotionAttemptBrew(items)) {
            return;
        }
        ItemStack ingredient = items.get(INGREDIENT_SLOT);

        for (int i = 0; i < 3; i++) {
            ItemStack bottle = items.get(i);
            BrewingInput input = new BrewingInput(bottle, ingredient);
            var recipe = recipes.getRecipeFor(input, level);
            if (recipe.isPresent()) {
                items.set(i, recipe.get().value().assemble(input));
            }
        }

        EventHooks.onPotionBrewed(items);
        ItemStackTemplate remainder = ingredient.getCraftingRemainder();
        ingredient.shrink(1);
        if (remainder != null) {
            if (ingredient.isEmpty()) {
                items.set(INGREDIENT_SLOT, remainder.create());
            } else {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), remainder.create());
            }
        }
        level.levelEvent(1035, pos, 0);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == INGREDIENT_SLOT) {
            return level != null && level.recipeAccess().propertySet(RecipePropertySet.BREWING_REAGENTS).test(stack);
        } else if (slot == FUEL_SLOT) {
            return isValidFuel(stack);
        } else {
            return level != null && this.getItem(slot).isEmpty()
                && (PotionIngredient.isPotionInput(stack, level.recipeAccess()) || stack.is(Items.GLASS_BOTTLE));
        }
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return switch (side) {
            case UP -> SLOTS_FOR_UP;
            case DOWN -> SLOTS_FOR_DOWN;
            default -> SLOTS_FOR_SIDES;
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot != INGREDIENT_SLOT || stack.is(Items.GLASS_BOTTLE);
    }
}
