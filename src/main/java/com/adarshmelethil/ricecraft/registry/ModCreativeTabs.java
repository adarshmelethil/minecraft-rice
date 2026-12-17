package com.adarshmelethil.ricecraft.registry;

import com.adarshmelethil.ricecraft.RiceCraftMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTabs {
    private ModCreativeTabs() {}

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RiceCraftMod.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RICECRAFT_TAB =
            CREATIVE_TABS.register("ricecraft_tab", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ricecraft"))
                    .icon(() -> new ItemStack(ModItems.CHICKEN_AND_RICE.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.PADDY_RICE.get());
                        output.accept(ModItems.WILD_RICE.get());
                        output.accept(ModItems.RICE_PANICLE.get());
                        output.accept(ModItems.BROWN_RICE.get());
                        output.accept(ModItems.WHITE_RICE.get());
                        output.accept(ModItems.RICE_HUSK.get());
                        output.accept(ModItems.RICE_STRAW.get());
                        output.accept(ModItems.RICE_STRAW_BALE.get());
                        output.accept(ModItems.RICE_BAG.get());
                        output.accept(ModItems.MORTAR_AND_PESTLE.get());
                        output.accept(ModItems.COOKING_POT.get());

                        output.accept(ModItems.COOKED_WHITE_RICE.get());
                        output.accept(ModItems.COOKED_BROWN_RICE.get());
                        output.accept(ModItems.RICE_PORRIDGE.get());
                        output.accept(ModItems.ONIGIRI.get());
                        output.accept(ModItems.GRILLED_ONIGIRI.get());
                        output.accept(ModItems.SALMON_ONIGIRI.get());
                        output.accept(ModItems.SUSHI_ROLL.get());

                        output.accept(ModItems.CHICKEN_AND_RICE.get());
                        output.accept(ModItems.CHICKEN_CURRY_RICE.get());
                        output.accept(ModItems.SALMON_RICE_BOWL.get());
                        output.accept(ModItems.COD_AND_RICE.get());
                        output.accept(ModItems.EGG_FRIED_RICE.get());
                        output.accept(ModItems.PORK_RICE_BOWL.get());
                        output.accept(ModItems.BEEF_RICE_BOWL.get());
                        output.accept(ModItems.MUSHROOM_RISOTTO.get());
                        output.accept(ModItems.RICE_PUDDING.get());
                        output.accept(ModItems.GOLDEN_RICE_BOWL.get());
                    })
                    .build());
}
