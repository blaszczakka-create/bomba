package pl.bomba;

import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public final class Config {
    public static boolean show = true, distance = true, health = true;
    public static int accent = 0x0A84FF, text = 0xFFFFFF, panel = 0x1C1C1E, opacity = 208, corner = 0;
    public static final List<String> players = new ArrayList<>();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("bomba.properties");
    }

    public static void load() {
        try (Reader r = Files.newBufferedReader(file())) {
            Properties p = new Properties();
            p.load(r);
            show = Boolean.parseBoolean(p.getProperty("show", "true"));
            distance = Boolean.parseBoolean(p.getProperty("distance", "true"));
            health = Boolean.parseBoolean(p.getProperty("health", "true"));
            accent = Integer.parseInt(p.getProperty("accent", "" + accent));
            text = Integer.parseInt(p.getProperty("text", "" + text));
            panel = Integer.parseInt(p.getProperty("panel", "" + panel));
            opacity = Math.max(30, Math.min(255, Integer.parseInt(p.getProperty("opacity", "" + opacity))));
            corner = Math.max(0, Math.min(3, Integer.parseInt(p.getProperty("corner", "" + corner))));
            players.clear();
            for (String n : p.getProperty("players", "").split(",")) {
                if (!n.isBlank() && players.size() < 6) players.add(n.trim());
            }
        } catch (Exception ignored) {
        }
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) {
            Properties p = new Properties();
            p.setProperty("show", "" + show);
            p.setProperty("distance", "" + distance);
            p.setProperty("health", "" + health);
            p.setProperty("accent", "" + accent);
            p.setProperty("text", "" + text);
            p.setProperty("panel", "" + panel);
            p.setProperty("opacity", "" + opacity);
            p.setProperty("corner", "" + corner);
            p.setProperty("players", String.join(",", players));
            p.store(w, "Bomba");
        } catch (Exception ignored) {
        }
    }
}
