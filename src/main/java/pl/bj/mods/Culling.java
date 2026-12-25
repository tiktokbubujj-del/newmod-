package pl.bj.mods;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

public class Culling {
    private record Result(long until, boolean hidden) {}
    private static final Map<Object, Result> CACHE = new WeakHashMap<>();
    private static final BlockPos.Mutable POS = new BlockPos.Mutable();
    private static long window;
    private static int checks;

    public static void clear() { CACHE.clear(); }

    public static boolean hidden(Object key, Box box, BlockPos self) {
        long now = System.currentTimeMillis();
        Result old = CACHE.get(key);
        if (old != null && now < old.until) return old.hidden;
        if (now - window >= 10) { window = now; checks = 0; }
        // limit pracy: bez skoków FPS przy setkach mobów
        if (++checks > 40) return old != null && old.hidden;
        boolean result = check(box.expand(0.25), self);
        // ukryte sprawdzamy częściej, żeby nie pojawiały się z opóźnieniem
        CACHE.put(key, new Result(now + (result ? 60 : 200) + (key.hashCode() & 31), result));
        return result;
    }

    private static boolean check(Box b, BlockPos self) {
        MinecraftClient mc = MinecraftClient.getInstance();
        Vec3d cam = mc.gameRenderer.getCamera().getPos();
        if (cam.squaredDistanceTo(b.getCenter()) > (double) BjMods.distance * BjMods.distance) return false;
        if (visible(mc.world, cam, b.getCenter(), self)) return false;
        for (int i = 0; i < 8; i++) {
            Vec3d corner = new Vec3d((i & 1) == 0 ? b.minX : b.maxX,
                    (i & 2) == 0 ? b.minY : b.maxY, (i & 4) == 0 ? b.minZ : b.maxZ);
            if (visible(mc.world, cam, corner, self)) return false;
        }
        return true;
    }

    // przejście po kolejnych blokach na linii wzroku (DDA), każdy tylko raz
    private static boolean visible(BlockView world, Vec3d a, Vec3d b, BlockPos self) {
        int x = MathHelper.floor(a.x), y = MathHelper.floor(a.y), z = MathHelper.floor(a.z);
        double dx = b.x - a.x, dy = b.y - a.y, dz = b.z - a.z;
        int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
        double ix = Math.abs(1 / dx), iy = Math.abs(1 / dy), iz = Math.abs(1 / dz);
        double tx = dx == 0 ? 2 : (dx > 0 ? x + 1 - a.x : a.x - x) * ix;
        double ty = dy == 0 ? 2 : (dy > 0 ? y + 1 - a.y : a.y - y) * iy;
        double tz = dz == 0 ? 2 : (dz > 0 ? z + 1 - a.z : a.z - z) * iz;
        while (Math.min(tx, Math.min(ty, tz)) <= 1) {
            if (tx < ty && tx < tz) { x += sx; tx += ix; }
            else if (ty < tz) { y += sy; ty += iy; }
            else { z += sz; tz += iz; }
            POS.set(x, y, z);
            if (!POS.equals(self) && world.getBlockState(POS).isOpaqueFullCube()) return false;
        }
        return true;
    }
}
