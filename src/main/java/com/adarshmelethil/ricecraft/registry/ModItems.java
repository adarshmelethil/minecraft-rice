package com.adarshmelethil.ricecraft.registry;

import com.adarshmelethil.ricecraft.RiceCraftMod;
import com.adarshmelethil.ricecraft.item.MortarAndPestleItem;
import com.adarshmelethil.ricecraft.item.PaddyRiceItem;
import com.adarshmelethil.ricecraft.item.RiceFoodItem;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RiceCraftMod.MOD_ID);

    // -------------------------------------------------------------------------
    // Farming, Harvest, & Processing Items
    // -------------------------------------------------------------------------

    public static final DeferredItem<PaddyRiceItem> PADDY_RICE = ITEMS.registerItem(
            "paddy_rice",
            props -> new PaddyRiceItem(ModBlocks.RICE_CROP.get(), props),
            () -> new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
    );

    public static final DeferredItem<Item> RICE_PANICLE = ITEMS.registerSimpleItem(
            "rice_panicle",
            () -> new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
    );

    public static final DeferredItem<Item> BROWN_RICE = ITEMS.registerSimpleItem(
            "brown_rice",
            () -> new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
    );

    public static final DeferredItem<Item> WHITE_RICE = ITEMS.registerSimpleItem(
            "white_rice",
            () -> new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_LOW)
    );

    public static final DeferredItem<Item> RICE_HUSK = ITEMS.registerSimpleItem(
            "rice_husk",
            () -> new Item.Properties()
                    .compostable(ContextIntProviders.COMPOSTABLE_LOW)
                    .cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS)
    );

    public static final DeferredItem<Item> RICE_STRAW = ITEMS.registerSimpleItem(
            "rice_straw",
            () -> new Item.Properties()
                    .compostable(ContextIntProviders.COMPOSTABLE_LOW_MEDIUM)
                    .cookingFuel(ContextIntProviders.COOKING_TIME_DRY_PLANTS)
    );

    public static final DeferredItem<MortarAndPestleItem> MORTAR_AND_PESTLE = ITEMS.registerItem(
            "mortar_and_pestle",
            MortarAndPestleItem::new,
            () -> new Item.Properties().durability(64)
    );

    // -------------------------------------------------------------------------
    // Block Items
    // -------------------------------------------------------------------------

    public static final DeferredItem<BlockItem> WILD_RICE = ITEMS.registerSimpleBlockItem(
            ModBlocks.WILD_RICE,
            () -> new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM)
    );

    public static final DeferredItem<BlockItem> COOKING_POT = ITEMS.registerItem(
            "cooking_pot",
            props -> new BlockItem(ModBlocks.COOKING_POT.get(), props) {
                @Override
                public void appendHoverText(
                        ItemStack stack,
                        Item.TooltipContext context,
                        TooltipDisplay display,
                        Consumer<Component> builder,
                        TooltipFlag tooltipFlag
                ) {
                    builder.accept(Component.translatable("tooltip.ricecraft.cooking_pot").withStyle(ChatFormatting.GRAY));
                }
            },
            () -> new Item.Properties().useBlockDescriptionPrefix()
    );

    public static final DeferredItem<BlockItem> RICE_STRAW_BALE = ITEMS.registerSimpleBlockItem(
            ModBlocks.RICE_STRAW_BALE,
            () -> new Item.Properties()
                    .compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)
                    .cookingFuel(ContextIntProviders.COOKING_TIME_DRIED_KELP_BLOCK)
    );

    public static final DeferredItem<BlockItem> RICE_BAG = ITEMS.registerSimpleBlockItem(
            ModBlocks.RICE_BAG,
            () -> new Item.Properties().compostable(ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH)
    );

    // -------------------------------------------------------------------------
    // Plain Cooked Rice & Hand-Formed Rice Foods
    // -------------------------------------------------------------------------

    public static final DeferredItem<Item> COOKED_WHITE_RICE = ITEMS.registerSimpleItem(
            "cooked_white_rice",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build())
                    .usingConvertsTo(Items.BOWL)
                    .craftRemainder(Items.BOWL)
    );

    public static final DeferredItem<Item> COOKED_BROWN_RICE = ITEMS.registerSimpleItem(
            "cooked_brown_rice",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).build())
                    .usingConvertsTo(Items.BOWL)
                    .craftRemainder(Items.BOWL)
    );

    public static final DeferredItem<RiceFoodItem> RICE_PORRIDGE = ITEMS.registerItem(
            "rice_porridge",
            props -> new RiceFoodItem(props, "tooltip.ricecraft.rice_porridge"),
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(
                            new FoodProperties.Builder().nutrition(5).saturationModifier(0.7F).build(),
                            Consumables.defaultFood()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0)))
                                    .build()
                    )
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<Item> ONIGIRI = ITEMS.registerSimpleItem(
            "onigiri",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(
                            new FoodProperties.Builder().nutrition(6).saturationModifier(0.65F).build(),
                            fastFood(1.1F)
                    )
    );

    public static final DeferredItem<Item> GRILLED_ONIGIRI = ITEMS.registerSimpleItem(
            "grilled_onigiri",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(
                            new FoodProperties.Builder().nutrition(8).saturationModifier(0.85F).build(),
                            fastFood(1.2F)
                    )
    );

    public static final DeferredItem<Item> SALMON_ONIGIRI = ITEMS.registerSimpleItem(
            "salmon_onigiri",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(
                            new FoodProperties.Builder().nutrition(8).saturationModifier(0.8F).build(),
                            fastFood(1.1F)
                    )
    );

    public static final DeferredItem<Item> SUSHI_ROLL = ITEMS.registerSimpleItem(
            "sushi_roll",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(
                            new FoodProperties.Builder().nutrition(5).saturationModifier(0.7F).build(),
                            fastFood(0.8F)
                    )
    );

    // -------------------------------------------------------------------------
    // Composite Meals Cooked With Chicken, Fish, Meat, Eggs & More
    // -------------------------------------------------------------------------

    public static final DeferredItem<Item> CHICKEN_AND_RICE = ITEMS.registerSimpleItem(
            "chicken_and_rice",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.85F).build())
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<RiceFoodItem> CHICKEN_CURRY_RICE = ITEMS.registerItem(
            "chicken_curry_rice",
            props -> new RiceFoodItem(props, "tooltip.ricecraft.chicken_curry_rice"),
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(
                            new FoodProperties.Builder().nutrition(13).saturationModifier(0.95F).build(),
                            Consumables.defaultFood()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0)))
                                    .build()
                    )
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<Item> SALMON_RICE_BOWL = ITEMS.registerSimpleItem(
            "salmon_rice_bowl",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(11).saturationModifier(0.85F).build())
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<Item> COD_AND_RICE = ITEMS.registerSimpleItem(
            "cod_and_rice",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8F).build())
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<Item> EGG_FRIED_RICE = ITEMS.registerSimpleItem(
            "egg_fried_rice",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8F).build())
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<Item> PORK_RICE_BOWL = ITEMS.registerSimpleItem(
            "pork_rice_bowl",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(12).saturationModifier(0.9F).build())
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<Item> BEEF_RICE_BOWL = ITEMS.registerSimpleItem(
            "beef_rice_bowl",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(12).saturationModifier(0.9F).build())
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<Item> MUSHROOM_RISOTTO = ITEMS.registerSimpleItem(
            "mushroom_risotto",
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(new FoodProperties.Builder().nutrition(11).saturationModifier(0.9F).build())
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<RiceFoodItem> RICE_PUDDING = ITEMS.registerItem(
            "rice_pudding",
            props -> new RiceFoodItem(props, "tooltip.ricecraft.rice_pudding"),
            () -> new Item.Properties()
                    .stacksTo(16)
                    .food(
                            new FoodProperties.Builder().nutrition(8).saturationModifier(0.75F).build(),
                            Consumables.defaultFood()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.SPEED, 200, 0)))
                                    .build()
                    )
                    .usingConvertsTo(Items.BOWL)
    );

    public static final DeferredItem<RiceFoodItem> GOLDEN_RICE_BOWL = ITEMS.registerItem(
            "golden_rice_bowl",
            props -> new RiceFoodItem(props, "tooltip.ricecraft.golden_rice_bowl"),
            () -> new Item.Properties()
                    .stacksTo(16)
                    .rarity(Rarity.RARE)
                    .food(
                            new FoodProperties.Builder().nutrition(14).saturationModifier(1.0F).alwaysEdible().build(),
                            Consumables.defaultFood()
                                    .onConsume(new ApplyStatusEffectsConsumeEffect(List.of(
                                            new MobEffectInstance(MobEffects.REGENERATION, 160, 0),
                                            new MobEffectInstance(MobEffects.ABSORPTION, 600, 0)
                                    )))
                                    .build()
                    )
                    .usingConvertsTo(Items.BOWL)
    );

    private static Consumable fastFood(float seconds) {
        return Consumables.defaultFood().consumeSeconds(seconds).build();
    }
}
