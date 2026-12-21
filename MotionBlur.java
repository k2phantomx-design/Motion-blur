package com.example.motionblur;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.*;
import org.lwjgl.opengl.GL30;

public class MotionBlur {
    public static ShaderProgram program;
    private static Framebuffer previous;
    private static Object lastWorld;

    public static void render() {
        MinecraftClient client = MinecraftClient.getInstance();
        float strength = MotionBlurClient.strength();
        if (strength == 0f || program == null) {
            lastWorld = null; // forget the old frame
            return;
        }

        Framebuffer main = client.getFramebuffer();
        int w = main.textureWidth, h = main.textureHeight;
        boolean fresh = lastWorld != client.world;

        if (previous == null || previous.textureWidth != w || previous.textureHeight != h) {
            if (previous != null) previous.delete();
            previous = new SimpleFramebuffer(w, h, false, MinecraftClient.IS_SYSTEM_MAC);
            fresh = true;
        }

        main.beginWrite(true);
        if (!fresh) {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(() -> program);
            RenderSystem.setShaderTexture(0, previous.getColorAttachment());

            BufferBuilder buffer = Tessellator.getInstance()
                    .begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
            buffer.vertex(-1f, -1f, 0f).texture(0f, 0f).color(1f, 1f, 1f, strength);
            buffer.vertex( 1f, -1f, 0f).texture(1f, 0f).color(1f, 1f, 1f, strength);
            buffer.vertex( 1f,  1f, 0f).texture(1f, 1f).color(1f, 1f, 1f, strength);
            buffer.vertex(-1f,  1f, 0f).texture(0f, 1f).color(1f, 1f, 1f, strength);
            BufferRenderer.drawWithGlobalProgram(buffer.end());

            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
        }

        // Save this blended frame for the next one
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, main.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, previous.fbo);
        GlStateManager._glBlitFrameBuffer(0, 0, w, h, 0, 0, w, h,
                GL30.GL_COLOR_BUFFER_BIT, GL30.GL_NEAREST);
        main.beginWrite(true);
        lastWorld = client.world;
    }
}
