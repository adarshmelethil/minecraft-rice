package com.adarshmelethil.ricecraft.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

/**
 * Stone mortar and wooden pestle used in crafting to hull paddy rice into brown rice
 * (producing rice husk) and polish brown rice into white rice.
 */
public class MortarAndPestleItem extends Item {
    public MortarAndPestleItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) {
        int currentDamage = instance.getOrDefault(DataComponents.DAMAGE, 0);
        int maxDamage = instance.getOrDefault(DataComponents.MAX_DAMAGE, 64);
        int nextDamage = currentDamage + 1;
        if (nextDamage >= maxDamage) {
            return null;
        }

        if (instance instanceof ItemStack stack) {
            ItemStack damaged = stack.copy();
            damaged.setDamageValue(nextDamage);
            return ItemStackTemplate.fromNonEmptyStack(damaged);
        }

        DataComponentPatch patch = DataComponentPatch.builder()
                .set(DataComponents.DAMAGE, nextDamage)
                .build();
        return new ItemStackTemplate(this, 1, patch);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> builder,
            TooltipFlag tooltipFlag
    ) {
        builder.accept(Component.translatable("tooltip.ricecraft.mortar_and_pestle").withStyle(ChatFormatting.GRAY));
    }
}
