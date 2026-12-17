package com.adarshmelethil.ricecraft.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * RecipeInput representing the 4 ingredient slots, the container (bowl) slot,
 * and the current water level (0..3) of a Cooking Pot.
 */
public record CookingPotRecipeInput(
        List<ItemStack> ingredients,
        ItemStack container,
        int waterLevel
) implements RecipeInput {

    public List<ItemStack> nonEmptyIngredients() {
        List<ItemStack> nonEmpty = new ArrayList<>(this.ingredients.size());
        for (ItemStack stack : this.ingredients) {
            if (!stack.isEmpty()) {
                nonEmpty.add(stack);
            }
        }
        return nonEmpty;
    }

    @Override
    public ItemStack getItem(int slot) {
        if (slot >= 0 && slot < this.ingredients.size()) {
            return this.ingredients.get(slot);
        }
        if (slot == this.ingredients.size()) {
            return this.container;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return this.ingredients.size() + 1;
    }

    @Override
    public boolean isEmpty() {
        if (!this.container.isEmpty()) {
            return false;
        }
        for (ItemStack stack : this.ingredients) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
