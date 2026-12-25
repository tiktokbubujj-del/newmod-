package pl.bj.mods.mixin;

import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.bj.mods.BjMods;

@Mixin(GameRenderer.class)
public class ViewMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void bj$view(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        float zoom = BjMods.zoomKey != null && BjMods.zoomKey.isPressed() ? 4f : 1f;
        Matrix4f m = cir.getReturnValue();
        m.m00(m.m00() * zoom * BjMods.ratio);
        m.m11(m.m11() * zoom);
    }
}
