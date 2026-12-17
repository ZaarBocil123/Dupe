package com.example.graygui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.text.Text;

public class GrayButton extends PressableWidget {
    private final Runnable action;

    public GrayButton(int x, int y, int w, String label, Runnable action) {
        super(x, y, w, 18, Text.literal(label));
        this.action = action;
    }

    @Override
    public void onPress() { action.run(); }

    @Override
    protected void renderWidget(DrawContext c, int mouseX, int mouseY, float delta) {
        int bg = isSelected() ? 0xFF6B6B6B : 0xFF3A3A3A;
        c.fill(getX(), getY(), getX() + width, getY() + height, bg);
        c.drawBorder(getX(), getY(), width, height, 0xFF9A9A9A);
        c.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer,
                getMessage(), getX() + width / 2, getY() + 5, 0xFFEEEEEE);
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        appendDefaultNarrations(builder);
    }
}
