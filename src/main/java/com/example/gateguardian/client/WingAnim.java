package com.example.gateguardian.client;

import com.example.gateguardian.GateGuardianEntity;
import net.minecraft.util.Mth;

/** Apre le sei ali: 0 = dormiente, 1 = spiegate al massimo. */
public final class WingAnim {
    private WingAnim() { }

    public static float spread(GateGuardianEntity entity, float partial) {
        float time = entity.attackTime + partial;
        float target;
        if (entity.getAttack() == GateGuardianEntity.AWAKENING) {
            target = smooth(time, 0F, GateGuardianEntity.AWAKEN_END);
        } else if (entity.getAttack() == GateGuardianEntity.TRANSITION) {
            target = smooth(time, 0F, 60F);
        } else if (entity.wingsSpread()) {
            target = 1F;
        } else {
            target = 0F;
        }
        return target;
    }

    public static float smooth(float time, float start, float end) {
        float p = Mth.clamp((time - start) / (end - start), 0F, 1F);
        return p * p * (3 - 2 * p);
    }
}
