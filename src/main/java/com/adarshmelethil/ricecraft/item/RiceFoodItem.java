package com.adarshmelethil.ricecraft.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

public class RiceFoodItem extends Item {
    private final @Nullable String tooltipKey;

    public RiceFoodItem(Item.Properties properties, @Nullable String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> builder,
            TooltipFlag tooltipFlag
    ) {
        if (this.tooltipKey != null) {
            builder.accept(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }
}
