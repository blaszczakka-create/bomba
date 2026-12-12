package pl.bomba;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class Bomba implements ClientModInitializer {
    public static KeyMapping OPEN;
    public static String bombTarget = null;
    public static long bombEnd = 0;
    public static final int HUD_W = 160, HUD_H = 34;

    @Override
    public void onInitializeClient() {
        Config.load();
        OPEN = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Bomba menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.misc"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN.consumeClick()) {
                if (mc.screen == null && mc.level != null) mc.setScreen(new MenuScreen());
            }
            if (bombTarget != null && System.currentTimeMillis() > bombEnd + 3000) bombTarget = null;
        });

        HudRenderCallback.EVENT.register((g, delta) -> drawBombHud(g, false));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Bomba::renderWorld);
    }

    public static void setBomb(String name) {
        if (bombTarget != null && bombTarget.equalsIgnoreCase(name)) {
            bombTarget = null;
        } else {
            bombTarget = name;
            bombEnd = System.currentTimeMillis() + Config.bombSeconds * 1000L;
        }
    }

    public static int bombLeft() {
        if (bombTarget == null) return 0;
        return Math.max(0, (int) Math.ceil((bombEnd - System.currentTimeMillis()) / 1000.0));
    }

    public static void drawBombHud(GuiGraphics g, boolean preview) {
        Minecraft mc = Minecraft.getInstance();
        if (!preview) {
            if (!Config.bombCounter || bombTarget == null || mc.level == null || mc.player == null) return;
            if (mc.screen instanceof MenuScreen || mc.screen instanceof HudEditScreen) return;
        }

        String name = preview ? "NickGracza" : bombTarget;
        int left = preview ? Config.bombSeconds : bombLeft();
        String info = preview ? "12 m" : "nie widać";
        if (!preview) {
            for (AbstractClientPlayer p : mc.level.players()) {
                if (p.getName().getString().equalsIgnoreCase(name)) {
                    info = (int) p.distanceTo(mc.player) + " m";
                    break;
                }
            }
        }

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        int x = Math.max(0, Math.min(sw - HUD_W, Config.hudX));
        int y = Math.max(0, Math.min(sh - HUD_H, Config.hudY));

        Ui.round(g, x, y, HUD_W, HUD_H, 8, 0xD01C1C1E);
        g.drawString(mc.font, "BOMBA", x + 8, y + 6, 0xFFFF9F0A, false);
        String t = left + "s";
        g.drawString(mc.font, t, x + HUD_W - 8 - mc.font.width(t), y + 6, left <= 10 ? 0xFFFF453A : 0xFFFFFFFF, false);
        g.drawString(mc.font, name, x + 8, y + 19, 0xFFFFFFFF, false);
        g.drawString(mc.font, info, x + HUD_W - 8 - mc.font.width(info), y + 19, 0xFF8E8E93, false);
    }

    // ---------- rysowanie w świecie ----------

    private static void renderWorld(WorldRenderContext ctx) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (!Config.tracers && !Config.boxes && !Config.nametags && !Config.miniHp) return;

        Vec3 cam = ctx.camera().getPosition();
        PoseStack pose = ctx.matrixStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        int color = 0xFF000000 | Mth.hsvToRgb(Config.hue / 360f, 0.9f, 1f);

        for (AbstractClientPlayer p : mc.level.players()) {
            if (p == mc.player) continue;
            boolean targeted = Config.tracersAll || p.getName().getString().equalsIgnoreCase(bombTarget);
            double dist = p.distanceTo(mc.player);
            if (!targeted && dist > Config.range) continue;

            double ex = p.getX() - cam.x;
            double ey = p.getY() - cam.y;
            double ez = p.getZ() - cam.z;
            float h = p.getBbHeight();

            if (Config.tracers && (Config.tracersAll || dist <= Config.range)) {
                               drawLine(pose, buffers, 0, -mc.player.getEyeHeight(), 0, ex, ey + h * 0.5, ez, color);
            }
            if (Config.boxes) drawBox(pose, buffers, ex - 0.3, ey, ez - 0.3, ex + 0.3, ey + h, ez + 0.3, color);
            if (Config.nametags || Config.miniHp) drawLabel(mc, p, ex, ey + h + 0.3, ez);
        }
        buffers.endBatch();
    }

    private static void drawLine(PoseStack pose, MultiBufferSource buffers, double sx, double sy, double sz, double ex, double ey, double ez, int color) {
        var buf = buffers.getBuffer(RenderType.lines());
        Matrix4f mat = pose.last().pose();
        float a = ((color >> 24) & 0xFF) / 255f, r = ((color >> 16) & 0xFF) / 255f, g = ((color >> 8) & 0xFF) / 255f, b = (color & 0xFF) / 255f;
        buf.addVertex(mat, (float) sx, (float) sy, (float) sz).setColor(r, g, b, a).setNormal(0, 1, 0);
        buf.addVertex(mat, (float) ex, (float) ey, (float) ez).setColor(r, g, b, a).setNormal(0, 1, 0);
    }
    }

    private static void drawBox(PoseStack pose, MultiBufferSource buffers, double x1, double y1, double z1, double x2, double y2, double z2, int color) {
        var buf = buffers.getBuffer(RenderType.lines());
        Matrix4f mat = pose.last().pose();
        float a = ((color >> 24) & 0xFF) / 255f, r = ((color >> 16) & 0xFF) / 255f, g = ((color >> 8) & 0xFF) / 255f, b = (color & 0xFF) / 255f;
        double[][] edges = {
                {x1, y1, z1, x2, y1, z1}, {x2, y1, z1, x2, y1, z2}, {x2, y1, z2, x1, y1, z2}, {x1, y1, z2, x1, y1, z1},
                {x1, y2, z1, x2, y2, z1}, {x2, y2, z1, x2, y2, z2}, {x2, y2, z2, x1, y2, z2}, {x1, y2, z2, x1, y2, z1},
                {x1, y1, z1, x1, y2, z1}, {x2, y1, z1, x2, y2, z1}, {x2, y1, z2, x2, y2, z2}, {x1, y1, z2, x1, y2, z2}
        };
        for (double[] e : edges) {
            buf.addVertex(mat, (float) e[0], (float) e[1], (float) e[2]).setColor(r, g, b, a).setNormal(0, 1, 0);
            buf.addVertex(mat, (float) e[3], (float) e[4], (float) e[5]).setColor(r, g, b, a).setNormal(0, 1, 0);
        }
    }

    private static void drawLabel(Minecraft mc, AbstractClientPlayer p, double x, double y, double z) {
        StringBuilder line = new StringBuilder();
        if (Config.nametags) {
            line.append(p.getName().getString());
            ItemStack main = p.getMainHandItem();
            if (!main.isEmpty()) line.append(" §7[§f").append(main.getHoverName().getString()).append("§7]");
        }
        if (Config.miniHp) {
            if (!line.isEmpty()) line.append("  ");
            line.append("§c").append((int) Math.ceil(p.getHealth())).append("♥");
        }
        if (Config.nametags) {
            StringBuilder armor = new StringBuilder();
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                ItemStack it = p.getItemBySlot(slot);
                if (!it.isEmpty()) armor.append(it.getHoverName().getString().charAt(0));
            }
            if (!armor.isEmpty()) {
                if (!line.isEmpty()) line.append("  ");
                line.append("§8[§7").append(armor).append("§8]");
            }
        }
        if (line.isEmpty()) return;

        Component text = Component.literal(line.toString());
        PoseStack lp = new PoseStack();
        lp.pushPose();
        lp.translate(x, y, z);
        lp.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        lp.scale(-0.025f, -0.025f, 0.025f);
        Matrix4f mat = lp.last().pose();
        int w = mc.font.width(text);
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        mc.font.drawInBatch(text, -w / 2f, 0, 0xFFFFFFFF, false, mat, buffers,
                net.minecraft.client.gui.Font.DisplayMode.SEE_THROUGH, 0x60000000, 0xF000F0);
        buffers.endBatch();
        lp.popPose();
    }
}
