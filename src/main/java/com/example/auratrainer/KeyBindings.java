package com.example.auratrainer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

public class KeyBindings {
    private static final String CATEGORY = "Aura Trainer";
    private static final KeyBinding TOGGLE = new KeyBinding("Toggle training mode", Keyboard.KEY_R, CATEGORY);
    private static final KeyBinding SETTINGS = new KeyBinding("Open settings", Keyboard.KEY_RSHIFT, CATEGORY);

    private final AuraTrainer trainer;

    public KeyBindings(AuraTrainer trainer) {
        this.trainer = trainer;
    }

    public static void register() {
        ClientRegistry.registerKeyBinding(TOGGLE);
        ClientRegistry.registerKeyBinding(SETTINGS);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        handleKeys();
    }

    /** Нужно, если клавишу переназначили на кнопку мыши */
    @SubscribeEvent
    public void onMouseInput(InputEvent.MouseInputEvent event) {
        handleKeys();
    }

    private void handleKeys() {
        if (TOGGLE.isPressed()) {
            trainer.toggle();
        }
        if (SETTINGS.isPressed()) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.currentScreen == null) {
                mc.displayGuiScreen(new GuiKillAuraSettings());
            }
        }
    }
}
