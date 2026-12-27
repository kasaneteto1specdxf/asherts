package com.example.auratrainer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

public class AuraSlider extends GuiButton {
    private final AuraConfig.Option option;
    private boolean dragging;

    public AuraSlider(int id, int x, int y, int width, AuraConfig.Option option) {
        super(id, x, y, width, 20, "");
        this.option = option;
        refresh();
    }

    private void refresh() {
        displayString = option.getLabel() + ": " + option.format();
    }

    private void updateFromMouse(int mouseX) {
        float fraction = (mouseX - (xPosition + 4)) / (float) (width - 8);
        option.setFraction(Math.max(0.0F, Math.min(1.0F, fraction)));
        refresh();
    }

    @Override
    protected int getHoverState(boolean mouseOver) {
        return 0; // тёмный фон дорожки
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (!super.mousePressed(mc, mouseX, mouseY)) {
            return false;
        }
        dragging = true;
        updateFromMouse(mouseX);
        return true;
    }

    /** Вызывается из drawButton каждый кадр */
    @Override
    protected void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
        if (!visible) {
            return;
        }
        if (dragging) {
            updateFromMouse(mouseX);
        }
        int knobX = xPosition + (int) (option.getFraction() * (width - 8));
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(knobX, yPosition, 0, 66, 4, 20);
        drawTexturedModalRect(knobX + 4, yPosition, 196, 66, 4, 20);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY) {
        dragging = false;
    }
}
