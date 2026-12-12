package pl.bomba;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    private static final String[] NAMES = {"Lista graczy", "Odległość", "Życie"};
    private static final int W = 200, ROW = 28, H = 40 + 3 * ROW + 8;

    public MenuScreen() {
        super(Component.literal("Bomba"));
    }

    private boolean value(int i) {
        return i == 0 ? Bomba.list : i == 1 ? Bomba.distance : Bomba.health;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = (width - W) / 2, y = (height - H) / 2;
        Ui.round(g, x, y, W, H, 14, 0xF0F2F2F7);
        g.drawString(font, "Bomba", x + (W - font.width("Bomba")) / 2, y + 16, 0xFF000000, false);
        Ui.round(g, x + 10, y + 36, W - 20, 3 * ROW, 10, 0xFFFFFFFF);

        for (int i = 0; i < 3; i++) {
            int ry = y + 36 + i * ROW;
            if (i > 0) g.fill(x + 20, ry, x + W - 10, ry + 1, 0xFFD1D1D6);
            g.drawString(font, NAMES[i], x + 20, ry + 10, 0xFF000000, false);
            int sx = x + W - 52;
            Ui.round(g, sx, ry + 6, 32, 16, 8, value(i) ? 0xFF34C759 : 0xFFD1D1D6);
            Ui.round(g, sx + (value(i) ? 18 : 2), ry + 8, 12, 12, 6, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = (width - W) / 2, top = (height - H) / 2 + 36;
        if (button == 0 && mx >= x + 10 && mx < x + W - 10 && my >= top && my < top + 3 * ROW) {
            int i = (int) (my - top) / ROW;
            if (i == 0) Bomba.list = !Bomba.list;
            else if (i == 1) Bomba.distance = !Bomba.distance;
            else Bomba.health = !Bomba.health;
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
