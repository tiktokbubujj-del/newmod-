package pl.bj.mods.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.bj.mods.BjMods;
import pl.bj.mods.Culling;

@Mixin(EntityRenderDispatcher.class)
public class EntityCullMixin {
    @Inject(method = "shouldRender", at = @At("RETURN"), cancellable = true)
    private <E extends Entity> void bj$cull(E e, Frustum f, double x, double y, double z,
                                            CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue() || e instanceof PlayerEntity || e.hasCustomName()
                || e.isGlowing() || e == MinecraftClient.getInstance().getCameraEntity()) return;
        double max = BjMods.mobDistance;
        if (e.squaredDistanceTo(x, y, z) > max * max) { cir.setReturnValue(false); return; }
        if (BjMods.culling && Culling.hidden(e, e.getBoundingBox(), null)) cir.setReturnValue(false);
    }
}
