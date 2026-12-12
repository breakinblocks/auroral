package com.breakinblocks.auroral.client.footprint;

import com.breakinblocks.auroral.Auroral;
import com.breakinblocks.auroral.config.AuroralConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = Auroral.MOD_ID, value = Dist.CLIENT)
public class SnowFootprintRenderer {

    private static final Identifier FOOTPRINT_TEXTURE = Auroral.id("textures/misc/footprint.png");
    private static final float FOOTPRINT_WIDTH = 0.15f;
    private static final float FOOTPRINT_LENGTH = 0.25f;
    private static final double MAX_RENDER_DISTANCE_SQ = 48.0 * 48.0;
    private static final int MAX_VISIBLE_FOOTPRINTS = 256;

    private static final ContextKey<List<FootprintState>> VISIBLE = new ContextKey<>(Auroral.id("footprints"));

    private record FootprintState(Vec3 position, float rotation, float opacity, boolean left) {}

    @SubscribeEvent
    public static void extractFootprints(ExtractLevelRenderStateEvent event) {
        LevelRenderState state = event.getRenderState();
        if (!AuroralConfig.CLIENT.showFootprints.get()) {
            return;
        }
        Vec3 camera = state.cameraRenderState.pos;
        List<FootprintState> visible = new ArrayList<>();
        for (SnowFootprint footprint : SnowFootprintManager.getFootprints()) {
            Vec3 offset = footprint.position.subtract(camera);
            double distance = offset.lengthSqr();
            if (distance > MAX_RENDER_DISTANCE_SQ) {
                continue;
            }
            float opacity = footprint.getOpacity(state.gameTime) * (1.0f - (float) (distance / MAX_RENDER_DISTANCE_SQ));
            if (opacity < 0.02f) {
                continue;
            }
            visible.add(new FootprintState(offset, footprint.rotation, opacity, footprint.isLeftFoot));
            if (visible.size() == MAX_VISIBLE_FOOTPRINTS) {
                break;
            }
        }
        state.setRenderData(VISIBLE, visible);
    }

    @SubscribeEvent
    public static void submitFootprints(SubmitCustomGeometryEvent event) {
        var visible = event.getLevelRenderState().getRenderData(VISIBLE);
        if (visible == null || visible.isEmpty()) {
            return;
        }
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), RenderTypes.entityShadow(FOOTPRINT_TEXTURE),
                (pose, buffer) -> {
                    for (FootprintState footprint : visible) {
                        Vec3 pos = footprint.position();
                        addFootprintQuad(pose, buffer, (float) pos.x, (float) pos.y + 0.005f, (float) pos.z,
                                footprint.rotation(), footprint.opacity(), footprint.left());
                    }
                });
    }

    private static void addFootprintQuad(PoseStack.Pose pose, VertexConsumer builder, float x, float y, float z,
                                         float rotation, float opacity, boolean isLeft) {
        float cos = (float) Math.cos(rotation);
        float sin = (float) Math.sin(rotation);

        float hw = FOOTPRINT_WIDTH;
        float hl = FOOTPRINT_LENGTH;

        float hwCos = hw * cos;
        float hwSin = hw * sin;
        float hlCos = hl * cos;
        float hlSin = hl * sin;

        float c0x = -hwCos - hlSin;
        float c0z = -hwSin + hlCos;
        float c1x = hwCos - hlSin;
        float c1z = hwSin + hlCos;
        float c2x = hwCos + hlSin;
        float c2z = hwSin - hlCos;
        float c3x = -hwCos + hlSin;
        float c3z = -hwSin - hlCos;

        float u0 = isLeft ? 1.0f : 0.0f;
        float u1 = isLeft ? 0.0f : 1.0f;

        int r = 60;
        int g = 60;
        int b = 70;
        int alpha = clamp((int) (opacity * 180), 0, 255);

        builder.addVertex(pose, x + c0x, y, z + c0z)
                .setUv(u0, 0.0f)
                .setColor(r, g, b, alpha)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        builder.addVertex(pose, x + c1x, y, z + c1z)
                .setUv(u1, 0.0f)
                .setColor(r, g, b, alpha)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        builder.addVertex(pose, x + c2x, y, z + c2z)
                .setUv(u1, 1.0f)
                .setColor(r, g, b, alpha)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        builder.addVertex(pose, x + c3x, y, z + c3z)
                .setUv(u0, 1.0f)
                .setColor(r, g, b, alpha)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

}
