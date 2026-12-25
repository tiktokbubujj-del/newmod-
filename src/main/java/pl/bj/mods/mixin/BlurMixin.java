package pl.bj.mods.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.bj.mods.MotionBlur;

@Mixin(GameRenderer.class)
public class BlurMixin {
    // po świecie, przed HUD - interfejs zostaje ostry
    @Inject(method = "render", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/render/GameRenderer;renderWorld(Lnet/minecraft/client/render/RenderTickCounter;)V"))
    private void bj$blur(RenderTickCounter counter, boolean tick, CallbackInfo ci) {
        MotionBlur.apply();
    }
}
