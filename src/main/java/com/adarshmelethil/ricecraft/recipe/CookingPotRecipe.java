package com.adarshmelethil.ricecraft.recipe;

import com.adarshmelethil.ricecraft.registry.ModRecipes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.RecipeMatcher;

/**
 * Custom simmering/steaming recipe for the Cooking Pot.
 * Supports 1 to 4 shapeless ingredients, an optional container (such as a Bowl),
 * water level consumption, cook time, and experience reward.
 */
public class CookingPotRecipe implements Recipe<CookingPotRecipeInput> {
    public static final int MAX_INGREDIENTS = 4;

    public static final MapCodec<CookingPotRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.optionalFieldOf("group", "").forGetter(CookingPotRecipe::group),
            Ingredient.CODEC.listOf(1, MAX_INGREDIENTS).fieldOf("ingredients").forGetter(CookingPotRecipe::ingredients),
            Ingredient.CODEC.optionalFieldOf("container").forGetter(CookingPotRecipe::container),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(CookingPotRecipe::result),
            ExtraCodecs.NON_NEGATIVE_INT.optionalFieldOf("water_cost", 1).forGetter(CookingPotRecipe::waterCost),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("cookingtime", 200).forGetter(CookingPotRecipe::cookingTime),
            Codec.FLOAT.optionalFieldOf("experience", 0.35F).forGetter(CookingPotRecipe::experience)
    ).apply(instance, CookingPotRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CookingPotRecipe> STREAM_CODEC = StreamCodec.of(
            CookingPotRecipe::toNetwork,
            CookingPotRecipe::fromNetwork
    );

    public static final RecipeSerializer<CookingPotRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    private final String group;
    private final List<Ingredient> ingredients;
    private final Optional<Ingredient> container;
    private final ItemStackTemplate result;
    private final int waterCost;
    private final int cookingTime;
    private final float experience;

    public CookingPotRecipe(
            String group,
            List<Ingredient> ingredients,
            Optional<Ingredient> container,
            ItemStackTemplate result,
            int waterCost,
            int cookingTime,
            float experience
    ) {
        this.group = group;
        this.ingredients = List.copyOf(ingredients);
        this.container = container;
        this.result = result;
        this.waterCost = waterCost;
        this.cookingTime = cookingTime;
        this.experience = experience;
    }

    private static void toNetwork(RegistryFriendlyByteBuf buf, CookingPotRecipe recipe) {
        ByteBufCodecs.STRING_UTF8.encode(buf, recipe.group);
        ByteBufCodecs.VAR_INT.encode(buf, recipe.ingredients.size());
        for (Ingredient ingredient : recipe.ingredients) {
            Ingredient.CONTENTS_STREAM_CODEC.encode(buf, ingredient);
        }
        Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.encode(buf, recipe.container);
        ItemStackTemplate.STREAM_CODEC.encode(buf, recipe.result);
        ByteBufCodecs.VAR_INT.encode(buf, recipe.waterCost);
        ByteBufCodecs.VAR_INT.encode(buf, recipe.cookingTime);
        ByteBufCodecs.FLOAT.encode(buf, recipe.experience);
    }

    private static CookingPotRecipe fromNetwork(RegistryFriendlyByteBuf buf) {
        String group = ByteBufCodecs.STRING_UTF8.decode(buf);
        int count = ByteBufCodecs.VAR_INT.decode(buf);
        java.util.ArrayList<Ingredient> ingredients = new java.util.ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ingredients.add(Ingredient.CONTENTS_STREAM_CODEC.decode(buf));
        }
        Optional<Ingredient> container = Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.decode(buf);
        ItemStackTemplate result = ItemStackTemplate.STREAM_CODEC.decode(buf);
        int waterCost = ByteBufCodecs.VAR_INT.decode(buf);
        int cookingTime = ByteBufCodecs.VAR_INT.decode(buf);
        float experience = ByteBufCodecs.FLOAT.decode(buf);
        return new CookingPotRecipe(group, ingredients, container, result, waterCost, cookingTime, experience);
    }

    @Override
    public boolean matches(CookingPotRecipeInput input, Level level) {
        if (input.waterLevel() < this.waterCost) {
            return false;
        }
        if (this.container.isPresent()) {
            if (input.container().isEmpty() || !this.container.get().test(input.container())) {
                return false;
            }
        }
        List<ItemStack> provided = input.nonEmptyIngredients();
        if (provided.size() != this.ingredients.size()) {
            return false;
        }
        return RecipeMatcher.findMatches(provided, this.ingredients) != null;
    }

    @Override
    public ItemStack assemble(CookingPotRecipeInput input) {
        return this.result.create();
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return this.group;
    }

    public List<Ingredient> ingredients() {
        return this.ingredients;
    }

    public Optional<Ingredient> container() {
        return this.container;
    }

    public ItemStackTemplate result() {
        return this.result;
    }

    public int waterCost() {
        return this.waterCost;
    }

    public int cookingTime() {
        return this.cookingTime;
    }

    public float experience() {
        return this.experience;
    }

    @Override
    public RecipeSerializer<CookingPotRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<CookingPotRecipe> getType() {
        return ModRecipes.COOKING_POT_TYPE.get();
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(this.ingredients);
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.FURNACE_FOOD;
    }
}
