package com.example.auratrainer;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class GuiFriendsScreen extends GuiScreen {
    private static final int ID_ADD = 0;
    private static final int ID_BACK = 1;
    private static final int ID_PREVIOUS = 2;
    private static final int ID_NEXT = 3;
    private static final int ID_REMOVE = 10;
    private static final int LIST_TOP = 58;
    private static final int ROW = 22;

    private final GuiScreen parent;
    private final List<String> shown = new ArrayList<String>();
    private GuiTextField nameField;
    private String typed = "";
    private int page;

    public GuiFriendsScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        nameField = new GuiTextField(0, fontRendererObj, width / 2 - 130, 30, 196, 20);
        nameField.setMaxStringLength(32);
        nameField.setText(typed); // текст не теряется при изменении размера окна
        nameField.setFocused(true);
        rebuild();
    }

    private void rebuild() {
        buttonList.clear();
        shown.clear();
        buttonList.add(new GuiButton(ID_ADD, width / 2 + 72, 30, 58, 20, "Add"));
        buttonList.add(new GuiButton(ID_BACK, width / 2 - 50, height - 28, 100, 20, "Back"));

        List<String> friends = new ArrayList<String>(FriendManager.getFriends());
        int perPage = Math.max(1, (height - 92) / ROW);
        int lastPage = Math.max(0, (friends.size() - 1) / perPage);
        page = Math.max(0, Math.min(page, lastPage));

        GuiButton previous = new GuiButton(ID_PREVIOUS, width / 2 - 76, height - 28, 20, 20, "<");
        GuiButton next = new GuiButton(ID_NEXT, width / 2 + 56, height - 28, 20, 20, ">");
        previous.enabled = page > 0;
        next.enabled = page < lastPage;
        buttonList.add(previous);
        buttonList.add(next);

        for (int i = page * perPage; i < Math.min(friends.size(), (page + 1) * perPage); i++) {
            int y = LIST_TOP + shown.size() * ROW;
            buttonList.add(new GuiButton(ID_REMOVE + shown.size(), width / 2 + 72, y, 58, 20, "Remove"));
            shown.add(friends.get(i));
        }
    }

    private void addTypedName() {
        if (FriendManager.add(nameField.getText())) {
            typed = "";
            nameField.setText("");
            rebuild();
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == ID_ADD) {
            addTypedName();
        } else if (button.id == ID_BACK) {
            mc.displayGuiScreen(parent);
        } else if (button.id == ID_PREVIOUS) {
            page--;
            rebuild();
        } else if (button.id == ID_NEXT) {
            page++;
            rebuild();
        } else if (button.id >= ID_REMOVE && button.id - ID_REMOVE < shown.size()) {
            FriendManager.remove(shown.get(button.id - ID_REMOVE));
            rebuild();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
        } else if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
            addTypedName();
        } else if (nameField.textboxKeyTyped(typedChar, keyCode)) {
            typed = nameField.getText();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        nameField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void updateScreen() {
        nameField.updateCursorCounter();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Friends", width / 2, 12, 0xFFFFFF);
        nameField.drawTextBox();
        for (int i = 0; i < shown.size(); i++) {
            drawString(fontRendererObj, shown.get(i), width / 2 - 130, LIST_TOP + i * ROW + 6, 0xFFFFFF);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }
}
