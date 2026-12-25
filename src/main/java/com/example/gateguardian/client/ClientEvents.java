package com.example.gateguardian.client;

import com.example.gateguardian.GateGuardianEntity;
import com.example.gateguardian.GateGuardianMod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = GateGuardianMod.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientEvents {

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GateGuardianModel.LAYER, GateGuardianModel::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(GateGuardianMod.GUARDIAN.get(), GateGuardianRenderer::new);
        event.registerEntityRenderer(GateGuardianMod.PILLAR.get(), HolyPillarRenderer::new);
    }

    /** Scuote la telecamera quando il Guardiano scatena le sue abilita'. */
    @Mod.EventBusSubscriber(modid = GateGuardianMod.MODID, value = Dist.CLIENT)
    public static class Shake {
        @SubscribeEvent
        public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null || minecraft.player == null) return;
            Entity camera = minecraft.getCameraEntity();
            if (camera == null) return;

            AABB area = camera.getBoundingBox().inflate(50);
            List<GateGuardianEntity> guardians =
                    new ArrayList<>(minecraft.level.getEntitiesOfClass(GateGuardianEntity.class, area));
            if (guardians.isEmpty()) return;

            float roll = BossCameraShake.roll(camera.getX(), camera.getY(), camera.getZ(),
                    event.getPartialTick(), guardians);
            event.setRoll(event.getRoll() + roll);
        }
    }
}
