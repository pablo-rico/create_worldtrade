package org.papiricoh.create_worldtrade.station.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Minimal terminal screen: shows the account balance and a slot to deposit credits.
 * (A richer route map / faction market tab is a planned follow-up.)
 */
public class TradeTerminalScreen extends AbstractContainerScreen<TradeTerminalMenu> {
    private static final int PANEL = 0xFF2B2B33;
    private static final int BORDER = 0xFF55555F;

    public TradeTerminalScreen(TradeTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, BORDER);
        graphics.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, PANEL);
        // Deposit slot frame (slot at 80,35).
        graphics.fill(x + 79, y + 34, x + 79 + 18, y + 34 + 18, BORDER);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, 0xFFFFFF, false);
        Component balance = Component.translatable("gui.create_worldtrade.balance", menu.getBalance());
        graphics.drawString(font, balance, titleLabelX, titleLabelY + 12, 0xFFD54A, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
