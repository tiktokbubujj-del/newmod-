package pl.bj.mods;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class Widgets {
    private static final int INK = 0xFF2B3A55, BG = 0xC0BDE6FF;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        int y = 6;
        if (BjMods.fps) y = pill(ctx, mc, y, mc.getCurrentFps() + " FPS");
        if (BjMods.coords) {
            var p = mc.player.getBlockPos();
            y = pill(ctx, mc, y, p.getX() + " " + p.getY() + " " + p.getZ() + "  " + mc.player.getHorizontalFacing().asString());
        }
        if (BjMods.ram) {
            Runtime r = Runtime.getRuntime();
            y = pill(ctx, mc, y, "RAM " + ((r.totalMemory() - r.freeMemory()) >> 20) + " / " + (r.maxMemory() >> 20) + " MB");
        }

        if (BjMods.armor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isEmpty()) continue;
                Hud.round(ctx, 6, y, 54, 20, 8, BG);
                ctx.drawItem(s, 9, y + 2);
                if (s.isDamageable()) {
                    int percent = 100 * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage();
                    ctx.drawText(mc.textRenderer, percent + "%", 29, y + 6, percent < 20 ? 0xFFC0103A : INK, false);
                }
                y += 22;
            }
        }
        if (BjMods.keys) {
            var o = mc.options;
            int x = ctx.getScaledWindowWidth() - 70;
            key(ctx, mc, o.forwardKey, "W", x + 22, 6, 20);
            key(ctx, mc, o.leftKey, "A", x, 28, 20);
            key(ctx, mc, o.backKey, "S", x + 22, 28, 20);
            key(ctx, mc, o.rightKey, "D", x + 44, 28, 20);
            key(ctx, mc, o.attackKey, "LPM", x, 50, 31);
            key(ctx, mc, o.useKey, "PPM", x + 33, 50, 31);
        }
    }

    private static int pill(DrawContext ctx, MinecraftClient mc, int y, String text) {
        Hud.round(ctx, 6, y, mc.textRenderer.getWidth(text) + 14, 16, 8, BG);
        ctx.drawText(mc.textRenderer, text, 13, y + 4, INK, false);
        return y + 19;
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding k, String text, int x, int y, int w) {
        Hud.round(ctx, x, y, w, 20, 7, k.isPressed() ? 0xFFFFB3D9 : BG);
        ctx.drawText(mc.textRenderer, text, x + (w - mc.textRenderer.getWidth(text)) / 2, y + 6, INK, false);
    }
}
