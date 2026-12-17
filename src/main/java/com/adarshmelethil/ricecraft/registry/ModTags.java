package com.adarshmelethil.ricecraft.registry;

import com.adarshmelethil.ricecraft.RiceCraftMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    private ModTags() {}

    public static final class Blocks {
        private Blocks() {}

        public static final TagKey<Block> HEAT_SOURCES = tag("heat_sources");

        private static TagKey<Block> tag(String name) {
            return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(RiceCraftMod.MOD_ID, name));
        }
    }

    public static final class Items {
        private Items() {}

        public static final TagKey<Item> RAW_RICE = tag("raw_rice");
        public static final TagKey<Item> COOKED_RICE = tag("cooked_rice");

        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(RiceCraftMod.MOD_ID, name));
        }
    }
}
