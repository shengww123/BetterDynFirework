package com.betterdynfirework.paper.protocol;

import java.util.List;

/** All 20 clientbound plugin-message channels of the BetterDynFirework protocol. */
public final class Channels {

    private Channels() {
    }

    public static final String BEAM_FIREWORK = "better_dynfirework:beam_firework";
    public static final String CLUSTERED = "better_dynfirework:clustered";
    public static final String COMBO_EXPANDING_CLUSTERED = "better_dynfirework:combo_expanding_clustered";
    public static final String CONSTANT_PARTICLE = "better_dynfirework:constant_particle";
    public static final String CONTINUOUS_SPRAY = "better_dynfirework:continuous_spray";
    public static final String DIRECTIONAL_FIREWORK = "better_dynfirework:directional_firework";
    public static final String DOUBLE_HELIX = "better_dynfirework:double_helix";
    public static final String DOUBLE_LAYER = "better_dynfirework:double_layer";
    public static final String EXPANDING_SPHERE = "better_dynfirework:expanding_sphere";
    public static final String EXPANDING_TRAJECTORY = "better_dynfirework:expanding_trajectory";
    public static final String LAUNCH_SPARK = "better_dynfirework:launch_spark";
    public static final String LAUNCH_TRAJECTORY = "better_dynfirework:launch_trajectory";
    public static final String NEBULA_FIREWORK = "better_dynfirework:nebula_firework";
    public static final String PARTICLE = "better_dynfirework:particle";
    public static final String PARTICLE_BATCH = "better_dynfirework:particle_batch";
    public static final String ROTATING_RING = "better_dynfirework:rotating_ring";
    public static final String SECONDARY_EXPLOSION_TYPE1 = "better_dynfirework:secondary_explosion_type1";
    public static final String SECONDARY_EXPLOSION_TYPE2 = "better_dynfirework:secondary_explosion_type2";
    public static final String SINGLE_LAYER = "better_dynfirework:single_layer";
    public static final String SPIRAL_TRAJECTORY = "better_dynfirework:spiral_trajectory";

    /** Immutable list of every channel the plugin registers as outgoing. */
    public static final List<String> ALL = List.of(
            BEAM_FIREWORK,
            CLUSTERED,
            COMBO_EXPANDING_CLUSTERED,
            CONSTANT_PARTICLE,
            CONTINUOUS_SPRAY,
            DIRECTIONAL_FIREWORK,
            DOUBLE_HELIX,
            DOUBLE_LAYER,
            EXPANDING_SPHERE,
            EXPANDING_TRAJECTORY,
            LAUNCH_SPARK,
            LAUNCH_TRAJECTORY,
            NEBULA_FIREWORK,
            PARTICLE,
            PARTICLE_BATCH,
            ROTATING_RING,
            SECONDARY_EXPLOSION_TYPE1,
            SECONDARY_EXPLOSION_TYPE2,
            SINGLE_LAYER,
            SPIRAL_TRAJECTORY
    );
}
