package pl.bomba;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public final class CombatFx {
    private record Ring(long start, int color) {}
    private record DmgPopup(long start, float amount) {}

    private static Ring ring = null;
    private static float lastHealth = 20f;
    private static long hurtFlashStart = 0;
    private static LivingEntity pendingTarget = null;
    private static float pendingHealthBefore = 0;
    private static int pendingTicks = 0;
    private static int combo = 0;
    private static long comboLastHit = 0;
    private static final List<DmgPopup> popups = new ArrayList<>();

    private CombatFx() {
    }

    public static void init() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hitResult) -> {
            onAttack(entity);
            return InteractionResult.PASS;
        });
        ClientTickEvents.END_CLIENT_TICK.register(CombatFx::tick);
        HudRenderCallback.EVENT.register((g, delta) -> render(g));
    }

    private static void onAttack(Entity entity) {
        if (!(entity instanceof LivingEntity target)) return;
        if (Config.hitRing) {
            int color = target instanceof Player ? 0xFFFF453A : 0xFFFFD60A;
            ring = new Ring(System.currentTimeMillis(), color);
        }
        if (Config.dmgNumbers) {
            pendingTarget = target;
            pendingHealthBefore = target.getHealth();
            pendingTicks = 3;
        }
        long now = System.currentTimeMillis();
        combo = (now - comboLastHit < 2500) ? combo + 1 : 1;
        comboLastHit = now;
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null) return;
        float h = mc.player.getHealth();
        if (h < lastHealth - 0.01f) hurtFlashStart = System.currentTimeMillis();
        lastHealth = h;

        if (pendingTarget != null && pendingTicks > 0) {
            pendingTicks--;
            if (pendingTicks == 0) {
                float dealt = pendingHealthBefore - pendingTarget.getHealth();
                if (dealt > 0.05f) popups.add(new DmgPopup(System.currentTimeMillis(), dealt));
                pendingTarget = null;
            }
        }
        popups.removeIf(p -> System.currentTimeMillis() - p.start() > 900);
        if (combo > 0 && System.currentTimeMillis() - comboLastHit > 2500) combo = 0;
    }

    private static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int cx = sw / 2, cy = sh / 2;

        if (Config.hitRing && ring != null) {
            long t = System.currentTimeMillis() - ring.start();
            if (t > 300) ring = null;
            else {
                float p = t / 300f;
                int r = (int) (10 + p * 14);
                int alpha = (int) (200 * (1 - p));
                drawRing(g, cx, cy, r, (alpha << 24) | (ring.color() & 0xFFFFFF));
            }
        }

        if (Config.dmgNumbers) {
            for (DmgPopup p : popups) {
                long t = System.currentTimeMillis() - p.start();
                float prog = t / 900f;
                int y = cy - 20 - (int) (prog * 20);
                int alpha = (int) (255 * (1 - prog));
                String txt = "-" + String.format("%.1f", p.amount());
                int color = (alpha << 24) | 0xFF453A;
                g.drawString(mc.font, txt, cx - mc.font.width(txt) / 2 + 20, y, color, false);
            }
        }

        long sinceHurt = System.currentTimeMillis() - hurtFlashStart;
        if (sinceHurt < 250) {
            int alpha = (int) (90 * (1 - sinceHurt / 250f));
            g.fill(0, 0, sw, sh, (alpha << 24) | 0xFF0000);
        }

        if (Config.comboCounter && combo > 1) {
            String txt = combo + "x COMBO";
            g.pose().pushPose();
            g.pose().translate(cx, cy + 30f, 0);
            g.pose().scale(1.4f, 1.4f, 1f);
            g.drawString(mc.font, txt, -mc.font.width(txt) / 2, 0, 0xFFFF9F0A, false);
            g.pose().popPose();
        }

        if (Config.musicBar) renderMusic(g, mc, sw, sh);
    }

    private static void drawRing(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int i = 0; i < 24; i++) {
            double a = i * (Math.PI * 2 / 24);
            int x = cx + (int) (Math.cos(a) * r);
            int y = cy + (int) (Math.sin(a) * r);
            g.fill(x - 1, y - 1, x + 1, y + 1, color);
        }
    }

    private static void renderMusic(GuiGraphics g, Minecraft mc, int sw, int sh) {
        int w = 200, h = 40;
        int x = Math.max(0, Math.min(sw - w, Config.musicX));
        int y = Math.max(0, Math.min(sh - h, Config.musicY));
        Ui.round(g, x, y, w, h, 10, 0xE0121212);
        Ui.round(g, x + 8, y + 8, 24, 24, 6, 0xFF1DB954);
        g.drawString(mc.font, "\u266B", x + 16, y + 14, 0xFFFFFFFF, false);

        String title = Config.musicText.isBlank() ? "Nic nie gra" : Config.musicText;
        g.drawString(mc.font, mc.font.plainSubstrByWidth(title, 140), x + 38, y + 10, 0xFFFFFFFF, false);
        g.drawString(mc.font, "Spotify", x + 38, y + 22, 0xFF1DB954, false);

        long t = System.currentTimeMillis();
        for (int i = 0; i < 4; i++) {
            double phase = (t / 150.0) + i * 1.3;
            int bh = 3 + (int) (Math.abs(Math.sin(phase)) * 10);
            int bx = x + w - 24 + i * 5;
            g.fill(bx, y + h - 8 - bh, bx + 3, y + h - 8, 0xFF1DB954);
        }
    }
}
