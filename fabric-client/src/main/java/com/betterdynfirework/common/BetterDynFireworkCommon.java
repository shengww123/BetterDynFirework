package com.betterdynfirework.common;

import com.betterdynfirework.client.network.ParticleBatchPayload;
import com.betterdynfirework.client.network.ParticlePayload;
import com.betterdynfirework.client.network.ConstantSizeParticlePayload;
import com.betterdynfirework.network.ClusteredFireworkPayload;
import com.betterdynfirework.network.ExpandingSphereFireworkPayload;
import com.betterdynfirework.network.SingleLayerFireworkPayload;
import com.betterdynfirework.network.DoubleLayerFireworkPayload;
import com.betterdynfirework.network.LaunchTrajectoryPayload;
import com.betterdynfirework.network.LaunchSparkTrajectoryPayload;
import com.betterdynfirework.network.DoubleHelixSpiralPayload;
import com.betterdynfirework.network.RotatingRingWithDispersionPayload;
import com.betterdynfirework.network.DirectionalFireworkPayload;
import com.betterdynfirework.network.ExpandingTrajectoryPayload;
import com.betterdynfirework.network.SecondaryExplosionType1Payload;
import com.betterdynfirework.network.SecondaryExplosionType2Payload;
import com.betterdynfirework.network.NebulaFireworkPayload;
import com.betterdynfirework.network.SpiralTrajectoryPayload;
import com.betterdynfirework.network.BeamFireworkPayload;
import com.betterdynfirework.network.ContinuousSprayPayload;
import com.betterdynfirework.network.ComboExpandingClusteredPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BetterDynFireworkCommon implements ModInitializer {

    public static final String MOD_ID = "better_dynfirework";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("===========================================");
        LOGGER.info("  BetterDynFirework Common Mod");
        LOGGER.info("  Version: 2.0.0-SNAPSHOT");
        LOGGER.info("===========================================");

        registerPayloadTypes();

        LOGGER.info("BetterDynFirework client companion initialized: S2C payload codecs registered");
    }

    private void registerPayloadTypes() {
        // 注册单个粒子Payload
        PayloadTypeRegistry.clientboundPlay().register(
            ParticlePayload.ID,
            ParticlePayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {}", ParticlePayload.ID.id());

        // 注册批量粒子Payload
        PayloadTypeRegistry.clientboundPlay().register(
            ParticleBatchPayload.ID,
            ParticleBatchPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {}", ParticleBatchPayload.ID.id());

        // 注册恒定大小粒子Payload
        PayloadTypeRegistry.clientboundPlay().register(
            ConstantSizeParticlePayload.ID,
            ConstantSizeParticlePayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {}", ConstantSizeParticlePayload.ID.id());

        // v2.0: Clustered Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            ClusteredFireworkPayload.ID,
            ClusteredFireworkPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", ClusteredFireworkPayload.ID.id());

        // v2.0: Expanding Sphere Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            ExpandingSphereFireworkPayload.ID,
            ExpandingSphereFireworkPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", ExpandingSphereFireworkPayload.ID.id());

        // v2.0: Single Layer Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            SingleLayerFireworkPayload.ID,
            SingleLayerFireworkPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", SingleLayerFireworkPayload.ID.id());

        // v2.0: Double Layer Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            DoubleLayerFireworkPayload.ID,
            DoubleLayerFireworkPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", DoubleLayerFireworkPayload.ID.id());

        // v2.0: Launch Trajectory Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            LaunchTrajectoryPayload.ID,
            LaunchTrajectoryPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", LaunchTrajectoryPayload.ID.id());

        // v2.0: Launch Spark Trajectory Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            LaunchSparkTrajectoryPayload.ID,
            LaunchSparkTrajectoryPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", LaunchSparkTrajectoryPayload.ID.id());

        // v2.0: Double Helix Spiral Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            DoubleHelixSpiralPayload.ID,
            DoubleHelixSpiralPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", DoubleHelixSpiralPayload.ID.id());

        // v2.0: Rotating Ring with Dispersion Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            RotatingRingWithDispersionPayload.ID,
            RotatingRingWithDispersionPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", RotatingRingWithDispersionPayload.ID.id());

        // v2.0: Directional Firework Payload
        PayloadTypeRegistry.clientboundPlay().register(
            DirectionalFireworkPayload.ID,
            DirectionalFireworkPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", DirectionalFireworkPayload.ID.id());

        // v2.0: Expanding Trajectory with Random Offset Payload
        PayloadTypeRegistry.clientboundPlay().register(
            ExpandingTrajectoryPayload.ID,
            ExpandingTrajectoryPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", ExpandingTrajectoryPayload.ID.id());

        // v2.0: Secondary Explosion Type 1 Firework Payload (菊花+白色扩散球面)
        PayloadTypeRegistry.clientboundPlay().register(
            SecondaryExplosionType1Payload.ID,
            SecondaryExplosionType1Payload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", SecondaryExplosionType1Payload.ID.id());

        // v2.0: Secondary Explosion Type 2 Firework Payload (菊花+小single_layer)
        PayloadTypeRegistry.clientboundPlay().register(
            SecondaryExplosionType2Payload.ID,
            SecondaryExplosionType2Payload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", SecondaryExplosionType2Payload.ID.id());

        // v2.0: Nebula Firework Payload (星云烟花)
        PayloadTypeRegistry.clientboundPlay().register(
            NebulaFireworkPayload.ID,
            NebulaFireworkPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", NebulaFireworkPayload.ID.id());

        // v2.0: Spiral Trajectory Payload (螺旋上升轨迹)
        PayloadTypeRegistry.clientboundPlay().register(
            SpiralTrajectoryPayload.ID,
            SpiralTrajectoryPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", SpiralTrajectoryPayload.ID.id());

        // v2.0: Beam Firework Payload (直线束状发射氛围烟花)
        PayloadTypeRegistry.clientboundPlay().register(
            com.betterdynfirework.network.BeamFireworkPayload.ID,
            com.betterdynfirework.network.BeamFireworkPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", com.betterdynfirework.network.BeamFireworkPayload.ID.id());

        // v2.0: Continuous Spray Firework Payload (持续喷射氛围烟花)
        PayloadTypeRegistry.clientboundPlay().register(
            com.betterdynfirework.network.ContinuousSprayPayload.ID,
            com.betterdynfirework.network.ContinuousSprayPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", com.betterdynfirework.network.ContinuousSprayPayload.ID.id());

        // v2.0: Combo Expanding Clustered Firework Payload (组合烟花：扩散球面+集束)
        PayloadTypeRegistry.clientboundPlay().register(
            com.betterdynfirework.network.ComboExpandingClusteredPayload.ID,
            com.betterdynfirework.network.ComboExpandingClusteredPayload.CODEC
        );
        LOGGER.info("Registered S2C Payload type: {} (v2.0)", com.betterdynfirework.network.ComboExpandingClusteredPayload.ID.id());
    }
}
