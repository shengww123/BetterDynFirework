package com.betterdynfirework.client;

import com.betterdynfirework.client.command.ConfigClientCommand;
import com.betterdynfirework.client.network.ParticleBatchPacketHandler;
import com.betterdynfirework.client.network.ParticleBatchPayload;
import com.betterdynfirework.client.network.ParticlePacketHandler;
import com.betterdynfirework.client.network.ParticlePayload;
import com.betterdynfirework.client.network.ConstantSizeParticlePayload;
import com.betterdynfirework.client.particle.CustomGlowParticle;
import com.betterdynfirework.client.particle.ConstantSizeParticle;
import com.betterdynfirework.client.particle.ParticleScheduler;
import com.betterdynfirework.fireworks.ClusteredFirework;
import com.betterdynfirework.fireworks.ExpandingSphereFirework;
import com.betterdynfirework.fireworks.SingleLayerFirework;
import com.betterdynfirework.fireworks.DoubleLayerFirework;
import com.betterdynfirework.fireworks.LaunchTrajectory;
import com.betterdynfirework.fireworks.LaunchSparkTrajectory;
import com.betterdynfirework.fireworks.DoubleHelixSpiral;
import com.betterdynfirework.fireworks.RotatingRingWithDispersion;
import com.betterdynfirework.fireworks.DirectionalFirework;
import com.betterdynfirework.fireworks.ExpandingTrajectoryWithRandomOffset;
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
import com.betterdynfirework.fireworks.SecondaryExplosionType1Firework;
import com.betterdynfirework.fireworks.SecondaryExplosionType2Firework;
import com.betterdynfirework.client.network.NebulaFireworkPacketHandler;
import com.betterdynfirework.client.network.SpiralTrajectoryPacketHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BetterDynFireworkClient implements ClientModInitializer {

    public static final String MOD_ID = "better_dynfirework";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final SimpleParticleType CUSTOM_GLOW_PARTICLE = 
        FabricParticleTypes.simple(true);
    
    public static final SimpleParticleType CONSTANT_SIZE_PARTICLE = 
        FabricParticleTypes.simple(true);

    public static final Identifier PARTICLE_CHANNEL =
        Identifier.fromNamespaceAndPath("better_dynfirework", "particle");

    private static com.betterdynfirework.client.particle.CustomGlowParticle.Factory particleFactory;
    private static com.betterdynfirework.client.particle.ConstantSizeParticle.Factory constantSizeParticleFactory;

    @Override
    public void onInitializeClient() {
        LOGGER.info("===========================================");
        LOGGER.info("  BetterDynFirework Client Mod");
        LOGGER.info("  Version: 2.0.0-SNAPSHOT");
        LOGGER.info("===========================================");

        registerParticleTypes();
        registerParticleFactories();
        registerNetworkHandlers();
        registerClientTickHandler();
        registerConnectionHandlers();
        registerClientCommands();

        LOGGER.info("BetterDynFirework Client Mod loaded successfully!");
        LOGGER.info("Custom particle types and network handlers registered");
        LOGGER.info("Note: S2C Payload is registered in BetterDynFireworkCommon (main entrypoint)");
    }

    private void registerParticleTypes() {
        Registry.register(
            BuiltInRegistries.PARTICLE_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "custom_glow"),
            CUSTOM_GLOW_PARTICLE
        );
        LOGGER.info("Registered particle type: custom_glow");

        Registry.register(
            BuiltInRegistries.PARTICLE_TYPE,
            Identifier.fromNamespaceAndPath(MOD_ID, "constant_glow"),
            CONSTANT_SIZE_PARTICLE
        );
        LOGGER.info("Registered particle type: constant_glow");
    }

    private void registerParticleFactories() {
        ParticleProviderRegistry.getInstance().register(
            CUSTOM_GLOW_PARTICLE,
            (spriteProvider) -> {
                BetterDynFireworkClient.particleFactory = new CustomGlowParticle.Factory(spriteProvider);
                return BetterDynFireworkClient.particleFactory;
            }
        );
        LOGGER.info("Registered particle factory: custom_glow");
        
        ParticleProviderRegistry.getInstance().register(
            CONSTANT_SIZE_PARTICLE,
            (spriteProvider) -> {
                BetterDynFireworkClient.constantSizeParticleFactory = new ConstantSizeParticle.Factory(spriteProvider);
                return BetterDynFireworkClient.constantSizeParticleFactory;
            }
        );
        LOGGER.info("Registered particle factory: constant_glow");
    }

    public static CustomGlowParticle.Factory getParticleFactory() {
        return particleFactory;
    }
    
    public static ConstantSizeParticle.Factory getConstantSizeParticleFactory() {
        return constantSizeParticleFactory;
    }

    private void registerNetworkHandlers() {
        // 注册单个粒子接收器
        ClientPlayNetworking.registerGlobalReceiver(
            ParticlePayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    ParticlePacketHandler.handle(context.client(), payload);
                });
            }
        );
        LOGGER.info("Registered network receiver: {}", ParticlePayload.ID.id());
        
        // 注册批量粒子接收器
        ClientPlayNetworking.registerGlobalReceiver(
            ParticleBatchPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    ParticleBatchPacketHandler.handle(context.client(), payload);
                });
            }
        );
        LOGGER.info("Registered network receiver: {}", ParticleBatchPayload.ID.id());
        
        // 注册恒定大小粒子接收器
        ClientPlayNetworking.registerGlobalReceiver(
            ConstantSizeParticlePayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    if (context.client().level != null && constantSizeParticleFactory != null) {
                        context.client().particleEngine.add(
                            constantSizeParticleFactory.createParticle(
                                context.client().level,
                                payload.x(), payload.y(), payload.z(),
                                payload.vx(), payload.vy(), payload.vz(),
                                payload.startR(), payload.startG(), payload.startB(),
                                payload.endR(), payload.endG(), payload.endB(),
                                payload.lifetime(),
                                payload.mass(),
                                payload.airResistance(),
                                payload.gravity(),
                                payload.size(),
                                false  // 默认启用渐出效果
                            )
                        );
                    }
                });
            }
        );
        LOGGER.info("Registered network receiver: {}", ConstantSizeParticlePayload.ID.id());
        
        // v2.0: Handle clustered firework
        ClientPlayNetworking.registerGlobalReceiver(
            ClusteredFireworkPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    ClusteredFirework.generate(
                        context.client(),
                        payload.x(), payload.y(), payload.z(),
                        payload.startR(), payload.startG(), payload.startB(),
                        payload.endR(), payload.endG(), payload.endB(),
                        payload.speed(),
                        payload.directionCount(),
                        payload.trackCount(),
                        payload.spreadAngle(),
                        payload.duration(),
                        payload.lifetime(),
                        payload.enableTailFlicker()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", ClusteredFireworkPayload.ID.id());
        
        // v2.0: Handle expanding sphere firework
        ClientPlayNetworking.registerGlobalReceiver(
            ExpandingSphereFireworkPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    ExpandingSphereFirework.generate(
                        context.client(),
                        payload.x(), payload.y(), payload.z(),
                        payload.startR(), payload.startG(), payload.startB(),
                        payload.endR(), payload.endG(), payload.endB(),
                        payload.radius(),
                        payload.particleCount(),
                        payload.radialSpeed(),
                        payload.lifetime(),
                        payload.enableTailFlicker()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", ExpandingSphereFireworkPayload.ID.id());
        
        // v2.0: Handle single layer firework
        ClientPlayNetworking.registerGlobalReceiver(
            SingleLayerFireworkPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    SingleLayerFirework.generate(
                        context.client(),
                        payload.x(), payload.y(), payload.z(),
                        payload.startR(), payload.startG(), payload.startB(),
                        payload.endR(), payload.endG(), payload.endB(),
                        payload.speed(),
                        payload.particleCount(),
                        payload.duration(),
                        payload.lifetime(),
                        payload.enableTailFlicker()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", SingleLayerFireworkPayload.ID.id());
        
        // v2.0: Handle double layer firework
        ClientPlayNetworking.registerGlobalReceiver(
            DoubleLayerFireworkPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    DoubleLayerFirework.generate(
                        context.client(),
                        payload.x(), payload.y(), payload.z(),
                        payload.innerStartR(), payload.innerStartG(), payload.innerStartB(),
                        payload.innerEndR(), payload.innerEndG(), payload.innerEndB(),
                        payload.outerStartR(), payload.outerStartG(), payload.outerStartB(),
                        payload.outerEndR(), payload.outerEndG(), payload.outerEndB(),
                        payload.innerSpeed(),
                        payload.outerSpeed(),
                        payload.innerParticleCount(),
                        payload.outerParticleCount(),
                        payload.duration(),
                        payload.lifetime(),
                        payload.enableTailFlicker()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", DoubleLayerFireworkPayload.ID.id());
        
        // v2.0: Handle launch trajectory firework
        ClientPlayNetworking.registerGlobalReceiver(
            LaunchTrajectoryPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    LaunchTrajectory.generate(
                        context.client(),
                        payload.x0(), payload.y0(), payload.z0(),
                        payload.x1(), payload.y1(), payload.z1(),
                        payload.startR(), payload.startG(), payload.startB(),
                        payload.endR(), payload.endG(), payload.endB(),
                        payload.duration(),
                        payload.k(),
                        payload.m0(),
                        payload.lifetime(),
                        payload.rho(),
                        payload.addShell(),
                        payload.shellR(), payload.shellG(), payload.shellB(),
                        payload.shellSize()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", LaunchTrajectoryPayload.ID.id());
        
        // v2.0: Handle launch spark trajectory firework
        ClientPlayNetworking.registerGlobalReceiver(
            LaunchSparkTrajectoryPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    LaunchSparkTrajectory.generate(
                        context.client(),
                        payload.x0(), payload.y0(), payload.z0(),
                        payload.x1(), payload.y1(), payload.z1(),
                        payload.duration(),
                        payload.k(),
                        payload.m0(),
                        payload.particleCount(),
                        payload.addShell(),
                        payload.shellR(), payload.shellG(), payload.shellB(),
                        payload.shellSize()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", LaunchSparkTrajectoryPayload.ID.id());
        
        // v2.0: Handle double helix spiral firework
        ClientPlayNetworking.registerGlobalReceiver(
            DoubleHelixSpiralPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    DoubleHelixSpiral.generate(
                        context.client(),
                        payload.centerX(), payload.centerZ(),
                        payload.baseY(),
                        payload.helixRadius(),
                        payload.riseSpeed(),
                        payload.rotationSpeed(),
                        payload.particleDensity(),
                        payload.minVy(),
                        payload.maxVy(),
                        payload.lifetime(),
                        payload.durationTicks(),
                        payload.startR1(), payload.startG1(), payload.startB1(),
                        payload.endR1(), payload.endG1(), payload.endB1(),
                        payload.startR2(), payload.startG2(), payload.startB2(),
                        payload.endR2(), payload.endG2(), payload.endB2()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", DoubleHelixSpiralPayload.ID.id());
        
        // v2.0: Handle rotating ring with dispersion firework
        ClientPlayNetworking.registerGlobalReceiver(
            RotatingRingWithDispersionPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    RotatingRingWithDispersion.generate(
                        context.client(),
                        payload.centerX(), payload.centerY(), payload.centerZ(),
                        payload.ringRadius(),
                        payload.tubeRadius(),
                        payload.rotationSpeed(),
                        payload.particleDensity(),
                        payload.radialVelocity(),
                        payload.lifetime(),
                        payload.durationTicks(),
                        payload.startR(), payload.startG(), payload.startB(),
                        payload.endR(), payload.endG(), payload.endB()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", RotatingRingWithDispersionPayload.ID.id());
        
        // v2.0: Handle directional firework
        ClientPlayNetworking.registerGlobalReceiver(
            DirectionalFireworkPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    DirectionalFirework.generate(
                        context.client(),
                        payload.x(), payload.y(), payload.z(),
                        payload.startR(), payload.startG(), payload.startB(),
                        payload.endR(), payload.endG(), payload.endB(),
                        payload.speed(),
                        payload.directionHorizontalAngle(),
                        payload.directionVerticalAngle(),
                        payload.spreadAngle(),
                        payload.trackCount(),
                        payload.duration(),
                        payload.lifetime(),
                        payload.enableTailFlicker()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", DirectionalFireworkPayload.ID.id());
        
        // v2.0: Handle expanding trajectory with random offset
        ClientPlayNetworking.registerGlobalReceiver(
            ExpandingTrajectoryPayload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    ExpandingTrajectoryWithRandomOffset.generate(
                        context.client(),
                        payload.x0(), payload.y0(), payload.z0(),
                        payload.x1(), payload.y1(), payload.z1(),
                        payload.k(), payload.m0(),
                        payload.duration(),
                        payload.lifetime(),
                        payload.rangeX(), payload.rangeY(), payload.rangeZ(),
                        payload.particleCount(),
                        payload.speedFactor(),
                        payload.addShell(),
                        payload.shellR(), payload.shellG(), payload.shellB(),
                        payload.shellSize()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", ExpandingTrajectoryPayload.ID.id());
        
        // v2.0: Handle secondary explosion type 1 firework (singlelayer + expanding)
        ClientPlayNetworking.registerGlobalReceiver(
            com.betterdynfirework.network.SecondaryExplosionType1Payload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    com.betterdynfirework.fireworks.SecondaryExplosionType1Firework.generate(
                        context.client(),
                        payload.mainX(), payload.mainY(), payload.mainZ(),
                        payload.mainStartR(), payload.mainStartG(), payload.mainStartB(),
                        payload.mainEndR(), payload.mainEndG(), payload.mainEndB(),
                        payload.mainSpeed(),
                        payload.mainParticleCount(),
                        payload.mainDuration(),
                        payload.mainLifetime(),
                        payload.mainEnableTailFlicker(),
                        payload.secondaryRadius(),
                        payload.secondaryParticleCount(),
                        payload.secondaryRadialSpeed(),
                        payload.secondaryLifetime()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", com.betterdynfirework.network.SecondaryExplosionType1Payload.ID.id());
        
        // v2.0: Handle secondary explosion type 2 firework (singlelayer + singlelayer)
        ClientPlayNetworking.registerGlobalReceiver(
            com.betterdynfirework.network.SecondaryExplosionType2Payload.ID,
            (payload, context) -> {
                context.client().execute(() -> {
                    com.betterdynfirework.fireworks.SecondaryExplosionType2Firework.generate(
                        context.client(),
                        payload.mainX(), payload.mainY(), payload.mainZ(),
                        payload.mainStartR(), payload.mainStartG(), payload.mainStartB(),
                        payload.mainEndR(), payload.mainEndG(), payload.mainEndB(),
                        payload.mainSpeed(),
                        payload.mainParticleCount(),
                        payload.mainDuration(),
                        payload.mainLifetime(),
                        payload.mainEnableTailFlicker(),
                        payload.secondaryStartR(), payload.secondaryStartG(), payload.secondaryStartB(),
                        payload.secondaryEndR(), payload.secondaryEndG(), payload.secondaryEndB(),
                        payload.secondarySpeed(),
                        payload.secondaryParticleCount(),
                        payload.secondaryDuration(),
                        payload.secondaryLifetime()
                    );
                });
            }
        );
        LOGGER.info("Registered network receiver: {} (v2.0)", com.betterdynfirework.network.SecondaryExplosionType2Payload.ID.id());
        
        // v2.0: Handle nebula firework (星云烟花)
        NebulaFireworkPacketHandler.register();
        LOGGER.info("Registered network receiver: {} (v2.0)", NebulaFireworkPayload.ID.id());
        
        // v2.0: Handle spiral trajectory (螺旋上升轨迹)
        SpiralTrajectoryPacketHandler.register();
        LOGGER.info("Registered network receiver: {} (v2.0)", SpiralTrajectoryPayload.ID.id());
        
        // v2.0: Handle beam firework (直线束状发射氛围烟花)
        com.betterdynfirework.client.network.BeamFireworkPacketHandler.register();
        LOGGER.info("Registered network receiver: {} (v2.0)", com.betterdynfirework.network.BeamFireworkPayload.ID.id());
        
        // v2.0: Handle continuous spray firework (持续喷射氛围烟花)
        com.betterdynfirework.client.network.ContinuousSprayPacketHandler.register();
        LOGGER.info("Registered network receiver: {} (v2.0)", com.betterdynfirework.network.ContinuousSprayPayload.ID.id());
        
        // v2.0: Handle combo expanding clustered firework (组合烟花：扩散球面+集束)
        com.betterdynfirework.client.network.ComboExpandingClusteredPacketHandler.register();
        LOGGER.info("Registered network receiver: {} (v2.0)", com.betterdynfirework.network.ComboExpandingClusteredPayload.ID.id());
    }

    private void registerClientTickHandler() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            ParticleScheduler.tick(client);
        });
        LOGGER.info("Registered client tick handler for particle scheduling");
    }

    private void registerConnectionHandlers() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ParticleScheduler.reset();
            LOGGER.info("Connection lost, particle scheduler reset");
        });
        LOGGER.info("Registered connection handlers");
    }
    
    private void registerClientCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> {
            ConfigClientCommand.register(dispatcher);
        });
        LOGGER.info("Registered client commands (dfconfig)");
    }
}

