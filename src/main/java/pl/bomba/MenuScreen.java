package pl.bomba;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.PlayerSkin;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MenuScreen extends Screen {
    private static final int W = 340, H = 288;
    private static final String[] TABS = {"Gracze", "Wyszukiwarka", "Visuals", "Ustawienia"};
    private static final String[] SUBS = {"Gracze", "Walka", "HUD"};
    private static final String[] TOGGLES = {"Tracery", "Tracery wszystkich", "Ramki graczy", "Nametagi", "Mini HP", "Licznik bomby"};
        private static final String[] COMBAT_TOGGLES = {"Pierścień trafień", "Liczby obrażeń", "Licznik combo", "Pasek muzyki", "Target HUD", "Efekt zabicia", "Crity na kolorowo", "Animowany celownik"};
    private static final int GRAY = 0xFF8E8E93, WHITE = 0xFFFFFFFF, CARD = 0xFF2C2C2E, HOVER = 0xFF3A3A3C;

    private int tab = 0, sub = 0, scroll = 0, dragging = 0;
    private String result = null;
    private EditBox filterBox, nickBox, musicBox;

    public MenuScreen() {
        super(Component.literal("BombaMod"));
    }

    private int px() {
        return (width - W) / 2;
    }

    private int py() {
        return (height - H) / 2;
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    protected void init() {
        int x = px(), y = py();
        filterBox = new EditBox(font, x + 22, y + 131, 296, 10, Component.literal("Szukaj"));
        filterBox.setBordered(false);
        filterBox.setMaxLength(16);
        filterBox.setHint(Component.literal("Szukaj gracza"));
        filterBox.setResponder(s -> scroll = 0);
        addWidget(filterBox);

        nickBox = new EditBox(font, x + 22, y + 131, 296, 10, Component.literal("Nick"));
        nickBox.setBordered(false);
        nickBox.setMaxLength(16);
        nickBox.setHint(Component.literal("Wpisz dowolny nick, np. ziomekjanek300"));
        addWidget(nickBox);

        musicBox = new EditBox(font, x + 22, y + 207, 296, 10, Component.literal("Utwor"));
        musicBox.setBordered(false);
        musicBox.setMaxLength(48);
        musicBox.setHint(Component.literal("Nazwa utworu – wykonawca"));
        musicBox.setValue(Config.musicText);
        musicBox.setResponder(s -> {
            Config.musicText = s;
            Config.save();
        });
        addWidget(musicBox);

        updateFocus();
    }

    private void updateFocus() {
        filterBox.visible = tab == 0;
        nickBox.visible = tab == 1;
        musicBox.visible = tab == 2 && sub == 1;
        musicBox.active = musicBox.visible;
        if (tab == 0) setFocused(filterBox);
        else if (tab == 1) setFocused(nickBox);
        else if (musicBox.visible) setFocused(musicBox);
        else setFocused(null);
    }

    // ---------- dane ----------

       private boolean getCombat(int i) {
        return switch (i) {
            case 0 -> Config.hitRing;
            case 1 -> Config.dmgNumbers;
            case 2 -> Config.comboCounter;
            case 3 -> Config.musicBar;
            case 4 -> Config.targetHud;
            case 5 -> Config.killEffect;
            case 6 -> Config.critColors;
            default -> Config.animatedCrosshair;
        };
    }

    private void flipCombat(int i) {
        switch (i) {
            case 0 -> Config.hitRing = !Config.hitRing;
            case 1 -> Config.dmgNumbers = !Config.dmgNumbers;
            case 2 -> Config.comboCounter = !Config.comboCounter;
            case 3 -> Config.musicBar = !Config.musicBar;
            case 4 -> Config.targetHud = !Config.targetHud;
            case 5 -> Config.killEffect = !Config.killEffect;
            case 6 -> Config.critColors = !Config.critColors;
            default -> Config.animatedCrosshair = !Config.animatedCrosshair;
        }
    }
        };
    }

   private void flipCombat(int i) {
        switch (i) {
            case 0 -> Config.hitRing = !Config.hitRing;
            case 1 -> Config.dmgNumbers = !Config.dmgNumbers;
            case 2 -> Config.comboCounter = !Config.comboCounter;
            case 3 -> Config.musicBar = !Config.musicBar;
            case 4 -> Config.targetHud = !Config.targetHud;
            case 5 -> Config.killEffect = !Config.killEffect;
            case 6 -> Config.critColors = !Config.critColors;
            default -> Config.animatedCrosshair = !Config.animatedCrosshair;
        }
    }

    private boolean getCombat(int i) {
        return switch (i) {
            case 0 -> Config.hitRing;
            case 1 -> Config.dmgNumbers;
            case 2 -> Config.comboCounter;
            default -> Config.musicBar;
        };
    }

    private void flipCombat(int i) {
        switch (i) {
            case 0 -> Config.hitRing = !Config.hitRing;
            case 1 -> Config.dmgNumbers = !Config.dmgNumbers;
            case 2 -> Config.comboCounter = !Config.comboCounter;
            default -> Config.musicBar = !Config.musicBar;
        }
    }

    private int online() {
        ClientPacketListener c = Minecraft.getInstance().getConnection();
        return c == null ? 0 : c.getOnlinePlayers().size();
    }

    private AbstractClientPlayer find(String name) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        for (AbstractClientPlayer p : mc.level.players()) {
            if (p.getName().getString().equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    private List<AbstractClientPlayer> nearby() {
        Minecraft mc = Minecraft.getInstance();
        List<AbstractClientPlayer> out = new ArrayList<>();
        if (mc.level == null || mc.player == null) return out;
        String f = filterBox.getValue().trim().toLowerCase();
        for (AbstractClientPlayer p : mc.level.players()) {
            if (p == mc.player) continue;
            if (p.distanceTo(mc.player) > Config.range) continue;
            if (!f.isEmpty() && !p.getName().getString().toLowerCase().contains(f)) continue;
            out.add(p);
        }
        out.sort(Comparator.comparingDouble(p -> p.distanceTo(mc.player)));
        return out;
    }

    private PlayerSkin skinFor(String name) {
        AbstractClientPlayer p = find(name);
        if (p != null) return p.getSkin();
        ClientPacketListener c = Minecraft.getInstance().getConnection();
        PlayerInfo info = c == null ? null : c.getPlayerInfo(name);
        return info != null ? info.getSkin() : DefaultPlayerSkin.getDefaultSkin();
    }

    private String statusFor(String name) {
        if (Bomba.trackTarget != null && Bomba.trackTarget.equalsIgnoreCase(name)) {
            AbstractClientPlayer p = find(name);
            if (p != null) return Bomba.coordsOf(p);
        }
        AbstractClientPlayer p = find(name);
        Minecraft mc = Minecraft.getInstance();
        if (p == null || mc.player == null) return "poza zasięgiem";
        return (int) p.distanceTo(mc.player) + " m";
    }

    private boolean isTarget(String name) {
        return Bomba.bombTarget != null && Bomba.bombTarget.equalsIgnoreCase(name);
    }

    private boolean isTracked(String name) {
        return Bomba.trackTarget != null && Bomba.trackTarget.equalsIgnoreCase(name);
    }

    // ---------- rysowanie: pomocnicze ----------

    private void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, s, x, y, color, false);
    }

    private void ctext(GuiGraphics g, String s, int cx, int y, int color) {
        g.drawString(font, s, cx - font.width(s) / 2, y, color, false);
    }

    private void rtext(GuiGraphics g, String s, int rx, int y, int color) {
        g.drawString(font, s, rx - font.width(s), y, color, false);
    }

    private void bold(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, Component.literal(s).withStyle(ChatFormatting.BOLD), x, y, color, false);
    }

    private void big(GuiGraphics g, String s, int x, int y, int color) {
        g.pose().pushPose();
        g.pose().translate((float) x, (float) y, 0f);
        g.pose().scale(1.5f, 1.5f, 1f);
        g.drawString(font, Component.literal(s).withStyle(ChatFormatting.BOLD), 0, 0, color, false);
        g.pose().popPose();
    }

    private void card(GuiGraphics g, int cx, int cy, int dot, String label, String value, String sub) {
        Ui.round(g, cx, cy, 98, 46, 10, CARD);
        Ui.round(g, cx + 8, cy + 8, 5, 5, 2, dot);
        bold(g, label, cx + 17, cy + 7, dot);
        big(g, value, cx + 8, cy + 19, WHITE);
        text(g, font.plainSubstrByWidth(sub, 82), cx + 8, cy + 35, GRAY);
    }

    private void row(GuiGraphics g, int rx, int ry, String name, PlayerSkin skin, String status, boolean selected, boolean tracked, int mx, int my) {
        if (in(mx, my, rx, ry, 312, 24)) Ui.round(g, rx, ry, 312, 24, 8, HOVER);
        PlayerFaceRenderer.draw(g, skin, rx + 6, ry + 4, 16);
        text(g, name, rx + 28, ry + 4, WHITE);
        text(g, status, rx + 28, ry + 14, tracked ? 0xFF30D158 : GRAY);

        int tx = rx + 228, ty = ry + 4;
        Ui.round(g, tx, ty, 20, 16, 8, tracked ? 0xFF30D158 : 0xFF48484A);
        ctext(g, "\uD83D\uDCCD", tx + 10, ty + 3, WHITE);

        int bx = rx + 252, by = ry + 4;
        Ui.round(g, bx, by, 52, 16, 8, selected ? 0xFFFF9F0A : 0xFFFF453A);
        ctext(g, selected ? "ANULUJ" : "BOMBA", bx + 26, by + 4, WHITE);
    }

    private void toggle(GuiGraphics g, int cx, int cy, String label, boolean on) {
        Ui.round(g, cx, cy, 154, 20, 8, CARD);
        text(g, font.plainSubstrByWidth(label, 104), cx + 8, cy + 6, WHITE);
        int sx = cx + 118;
        Ui.round(g, sx, cy + 3, 28, 14, 7, on ? 0xFF34C759 : 0xFF48484A);
        Ui.round(g, sx + (on ? 15 : 1), cy + 4, 12, 12, 6, WHITE);
    }

    private void slider(GuiGraphics g, int sy, String label, String value, double t, boolean rainbow, int dot) {
        int x = px();
        Ui.round(g, x + 14, sy, 312, 26, 8, CARD);
        text(g, label, x + 22, sy + 5, WHITE);
        rtext(g, value, x + 318, sy + 5, GRAY);
        if (dot != 0) Ui.round(g, x + 318 - font.width(value) - 12, sy + 6, 7, 7, 3, dot);
        int tl = x + 22;
        if (rainbow) {
            for (int i = 0; i < 296; i++) {
                g.fill(tl + i, sy + 17, tl + i + 1, sy + 22, 0xFF000000 | Mth.hsvToRgb(i / 296f, 0.9f, 1f));
            }
        } else {
            Ui.round(g, tl, sy + 17, 296, 5, 2, 0xFF48484A);
            int fw = (int) (t * 296);
            if (fw >= 4) Ui.round(g, tl, sy + 17, fw, 5, 2, 0xFF0A84FF);
        }
        int kx = tl + (int) (t * 296);
        Ui.round(g, kx - 5, sy + 14, 11, 11, 5, GRAY);
        Ui.round(g, kx - 4, sy + 15, 9, 9, 4, WHITE);
    }

    private void stepper(GuiGraphics g, int x, int ry, String value) {
        Ui.round(g, x + 208, ry + 4, 18, 18, 9, 0xFF48484A);
        ctext(g, "-", x + 217, ry + 9, WHITE);
        ctext(g, value, x + 262, ry + 9, GRAY);
        Ui.round(g, x + 298, ry + 4, 18, 18, 9, 0xFF48484A);
        ctext(g, "+", x + 307, ry + 9, WHITE);
    }

    // ---------- render ----------

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        Minecraft mc = Minecraft.getInstance();
        int x = px(), y = py();

        Ui.round(g, x, y, W, H, 16, 0xF01C1C1E);

        Ui.round(g, x + 14, y + 10, 26, 26, 8, 0xFFFF9F0A);
        Ui.round(g, x + 19, y + 18, 14, 14, 7, WHITE);
        g.fill(x + 28, y + 14, x + 31, y + 19, WHITE);
        bold(g, "BombaMod", x + 48, y + 12, WHITE);
        text(g, "Panel graczy", x + 48, y + 24, GRAY);
        Ui.round(g, x + W - 36, y + 12, 22, 22, 11, 0xFF3A3A3C);
        ctext(g, "×", x + W - 25, y + 19, WHITE);

        card(g, x + 14, y + 44, 0xFF0A84FF, "ONLINE", String.valueOf(online()), "graczy");
        if (Bomba.bombTarget == null) {
            card(g, x + 121, y + 44, 0xFFFF9F0A, "BOMBA", "—", "Wybierz cel");
        } else {
            card(g, x + 121, y + 44, 0xFFFF9F0A, "BOMBA", Bomba.bombLeft() + "s", Bomba.bombTarget);
        }
        if (Bomba.trackTarget == null) {
            card(g, x + 228, y + 44, 0xFF30D158, "NAMIERZ", "—", "Zasięg: " + Config.range);
        } else {
            card(g, x + 228, y + 44, 0xFF30D158, "NAMIERZ", "📍", Bomba.trackTarget);
        }

        int tw = 78;
        Ui.round(g, x + 14, y + 98, 312, 20, 10, CARD);
        for (int i = 0; i < 4; i++) {
            if (tab == i) Ui.round(g, x + 14 + i * tw + 2, y + 100, tw - 4, 16, 8, 0xFF636366);
            ctext(g, TABS[i], x + 14 + i * tw + tw / 2, y + 104, tab == i ? WHITE : GRAY);
        }

        if (tab == 0) renderPlayers(g, mx, my, delta, mc, x, y);
        else if (tab == 1) renderSearch(g, mx, my, delta, x, y);
        else if (tab == 2) renderVisuals(g, mx, my, delta, x, y);
        else renderSettings(g, x, y);
    }

    private void renderPlayers(GuiGraphics g, int mx, int my, float delta, Minecraft mc, int x, int y) {
        Ui.round(g, x + 14, y + 126, 312, 18, 9, CARD);
        filterBox.render(g, mx, my, delta);

        List<AbstractClientPlayer> list = nearby();
        int max = Math.max(0, list.size() - 5);
        scroll = Mth.clamp(scroll, 0, max);
        int ly = y + 150;

        if (list.isEmpty()) {
            ctext(g, "Brak graczy w zasięgu", x + W / 2, ly + 50, GRAY);
        }
        for (int i = 0; i < 5 && scroll + i < list.size(); i++) {
            AbstractClientPlayer p = list.get(scroll + i);
            String name = p.getName().getString();
            row(g, x + 14, ly + i * 24, name, p.getSkin(), statusFor(name), isTarget(name), isTracked(name), mx, my);
        }
        if (list.size() > 5) {
            int th = Math.max(12, 120 * 5 / list.size());
            int ty = ly + (120 - th) * scroll / max;
            Ui.round(g, x + W - 9, ty, 3, th, 1, 0xFF636366);
        }
    }

    private void renderSearch(GuiGraphics g, int mx, int my, float delta, int x, int y) {
        Ui.round(g, x + 14, y + 126, 312, 18, 9, CARD);
        nickBox.render(g, mx, my, delta);
        Ui.round(g, x + 14, y + 150, 312, 60, 10, CARD);
        if (result == null) {
            ctext(g, "Wpisz nick i naciśnij Enter.", x + W / 2, y + 176, GRAY);
        } else {
            row(g, x + 14, y + 168, result, skinFor(result), statusFor(result), isTarget(result), isTracked(result), mx, my);
        }
    }

    private void renderVisuals(GuiGraphics g, int mx, int my, float delta, int x, int y) {
        for (int i = 0; i < 3; i++) {
            Ui.round(g, x + 14 + i * 106, y + 126, 100, 18, 9, sub == i ? 0xFF0A84FF : CARD);
            ctext(g, SUBS[i], x + 14 + i * 106 + 50, y + 131, sub == i ? WHITE : GRAY);
        }
        if (sub == 0) {
            for (int i = 0; i < 6; i++) {
                toggle(g, x + 14 + (i % 2) * 158, y + 150 + (i / 2) * 23, TOGGLES[i], get(i));
            }
            slider(g, y + 221, "Kolor tracerów", Config.hue + "°", Config.hue / 360.0, true,
                    0xFF000000 | Mth.hsvToRgb(Config.hue / 360f, 0.9f, 1f));
            slider(g, y + 250, "Grubość tracerów", (Config.thickness / 10) + "." + (Config.thickness % 10) + " px",
                    (Config.thickness - 10) / 30.0, false, 0);
        } else if (sub == 1) {
            for (int i = 0; i < 4; i++) {
                toggle(g, x + 14 + (i % 2) * 158, y + 150 + (i / 2) * 23, COMBAT_TOGGLES[i], getCombat(i));
            }
            Ui.round(g, x + 14, y + 200, 312, 18, 9, CARD);
            musicBox.render(g, mx, my, delta);
            text(g, "Pasek muzyki jest tylko dekoracją ekranu.", x + 16, y + 226, GRAY);
        } else {
            toggle(g, x + 14, y + 150, "Licznik bomby", Config.bombCounter);
            Ui.round(g, x + 14, y + 176, 312, 20, 8, CARD);
            text(g, "Pozycje elementów HUD", x + 22, y + 182, WHITE);
            Ui.round(g, x + 266, y + 178, 52, 16, 8, 0xFF0A84FF);
            ctext(g, "Edytuj", x + 292, y + 182, WHITE);
        }
    }

    private void renderSettings(GuiGraphics g, int x, int y) {
        Ui.round(g, x + 14, y + 126, 312, 104, 10, CARD);
        String[] lbl = {"Skrót otwierający panel", "Zasięg wykrywania", "Licznik bomby", "Pozycje elementów HUD"};
        for (int i = 0; i < 4; i++) {
            int ry = y + 126 + i * 26;
            if (i > 0) g.fill(x + 24, ry, x + 316, ry + 1, HOVER);
            text(g, lbl[i], x + 24, ry + 9, WHITE);
        }
        String key = Bomba.OPEN.getTranslatedKeyMessage().getString();
        Ui.round(g, x + 282, y + 130, 34, 18, 6, 0xFF48484A);
        ctext(g, key, x + 299, y + 135, WHITE);

        stepper(g, x, y + 152, Config.range + " bloków");
        stepper(g, x, y + 178, Config.bombSeconds + " sekund");

        Ui.round(g, x + 260, y + 208, 56, 18, 9, 0xFF0A84FF);
        ctext(g, "Edytuj", x + 288, y + 213, WHITE);

        text(g, "📍 Namierz pokazuje koordynaty i kierunek", x + 16, y + 238, GRAY);
        text(g, "Klawisz zmienisz w Opcje → Sterowanie", x + 16, y + 250, GRAY);
    }

    // ---------- myszka i klawiatura ----------

    private void drag(double mx) {
        double t = Mth.clamp((mx - (px() + 22)) / 296.0, 0.0, 1.0);
        if (dragging == 1) Config.hue = (int) Math.round(t * 360);
        else if (dragging == 2) Config.thickness = 10 + (int) Math.round(t * 30);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return super.mouseClicked(mx, my, button);
        int x = px(), y = py();
        Minecraft mc = Minecraft.getInstance();

        if (in(mx, my, x + W - 36, y + 12, 22, 22)) {
            onClose();
            return true;
        }

        if (in(mx, my, x + 14, y + 98, 312, 20)) {
            tab = Mth.clamp((int) ((mx - x - 14) / 78), 0, 3);
            scroll = 0;
            updateFocus();
            return true;
        }

        if (tab == 0) {
            List<AbstractClientPlayer> list = nearby();
            for (int i = 0; i < 5 && scroll + i < list.size(); i++) {
                int ry = y + 150 + i * 24;
                String name = list.get(scroll + i).getName().getString();
                if (in(mx, my, x + 242, ry + 4, 20, 16)) {
                    Bomba.setTrack(name);
                    return true;
                }
                if (in(mx, my, x + 266, ry + 4, 52, 16)) {
                    Bomba.setBomb(name);
                    return true;
                }
            }
        } else if (tab == 1) {
            if (result != null) {
                if (in(mx, my, x + 242, y + 172, 20, 16)) {
                    Bomba.setTrack(result);
                    return true;
                }
                if (in(mx, my, x + 266, y + 172, 52, 16)) {
                    Bomba.setBomb(result);
                    return true;
                }
            }
        } else if (tab == 2) {
            if (in(mx, my, x + 14, y + 126, 312, 18)) {
                sub = Mth.clamp((int) ((mx - x - 14) / 106), 0, 2);
                updateFocus();
                return true;
            }
            if (sub == 0) {
                for (int i = 0; i < 6; i++) {
                    if (in(mx, my, x + 14 + (i % 2) * 158, y + 150 + (i / 2) * 23, 154, 20)) {
                        flip(i);
                        Config.save();
                        return true;
                    }
                }
                if (in(mx, my, x + 14, y + 221, 312, 26)) {
                    dragging = 1;
                    drag(mx);
                    return true;
                }
                if (in(mx, my, x + 14, y + 250, 312, 26)) {
                    dragging = 2;
                    drag(mx);
                    return true;
                }
            } else if (sub == 1) {
                for (int i = 0; i < 4; i++) {
                    if (in(mx, my, x + 14 + (i % 2) * 158, y + 150 + (i / 2) * 23, 154, 20)) {
                        flipCombat(i);
                        Config.save();
                        return true;
                    }
                }
            } else if (sub == 2) {
                if (in(mx, my, x + 14, y + 150, 154, 20)) {
                    flip(5);
                    Config.save();
                    return true;
                }
                if (in(mx, my, x + 266, y + 178, 52, 16)) {
                    mc.setScreen(new HudEditScreen());
                    return true;
                }
            }
        } else {
            int r1 = y + 152, r2 = y + 178;
            if (in(mx, my, x + 208, r1 + 4, 18, 18)) {
                Config.range = Math.max(16, Config.range - 8);
                Config.save();
                return true;
            }
            if (in(mx, my, x + 298, r1 + 4, 18, 18)) {
                Config.range = Math.min(256, Config.range + 8);
                Config.save();
                return true;
            }
            if (in(mx, my, x + 208, r2 + 4, 18, 18)) {
                Config.bombSeconds = Math.max(10, Config.bombSeconds - 5);
                Config.save();
                return true;
            }
            if (in(mx, my, x + 298, r2 + 4, 18, 18)) {
                Config.bombSeconds = Math.min(300, Config.bombSeconds + 5);
                Config.save();
                return true;
            }
            if (in(mx, my, x + 260, y + 208, 56, 18)) {
                mc.setScreen(new HudEditScreen());
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != 0) {
            drag(mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (dragging != 0) {
            dragging = 0;
            Config.save();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (tab == 0) {
            scroll -= (int) Math.signum(sy);
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (tab == 1 && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            String n = nickBox.getValue().trim();
            if (n.matches("[A-Za-z0-9_]{3,16}")) result = n;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
