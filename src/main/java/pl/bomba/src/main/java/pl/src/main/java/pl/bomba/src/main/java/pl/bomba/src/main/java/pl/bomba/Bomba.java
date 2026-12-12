package pl.bomba;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import org.lwjgl.glfw.GLFW;

import java.util.Comparator;
import java.util.List;

public class Bomba implements ClientModInitializer {
    public static boolean list = true, distance = true, health = true;

    @Override
    public void onInitializeClient() {
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Bomba menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.misc"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new MenuScreen());
        });

        HudRenderCallback.EVENT.register((g, delta) -> drawList(g));
    }

    private static void drawList(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!list || mc.level == null || mc.player == null) return;

        List<AbstractClientPlayer> players = mc.level.players().stream()
                .filter(p -> p != mc.player && !p.isInvisible() && !p.isSpectator())
                .sorted(Comparator.comparingDouble((AbstractClientPlayer p) -> p.distanceTo(mc.player)))
                .limit(8).toList();

        int w = 170, h = 24 + Math.max(1, players.size()) * 14;
        Ui.round(g, 8, 8, w, h, 8, 0xD01C1C1E);
        g.drawString(mc.font, "Gracze w pobliżu", 16, 15, 0xFF0A84FF, false);

        int y = 30;
        if (players.isEmpty()) g.drawString(mc.font, "Nikogo nie ma", 16, y, 0xFF8E8E93, false);
        for (AbstractClientPlayer p : players) {
            g.drawString(mc.font, p.getName().getString(), 16, y, 0xFFFFFFFF, false);
            String info = (health ? (int) Math.ceil(p.getHealth()) + "❤ " : "")
                    + (distance ? (int) p.distanceTo(mc.player) + "m" : "");
            g.drawString(mc.font, info, 8 + w - 8 - mc.font.width(info), y, 0xFF8E8E93, false);
            y += 14;
        }
    }
}
