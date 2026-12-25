package com.example.gateguardian.client;

import com.example.gateguardian.GateGuardianEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;

/**
 * Sei ali di luce, bagliore della Fase 2 e fiamme dorate della Fase 3.
 * Le ali sono attaccate dietro la schiena e si aprono dal centro verso l'esterno.
 */
public class HolyLayer extends RenderLayer<GateGuardianEntity, GateGuardianModel> {
    private static final int IVORY = 0xFFF6D8;
    private static final int GOLD = 0xFFC244;

    public HolyLayer(RenderLayerParent<GateGuardianEntity, GateGuardianModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light,
                       GateGuardianEntity entity, float limbSwing, float limbAmount,
                       float partial, float age, float headYaw, float headPitch) {
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        int color = entity.phaseColor();
        float spread = WingAnim.spread(entity, partial);

        for (int pair = 0; pair < 3; pair++) {
            wing(vc, pose, 1, pair, age, color, spread, entity.getPhase());
            wing(vc, pose, -1, pair, age, color, spread, entity.getPhase());
        }
        halo(vc, pose, age, color, entity.getPhase());
        blade(vc, pose, age, color, entity.getPhase());
    }

    private void wing(VertexConsumer vc, PoseStack pose, int side, int pair, float age,
                      int color, float spread, int phase) {
        float[] yaw = {8F, 34F, 62F};
        float[] lift = {18F, 34F, 52F};
        float[] scale = {1.0F, 0.84F, 0.66F};

        pose.pushPose();
        // Attacco: dietro la schiena, in alto
        pose.translate(side * 0.28F, 0.6F - pair * 0.16F, 0.32F);
        // Chiusa: ripiegata lungo il corpo. Aperta: distesa verso l'esterno
        float flap = Mth.sin(age * 0.07F - pair * 0.8F) * (8F + spread * 10F);
        pose.mulPose(Axis.YP.rotationDegrees(-side * (yaw[pair] * spread)));
        pose.mulPose(Axis.ZP.rotationDegrees(side * (1F - spread) * 34F));
        pose.mulPose(Axis.XP.rotationDegrees(-lift[pair] * spread + flap));

        int feathers = 9;
        for (int i = 0; i < feathers; i++) {
            float f = i / (float) (feathers - 1);
            float a = (58F - pair * 12F - f * 72F) * Mth.DEG_TO_RAD;
            float length = (2.15F - f * 1.0F) * scale[pair] * (0.55F + 0.45F * spread);
            float x = Mth.cos(a);
            float y = -Mth.sin(a);
            int featherColor = phase == 3 ? GOLD : color;
            feather(vc, pose, side, x, y, i * 0.014F, 0.10F, length, featherColor, 200, 12);
            feather(vc, pose, side, x, y, i * 0.014F - 0.012F,
                    0.03F, length * 0.78F, IVORY, 235, 0);
        }
        pose.popPose();
    }

    private void feather(VertexConsumer vc, PoseStack pose, int side, float x, float y, float z,
                         float width, float length, int color, int alpha0, int alpha1) {
        float px = -y * width;
        float py = x * width;
        float bx = x * 0.14F;
        float by = y * 0.14F;
        float ex = x * length;
        float ey = y * length;
        FxRender.quad(vc, pose,
                new float[]{side * (bx - px), by - py, z},
                new float[]{side * (bx + px), by + py, z},
                new float[]{side * (ex + px * 0.5F), ey + py * 0.5F, z + 0.10F},
                new float[]{side * (ex - px * 0.5F), ey - py * 0.5F, z + 0.10F},
                color, alpha0, alpha1);
    }

    /** Aureola sopra la testa, che si accende con le fasi. */
    private void halo(VertexConsumer vc, PoseStack pose, float age, int color, int phase) {
        pose.pushPose();
        pose.translate(0, -1.60F + Mth.sin(age * 0.06F) * 0.025F, 0);
        pose.mulPose(Axis.YP.rotationDegrees(age * 2.4F));
        FxRender.tube(vc, pose, 0.36F, 0.42F, 0, 0, 26, IVORY, 240, 240);
        FxRender.tube(vc, pose, 0.42F, 0.60F, 0, 0, 26, color,
                phase == 1 ? 120 : 180, 0);
        for (int i = 0; i < 10; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i * 36F));
            FxRender.quad(vc, pose,
                    new float[]{0.44F, 0, -0.03F}, new float[]{0.44F, 0, 0.03F},
                    new float[]{0.74F, 0, 0.006F}, new float[]{0.74F, 0, -0.006F},
                    IVORY, 240, phase == 1 ? 40 : 90);
            pose.popPose();
        }
        pose.popPose();
    }

    /** Lama della spada, sempre visibile: spenta in Fase 1, incendiata in Fase 3. */
    private void blade(VertexConsumer vc, PoseStack pose, float age, int color, int phase) {
        pose.pushPose();
        getParentModel().rightArm.translateAndRotate(pose);
        pose.translate(-1F / 16F, 10F / 16F, -5F / 16F);
        pose.mulPose(Axis.XP.rotationDegrees(-92F));
        float length = 1.9F + phase * 0.25F;
        float flicker = Mth.sin(age * 0.9F) * 0.015F;

        FxRender.tube(vc, pose, 0.055F, 0.012F, 0, length, 4, IVORY, 255, 210);
        FxRender.tube(vc, pose, 0.11F + flicker, 0.03F, 0, length * 1.05F, 6, color,
                phase == 1 ? 90 : 180, 30);
        if (phase >= 2) {
            for (int i = 0; i < 8; i++) {
                float p = (age * 0.04F + i / 8F) % 1F;
                pose.pushPose();
                pose.translate(0, p * length, 0);
                pose.mulPose(Axis.YP.rotationDegrees(i * 97F + age * 6F));
                FxRender.tube(vc, pose, 0.14F * (1 - p * 0.6F), 0, 0, 0.34F, 5,
                        color, (int) (150 * (1 - p)), 0);
                pose.popPose();
            }
        }
        pose.popPose();
    }
}
