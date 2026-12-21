package com.example.motionblur.mixin;

import com.example.motionblur.MotionBlur;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // Runs after the world and hand are drawn, before the HUD, so the HUD stays sharp
    @Inject(method = "renderWorld", at = @At("TAIL"))
    private void motionblur$apply(RenderTickCounter tickCounter, CallbackInfo ci) {
        MotionBlur.render();
    }
}
