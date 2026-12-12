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

import java.util.List;

public class Bomba implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyMapping open = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Bomba menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "key.categories.misc"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (open.consumeClick()) mc.setScreen(new MenuScreen());
        });

        HudRenderCallback.EVENT.register((g, delta) -> drawList(g));
    }

    private static void drawList(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (!Config.show || mc.level == null || mc.player == null) return;

        List<String> names = Config.players;
        int rows = Math.max(1, names.size());
        String[] label = new String[rows];
        String[] info = new String[rows];
        boolean[] here = new boolean[rows];

        if (names.isEmpty()) {
            label[0] = "Dodaj graczy w menu";
            info[0] = "";
        }
        for (int i = 0; i < names.size(); i++) {
            label[i] = names.get(i);
            AbstractClientPlayer found = null;
            for (AbstractClientPlayer p : mc.level.players()) {
                if (p.getName().getString().equalsIgnoreCase(names.get(i))) {
                    found = p;
                    break;
                }
            }
            if (found == null) {
                info[i] = "poza zasięgiem";
            } else {
                here[i] = true;
                String s = "";
                if (Config.health) s += (int) Math.ceil(found.getHealth()) + " HP  ";
                if (Config.distance) s += (int) found.distanceTo(mc.player) + "m";
                s = s.trim();
                info[i] = s.isEmpty() ? "w zasięgu" : s;
            }
        }

        int w = 110;
        for (int i = 0; i < rows; i++) {
            int rw = mc.font.width(label[i]) + (info[i].isEmpty() ? 0 : 14 + mc.font.width(info[i])) + 16;
            w = Math.max(w, rw);
        }
        int h = 22 + rows * 14 + 6;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int x = (Config.corner == 0 || Config.corner == 2) ? 8 : sw - w - 8;
        int y = (Config.corner == 0 || Config.corner == 1) ? 8 : sh - h - 8;

        Ui.round(g, x, y, w, h, 8, (Config.opacity << 24) | Config.panel);
        g.drawString(mc.font, "Gracze", x + 8, y + 7, 0xFF000000 | Config.accent, false);

        int ty = y + 22;
        for (int i = 0; i < rows; i++) {
            g.drawString(mc.font, label[i], x + 8, ty, 0xFF000000 | Config.text, false);
            if (!info[i].isEmpty()) {
                int color = here[i] ? (0xFF000000 | Config.accent) : 0xFF8E8E93;
                g.drawString(mc.font, info[i], x + w - 8 - mc.font.width(info[i]), ty, color, false);
            }
            ty += 14;
        }
    }
}
