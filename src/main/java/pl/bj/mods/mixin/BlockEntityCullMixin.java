package pl.bj.mods.mixin;

import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.EndGatewayBlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.bj.mods.BjMods;
import pl.bj.mods.Culling;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityCullMixin {
    @Inject(method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void bj$cull(E be, float delta, MatrixStack m, VertexConsumerProvider v, CallbackInfo ci) {
        if (!BjMods.culling || be instanceof BeaconBlockEntity || be instanceof EndGatewayBlockEntity) return;
        if (Culling.hidden(be, new Box(be.getPos()), be.getPos())) ci.cancel();
    }
}
