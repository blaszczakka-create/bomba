package pl.bomba;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class HudEditScreen extends Screen {
    private boolean drag = false;
    private int offX, offY;

    public HudEditScreen() {
        super(Component.literal("HUD"));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        String s = "Przeciągnij licznik bomby. Esc — wróć do menu.";
        g.drawString(font, s, (width - font.width(s)) / 2, 20, 0xFFFFFFFF, false);
        Bomba.drawBombHud(g, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && mx >= Config.hudX && mx < Config.hudX + Bomba.HUD_W
                && my >= Config.hudY && my < Config.hudY + Bomba.HUD_H) {
            drag = true;
            offX = (int) mx - Config.hudX;
            offY = (int) my - Config.hudY;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag) {
            Config.hudX = Mth.clamp((int) mx - offX, 0, width - Bomba.HUD_W);
            Config.hudY = Mth.clamp((int) my - offY, 0, height - Bomba.HUD_H);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (drag) {
            drag = false;
            Config.save();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(new MenuScreen());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
