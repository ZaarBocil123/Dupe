package com.example.graygui;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class GrayGuiClient implements ClientModInitializer {
    private static final int X = 4, Y = 4, W = 120;

    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, sw, sh) -> {
            if (!(screen instanceof HandledScreen<?> handled)) return;
            ScreenHandler handler = handled.getScreenHandler();

            ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> {
                var font = client.textRenderer;
                c.drawTextWithShadow(font, "Gray GUI Utils", X, Y, 0xFFBBBBBB);
                c.drawTextWithShadow(font, "Sync ID: " + handler.syncId, X, Y + 108, 0xFFAAAAAA);
                c.drawTextWithShadow(font, "Revision: " + handler.getRevision(), X, Y + 119, 0xFFAAAAAA);
                c.drawTextWithShadow(font, "Slot: " + handler.slots.size(), X, Y + 130, 0xFFAAAAAA);
            });

            var buttons = Screens.getButtons(screen);
            buttons.add(new GrayButton(X, Y + 12, W, "Tutup GUI", handled::close));
            buttons.add(new GrayButton(X, Y + 32, W, "Copy judul (JSON)", () -> copy(client,
                    Text.Serialization.toJsonString(screen.getTitle(), client.world.getRegistryManager()))));
            buttons.add(new GrayButton(X, Y + 52, W, "Copy daftar item", () -> copy(client, items(handler))));

            TextFieldWidget chat = new TextFieldWidget(client.textRenderer, X, Y + 80, W, 18, Text.literal("Chat"));
            chat.setMaxLength(256);
            chat.setPlaceholder(Text.literal("Chat / command"));
            buttons.add(chat);

            // Cegah tombol inventory (E) menutup GUI saat mengetik
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scan, mods) -> {
                if (!chat.isFocused() || key == GLFW.GLFW_KEY_ESCAPE) return true;
                if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) send(client, chat);
                else chat.keyPressed(key, scan, mods);
                return false;
            });
            ScreenMouseEvents.allowMouseClick(screen).register((s, mx, my, button) -> {
                if (chat.isFocused() && !chat.isMouseOver(mx, my)) {
                    chat.setFocused(false);
                    s.setFocused(null);
                }
                return true;
            });
        });
    }

    private static void send(MinecraftClient client, TextFieldWidget chat) {
        String msg = chat.getText().trim();
        if (msg.isEmpty() || client.player == null) return;
        if (msg.startsWith("/")) client.player.networkHandler.sendChatCommand(msg.substring(1));
        else client.player.networkHandler.sendChatMessage(msg);
        chat.setText("");
    }

    private static String items(ScreenHandler handler) {
        StringBuilder out = new StringBuilder();
        for (Slot slot : handler.slots) {
            ItemStack stack = slot.getStack();
            if (stack.isEmpty()) continue;
            out.append(slot.id).append(": ").append(Registries.ITEM.getId(stack.getItem()))
               .append(" x").append(stack.getCount()).append('\n');
        }
        return out.toString();
    }

    private static void copy(MinecraftClient client, String text) {
        client.keyboard.setClipboard(text);
        if (client.player != null) client.player.sendMessage(Text.literal("Disalin ke clipboard"), false);
    }
}
