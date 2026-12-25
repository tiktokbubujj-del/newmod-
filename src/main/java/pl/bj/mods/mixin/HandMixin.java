package pl.bj.mods.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.bj.mods.BjMods;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    private static final String ITEM = "renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ModelTransformationMode;ZLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void bj$move(AbstractClientPlayerEntity player, float delta, float pitch, Hand hand, float swing,
                         ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        m.push();
        if (arm == Arm.RIGHT) m.translate(BjMods.rx, BjMods.ry, 0f);
        else m.translate(BjMods.lx, BjMods.ly, 0f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void bj$moveEnd(AbstractClientPlayerEntity player, float delta, float pitch, Hand hand, float swing,
                            ItemStack item, float equip, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.pop();
    }

    @Inject(method = ITEM, at = @At("HEAD"))
    private void bj$size(LivingEntity e, ItemStack stack, ModelTransformationMode mode, boolean left,
                         MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.push();
        if (mode.isFirstPerson()) m.scale(BjMods.itemSize, BjMods.itemSize, BjMods.itemSize);
    }

    @Inject(method = ITEM, at = @At("RETURN"))
    private void bj$sizeEnd(LivingEntity e, ItemStack stack, ModelTransformationMode mode, boolean left,
                            MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        m.pop();
    }
}
