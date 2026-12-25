package pl.bj.mods;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.ProjectionType;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Defines;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.ShaderProgramKey;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.*;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL30;

public class MotionBlur {
    private static Framebuffer previous, copy;
    private static final ShaderProgramKey SATURATION = new ShaderProgramKey(
            Identifier.of("bjmods", "core/saturation"), VertexFormats.POSITION_TEXTURE, Defines.EMPTY);
    private static boolean ready;

    public static void apply() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null) { ready = false; return; }
        Framebuffer main = mc.getFramebuffer();
        int w = main.textureWidth, h = main.textureHeight;
        if (previous == null) {
            previous = new SimpleFramebuffer(w, h, false);
            copy = new SimpleFramebuffer(w, h, false);
        }
        if (previous.textureWidth != w || previous.textureHeight != h) {
            previous.resize(w, h);
            copy.resize(w, h);
            ready = false;
        }
        main.beginWrite(true);
        if (BjMods.blur > 0.01f) {
            if (ready) draw(previous, BjMods.blur, false);
            blit(main, previous);
            ready = true;
        } else ready = false;

        if (Math.abs(BjMods.saturation - 1f) > 0.01f || BjMods.daltonism > 0) {
            blit(main, copy);
            draw(copy, 1f, true);
        }
    }

    private static void blit(Framebuffer from, Framebuffer to) {
        int w = from.textureWidth, h = from.textureHeight;
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, from.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, to.fbo);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h, GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        MinecraftClient.getInstance().getFramebuffer().beginWrite(true);
    }

    private static void draw(Framebuffer source, float alpha, boolean saturate) {
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(), ProjectionType.ORTHOGRAPHIC);
        RenderSystem.getModelViewStack().pushMatrix().identity();
        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        if (saturate) {
            ShaderProgram program = RenderSystem.setShader(SATURATION);
            if (program != null && program.getUniform("Saturation") != null)
                program.getUniform("Saturation").set(BjMods.saturation);
            if (program != null && program.getUniform("Mode") != null)
                program.getUniform("Mode").set((float) BjMods.daltonism);
        } else RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX);
        RenderSystem.setShaderTexture(0, source.getColorAttachment());
        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
        BufferBuilder q = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE);
        q.vertex(-1, -1, 0).texture(0, 0);
        q.vertex(1, -1, 0).texture(1, 0);
        q.vertex(1, 1, 0).texture(1, 1);
        q.vertex(-1, 1, 0).texture(0, 1);
        BufferRenderer.drawWithGlobalProgram(q.end());
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.restoreProjectionMatrix();
    }
}
