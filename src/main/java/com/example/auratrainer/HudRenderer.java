package com.example.auratrainer;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class HudRenderer {
    private final AuraTrainer trainer;

    public HudRenderer(AuraTrainer trainer) {
        this.trainer = trainer;
    }

    @SubscribeEvent
    public void onRenderText(RenderGameOverlayEvent.Text event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!AuraConfig.showHud || mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        EntityLivingBase target = trainer.getTarget();
        String[] lines = {
                "Aura Trainer: " + (AuraConfig.enabled ? "ON" : "OFF"),
                "Target: " + (target == null ? "none" : target.getName()),
                "Range: " + AuraConfig.RANGE.format(),
                "CPS: " + AuraConfig.CPS.format(),
                "Friends: " + FriendManager.getFriends().size()
        };
        for (int i = 0; i < lines.length; i++) {
            mc.fontRendererObj.drawStringWithShadow(lines[i], 2, 2 + i * 10, 0xFFFFFF);
        }
    }
}
