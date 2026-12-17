package com.adarshmelethil.ricecraft;

import static org.junit.jupiter.api.Assertions.*;

import com.adarshmelethil.ricecraft.item.MortarAndPestleItem;
import com.adarshmelethil.ricecraft.recipe.CookingPotRecipe;
import com.adarshmelethil.ricecraft.recipe.CookingPotRecipeInput;
import com.adarshmelethil.ricecraft.registry.ModItems;
import com.adarshmelethil.ricecraft.registry.ModRecipes;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import javax.imageio.ImageIO;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(EphemeralTestServerProvider.class)
class RiceCraftValidationTest {
    private static final Path RESOURCES_ROOT = Path.of(System.getProperty("ricecraft.resourcesDir", "src/main/resources"));
    private static final Path ASSETS_ROOT = RESOURCES_ROOT.resolve("assets/ricecraft");
    private static final Path DATA_ROOT = RESOURCES_ROOT.resolve("data");

    private static final List<String> EXPECTED_ITEMS = List.of(
            "paddy_rice",
            "rice_panicle",
            "brown_rice",
            "white_rice",
            "rice_husk",
            "rice_straw",
            "mortar_and_pestle",
            "wild_rice",
            "cooking_pot",
            "rice_straw_bale",
            "rice_bag",
            "cooked_white_rice",
            "cooked_brown_rice",
            "rice_porridge",
            "onigiri",
            "grilled_onigiri",
            "salmon_onigiri",
            "sushi_roll",
            "chicken_and_rice",
            "chicken_curry_rice",
            "salmon_rice_bowl",
            "cod_and_rice",
            "egg_fried_rice",
            "pork_rice_bowl",
            "beef_rice_bowl",
            "mushroom_risotto",
            "rice_pudding",
            "golden_rice_bowl"
    );

    @Test
    void allResourceJsonsParseCleanly() throws IOException {
        try (Stream<Path> paths = Files.walk(RESOURCES_ROOT)) {
            List<Path> jsonFiles = paths.filter(p -> p.toString().endsWith(".json")).toList();
            assertFalse(jsonFiles.isEmpty(), "Expected JSON resource files");

            for (Path file : jsonFiles) {
                String raw = Files.readString(file);
                assertDoesNotThrow(
                        () -> JsonParser.parseString(raw),
                        () -> "Invalid JSON in " + RESOURCES_ROOT.relativize(file)
                );
            }
        }
    }

    @Test
    void allExpectedItemsHaveDefinitionsModelsAndTranslations() throws IOException {
        JsonObject lang = JsonParser.parseString(Files.readString(ASSETS_ROOT.resolve("lang/en_us.json"))).getAsJsonObject();

        for (String itemId : EXPECTED_ITEMS) {
            Path itemDefPath = ASSETS_ROOT.resolve("items/" + itemId + ".json");
            assertTrue(Files.isRegularFile(itemDefPath), "Missing 26.3 item definition: " + itemDefPath);

            JsonObject itemDef = JsonParser.parseString(Files.readString(itemDefPath)).getAsJsonObject();
            String modelRef = itemDef.getAsJsonObject("model").get("model").getAsString();
            assertTrue(modelRef.startsWith("ricecraft:"), "Unexpected model namespace: " + modelRef);
            String modelRelPath = modelRef.substring("ricecraft:".length());
            assertTrue(
                    Files.isRegularFile(ASSETS_ROOT.resolve("models/" + modelRelPath + ".json")),
                    "Missing item model for " + itemId + ": " + modelRelPath
            );

            boolean hasItemKey = lang.has("item.ricecraft." + itemId);
            boolean hasBlockKey = lang.has("block.ricecraft." + itemId);
            assertTrue(hasItemKey || hasBlockKey, "Missing translation key for " + itemId);
        }
    }

    @Test
    void allReferencedModelsAndTexturesExist() throws IOException {
        Set<Path> checkedTextures = new HashSet<>();

        try (Stream<Path> blockstates = Files.list(ASSETS_ROOT.resolve("blockstates"))) {
            for (Path bsPath : blockstates.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject variants = JsonParser.parseString(Files.readString(bsPath))
                        .getAsJsonObject()
                        .getAsJsonObject("variants");
                assertNotNull(variants, "Missing variants in " + bsPath);
                for (var entry : variants.entrySet()) {
                    String model = entry.getValue().getAsJsonObject().get("model").getAsString();
                    assertTrue(model.startsWith("ricecraft:"));
                    String rel = model.substring("ricecraft:".length());
                    assertTrue(
                            Files.isRegularFile(ASSETS_ROOT.resolve("models/" + rel + ".json")),
                            "Missing block model " + rel + " referenced in " + bsPath.getFileName()
                    );
                }
            }
        }

        try (Stream<Path> models = Files.walk(ASSETS_ROOT.resolve("models"))) {
            for (Path modelPath : models.filter(p -> p.toString().endsWith(".json")).toList()) {
                JsonObject obj = JsonParser.parseString(Files.readString(modelPath)).getAsJsonObject();
                if (!obj.has("textures")) {
                    continue;
                }
                for (var tex : obj.getAsJsonObject("textures").entrySet()) {
                    String texId = tex.getValue().getAsString();
                    if (texId.startsWith("#")) {
                        continue;
                    }
                    assertTrue(texId.startsWith("ricecraft:"), "Unexpected texture id: " + texId);
                    Path pngPath = ASSETS_ROOT.resolve("textures/" + texId.substring("ricecraft:".length()) + ".png");
                    assertTrue(Files.isRegularFile(pngPath), "Missing PNG texture " + pngPath + " for " + modelPath.getFileName());
                    checkedTextures.add(pngPath);
                }
            }
        }

        assertFalse(checkedTextures.isEmpty());

        Path guiPath = ASSETS_ROOT.resolve("textures/gui/cooking_pot.png");
        assertTrue(Files.isRegularFile(guiPath), "Missing Cooking Pot GUI texture");
        BufferedImage guiImg = ImageIO.read(guiPath.toFile());
        assertNotNull(guiImg);
        assertEquals(256, guiImg.getWidth());
        assertEquals(256, guiImg.getHeight());
    }

    @Test
    void allCookingPotRecipesAreWellFormed() throws IOException {
        Path cookingDir = DATA_ROOT.resolve("ricecraft/recipe/cooking");
        try (Stream<Path> files = Files.list(cookingDir)) {
            List<Path> recipes = files.filter(p -> p.toString().endsWith(".json")).toList();
            assertTrue(recipes.size() >= 12, "Expected at least 12 cooking pot recipes");

            for (Path path : recipes) {
                JsonObject obj = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                assertEquals("ricecraft:cooking", obj.get("type").getAsString(), "Wrong type in " + path.getFileName());
                int ingredientCount = obj.getAsJsonArray("ingredients").size();
                assertTrue(ingredientCount >= 1 && ingredientCount <= CookingPotRecipe.MAX_INGREDIENTS);
                assertTrue(obj.get("water_cost").getAsInt() >= 0);
                assertTrue(obj.get("cookingtime").getAsInt() > 0);
                String resultId = obj.getAsJsonObject("result").get("id").getAsString();
                assertTrue(resultId.startsWith("ricecraft:"));
                String itemPath = resultId.substring("ricecraft:".length());
                assertTrue(EXPECTED_ITEMS.contains(itemPath), "Unknown result item in " + path.getFileName() + ": " + resultId);
            }
        }
    }

    @Test
    void cookingPotRecipeMatchesRespectsWaterContainerAndIngredients(MinecraftServer server) {
        CookingPotRecipe recipe = new CookingPotRecipe(
                "",
                List.of(Ingredient.of(Items.CHICKEN), Ingredient.of(ModItems.WHITE_RICE.get())),
                Optional.of(Ingredient.of(Items.BOWL)),
                new ItemStackTemplate(ModItems.CHICKEN_AND_RICE.get()),
                1,
                200,
                0.5F
        );

        List<ItemStack> validIngredients = List.of(
                new ItemStack(ModItems.WHITE_RICE.get()),
                new ItemStack(Items.CHICKEN),
                ItemStack.EMPTY,
                ItemStack.EMPTY
        );
        CookingPotRecipeInput validInput = new CookingPotRecipeInput(validIngredients, new ItemStack(Items.BOWL), 1);
        assertTrue(recipe.matches(validInput, null));
        assertEquals(ModItems.CHICKEN_AND_RICE.get(), recipe.assemble(validInput).getItem());

        // Insufficient water -> does not match
        CookingPotRecipeInput dryInput = new CookingPotRecipeInput(validIngredients, new ItemStack(Items.BOWL), 0);
        assertFalse(recipe.matches(dryInput, null));

        // Missing bowl -> does not match
        CookingPotRecipeInput noBowlInput = new CookingPotRecipeInput(validIngredients, ItemStack.EMPTY, 2);
        assertFalse(recipe.matches(noBowlInput, null));

        // Extra unmatched ingredient -> does not match
        List<ItemStack> extraIngredients = List.of(
                new ItemStack(ModItems.WHITE_RICE.get()),
                new ItemStack(Items.CHICKEN),
                new ItemStack(Items.CARROT),
                ItemStack.EMPTY
        );
        assertFalse(recipe.matches(new CookingPotRecipeInput(extraIngredients, new ItemStack(Items.BOWL), 2), null));

        // Verify datapack-loaded CookingPotRecipe lookup on the live RecipeManager!
        Optional<RecipeHolder<CookingPotRecipe>> chickenAndRice = server.getRecipeManager()
                .getRecipeFor(ModRecipes.COOKING_POT_TYPE.get(), validInput, null);
        assertTrue(chickenAndRice.isPresent(), "Expected datapack recipe ricecraft:cooking/chicken_and_rice to load and match");
        assertEquals(ModItems.CHICKEN_AND_RICE.get(), chickenAndRice.get().value().assemble(validInput).getItem());

        CookingPotRecipeInput salmonInput = new CookingPotRecipeInput(
                List.of(new ItemStack(ModItems.BROWN_RICE.get()), new ItemStack(Items.SALMON), new ItemStack(Items.DRIED_KELP), ItemStack.EMPTY),
                new ItemStack(Items.BOWL),
                1
        );
        Optional<RecipeHolder<CookingPotRecipe>> salmonBowl = server.getRecipeManager()
                .getRecipeFor(ModRecipes.COOKING_POT_TYPE.get(), salmonInput, null);
        assertTrue(salmonBowl.isPresent(), "Expected datapack recipe ricecraft:cooking/salmon_rice_bowl to match brown rice + salmon + dried kelp");
        assertEquals(ModItems.SALMON_RICE_BOWL.get(), salmonBowl.get().value().assemble(salmonInput).getItem());
    }

    @Test
    void mortarAndPestleConsumesDurabilityOnCraftingRemainder(MinecraftServer server) {
        MortarAndPestleItem mortar = ModItems.MORTAR_AND_PESTLE.get();
        ItemStack fresh = new ItemStack(mortar);
        assertEquals(0, fresh.getDamageValue());

        ItemStackTemplate afterOne = mortar.getCraftingRemainder(fresh);
        assertNotNull(afterOne);
        ItemStack afterOneStack = afterOne.create();
        assertEquals(1, afterOneStack.get(DataComponents.DAMAGE));

        ItemStack nearlyBroken = new ItemStack(mortar);
        nearlyBroken.setDamageValue(nearlyBroken.getMaxDamage() - 1);
        assertNull(mortar.getCraftingRemainder(nearlyBroken));
    }
}
