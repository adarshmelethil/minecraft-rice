package com.adarshmelethil.ricecraft.block.entity;

import com.adarshmelethil.ricecraft.block.CookingPotBlock;
import com.adarshmelethil.ricecraft.menu.CookingPotMenu;
import com.adarshmelethil.ricecraft.recipe.CookingPotRecipe;
import com.adarshmelethil.ricecraft.recipe.CookingPotRecipeInput;
import com.adarshmelethil.ricecraft.registry.ModBlockEntities;
import com.adarshmelethil.ricecraft.registry.ModRecipes;
import com.adarshmelethil.ricecraft.registry.ModTags;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * Block entity for the Cooking Pot.
 * Slots:
 *   0..3 = Ingredient slots (2x2)
 *   4    = Container / Bowl slot
 *   5    = Output slot
 */
public class CookingPotBlockEntity extends net.minecraft.world.level.block.entity.BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int SLOT_INGREDIENT_FIRST = 0;
    public static final int INGREDIENT_SLOT_COUNT = 4;
    public static final int SLOT_CONTAINER = 4;
    public static final int SLOT_OUTPUT = 5;
    public static final int TOTAL_SLOTS = 6;
    public static final int MAX_WATER_LEVEL = 3;

    public static final int DATA_COOK_PROGRESS = 0;
    public static final int DATA_COOK_TOTAL_TIME = 1;
    public static final int DATA_WATER_LEVEL = 2;
    public static final int DATA_HEATED = 3;
    public static final int DATA_COUNT = 4;

    private static final int[] SLOTS_FOR_UP = new int[] { 0, 1, 2, 3 };
    private static final int[] SLOTS_FOR_SIDES = new int[] { 4, 0, 1, 2, 3 };
    private static final int[] SLOTS_FOR_DOWN = new int[] { 5 };

    private NonNullList<ItemStack> items = NonNullList.withSize(TOTAL_SLOTS, ItemStack.EMPTY);
    private int cookProgress;
    private int cookTotalTime;
    private int waterLevel;
    private boolean heated;
    private float storedExperience;

    private final RecipeManager.CachedCheck<CookingPotRecipeInput, CookingPotRecipe> quickCheck =
            RecipeManager.createCheck(ModRecipes.COOKING_POT_TYPE.get());

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_COOK_PROGRESS -> CookingPotBlockEntity.this.cookProgress;
                case DATA_COOK_TOTAL_TIME -> CookingPotBlockEntity.this.cookTotalTime;
                case DATA_WATER_LEVEL -> CookingPotBlockEntity.this.waterLevel;
                case DATA_HEATED -> CookingPotBlockEntity.this.heated ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_COOK_PROGRESS -> CookingPotBlockEntity.this.cookProgress = value;
                case DATA_COOK_TOTAL_TIME -> CookingPotBlockEntity.this.cookTotalTime = value;
                case DATA_WATER_LEVEL -> CookingPotBlockEntity.this.waterLevel = Mth.clamp(value, 0, MAX_WATER_LEVEL);
                case DATA_HEATED -> CookingPotBlockEntity.this.heated = value != 0;
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT;
        }
    };

    public CookingPotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COOKING_POT.get(), pos, state);
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, CookingPotBlockEntity pot) {
        boolean currentlyHeated = isHeated(level, pos);
        boolean dirty = false;

        if (pot.heated != currentlyHeated) {
            pot.heated = currentlyHeated;
            dirty = true;
        }

        CookingPotRecipeInput input = pot.createRecipeInput();
        Optional<RecipeHolder<CookingPotRecipe>> match = pot.quickCheck.getRecipeFor(input, level);

        if (currentlyHeated && match.isPresent()) {
            CookingPotRecipe recipe = match.get().value();
            ItemStack outputPreview = recipe.assemble(input);

            if (pot.canAcceptOutput(outputPreview)) {
                if (pot.cookTotalTime != recipe.cookingTime()) {
                    pot.cookTotalTime = recipe.cookingTime();
                }
                pot.cookProgress++;
                dirty = true;

                if (pot.cookProgress >= pot.cookTotalTime) {
                    pot.cookProgress = 0;
                    pot.craftRecipe(level, pos, recipe, outputPreview);
                    dirty = true;
                }
            } else {
                if (pot.cookProgress > 0) {
                    pot.cookProgress = Math.max(0, pot.cookProgress - 2);
                    dirty = true;
                }
            }
        } else {
            if (pot.cookProgress > 0) {
                pot.cookProgress = Math.max(0, pot.cookProgress - 2);
                dirty = true;
            }
            if (match.isEmpty()) {
                pot.cookTotalTime = 0;
            }
        }

        boolean shouldBeLit = currentlyHeated && (pot.waterLevel > 0 || pot.cookProgress > 0);
        boolean shouldHaveWater = pot.waterLevel > 0;
        if (state.getValue(CookingPotBlock.LIT) != shouldBeLit || state.getValue(CookingPotBlock.HAS_WATER) != shouldHaveWater) {
            BlockState updated = state
                    .setValue(CookingPotBlock.LIT, shouldBeLit)
                    .setValue(CookingPotBlock.HAS_WATER, shouldHaveWater);
            level.setBlock(pos, updated, 3);
            dirty = true;
        }

        if (dirty) {
            pot.setChanged();
        }
    }

    public static boolean isHeated(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (!below.is(ModTags.Blocks.HEAT_SOURCES)) {
            return false;
        }
        if (below.getBlock() instanceof CampfireBlock || below.hasProperty(CampfireBlock.LIT)) {
            return below.getValue(CampfireBlock.LIT);
        }
        if (below.getBlock() instanceof AbstractFurnaceBlock || below.hasProperty(AbstractFurnaceBlock.LIT)) {
            return below.getValue(AbstractFurnaceBlock.LIT);
        }
        return true;
    }

    private CookingPotRecipeInput createRecipeInput() {
        List<ItemStack> ingredients = new ArrayList<>(INGREDIENT_SLOT_COUNT);
        for (int i = 0; i < INGREDIENT_SLOT_COUNT; i++) {
            ingredients.add(this.items.get(SLOT_INGREDIENT_FIRST + i));
        }
        return new CookingPotRecipeInput(ingredients, this.items.get(SLOT_CONTAINER), this.waterLevel);
    }

    private boolean canAcceptOutput(ItemStack result) {
        if (result.isEmpty()) {
            return false;
        }
        ItemStack currentOutput = this.items.get(SLOT_OUTPUT);
        if (currentOutput.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(currentOutput, result)) {
            return false;
        }
        return currentOutput.getCount() + result.getCount() <= Math.min(this.getMaxStackSize(), currentOutput.getMaxStackSize());
    }

    private void craftRecipe(ServerLevel level, BlockPos pos, CookingPotRecipe recipe, ItemStack result) {
        for (int i = 0; i < INGREDIENT_SLOT_COUNT; i++) {
            int slotIndex = SLOT_INGREDIENT_FIRST + i;
            ItemStack ingredient = this.items.get(slotIndex);
            if (!ingredient.isEmpty()) {
                ItemStackTemplate remainderTemplate = ingredient.getItem().getCraftingRemainder(ingredient);
                ItemStack remainder = remainderTemplate != null ? remainderTemplate.create() : ItemStack.EMPTY;

                ingredient.shrink(1);
                if (ingredient.isEmpty()) {
                    this.items.set(slotIndex, remainder);
                } else if (!remainder.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.75, pos.getZ() + 0.5, remainder);
                }
            }
        }

        if (recipe.container().isPresent()) {
            ItemStack containerStack = this.items.get(SLOT_CONTAINER);
            if (!containerStack.isEmpty()) {
                containerStack.shrink(1);
                if (containerStack.isEmpty()) {
                    this.items.set(SLOT_CONTAINER, ItemStack.EMPTY);
                }
            }
        }

        this.waterLevel = Math.max(0, this.waterLevel - recipe.waterCost());

        ItemStack currentOutput = this.items.get(SLOT_OUTPUT);
        if (currentOutput.isEmpty()) {
            this.items.set(SLOT_OUTPUT, result.copy());
        } else {
            currentOutput.grow(result.getCount());
        }

        this.storedExperience += recipe.experience();
    }

    public int getWaterLevel() {
        return this.waterLevel;
    }

    public boolean addWater(int amount) {
        if (this.waterLevel >= MAX_WATER_LEVEL || amount <= 0) {
            return false;
        }
        this.waterLevel = Math.min(MAX_WATER_LEVEL, this.waterLevel + amount);
        this.syncWaterBlockState();
        this.setChanged();
        return true;
    }

    public boolean drainFullWater() {
        if (this.waterLevel < MAX_WATER_LEVEL) {
            return false;
        }
        this.waterLevel = 0;
        this.cookProgress = 0;
        this.syncWaterBlockState();
        this.setChanged();
        return true;
    }

    private void syncWaterBlockState() {
        if (this.level != null && !this.level.isClientSide()) {
            BlockState state = this.getBlockState();
            if (state.hasProperty(CookingPotBlock.HAS_WATER)) {
                boolean hasWater = this.waterLevel > 0;
                boolean isLit = isHeated(this.level, this.worldPosition) && (hasWater || this.cookProgress > 0);
                this.level.setBlock(
                        this.worldPosition,
                        state.setValue(CookingPotBlock.HAS_WATER, hasWater).setValue(CookingPotBlock.LIT, isLit),
                        3
                );
            }
        }
    }

    public void popStoredExperience(ServerPlayer player) {
        if (this.storedExperience <= 0.0F) {
            return;
        }
        if (player.level() instanceof ServerLevel serverLevel) {
            int whole = Mth.floor(this.storedExperience);
            float frac = Mth.frac(this.storedExperience);
            if (frac != 0.0F && serverLevel.getRandom().nextFloat() < frac) {
                whole++;
            }
            if (whole > 0) {
                ExperienceOrb.award(serverLevel, Vec3.atCenterOf(this.worldPosition), whole);
            }
        }
        this.storedExperience = 0.0F;
        this.setChanged();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.cookProgress = input.getIntOr("cook_progress", 0);
        this.cookTotalTime = input.getIntOr("cook_total_time", 0);
        this.waterLevel = Mth.clamp(input.getIntOr("water_level", 0), 0, MAX_WATER_LEVEL);
        this.storedExperience = input.getFloatOr("stored_experience", 0.0F);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("cook_progress", this.cookProgress);
        output.putInt("cook_total_time", this.cookTotalTime);
        output.putInt("water_level", this.waterLevel);
        output.putFloat("stored_experience", this.storedExperience);
    }

    @Override
    public int getContainerSize() {
        return TOTAL_SLOTS;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty()) {
            this.setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        if (slot < SLOT_OUTPUT) {
            this.cookProgress = 0;
        }
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return net.minecraft.world.Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        }
        if (side == Direction.UP) {
            return SLOTS_FOR_UP;
        }
        return SLOTS_FOR_SIDES;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot != SLOT_OUTPUT;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction direction) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction direction) {
        return direction == Direction.DOWN && slot == SLOT_OUTPUT;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.ricecraft.cooking_pot");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new CookingPotMenu(containerId, playerInventory, this, this.dataAccess, this.worldPosition);
    }
}
