package pl.bomba;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static boolean tracers = false, tracersAll = false, boxes = false, nametags = false, miniHp = false;
    public static boolean bombCounter = true;
    public static int hue = 183, thickness = 16, range = 48, bombSeconds = 60, hudX = 8, hudY = 8;
    public static int trackHudX = 8, trackHudY = 50;
    public static boolean hitRing = true, dmgNumbers = true, comboCounter = true, musicBar = false;
    public static boolean targetHud = true, killEffect = true, critColors = true, animatedCrosshair = true;
    public static String musicText = "";
    public static int musicX = 8, musicY = 94;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("bomba.properties");
    }

    private static int num(Properties p, String k, int def, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(p.getProperty(k, "" + def))));
        } catch (Exception e) {
            return def;
        }
    }

    private static boolean bool(Properties p, String k, boolean def) {
        return Boolean.parseBoolean(p.getProperty(k, "" + def));
    }

    public static void load() {
        try (Reader r = Files.newBufferedReader(file())) {
            Properties p = new Properties();
            p.load(r);
            tracers = bool(p, "tracers", false);
            tracersAll = bool(p, "tracersAll", false);
            boxes = bool(p, "boxes", false);
            nametags = bool(p, "nametags", false);
            miniHp = bool(p, "miniHp", false);
            bombCounter = bool(p, "bombCounter", true);
            hue = num(p, "hue", 183, 0, 360);
            thickness = num(p, "thickness", 16, 10, 40);
            range = num(p, "range", 48, 16, 256);
            bombSeconds = num(p, "bombSeconds", 60, 10, 300);
            hudX = num(p, "hudX", 8, 0, 5000);
            hudY = num(p, "hudY", 8, 0, 5000);
            trackHudX = num(p, "trackHudX", 8, 0, 5000);
            trackHudY = num(p, "trackHudY", 50, 0, 5000);
            hitRing = bool(p, "hitRing", true);
            dmgNumbers = bool(p, "dmgNumbers", true);
            comboCounter = bool(p, "comboCounter", true);
            musicBar = bool(p, "musicBar", false);
            targetHud = bool(p, "targetHud", true);
            killEffect = bool(p, "killEffect", true);
            critColors = bool(p, "critColors", true);
            animatedCrosshair = bool(p, "animatedCrosshair", true);
            musicText = p.getProperty("musicText", "");
            musicX = num(p, "musicX", 8, 0, 5000);
            musicY = num(p, "musicY", 94, 0, 5000);
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            Properties p = new Properties();
            p.setProperty("tracers", "" + tracers);
            p.setProperty("tracersAll", "" + tracersAll);
            p.setProperty("boxes", "" + boxes);
            p.setProperty("nametags", "" + nametags);
            p.setProperty("miniHp", "" + miniHp);
            p.setProperty("bombCounter", "" + bombCounter);
            p.setProperty("hue", "" + hue);
            p.setProperty("thickness", "" + thickness);
            p.setProperty("range", "" + range);
            p.setProperty("bombSeconds", "" + bombSeconds);
            p.setProperty("hudX", "" + hudX);
            p.setProperty("hudY", "" + hudY);
            p.setProperty("trackHudX", "" + trackHudX);
            p.setProperty("trackHudY", "" + trackHudY);
            p.setProperty("hitRing", "" + hitRing);
            p.setProperty("dmgNumbers", "" + dmgNumbers);
            p.setProperty("comboCounter", "" + comboCounter);
            p.setProperty("musicBar", "" + musicBar);
            p.setProperty("targetHud", "" + targetHud);
            p.setProperty("killEffect", "" + killEffect);
            p.setProperty("critColors", "" + critColors);
            p.setProperty("animatedCrosshair", "" + animatedCrosshair);
            p.setProperty("musicText", musicText);
            p.setProperty("musicX", "" + musicX);
            p.setProperty("musicY", "" + musicY);
            p.store(w, "Bomba");
        } catch (Exception ignored) {
        }
    }
}
