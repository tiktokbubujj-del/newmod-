package pl.bj.mods;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class Hud extends Screen {
    private static final int W = 240, H = 214;
    private static final int INK = 0xFF2B3A55, PINK = 0xFFFFB3D9;
    // litery B J M o d s
    private static final String[][] LOGO = {
        {"1110","1001","1001","1110","1001","1001","1110"},
        {"0111","0010","0010","0010","0010","1010","0100"},
        {"00","00","00","00","00","00","00"},
        {"10001","11011","10101","10101","10001","10001","10001"},
        {"0000","0000","0110","1001","1001","1001","0110"},
        {"0001","0001","0111","1001","1001","1001","0111"},
        {"0000","0000","0111","1000","0110","0001","1110"}
    };

    private int tab = 0;
    private final long opened = System.currentTimeMillis();
    private long closing = 0;

    public Hud() { super(Text.literal("BJ Mods")); }

    @Override
    protected void init() {
        int x = (width - W) / 2 + 16, y = (height - H) / 2 + 66;
        String[] tabs = {"Obraz", "Ręce", "HUD", "Inne"};
        for (int i = 0; i < 4; i++) {
            int n = i;
            addDrawableChild(new Pill(x + i * 53, y - 22, 49, tabs[i], () -> tab == n, () -> { tab = n; clearAndInit(); }));
        }
        if (tab == 0) {
            slider(x, y, "Motion blur", 0, 0.96f, BjMods.blur, v -> BjMods.blur = v);
            slider(x, y + 28, "Nasycenie", 0, 2, BjMods.saturation, v -> BjMods.saturation = v);
            slider(x, y + 56, "Visual ratio", 0.5f, 1.5f, BjMods.ratio, v -> BjMods.ratio = v);
            String[] modes = {"wył.", "protanopia", "deuteranopia", "tritanopia"};
            addDrawableChild(new Pill(x, y + 90, W - 32, "Daltonizm: " + modes[BjMods.daltonism % 4],
                    () -> BjMods.daltonism > 0, () -> { BjMods.daltonism = (BjMods.daltonism + 1) % 4; clearAndInit(); }));
        } else if (tab == 1) {
            slider(x, y, "Prawa: lewo/prawo", -0.6f, 0.6f, BjMods.rx, v -> BjMods.rx = v);
            slider(x, y + 28, "Prawa: dół/góra", -0.6f, 0.6f, BjMods.ry, v -> BjMods.ry = v);
            slider(x, y + 56, "Lewa: lewo/prawo", -0.6f, 0.6f, BjMods.lx, v -> BjMods.lx = v);
            slider(x, y + 84, "Lewa: dół/góra", -0.6f, 0.6f, BjMods.ly, v -> BjMods.ly = v);
            slider(x, y + 112, "Wielkość itemów", 0.3f, 1.8f, BjMods.itemSize, v -> BjMods.itemSize = v);
        } else if (tab == 2) {
            toggle(x, y, "Licznik FPS", () -> BjMods.fps, () -> BjMods.fps = !BjMods.fps);
            toggle(x, y + 24, "Koordynaty i kierunek", () -> BjMods.coords, () -> BjMods.coords = !BjMods.coords);
            toggle(x, y + 48, "Stan zbroi", () -> BjMods.armor, () -> BjMods.armor = !BjMods.armor);
            toggle(x, y + 72, "Klawisze WASD i myszka", () -> BjMods.keys, () -> BjMods.keys = !BjMods.keys);
            toggle(x, y + 96, "Zużycie RAM", () -> BjMods.ram, () -> BjMods.ram = !BjMods.ram);
        } else {
            slider(x, y, "Optymalizacja (kratki)", 0, 128, BjMods.distance,
                    v -> { BjMods.distance = Math.round(v); BjMods.culling = BjMods.distance > 0; });
            slider(x, y + 28, "Zasięg mobów (kratki)", 16, 128, BjMods.mobDistance, v -> BjMods.mobDistance = Math.round(v));
            slider(x, y + 56, "Cząsteczki", 0, 1, BjMods.particles / 100f, v -> BjMods.particles = Math.round(v * 100));
            toggle(x, y + 90, "Tryb MAX FPS", () -> false, () -> {
                client.options.getEntityShadows().setValue(false);
                client.options.getCloudRenderMode().setValue(net.minecraft.client.option.CloudRenderMode.OFF);
                client.options.getBiomeBlendRadius().setValue(0);
                client.options.write();
                BjMods.particles = 30; BjMods.mobDistance = 48; BjMods.blur = 0;
                BjMods.distance = 64; BjMods.culling = true; clearAndInit(); });
            addDrawableChild(new Pill(x, y + 114, W - 32, "Reset ustawień", () -> false, () -> {
                BjMods.blur = 0; BjMods.saturation = BjMods.ratio = BjMods.itemSize = 1;
                BjMods.rx = BjMods.ry = BjMods.lx = BjMods.ly = 0; BjMods.daltonism = 0;
                BjMods.distance = 64; BjMods.culling = true; BjMods.fps = BjMods.coords = BjMods.armor = BjMods.keys = BjMods.ram = false;
                BjMods.particles = 100; BjMods.mobDistance = 128; clearAndInit(); }));
        }
    }

    private void toggle(int x, int y, String name, java.util.function.BooleanSupplier on, Runnable flip) {
        addDrawableChild(new Pill(x, y, W - 32, name, on, flip));
    }

    private void slider(int x, int y, String name, float min, float max, float now, java.util.function.Consumer<Float> set) {
        addDrawableChild(new Slider(x, y, (now - min) / (max - min),
                v -> set.accept((float) (min + v * (max - min))),
                v -> {
                    double real = min + v * (max - min);
                    return name + ": " + (max > 10 ? String.valueOf(Math.round(real)) : Math.round(real * 100) + "%");
                }));
    }

    // wyskakuje z niczego z lekkim odbiciem, znika tak samo
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float t = Math.min(1f, (now - opened) / 180f);
        float u = t - 1;
        float scale = 1 + 2.7f * u * u * u + 1.7f * u * u;
        if (closing > 0) {
            float c = (now - closing) / 120f;
            if (c >= 1) { super.close(); return; }
            scale = 1 - c * c;
        }
        scale = Math.max(0.001f, scale);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(width / 2f, height / 2f, 0);
        ctx.getMatrices().scale(scale, scale, 1f);
        ctx.getMatrices().translate(-width / 2f, -height / 2f, 0);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.getMatrices().pop();
    }

    @Override
    public void close() { if (closing == 0) closing = System.currentTimeMillis(); }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = (width - W) / 2, y = (height - H) / 2;
        round(ctx, x + 3, y + 4, W, H, 14, 0x50000000);    // cień
        round(ctx, x - 2, y - 2, W + 4, H + 4, 16, 0xFFFFFFFF);
        round(ctx, x, y, W, H, 14, 0xFFBDE6FF);
        logo(ctx, x + 12, y + 8);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (BjMods.menuKey.matchesKey(key, scan)) { close(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void removed() { BjMods.save(); }

    @Override
    public boolean shouldPause() { return false; }

    // bąbelkowe litery: obrys, biała otoczka, róż, połysk
    private void logo(DrawContext ctx, int x, int y) {
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(0.5f, 0.5f, 1f);
        for (int pass = 0; pass < 4; pass++) {
            int cx = 6;
            for (int i = 0; i < LOGO.length; i++) {
                for (int r = 0; r < 7; r++) {
                    for (int c = 0; c < LOGO[i][r].length(); c++) {
                        if (LOGO[i][r].charAt(c) != '1') continue;
                        int px = cx + c * 6, py = 6 + r * 6;
                        if (pass == 0) round(ctx, px - 5, py - 5, 18, 18, 9, INK);
                        else if (pass == 1) round(ctx, px - 3, py - 3, 14, 14, 7, 0xFFFFFFFF);
                        else if (pass == 2) round(ctx, px - 1, py - 1, 10, 10, 5, PINK);
                        else if (r == 0 || LOGO[i][r - 1].charAt(c) != '1') round(ctx, px + 1, py, 4, 3, 1, 0xFFFFFFFF);
                    }
                }
                cx += LOGO[i][0].length() * 6 + 10;
            }
        }
        ctx.getMatrices().pop();
    }

    static void round(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
        for (int row = 0; row < h; row++) {
            double d = row < r ? r - row - 0.5 : row >= h - r ? row - (h - r) + 0.5 : 0;
            int inset = (int) Math.round(r - Math.sqrt(Math.max(0, r * r - d * d)));
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }

    private class Slider extends SliderWidget {
        private final DoubleConsumer apply;
        private final DoubleFunction<String> label;

        Slider(int x, int y, double start, DoubleConsumer apply, DoubleFunction<String> label) {
            super(x, y, W - 32, 26, Text.empty(), Math.max(0, Math.min(1, start)));
            this.apply = apply;
            this.label = label;
            updateMessage();
        }

        @Override protected void updateMessage() { setMessage(Text.literal(label.apply(value))); }
        @Override protected void applyValue() { apply.accept(value); }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            int x = getX(), y = getY(), w = getWidth();
            ctx.drawText(textRenderer, getMessage(), x, y + 2, INK, false);
            round(ctx, x, y + 15, w, 8, 4, 0xFFFFFFFF);
            int knob = x + (int) (value * (w - 14));
            round(ctx, x, y + 15, knob - x + 8, 8, 4, 0xFFFF9FCF);
            round(ctx, knob, y + 12, 14, 14, 7, INK);
            round(ctx, knob + 2, y + 14, 10, 10, 5, isHovered() ? 0xFFFFD6EB : PINK);
        }
    }

    private class Pill extends net.minecraft.client.gui.widget.PressableWidget {
        private final java.util.function.BooleanSupplier on;
        private final Runnable action;

        Pill(int x, int y, int w, String text, java.util.function.BooleanSupplier on, Runnable action) {
            super(x, y, w, 20, Text.literal(text));
            this.on = on;
            this.action = action;
        }

        @Override public void onPress() { action.run(); }
        @Override protected void appendClickableNarrations(net.minecraft.client.gui.screen.narration.NarrationMessageBuilder b) {
            appendDefaultNarrations(b);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            round(ctx, getX(), getY(), width, 20, 9, on.getAsBoolean() ? PINK : isHovered() ? 0xFFE8F6FF : 0xFFFFFFFF);
            int tx = getX() + (width - textRenderer.getWidth(getMessage())) / 2;
            ctx.drawText(textRenderer, getMessage(), tx, getY() + 6, INK, false);
        }
    }
}
