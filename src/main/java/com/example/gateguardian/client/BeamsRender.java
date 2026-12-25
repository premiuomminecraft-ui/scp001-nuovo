package com.example.gateguardian.client;

import com.example.gateguardian.GateGuardianEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/** Effetti delle due abilita': onde divine e raggi di Wrath of Eden. */
public class BeamsRender {
    private BeamsRender() { }

    private static final int GOLD = 0xFFC244;
    private static final int IVORY = 0xFFF6D8;

    public static void render(PoseStack pose, MultiBufferSource buffers,
                              GateGuardianEntity entity, float partial) {
        float time = entity.attackTime + partial;
        VertexConsumer vc = buffers.getBuffer(RenderType.lightning());
        int color = entity.phaseColor();

        if (entity.getAttack() == GateGuardianEntity.DIVINE_JUDGMENT) {
            judgment(pose, vc, time, color);
        }
        if (entity.getAttack() == GateGuardianEntity.WRATH_OF_EDEN) {
            wrath(pose, vc, time, color);
        }
    }

    /** Divine Judgment: onde concentriche che si allargano dal corpo. */
    private static void judgment(PoseStack pose, VertexConsumer vc, float time, int color) {
        float phase = time - GateGuardianEntity.JUDGMENT_CHARGE;
        if (phase < 0 || phase > GateGuardianEntity.JUDGMENT_WAVES * 12 + 30) return;

        pose.pushPose();
        pose.translate(0, 0.5F, 0);
        FxRender.tube(vc, pose, 1.2F, 1.2F, 0, 0, 30, color, 150, 150);
        FxRender.tube(vc, pose, 0.7F, 0.7F, 0, 0, 24, IVORY, 210, 210);
        pose.popPose();
    }

    /** Wrath of Eden: raggi rotanti e colonna di fuoco. */
    private static void wrath(PoseStack pose, VertexConsumer vc, float time, int color) {
        if (time < GateGuardianEntity.WRATH_CHARGE - 30) return;

        pose.pushPose();
        pose.translate(0, 0.4F, 0);
        if (time >= GateGuardianEntity.WRATH_CHARGE) {
            FxRender.tube(vc, pose, 1.6F, 0.2F, 0, 12, 8, color, 200, 20);
            FxRender.tube(vc, pose, 0.9F, 0.1F, 0, 14, 6, IVORY, 230, 0);
        }
        for (int i = 0; i < 6; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees((float) Math.toDegrees(
                    GateGuardianEntity.beamAngle(time, i))));
            FxRender.tube(vc, pose, 0.8F, 0.04F, 0, GateGuardianEntity.BEAM_LENGTH, 6,
                    color, 140, 8);
            pose.popPose();
        }
        pose.popPose();
    }

    public static float pulse(float time, float speed) {
        return 0.75F + 0.25F * Mth.sin(time * speed);
    }
}
