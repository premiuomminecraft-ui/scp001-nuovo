package com.example.gateguardian.client;

import com.example.gateguardian.GateGuardianEntity;
import com.example.gateguardian.GateGuardianMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class GateGuardianRenderer extends MobRenderer<GateGuardianEntity, GateGuardianModel> {
    private static final ResourceLocation TEXTURE = new ResourceLocation(
            GateGuardianMod.MODID, "textures/entity/gate_guardian.png");

    public GateGuardianRenderer(EntityRendererProvider.Context context) {
        super(context, new GateGuardianModel(context.bakeLayer(GateGuardianModel.LAYER)), 1.5F);
        this.addLayer(new HolyLayer(this));
    }

    @Override
    public ResourceLocation getTextureLocation(GateGuardianEntity entity) {
        return TEXTURE;
    }

    @Override
    protected void scale(GateGuardianEntity entity, PoseStack pose, float partial) {
        float s = 1.75F;
        if (entity.getAttack() == GateGuardianEntity.AWAKENING) {
            s *= 1F + 0.08F * WingAnim.smooth(entity.attackTime + partial, 0,
                    GateGuardianEntity.AWAKEN_END);
        }
        if (entity.getAttack() == GateGuardianEntity.TRANSITION) {
            s *= 1F + 0.15F * Mth.sin((entity.attackTime + partial) * 0.3F);
        }
        pose.scale(s, s, s);
    }

    @Override
    public void render(GateGuardianEntity entity, float yaw, float partial, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        super.render(entity, yaw, partial, pose, buffers, light);
        pose.pushPose();
        pose.translate(0, entity.getBbHeight() * 0.55F, 0);
        BeamsRender.render(pose, buffers, entity, partial);
        pose.popPose();
    }
}
