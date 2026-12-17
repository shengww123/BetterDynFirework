package com.betterdynfirework.paper.protocol;

import org.junit.jupiter.api.Test;

import java.nio.ByteBuffer;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Byte-level regression tests for the 20 wire payloads.
 * Sizes and field order are taken from the original Fabric PacketCodec#encode() implementations.
 */
class ProtocolLayoutTest {

    private static ByteBuffer encode(DfPayload payload) {
        byte[] bytes = PayloadWriter.toBytes(payload);
        assertTrue(bytes.length > 0);
        return ByteBuffer.wrap(bytes);
    }

    @Test
    void channelNamesMatchProtocolIds() {
        assertEquals(76, PayloadWriter.toBytes(sampleParticle()).length);
        assertEquals("better_dynfirework:particle", ParticlePayload.CHANNEL);
        assertEquals("better_dynfirework:particle_batch", ParticleBatchPayload.CHANNEL);
        assertEquals("better_dynfirework:constant_particle", ConstantSizeParticlePayload.CHANNEL);
        assertEquals(20, Channels.ALL.size());
    }

    private static ParticlePayload sampleParticle() {
        // x=1.5, y=2.5, z=3.5, colours 1..6, v = 0.25/0.5/0.75, lifetime 40
        return new ParticlePayload(1.5, 2.5, 3.5, 1, 2, 3, 4, 5, 6, 0.25, 0.5, 0.75, 40);
    }

    @Test
    void particlePayloadIs76BytesBigEndian() {
        ByteBuffer b = encode(sampleParticle());
        assertEquals(76, b.capacity());
        assertEquals(1.5, b.getDouble(0));
        assertEquals(2.5, b.getDouble(8));
        assertEquals(3.5, b.getDouble(16));
        assertEquals(1, b.getInt(24));
        assertEquals(2, b.getInt(28));
        assertEquals(3, b.getInt(32));
        assertEquals(4, b.getInt(36));
        assertEquals(5, b.getInt(40));
        assertEquals(6, b.getInt(44));
        assertEquals(0.25, b.getDouble(48));
        assertEquals(0.5, b.getDouble(56));
        assertEquals(0.75, b.getDouble(64));
        assertEquals(40, b.getInt(72));
    }

    @Test
    void constantSizeParticleIs108BytesAndFieldOrderIsPhysicsFirst() {
        // Command order is size, mass, airResistance, gravity but the wire order is mass, airResistance, gravity, size.
        ConstantSizeParticlePayload p = new ConstantSizeParticlePayload(
                1, 2, 3, 10, 20, 30, 40, 50, 60, 0.5, 0.6, 0.7, 100, 0.02, 3.0, 9.8, 1.5);
        ByteBuffer b = encode(p);
        assertEquals(108, b.capacity());
        assertEquals(100, b.getInt(72));          // lifetime
        assertEquals(0.02, b.getDouble(76));      // mass
        assertEquals(3.0, b.getDouble(84));       // airResistance
        assertEquals(9.8, b.getDouble(92));       // gravity
        assertEquals(1.5, b.getDouble(100));      // size
    }

    @Test
    void singleLayerIs77BytesWithTrailingBoolean() {
        SingleLayerFireworkPayload p = new SingleLayerFireworkPayload(
                1, 2, 3, 255, 0, 0, 0, 0, 255, 20.0, 80, 3.0, 1.0, true);
        ByteBuffer b = encode(p);
        assertEquals(77, b.capacity());
        assertEquals(1.0, b.getDouble(0));
        assertEquals(20.0, b.getDouble(48));
        assertEquals(80, b.getInt(56));
        assertEquals(3.0, b.getDouble(60));
        assertEquals(1.0, b.getDouble(68));
        assertEquals((byte) 1, b.get(76));
    }

    @Test
    void allFireworkPayloadSizes() {
        assertEquals(104, encode(new BeamFireworkPayload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                1, 2, 3, 4, 5, 6, 7, 8)).capacity());
        assertEquals(89, encode(new ClusteredFireworkPayload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                1, 2, 3, 4, 5, 6, false)).capacity());
        assertEquals(117, encode(new ComboExpandingClusteredPayload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, true)).capacity());
        assertEquals(100, encode(new ContinuousSprayPayload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                1, 2, 3, 4, 5, 6, 7, 8)).capacity());
        assertEquals(101, encode(new DirectionalFireworkPayload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                1, 2, 3, 4, 5, 6, 7, true)).capacity());
        assertEquals(128, encode(new DoubleHelixSpiralPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11,
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12)).capacity());
        assertEquals(113, encode(new DoubleLayerFireworkPayload(1, 2, 3,
                1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, false)).capacity());
        assertEquals(77, encode(new ExpandingSphereFireworkPayload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                10, 20, 0.5, 1.5, true)).capacity());
        assertEquals(137, encode(new ExpandingTrajectoryPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                11, 12, 13, 14, 15, true, 16, 17, 18, 19)).capacity());
        assertEquals(97, encode(new LaunchSparkTrajectoryPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                true, 11, 12, 13, 14)).capacity());
        assertEquals(133, encode(new LaunchTrajectoryPayload(1, 2, 3, 4, 5, 6, 1, 2, 3, 4, 5, 6,
                7, 8, 9, 10, 11, true, 12, 13, 14, 15)).capacity());
        assertEquals(76, encode(new NebulaFireworkPayload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                10, 1.5, 2.0, 0.5)).capacity());
        assertEquals(96, encode(new RotatingRingWithDispersionPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                1, 2, 3, 4, 5, 6)).capacity());
        assertEquals(105, encode(new SecondaryExplosionType1Payload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                7, 8, 9, 10, true, 11, 12, 13, 14)).capacity());
        assertEquals(129, encode(new SecondaryExplosionType2Payload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                7, 8, 9, 10, true, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20)).capacity());
        assertEquals(161, encode(new SpiralTrajectoryPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                11, 12, 13, 14, 0.08, 0.15, 0.15, 0.15, true, 15, 16, 17, 18)).capacity());
    }

    @Test
    void spiralHiddenConstantsUseVariableOrder() {
        SpiralTrajectoryPayload p = new SpiralTrajectoryPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                11, 12, 13, 14, 0.08, 0.15, 0.15, 0.15, true, 15, 16, 17, 18);
        ByteBuffer b = encode(p);
        assertEquals(161, b.capacity());
        assertEquals(7.0, b.getDouble(48));   // k
        assertEquals(8.0, b.getDouble(56));   // m0
        assertEquals(9.0, b.getDouble(64));   // duration
        assertEquals(10.0, b.getDouble(72));  // lifetime
        assertEquals(14, b.getInt(104));      // particleCount
        assertEquals(0.08, b.getDouble(108)); // microOffsetStrength
        assertEquals(0.15, b.getDouble(116)); // rangeX
        assertEquals(0.15, b.getDouble(124)); // rangeY
        assertEquals(0.15, b.getDouble(132)); // rangeZ
        assertEquals((byte) 1, b.get(140));   // addShell
        assertEquals(18.0, b.getDouble(153)); // shellSize (last field)
    }

    @Test
    void doubleHelixUsesCenterXCenterZBaseYOrder() {
        DoubleHelixSpiralPayload p = new DoubleHelixSpiralPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11,
                12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23);
        ByteBuffer b = encode(p);
        assertEquals(128, b.capacity());
        assertEquals(1.0, b.getDouble(0));  // centerX
        assertEquals(2.0, b.getDouble(8));  // centerZ
        assertEquals(3.0, b.getDouble(16)); // baseY
        assertEquals(7, b.getInt(48));      // particleDensity
        assertEquals(11, b.getInt(76));     // durationTicks
        assertEquals(23, b.getInt(124));    // endB2
    }

    @Test
    void batchPayloadIsCountPlus124BytesPerParticle() {
        var p1 = ParticleBatchPayload.defaultParticle(1.5, 2.5, 3.5, 1, 2, 3, 4, 5, 6, 0.1, 0.2, 0.3, 50, 0);
        var p2 = ParticleBatchPayload.defaultParticle(4, 5, 6, 7, 8, 9, 10, 11, 12, 0, 0, 0, 60, 3);
        ByteBuffer b = encode(new ParticleBatchPayload(List.of(p1, p2)));
        assertEquals(4 + 124 * 2, b.capacity());
        assertEquals(2, b.getInt(0));
        // first particle record starts at offset 4
        assertEquals(1.5, b.getDouble(4));
        assertEquals(50, b.getInt(4 + 72));   // lifetime
        assertEquals(0, b.getInt(4 + 76));    // tickDelay
        assertEquals(0.02, b.getDouble(4 + 80)); // mass
        assertEquals(3.0, b.getDouble(4 + 88));  // airResistance
        assertEquals(9.8, b.getDouble(4 + 96));  // gravity
        assertEquals(0, b.getInt(4 + 104));   // particleType NORMAL
        assertEquals(0.3, b.getDouble(4 + 108)); // size
        assertEquals(0.0, b.getDouble(4 + 116)); // trajectoryTime
        // second record
        assertEquals(4.0, b.getDouble(4 + 124));
        assertEquals(3, b.getInt(4 + 124 + 76)); // tickDelay
    }

    @Test
    void payloadInterfaceReportsItsChannel() {
        assertTrue(sampleParticle().channel().startsWith("better_dynfirework:"));
        assertEquals(76, PayloadWriter.toBytes(sampleParticle()).length);
    }

    @Test
    void payloadsExposeTheirEffectPositionForDistanceFiltering() {
        // particle: (1.5, 2.5, 3.5) -> distance to (4.5, 5.5, 7.5) = 9 + 9 + 16 = 34
        assertEquals(34.0, sampleParticle().distanceSquaredTo(4.5, 5.5, 7.5), 1e-9);

        SingleLayerFireworkPayload single = new SingleLayerFireworkPayload(
                0, 100, 0, 255, 0, 0, 0, 0, 255, 20.0, 80, 3.0, 1.0, true);
        assertEquals(0.0, single.distanceSquaredTo(0, 100, 0), 1e-9);

        // double helix uses centerX/centerZ/baseY on the wire
        DoubleHelixSpiralPayload helix = new DoubleHelixSpiralPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11,
                12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23);
        // centerX=1, baseY=3, centerZ=2 -> (4,5,6): dx=3, dy=2, dz=4 -> 29
        assertEquals(29.0, helix.distanceSquaredTo(4, 5, 6), 1e-9);

        // rotating ring uses centerX/centerY/centerZ
        RotatingRingWithDispersionPayload ring = new RotatingRingWithDispersionPayload(1, 2, 3, 4, 5, 6, 7, 8, 9, 10,
                1, 2, 3, 4, 5, 6);
        assertEquals(0.0, ring.distanceSquaredTo(1, 2, 3), 1e-9);

        // secondary explosion uses mainX/mainY/mainZ
        SecondaryExplosionType1Payload secondary = new SecondaryExplosionType1Payload(1, 2, 3, 1, 2, 3, 4, 5, 6,
                7, 8, 9, 10, true, 11, 12, 13, 14);
        assertEquals(1.0, secondary.distanceSquaredTo(1, 2, 4), 1e-9);

        // trajectory payloads use the nearer of start and end
        LaunchTrajectoryPayload launch = new LaunchTrajectoryPayload(0, 64, 0, 0, 100, 0, 1, 2, 3, 4, 5, 6,
                7, 8, 9, 10, 11, true, 12, 13, 14, 15);
        assertEquals(36.0, launch.distanceSquaredTo(0, 100, 6), 1e-9);
    }

    @Test
    void batchPayloadDistanceUsesNearestParticle() {
        var p1 = ParticleBatchPayload.defaultParticle(0, 0, 0, 255, 0, 0, 0, 0, 255, 0, 0, 0, 20, 0);
        var p2 = ParticleBatchPayload.defaultParticle(10, 0, 0, 255, 0, 0, 0, 0, 255, 0, 0, 0, 20, 0);
        ParticleBatchPayload batch = new ParticleBatchPayload(List.of(p1, p2));
        assertEquals(0.0, batch.distanceSquaredTo(10, 0, 0), 1e-9);
        // (8,6,0): p1 -> 100, p2 -> 4 + 36 = 40 -> nearest is p2
        assertEquals(40.0, batch.distanceSquaredTo(8, 6, 0), 1e-9);
        // (2,0,0): p1 -> 4, p2 -> 64 -> nearest is p1
        assertEquals(4.0, batch.distanceSquaredTo(2, 0, 0), 1e-9);
        // empty batch has no position
        assertTrue(new ParticleBatchPayload(List.of()).distanceSquaredTo(0, 0, 0) < 0);
    }
}
