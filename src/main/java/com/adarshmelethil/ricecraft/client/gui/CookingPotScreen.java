package com.adarshmelethil.ricecraft.client.gui;

import com.adarshmelethil.ricecraft.RiceCraftMod;
import com.adarshmelethil.ricecraft.block.entity.CookingPotBlockEntity;
import com.adarshmelethil.ricecraft.menu.CookingPotMenu;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client screen for the Cooking Pot, displaying the 2x2 ingredient grid, bowl slot,
 * output slot, 3-level water gauge, heat status flame, and simmering progress arrow.
 */
public class CookingPotScreen extends AbstractContainerScreen<CookingPotMenu> {
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(RiceCraftMod.MOD_ID, "textures/gui/cooking_pot.png");

    private static final int WATER_X = 16;
    private static final int WATER_Y = 19;
    private static final int WATER_W = 10;
    private static final int WATER_H = 36;

    private static final int FLAME_X = 87;
    private static final int FLAME_Y = 57;
    private static final int FLAME_SIZE = 14;

    private static final int ARROW_X = 83;
    private static final int ARROW_Y = 31;
    private static final int ARROW_W = 24;
    private static final int ARROW_H = 17;

    public CookingPotScreen(CookingPotMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 166);
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = this.leftPos;
        int y = this.topPos;

        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);

        int water = this.menu.getWaterLevel();
        if (water > 0) {
            int fillH = water * (WATER_H / CookingPotBlockEntity.MAX_WATER_LEVEL);
            int yOffset = WATER_H - fillH;
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    x + WATER_X,
                    y + WATER_Y + yOffset,
                    176.0F,
                    14.0F + yOffset,
                    WATER_W,
                    fillH,
                    256,
                    256
            );
        }

        if (this.menu.isHeated()) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    x + FLAME_X,
                    y + FLAME_Y,
                    176.0F,
                    0.0F,
                    FLAME_SIZE,
                    FLAME_SIZE,
                    256,
                    256
            );
        }

        int progress = this.menu.getCookProgressScaled(ARROW_W);
        if (progress > 0) {
            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    TEXTURE,
                    x + ARROW_X,
                    y + ARROW_Y,
                    176.0F,
                    50.0F,
                    progress,
                    ARROW_H,
                    256,
                    256
            );
        }
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        if (!this.menu.getCarried().isEmpty()) {
            return;
        }

        if (this.isHovering(WATER_X, WATER_Y, WATER_W, WATER_H, mouseX, mouseY)) {
            int water = this.menu.getWaterLevel();
            graphics.setTooltipForNextFrame(
                    this.font,
                    List.of(
                            Component.translatable("tooltip.ricecraft.cooking_pot.water", water, CookingPotBlockEntity.MAX_WATER_LEVEL)
                                    .withStyle(ChatFormatting.AQUA),
                            Component.translatable("tooltip.ricecraft.cooking_pot.water_hint")
                                    .withStyle(ChatFormatting.GRAY)
                    ),
                    Optional.empty(),
                    mouseX,
                    mouseY
            );
        } else if (this.isHovering(FLAME_X, FLAME_Y, FLAME_SIZE, FLAME_SIZE, mouseX, mouseY)) {
            Component heatText = this.menu.isHeated()
                    ? Component.translatable("tooltip.ricecraft.cooking_pot.heated").withStyle(ChatFormatting.GOLD)
                    : Component.translatable("tooltip.ricecraft.cooking_pot.unheated").withStyle(ChatFormatting.GRAY);
            graphics.setTooltipForNextFrame(this.font, List.of(heatText), Optional.empty(), mouseX, mouseY);
        }
    }
}
