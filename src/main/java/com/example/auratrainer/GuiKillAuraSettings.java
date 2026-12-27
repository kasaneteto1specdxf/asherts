package com.example.auratrainer;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class GuiKillAuraSettings extends GuiScreen {
    private static final int ID_HUD = 100;
    private static final int ID_RESET = 101;
    private static final int ID_FRIENDS = 102;
    private static final int ID_DONE = 103;
    private static final int ID_CPS_MODE = 104;

    private int top;

    @Override
    public void initGui() {
        buttonList.clear();
        int left = width / 2 - 155;
        top = Math.max(30, height / 2 - 75);
        for (int i = 0; i < AuraConfig.OPTIONS.length; i++) {
            buttonList.add(new AuraSlider(i, left + (i % 2) * 160, top + (i / 2) * 24, 150, AuraConfig.OPTIONS[i]));
        }
        int row = top + 100;
        buttonList.add(new GuiButton(ID_HUD, left, row, 150, 20, "Show HUD: " + (AuraConfig.showHud ? "ON" : "OFF")));
        buttonList.add(new GuiButton(ID_RESET, left + 160, row, 150, 20, "Reset to defaults"));
        buttonList.add(new GuiButton(ID_FRIENDS, left, row + 24, 150, 20, "Friends..."));
        buttonList.add(new GuiButton(ID_DONE, left + 160, row + 24, 150, 20, "Done"));
        buttonList.add(new GuiButton(ID_CPS_MODE, left, row + 48, 310, 20,
                "CPS mode: " + (AuraConfig.inconsistentCps ? "Inconsistent" : "Stable")));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == ID_HUD) {
            AuraConfig.showHud = !AuraConfig.showHud;
            button.displayString = "Show HUD: " + (AuraConfig.showHud ? "ON" : "OFF");
        } else if (button.id == ID_RESET) {
            AuraConfig.resetToDefaults();
            initGui();
        } else if (button.id == ID_FRIENDS) {
            mc.displayGuiScreen(new GuiFriendsScreen(this));
        } else if (button.id == ID_CPS_MODE) {
            AuraConfig.inconsistentCps = !AuraConfig.inconsistentCps;
            button.displayString = "CPS mode: " + (AuraConfig.inconsistentCps ? "Inconsistent" : "Stable");
            AuraConfig.save();
        } else if (button.id == ID_DONE) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Aura Trainer", width / 2, top - 18, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void onGuiClosed() {
        AuraConfig.save();
    }
}
