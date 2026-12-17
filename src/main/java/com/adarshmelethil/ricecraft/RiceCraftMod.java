package com.adarshmelethil.ricecraft;

import com.adarshmelethil.ricecraft.registry.ModBlockEntities;
import com.adarshmelethil.ricecraft.registry.ModBlocks;
import com.adarshmelethil.ricecraft.registry.ModCreativeTabs;
import com.adarshmelethil.ricecraft.registry.ModItems;
import com.adarshmelethil.ricecraft.registry.ModMenuTypes;
import com.adarshmelethil.ricecraft.registry.ModRecipes;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(RiceCraftMod.MOD_ID)
public class RiceCraftMod {
    public static final String MOD_ID = "ricecraft";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RiceCraftMod(IEventBus modEventBus) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModMenuTypes.MENUS.register(modEventBus);
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModRecipes.TYPES.register(modEventBus);
        ModCreativeTabs.CREATIVE_TABS.register(modEventBus);
        LOGGER.info("RiceCraft initialized for Minecraft 26.3 / NeoForge 26.3.0.119");
    }
}
