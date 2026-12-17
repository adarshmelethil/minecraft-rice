package com.adarshmelethil.ricecraft;

import com.adarshmelethil.ricecraft.client.gui.CookingPotScreen;
import com.adarshmelethil.ricecraft.registry.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = RiceCraftMod.MOD_ID, value = Dist.CLIENT)
public final class RiceCraftClient {
    private RiceCraftClient() {}

    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.COOKING_POT.get(), CookingPotScreen::new);
    }
}
