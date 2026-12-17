package com.adarshmelethil.ricecraft.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

/**
 * Unhulled rice grain (seed) that can be planted in shallow flooded mud/farmland paddies
 * or on dry farmland, and milled with a mortar and pestle into edible brown rice.
 */
public class PaddyRiceItem extends BlockItem {
    public PaddyRiceItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> builder,
            TooltipFlag tooltipFlag
    ) {
        builder.accept(Component.translatable("tooltip.ricecraft.paddy_rice").withStyle(ChatFormatting.GRAY));
    }
}
