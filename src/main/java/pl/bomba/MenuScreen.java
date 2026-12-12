package pl.bomba;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 260, H = 216, ROW = 28, SX = 107, SW = 133;
    private static final int[] ACCENTS = {0x0A84FF, 0x30D158, 0xFF453A, 0xFF9F0A, 0xFFD60A, 0xBF5AF2, 0xFF375F, 0xFFFFFF};
    private static final int[] TEXTS = {0xFFFFFF, 0x000000, 0x0A84FF, 0x30D158, 0xFF453A, 0xFF9F0A, 0xFFD60A, 0xBF5AF2};
    private static final int[] PANELS = {0x1C1C1E, 0x000000, 0x1E3A5F, 0x1F3D2B, 0x4A1F1F, 0x3B2A5A, 0xF2F2F7, 0xFFFFFF};
    private static final String[] TABS = {"Ogólne", "Visuals", "Gracze"};
    private static final String[] GENERAL = {"Panel graczy", "Odległość", "Życie"};
    private static final String[] VISUAL = {"Akcent", "Tekst", "Tło", "Krycie", "Pozycja"};
    private static final String[] CORNERS = {"LG", "PG", "LD", "PD"};

    private int tab = 0;
    private boolean dragging = false;
    private EditBox box;

    public MenuScreen() {
        super(Component.literal("Bomba"));
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return (height - H) / 2;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    protected void init() {
        box = new EditBox(font, left() + 16, top() + 66, 150, 18, Component.literal("Nick"));
        box.setMaxLength(16);
        box.setHint(Component.literal("Nick gracza"));
        addWidget(box);
        updateBox();
    }

    private void updateBox() {
        box.visible = tab == 2;
        box.active = tab == 2;
        if (tab == 2) setFocused(box);
        else box.setFocused(false);
    }

    private void addPlayer() {
        String n = box.getValue().trim();
        if (n.matches("[A-Za-z0-9_]{1,16}") && Config.players.size() < 6
                && Config.players.stream().noneMatch(s -> s.equalsIgnoreCase(n))) {
            Config.players.add(n);
            Config.save();
            box.setValue("");
        }
    }

    private void setOpacity(double mx) {
        double t = Math.max(0, Math.min(1, (mx - (left() + SX)) / SW));
        Config.opacity = 30 + (int) Math.round(t * 225);
    }

    private void center(GuiGraphics g, String s, int cx, int y, int color) {
        g.drawString(font, s, cx - font.width(s) / 2, y, color, false);
    }

    private void swatches(GuiGraphics g, int[] cols, int sel, int sx, int cy) {
        for (int i = 0; i < cols.length; i++) {
            int px = sx + i * 17;
            if (cols[i] == sel) Ui.round(g, px - 2, cy + 5, 18, 18, 5, 0xFF000000);
            Ui.round(g, px - 1, cy + 6, 16, 16, 4, 0xFFD1D1D6);
            Ui.round(g, px, cy + 7, 14, 14, 4, 0xFF000000 | cols[i]);
        }
    }

    private void toggle(GuiGraphics g, boolean on, int x, int cy) {
        Ui.round(g, x, cy + 6, 32, 16, 8, on ? 0xFF34C759 : 0xFFD1D1D6);
        Ui.round(g, x + (on ? 18 : 2), cy + 8, 12, 12, 6, 0xFFFFFFFF);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = left(), y = top();

        Ui.round(g, x, y, W, H, 14, 0xF0F2F2F7);
        center(g, "Bomba", x + W / 2, y + 14, 0xFF000000);

        // zakładki
        int tw = (W - 32) / 3;
        Ui.round(g, x + 16, y + 32, W - 32, 18, 8, 0xFFE3E3E8);
        for (int i = 0; i < 3; i++) {
            if (tab == i) Ui.round(g, x + 16 + i * tw + 2, y + 34, tw - 4, 14, 6, 0xFFFFFFFF);
            center(g, TABS[i], x + 16 + i * tw + tw / 2, y + 37, 0xFF000000);
        }

        int cardH = tab == 0 ? 3 * ROW : tab == 1 ? 5 * ROW : H - 58 - 10;
        Ui.round(g, x + 10, y + 58, W - 20, cardH, 10, 0xFFFFFFFF);

        if (tab == 0) {
            boolean[] v = {Config.show, Config.distance, Config.health};
            for (int i = 0; i < 3; i++) {
                int cy = y + 58 + i * ROW;
                if (i > 0) g.fill(x + 20, cy, x + W - 10, cy + 1, 0xFFD1D1D6);
                g.drawString(font, GENERAL[i], x + 20, cy + 10, 0xFF000000, false);
                toggle(g, v[i], x + W - 52, cy);
            }
        } else if (tab == 1) {
            for (int i = 0; i < 5; i++) {
                int cy = y + 58 + i * ROW;
                if (i > 0) g.fill(x + 20, cy, x + W - 10, cy + 1, 0xFFD1D1D6);
                g.drawString(font, VISUAL[i], x + 20, cy + 10, 0xFF000000, false);
            }
            swatches(g, ACCENTS, Config.accent, x + SX, y + 58);
            swatches(g, TEXTS, Config.text, x + SX, y + 58 + ROW);
            swatches(g, PANELS, Config.panel, x + SX, y + 58 + 2 * ROW);

            int cy = y + 58 + 3 * ROW;
            int fw = (int) Math.round((Config.opacity - 30) / 225.0 * SW);
            Ui.round(g, x + SX, cy + 12, SW, 4, 2, 0xFFD1D1D6);
            if (fw >= 4) Ui.round(g, x + SX, cy + 12, fw, 4, 2, 0xFF0A84FF);
            Ui.round(g, x + SX + fw - 7, cy + 7, 14, 14, 7, 0xFFD1D1D6);
            Ui.round(g, x + SX + fw - 6, cy + 8, 12, 12, 6, 0xFFFFFFFF);

            cy = y + 58 + 4 * ROW;
            Ui.round(g, x + SX, cy + 5, SW, 18, 8, 0xFFE3E3E8);
            for (int i = 0; i < 4; i++) {
                if (Config.corner == i) Ui.round(g, x + SX + i * 33 + 1, cy + 6, 31, 16, 7, 0xFFFFFFFF);
                center(g, CORNERS[i], x + SX + i * 33 + 16, cy + 10, 0xFF000000);
            }
        } else {
            box.render(g, mouseX, mouseY, delta);
            Ui.round(g, x + 172, y + 66, 72, 18, 8, 0xFF0A84FF);
            center(g, "Dodaj", x + 172 + 36, y + 71, 0xFFFFFFFF);

            if (Config.players.isEmpty()) {
                g.drawString(font, "Wpisz nick i kliknij Dodaj.", x + 20, y + 96, 0xFF8E8E93, false);
            }
            for (int i = 0; i < Config.players.size(); i++) {
                int ry = y + 92 + i * 17;
                if (i > 0) g.fill(x + 20, ry - 2, x + W - 20, ry - 1, 0xFFD1D1D6);
                g.drawString(font, Config.players.get(i), x + 20, ry + 3, 0xFF000000, false);
                g.drawString(font, "X", x + W - 32, ry + 3, 0xFFFF453A, false);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            int x = left(), y = top();
            int tw = (W - 32) / 3;

            if (in(mx, my, x + 16, y + 32, W - 32, 18)) {
                tab = Math.max(0, Math.min(2, (int) ((mx - x - 16) / tw)));
                updateBox();
                return true;
            }

            if (tab == 0 && in(mx, my, x + 10, y + 58, W - 20, 3 * ROW)) {
                int row = (int) ((my - (y + 58)) / ROW);
                if (row == 0) Config.show = !Config.show;
                else if (row == 1) Config.distance = !Config.distance;
                else Config.health = !Config.health;
                Config.save();
                return true;
            }

            if (tab == 1 && in(mx, my, x + 10, y + 58, W - 20, 5 * ROW)) {
                int row = (int) ((my - (y + 58)) / ROW);
                int col = (int) Math.floor((mx - (x + SX) + 1) / 17.0);
                boolean onSwatches = mx >= x + SX - 1 && col >= 0 && col < 8;
                if (row == 0 && onSwatches) Config.accent = ACCENTS[col];
                else if (row == 1 && onSwatches) Config.text = TEXTS[col];
                else if (row == 2 && onSwatches) Config.panel = PANELS[col];
                else if (row == 3 && mx >= x + SX - 8) {
                    dragging = true;
                    setOpacity(mx);
                } else if (row == 4 && mx >= x + SX && mx < x + SX + SW) {
                    Config.corner = Math.max(0, Math.min(3, (int) ((mx - (x + SX)) / 33)));
                }
                Config.save();
                return true;
            }

            if (tab == 2) {
                if (in(mx, my, x + 172, y + 66, 72, 18)) {
                    addPlayer();
                    return true;
                }
                for (int i = 0; i < Config.players.size(); i++) {
                    int ry = y + 92 + i * 17;
                    if (in(mx, my, x + W - 36, ry, 20, 15)) {
                        Config.players.remove(i);
                        Config.save();
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging && tab == 1) {
            setOpacity(mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (dragging) {
            dragging = false;
            Config.save();
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (tab == 2 && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            addPlayer();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
