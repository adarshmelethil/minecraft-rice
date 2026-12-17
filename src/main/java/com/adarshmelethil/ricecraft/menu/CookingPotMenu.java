package com.adarshmelethil.ricecraft.menu;

import com.adarshmelethil.ricecraft.block.entity.CookingPotBlockEntity;
import com.adarshmelethil.ricecraft.registry.ModBlocks;
import com.adarshmelethil.ricecraft.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

/**
 * Container menu for the Cooking Pot (4 ingredient slots, 1 container/bowl slot, 1 output slot).
 */
public class CookingPotMenu extends AbstractContainerMenu {
    private static final int POT_SLOTS = CookingPotBlockEntity.TOTAL_SLOTS;
    private static final int PLAYER_INV_START = POT_SLOTS;
    private static final int PLAYER_INV_END = PLAYER_INV_START + 36;

    private final Container container;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final @Nullable CookingPotRef potRef;

    public CookingPotMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf extraData) {
        this(
                containerId,
                playerInventory,
                new SimpleContainer(POT_SLOTS),
                new SimpleContainerData(CookingPotBlockEntity.DATA_COUNT),
                extraData.readBlockPos()
        );
    }

    public CookingPotMenu(
            int containerId,
            Inventory playerInventory,
            Container container,
            ContainerData data,
            BlockPos pos
    ) {
        super(ModMenuTypes.COOKING_POT.get(), containerId);
        checkContainerSize(container, POT_SLOTS);
        checkContainerDataCount(data, CookingPotBlockEntity.DATA_COUNT);

        this.container = container;
        this.data = data;
        this.access = ContainerLevelAccess.create(playerInventory.player.level(), pos);
        this.potRef = container instanceof CookingPotBlockEntity pot ? () -> pot : null;

        // 2x2 Ingredient grid (slots 0..3)
        this.addSlot(new Slot(container, 0, 38, 17));
        this.addSlot(new Slot(container, 1, 56, 17));
        this.addSlot(new Slot(container, 2, 38, 35));
        this.addSlot(new Slot(container, 3, 56, 35));

        // Container / bowl slot (slot 4)
        this.addSlot(new Slot(container, CookingPotBlockEntity.SLOT_CONTAINER, 47, 57));

        // Output slot (slot 5)
        this.addSlot(new OutputSlot(container, CookingPotBlockEntity.SLOT_OUTPUT, 124, 31));

        // Standard 3x9 player inventory + hotbar
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addDataSlots(data);
    }

    public boolean isHeated() {
        return this.data.get(CookingPotBlockEntity.DATA_HEATED) != 0;
    }

    public int getWaterLevel() {
        return this.data.get(CookingPotBlockEntity.DATA_WATER_LEVEL);
    }

    public boolean isCooking() {
        return this.data.get(CookingPotBlockEntity.DATA_COOK_PROGRESS) > 0
                && this.data.get(CookingPotBlockEntity.DATA_COOK_TOTAL_TIME) > 0;
    }

    public int getCookProgressScaled(int pixels) {
        int progress = this.data.get(CookingPotBlockEntity.DATA_COOK_PROGRESS);
        int total = this.data.get(CookingPotBlockEntity.DATA_COOK_TOTAL_TIME);
        if (total <= 0 || progress <= 0) {
            return 0;
        }
        return Math.min(pixels, progress * pixels / total);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            result = slotStack.copy();

            if (index == CookingPotBlockEntity.SLOT_OUTPUT) {
                if (!this.moveItemStackTo(slotStack, PLAYER_INV_START, PLAYER_INV_END, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(slotStack, result);
            } else if (index >= PLAYER_INV_START) {
                if (slotStack.is(Items.BOWL)) {
                    if (!this.moveItemStackTo(slotStack, CookingPotBlockEntity.SLOT_CONTAINER, CookingPotBlockEntity.SLOT_CONTAINER + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(slotStack, 0, CookingPotBlockEntity.INGREDIENT_SLOT_COUNT, false)) {
                    if (index < PLAYER_INV_START + 27) {
                        if (!this.moveItemStackTo(slotStack, PLAYER_INV_START + 27, PLAYER_INV_END, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (!this.moveItemStackTo(slotStack, PLAYER_INV_START, PLAYER_INV_START + 27, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (!this.moveItemStackTo(slotStack, PLAYER_INV_START, PLAYER_INV_END, false)) {
                return ItemStack.EMPTY;
            }

            if (slotStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (slotStack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, slotStack);
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.COOKING_POT.get());
    }

    @FunctionalInterface
    private interface CookingPotRef {
        CookingPotBlockEntity get();
    }

    private class OutputSlot extends Slot {
        OutputSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            super.onTake(player, stack);
            if (player instanceof ServerPlayer serverPlayer && CookingPotMenu.this.potRef != null) {
                CookingPotMenu.this.potRef.get().popStoredExperience(serverPlayer);
            }
        }
    }
}
