package com.example.gateguardian.client;

import com.example.gateguardian.GateGuardianEntity;

import java.util.List;

/** Scuote la telecamera durante le abilita' e le transizioni. */
public final class BossCameraShake {
    private BossCameraShake() { }

    public static float roll(double playerX, double playerY, double playerZ,
                             float partial, List<GateGuardianEntity> guardians) {
        float amount = 0F;
        for (GateGuardianEntity guardian : guardians) {
            double sqr = guardian.distanceToSqr(playerX, playerY, playerZ);
            if (sqr > 2500) continue;
            float fade = 1F - clamp((float) Math.sqrt(sqr) / 50F, 0F, 1F);
            float time = guardian.attackTime + partial;
            float local = 0F;
            switch (guardian.getAttack()) {
                case GateGuardianEntity.AWAKENING -> {
                    if (time >= 52 && time < 62) local = 7F;
                }
                case GateGuardianEntity.DASH -> {
                    if (time >= 20 && time < 34) local = 5F;
                }
                case GateGuardianEntity.DIVINE_JUDGMENT -> {
                    if (time >= GateGuardianEntity.JUDGMENT_CHARGE
                            && time < GateGuardianEntity.JUDGMENT_CHARGE + 50) local = 3F;
                }
                case GateGuardianEntity.WRATH_OF_EDEN -> {
                    if (time >= GateGuardianEntity.WRATH_CHARGE - 4
                            && time < GateGuardianEntity.WRATH_END) local = 6F;
                }
                case GateGuardianEntity.TRANSITION -> {
                    if (time >= 58 && time < 68) local = 9F;
                }
                default -> { }
            }
            if (guardian.deathTime >= GateGuardianEntity.DEATH_DURATION) local = 9F;
            amount = Math.max(amount, local * fade);
        }
        if (amount <= 0F) return 0F;
        float t = (float) (System.currentTimeMillis() % 100000L) * 0.06F + partial;
        return (float) Math.sin(t) * amount * 0.25F;
    }

    private static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }
}
