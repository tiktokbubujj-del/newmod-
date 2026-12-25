package pl.bj.mods;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import org.lwjgl.glfw.GLFW;

public class BjMods implements ClientModInitializer {
    public static float blur = 0.4f;        // 0 - 0.9
    public static float saturation = 1.2f;  // 0 - 2
    public static int distance = 64;        // 0 - 128 kratek
    public static boolean culling = true, fps = false;
    public static boolean coords = false, armor = false, keys = false, ram = false;
    public static int particles = 100, mobDistance = 128;
    public static float ratio = 1f, rx = 0f, ry = 0f, lx = 0f, ly = 0f, itemSize = 1f;
    public static int daltonism = 0;        // 0 wył., 1 protan, 2 deutan, 3 tritan
    public static KeyBinding zoomKey;
    public static KeyBinding menuKey;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bjmods.properties");

    @Override
    public void onInitializeClient() {
        load();
        menuKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Menu", GLFW.GLFW_KEY_RIGHT_SHIFT, "BJ Mods"));
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Zoom", GLFW.GLFW_KEY_V, "BJ Mods"));
        net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback.EVENT.register((ctx, tick) -> Widgets.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.world == null) Culling.clear();
            while (menuKey.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new Hud());
        });
    }

    private static float get(Properties p, String k, float def) {
        try { return Float.parseFloat(p.getProperty(k, "" + def)); }
        catch (NumberFormatException e) { return def; }
    }

    private static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) { p.load(r); } catch (IOException ignored) { }
        blur = get(p, "blur", blur); saturation = get(p, "saturation", saturation);
        distance = (int) get(p, "distance", distance); ratio = get(p, "ratio", ratio);
        rx = get(p, "rx", rx); ry = get(p, "ry", ry); lx = get(p, "lx", lx); ly = get(p, "ly", ly);
        itemSize = get(p, "itemSize", itemSize); daltonism = (int) get(p, "daltonism", 0);
        fps = get(p, "fps", 0) > 0;
        coords = get(p, "coords", 0) > 0; armor = get(p, "armor", 0) > 0;
        keys = get(p, "keys", 0) > 0; ram = get(p, "ram", 0) > 0;
        particles = (int) get(p, "particles", 100); mobDistance = (int) get(p, "mobDistance", 128);
        culling = distance > 0;
    }

    public static void save() {
        Properties p = new Properties();
        String[] names = {"blur", "saturation", "distance", "ratio", "rx", "ry", "lx", "ly", "itemSize", "daltonism", "fps", "coords", "armor", "keys", "ram", "particles", "mobDistance"};
        float[] vals = {blur, saturation, distance, ratio, rx, ry, lx, ly, itemSize, daltonism, fps ? 1 : 0,
                coords ? 1 : 0, armor ? 1 : 0, keys ? 1 : 0, ram ? 1 : 0, particles, mobDistance};
        for (int i = 0; i < names.length; i++) p.setProperty(names[i], "" + vals[i]);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "BJ Mods"); }
        catch (IOException ignored) { }
    }
}
