package com.breakinblocks.auroral.mixin.client;

import com.breakinblocks.auroral.client.renderer.AuroraSkyRenderer;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
abstract class SkyRendererMixin {
    // Both fog modes render here, with different attachments and the sky pass still open.
    @Inject(method = "render", at = @At("TAIL"))
    private void auroral$renderRibbons(SkyRenderState state, RenderPass pass, Vector4f fogColor, CallbackInfo ci) {
        AuroraSkyRenderer.renderAurora(pass);
    }
}
