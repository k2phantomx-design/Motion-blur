package com.example.motionblur;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MotionBlurClient implements ClientModInitializer {
    private static final float[] LEVELS = {0f, 0.15f, 0.3f, 0.5f};
    private static int level = 1;

    public static float strength() { return LEVELS[level]; }

    @Override
    public void onInitializeClient() {
        CoreShaderRegistrationCallback.EVENT.register(context -> context.register(
                Identifier.of("motionblur", "motion_blur"),
                VertexFormats.POSITION_TEXTURE_COLOR,
                program -> MotionBlur.program = program));

        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.motionblur.cycle", GLFW.GLFW_KEY_N, "category.motionblur"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                level = (level + 1) % LEVELS.length;
                if (client.player != null) {
                    String label = level == 0 ? "OFF" : Math.round(strength() * 100) + "%";
                    client.player.sendMessage(Text.literal("Motion blur: " + label), true);
                }
            }
        });
    }
}
