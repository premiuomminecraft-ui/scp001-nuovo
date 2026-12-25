package com.example.gateguardian.client;

import com.example.gateguardian.HolyPillarEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Cerchio di avviso a terra, poi colonna di luce. */
public class HolyPillarRenderer extends EntityRenderer<HolyPillarEntity> {
    public HolyPillarRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(HolyPillarEntity entity) {
        return new ResourceLocation("minecraft", "textures/misc/white.png");
    }

    @Override
    public boolean shouldRender(HolyPillarEntity entity, Frustum frustum,
                                double x, double y, double z) {
        return true;
    }

    @Override
    public void render(HolyPillarEntity entity, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        float time = entity.tickCount + partial;
        float delay = entity.getDelay();
        float radius = entity.getRadius();
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        pose.pushPose();
        pose.translate(0, 0.07, 0);

        if (time < delay) {
            float charge = Mth.clamp(time / delay, 0F, 1F);
            float pulse = 0.6F + 0.4F * Mth.sin(time * 0.9F);
            int alpha = (int) (70 + 130 * charge * pulse);
            FxRender.tube(vc, pose, radius, radius, 0, 0, 30, 0xFFC244, alpha, alpha);
            FxRender.tube(vc, pose, radius * 0.4F, radius * 0.4F, 0, 0, 22,
                    0xFFF6D8, (int) (alpha * 0.65F), (int) (alpha * 0.65F));
        } else {
            float life = Mth.clamp((time - delay) / HolyPillarEntity.ACTIVE_TIME, 0F, 1F);
            int alpha = (int) (235 * (1 - life));
            FxRender.tube(vc, pose, radius, radius * 0.78F, 0, 16, 26, 0xFFD98A, alpha, 0);
            FxRender.tube(vc, pose, radius * 0.55F, radius * 0.4F, 0, 18, 22, 0xFFF6D8, alpha, 0);
            FxRender.tube(vc, pose, radius, radius, 0, 0, 30,
                    0xFFB040, (int) (alpha * 0.85F), (int) (alpha * 0.85F));
        }
        pose.popPose();
    }
}
