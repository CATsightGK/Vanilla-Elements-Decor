package com.java.c2h.client;

import com.java.c2h.VsDecoMod;
import com.java.c2h.menu.ConversionTableMenu;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ConversionTableScreen extends AbstractContainerScreen<ConversionTableMenu> {
    public static final ResourceLocation TEXTURE = new ResourceLocation(VsDecoMod.MODID, "textures/gui/conversion_table.png");
    public static final int WIDTH = 176;
    public static final int HEIGHT = 166;
    public static final int TOP_PANEL_HEIGHT = 74;
    private static final ResourceLocation ARROW_ANIMATION = new ResourceLocation(VsDecoMod.MODID, "textures/gui/conversion_table_arrow.png");
    private boolean gearActive;
    private boolean buttonDown;
    private int animationTicks;
    private int arrowFrame = 23;

    public ConversionTableScreen(ConversionTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = WIDTH;
        imageHeight = HEIGHT;
    }

    @Override
    protected void init() {
        super.init();
        titleLabelX = 8;
        titleLabelY = 5;
        inventoryLabelX = 8;
        inventoryLabelY = 75;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        gearActive = menu.isActive();
        if (!gearActive) {
            return;
        }
        if (++animationTicks >= 2) {
            animationTicks = 0;
            arrowFrame = (arrowFrame + 1) % 46;
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        graphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        drawArrow(graphics, leftPos, topPos, arrowFrame);
        if (buttonDown) {
            graphics.fill(leftPos + 78, topPos + 46, leftPos + 98, topPos + 66, 0x60000000);
        }
    }

    public static void drawArrow(GuiGraphics graphics, int x, int y, int frame) {
        graphics.blit(ARROW_ANIMATION, x + 68, y + 28, frame * 46, 0, 46, 16, 2116, 16);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int titleWidth = ConversionTableMenu.BLUEPRINT_X - titleLabelX - 4;
        float scale = Math.min(1.0F, (float) titleWidth / Math.max(1, font.width(title)));
        graphics.pose().pushPose();
        graphics.pose().translate(titleLabelX, titleLabelY, 0);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, title, 0, 0, 0x382314, false);
        graphics.pose().popPose();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isGearButton(mouseX, mouseY)) {
            if (minecraft != null && minecraft.gameMode != null) {
                buttonDown = true;
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
                animationTicks = 0;
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            buttonDown = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean isGearButton(double mouseX, double mouseY) {
        return mouseX >= leftPos + 78 && mouseX < leftPos + 98
                && mouseY >= topPos + 46 && mouseY < topPos + 66;
    }
}





