package com.betterdynfirework.paper.command;

import com.betterdynfirework.paper.BetterDynFireworkRuntime;
import com.betterdynfirework.paper.protocol.*;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.math.FinePosition;

import java.util.List;

import static com.betterdynfirework.paper.command.CmdUtil.b;
import static com.betterdynfirework.paper.command.CmdUtil.chain;
import static com.betterdynfirework.paper.command.CmdUtil.d;
import static com.betterdynfirework.paper.command.CmdUtil.dbl;
import static com.betterdynfirework.paper.command.CmdUtil.i;
import static com.betterdynfirework.paper.command.CmdUtil.nest;
import static com.betterdynfirework.paper.command.CmdUtil.position;
import static com.betterdynfirework.paper.command.CmdUtil.positiveInt;
import static com.betterdynfirework.paper.command.CmdUtil.rgb;

/**
 * Ports the 16 {@code /df <type> ...} firework commands.
 * <p>
 * Coordinates registered with {@link CmdUtil#position(String)} support {@code ~} / {@code ^};
 * the trajectory-style commands (launch, launchspark, doublehelix, rotatingring, expandingtraj, spiral)
 * take six/three plain double coordinates exactly like the original mod (absolute only).
 */
public final class DfShowCommand {

    private DfShowCommand() {
    }

    public static void register(Commands commands) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("df")
                .requires(CmdUtil::allowed);
        root.then(clustered());
        root.then(expanding());
        root.then(singleLayer());
        root.then(doubleLayer());
        root.then(launch());
        root.then(launchSpark());
        root.then(doubleHelix());
        root.then(rotatingRing());
        root.then(directional());
        root.then(expandingTrajectory());
        root.then(secondaryExplosion());
        root.then(nebula());
        root.then(spiral());
        root.then(beam());
        root.then(spray());
        root.then(comboExpandingClustered());
        commands.register(root.build());
    }

    private static String fmt3(double x, double y, double z) {
        return String.format("(%.1f, %.1f, %.1f)", x, y, z);
    }

    // ------------------------------------------------------------------ clustered

    private static ArgumentBuilder<CommandSourceStack, ?> clustered() {
        return Commands.literal("clustered")
                .then(nest(chain(
                        position("position"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2"),
                        dbl("speed"),
                        positiveInt("direction_count"),
                        positiveInt("track_count"),
                        dbl("spread"), dbl("duration"), dbl("lifetime"),
                        CmdUtil.bool("enable_tail_flicker").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                ClusteredFireworkPayload payload = new ClusteredFireworkPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                                        i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                                        d(ctx, "speed"), i(ctx, "direction_count"), i(ctx, "track_count"),
                                        d(ctx, "spread"), d(ctx, "duration"), d(ctx, "lifetime"),
                                        b(ctx, "enable_tail_flicker"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Clustered firework spawned at " + fmt3(p.x(), p.y(), p.z()));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ expanding

    private static ArgumentBuilder<CommandSourceStack, ?> expanding() {
        return Commands.literal("expanding")
                .then(nest(chain(
                        position("position"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2"),
                        dbl("radius"), positiveInt("particle_count"), dbl("radial_speed"), dbl("lifetime"),
                        CmdUtil.bool("enable_tail_flicker").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                ExpandingSphereFireworkPayload payload = new ExpandingSphereFireworkPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                                        i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                                        d(ctx, "radius"), i(ctx, "particle_count"),
                                        d(ctx, "radial_speed"), d(ctx, "lifetime"),
                                        b(ctx, "enable_tail_flicker"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Expanding sphere firework spawned at " + fmt3(p.x(), p.y(), p.z()));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ singlelayer

    private static ArgumentBuilder<CommandSourceStack, ?> singleLayer() {
        return Commands.literal("singlelayer")
                .then(nest(chain(
                        position("position"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2"),
                        dbl("speed"), positiveInt("particle_count"), dbl("duration"), dbl("lifetime"),
                        CmdUtil.bool("enable_tail_flicker").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                SingleLayerFireworkPayload payload = new SingleLayerFireworkPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                                        i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                                        d(ctx, "speed"), i(ctx, "particle_count"),
                                        d(ctx, "duration"), d(ctx, "lifetime"),
                                        b(ctx, "enable_tail_flicker"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Single layer firework spawned at " + fmt3(p.x(), p.y(), p.z()));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ doublelayer

    private static ArgumentBuilder<CommandSourceStack, ?> doubleLayer() {
        return Commands.literal("doublelayer")
                .then(nest(chain(
                        position("position"),
                        rgb("inner_r1"), rgb("inner_g1"), rgb("inner_b1"),
                        rgb("inner_r2"), rgb("inner_g2"), rgb("inner_b2"),
                        rgb("outer_r1"), rgb("outer_g1"), rgb("outer_b1"),
                        rgb("outer_r2"), rgb("outer_g2"), rgb("outer_b2"),
                        dbl("inner_speed"), dbl("outer_speed"),
                        positiveInt("inner_particle_count"), positiveInt("outer_particle_count"),
                        dbl("duration"), dbl("lifetime"),
                        CmdUtil.bool("enable_tail_flicker").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                DoubleLayerFireworkPayload payload = new DoubleLayerFireworkPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "inner_r1"), i(ctx, "inner_g1"), i(ctx, "inner_b1"),
                                        i(ctx, "inner_r2"), i(ctx, "inner_g2"), i(ctx, "inner_b2"),
                                        i(ctx, "outer_r1"), i(ctx, "outer_g1"), i(ctx, "outer_b1"),
                                        i(ctx, "outer_r2"), i(ctx, "outer_g2"), i(ctx, "outer_b2"),
                                        d(ctx, "inner_speed"), d(ctx, "outer_speed"),
                                        i(ctx, "inner_particle_count"), i(ctx, "outer_particle_count"),
                                        d(ctx, "duration"), d(ctx, "lifetime"),
                                        b(ctx, "enable_tail_flicker"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Double layer firework spawned at " + fmt3(p.x(), p.y(), p.z()));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ launch

    private static ArgumentBuilder<CommandSourceStack, ?> launch() {
        return Commands.literal("launch")
                .then(nest(chain(
                        dbl("x0"), dbl("y0"), dbl("z0"),
                        dbl("x1"), dbl("y1"), dbl("z1"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2"),
                        dbl("duration"), dbl("k"), dbl("m0"), dbl("lifetime"), dbl("rho"),
                        CmdUtil.bool("add_shell"),
                        rgb("shell_r"), rgb("shell_g"), rgb("shell_b"), dbl("shell_size")
                                .executes(ctx -> {
                                    try {
                                        LaunchTrajectoryPayload payload = new LaunchTrajectoryPayload(
                                                d(ctx, "x0"), d(ctx, "y0"), d(ctx, "z0"),
                                                d(ctx, "x1"), d(ctx, "y1"), d(ctx, "z1"),
                                                i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                                                i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                                                d(ctx, "duration"), d(ctx, "k"), d(ctx, "m0"),
                                                d(ctx, "lifetime"), d(ctx, "rho"),
                                                b(ctx, "add_shell"),
                                                i(ctx, "shell_r"), i(ctx, "shell_g"), i(ctx, "shell_b"),
                                                d(ctx, "shell_size"));
                                        BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                        CmdUtil.spawnSuccess(ctx.getSource(), "Launch trajectory spawned from "
                                                + fmt3(d(ctx, "x0"), d(ctx, "y0"), d(ctx, "z0")) + " to "
                                                + fmt3(d(ctx, "x1"), d(ctx, "y1"), d(ctx, "z1")));
                                        return 1;
                                    } catch (Exception e) {
                                        return CmdUtil.error(ctx.getSource(), e);
                                    }
                                })
                )));
    }

    // ------------------------------------------------------------------ launchspark

    private static ArgumentBuilder<CommandSourceStack, ?> launchSpark() {
        return Commands.literal("launchspark")
                .then(nest(chain(
                        dbl("x0"), dbl("y0"), dbl("z0"),
                        dbl("x1"), dbl("y1"), dbl("z1"),
                        dbl("duration"), dbl("k"), dbl("m0"),
                        positiveInt("particle_count"),
                        CmdUtil.bool("add_shell"),
                        rgb("shell_r"), rgb("shell_g"), rgb("shell_b"), dbl("shell_size")
                                .executes(ctx -> {
                                    try {
                                        LaunchSparkTrajectoryPayload payload = new LaunchSparkTrajectoryPayload(
                                                d(ctx, "x0"), d(ctx, "y0"), d(ctx, "z0"),
                                                d(ctx, "x1"), d(ctx, "y1"), d(ctx, "z1"),
                                                d(ctx, "duration"), d(ctx, "k"), d(ctx, "m0"),
                                                i(ctx, "particle_count"),
                                                b(ctx, "add_shell"),
                                                i(ctx, "shell_r"), i(ctx, "shell_g"), i(ctx, "shell_b"),
                                                d(ctx, "shell_size"));
                                        BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                        CmdUtil.spawnSuccess(ctx.getSource(), "Launch spark trajectory spawned from "
                                                + fmt3(d(ctx, "x0"), d(ctx, "y0"), d(ctx, "z0")) + " to "
                                                + fmt3(d(ctx, "x1"), d(ctx, "y1"), d(ctx, "z1")));
                                        return 1;
                                    } catch (Exception e) {
                                        return CmdUtil.error(ctx.getSource(), e);
                                    }
                                })
                )));
    }

    // ------------------------------------------------------------------ doublehelix

    private static ArgumentBuilder<CommandSourceStack, ?> doubleHelix() {
        return Commands.literal("doublehelix")
                .then(nest(chain(
                        dbl("center_x"), dbl("center_z"), dbl("base_y"),
                        dbl("helix_radius"), dbl("rise_speed"), dbl("rotation_speed"),
                        positiveInt("particle_density"),
                        dbl("min_vy"), dbl("max_vy"), dbl("lifetime"),
                        positiveInt("duration_ticks"),
                        rgb("sr1"), rgb("sg1"), rgb("sb1"),
                        rgb("er1"), rgb("eg1"), rgb("eb1"),
                        rgb("sr2"), rgb("sg2"), rgb("sb2"),
                        rgb("er2"), rgb("eg2"), rgb("eb2").executes(ctx -> {
                            try {
                                double centerX = d(ctx, "center_x");
                                double centerZ = d(ctx, "center_z");
                                double baseY = d(ctx, "base_y");
                                DoubleHelixSpiralPayload payload = new DoubleHelixSpiralPayload(
                                        centerX, centerZ, baseY,
                                        d(ctx, "helix_radius"), d(ctx, "rise_speed"), d(ctx, "rotation_speed"),
                                        i(ctx, "particle_density"), d(ctx, "min_vy"), d(ctx, "max_vy"),
                                        d(ctx, "lifetime"), i(ctx, "duration_ticks"),
                                        i(ctx, "sr1"), i(ctx, "sg1"), i(ctx, "sb1"),
                                        i(ctx, "er1"), i(ctx, "eg1"), i(ctx, "eb1"),
                                        i(ctx, "sr2"), i(ctx, "sg2"), i(ctx, "sb2"),
                                        i(ctx, "er2"), i(ctx, "eg2"), i(ctx, "eb2"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Double helix spiral spawned at "
                                        + String.format("(%.1f, %.1f)", centerX, centerZ) + ", base Y: " + baseY);
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ rotatingring

    private static ArgumentBuilder<CommandSourceStack, ?> rotatingRing() {
        return Commands.literal("rotatingring")
                .then(nest(chain(
                        dbl("center_x"), dbl("center_y"), dbl("center_z"),
                        dbl("ring_radius"), dbl("tube_radius"), dbl("rotation_speed"),
                        positiveInt("particle_density"),
                        dbl("radial_velocity"), dbl("lifetime"),
                        positiveInt("duration_ticks"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2").executes(ctx -> {
                            try {
                                RotatingRingWithDispersionPayload payload = new RotatingRingWithDispersionPayload(
                                        d(ctx, "center_x"), d(ctx, "center_y"), d(ctx, "center_z"),
                                        d(ctx, "ring_radius"), d(ctx, "tube_radius"), d(ctx, "rotation_speed"),
                                        i(ctx, "particle_density"), d(ctx, "radial_velocity"),
                                        d(ctx, "lifetime"), i(ctx, "duration_ticks"),
                                        i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                                        i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Rotating ring spawned at "
                                        + fmt3(d(ctx, "center_x"), d(ctx, "center_y"), d(ctx, "center_z")));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ directional

    private static ArgumentBuilder<CommandSourceStack, ?> directional() {
        return Commands.literal("directional")
                .then(nest(chain(
                        position("position"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2"),
                        dbl("speed"), dbl("direction_h_angle"), dbl("direction_v_angle"),
                        dbl("spread_angle"), positiveInt("track_count"),
                        dbl("duration"), dbl("lifetime"),
                        CmdUtil.bool("enable_tail_flicker").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                DirectionalFireworkPayload payload = new DirectionalFireworkPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                                        i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                                        d(ctx, "speed"), d(ctx, "direction_h_angle"), d(ctx, "direction_v_angle"),
                                        d(ctx, "spread_angle"), i(ctx, "track_count"),
                                        d(ctx, "duration"), d(ctx, "lifetime"),
                                        b(ctx, "enable_tail_flicker"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Directional firework spawned at " + fmt3(p.x(), p.y(), p.z()));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ expandingtraj

    private static ArgumentBuilder<CommandSourceStack, ?> expandingTrajectory() {
        return Commands.literal("expandingtraj")
                .then(nest(chain(
                        dbl("x0"), dbl("y0"), dbl("z0"),
                        dbl("x1"), dbl("y1"), dbl("z1"),
                        dbl("k"), dbl("m0"), dbl("duration"), dbl("lifetime"),
                        dbl("range_x"), dbl("range_y"), dbl("range_z"),
                        positiveInt("particle_count"), dbl("speed_factor"),
                        CmdUtil.bool("add_shell"),
                        rgb("shell_r"), rgb("shell_g"), rgb("shell_b"), dbl("shell_size")
                                .executes(ctx -> {
                                    try {
                                        ExpandingTrajectoryPayload payload = new ExpandingTrajectoryPayload(
                                                d(ctx, "x0"), d(ctx, "y0"), d(ctx, "z0"),
                                                d(ctx, "x1"), d(ctx, "y1"), d(ctx, "z1"),
                                                d(ctx, "k"), d(ctx, "m0"), d(ctx, "duration"), d(ctx, "lifetime"),
                                                d(ctx, "range_x"), d(ctx, "range_y"), d(ctx, "range_z"),
                                                i(ctx, "particle_count"), d(ctx, "speed_factor"),
                                                b(ctx, "add_shell"),
                                                i(ctx, "shell_r"), i(ctx, "shell_g"), i(ctx, "shell_b"),
                                                d(ctx, "shell_size"));
                                        BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                        CmdUtil.spawnSuccess(ctx.getSource(), "Expanding trajectory spawned from "
                                                + fmt3(d(ctx, "x0"), d(ctx, "y0"), d(ctx, "z0")) + " to "
                                                + fmt3(d(ctx, "x1"), d(ctx, "y1"), d(ctx, "z1")));
                                        return 1;
                                    } catch (Exception e) {
                                        return CmdUtil.error(ctx.getSource(), e);
                                    }
                                })
                )));
    }

    // ------------------------------------------------------------------ secondaryexplosion

    private static ArgumentBuilder<CommandSourceStack, ?> secondaryExplosion() {
        RequiredArgumentBuilder<CommandSourceStack, Boolean> mainLast = CmdUtil.bool("main_enable_tail_flicker");

        mainLast.then(Commands.literal("expanding")
                .then(nest(chain(
                        dbl("secondary_radius"),
                        positiveInt("secondary_particle_count"),
                        dbl("secondary_radial_speed"),
                        dbl("secondary_lifetime").executes(ctx -> {
                            try {
                                FinePosition mp = position(ctx, "main_position");
                                SecondaryExplosionType1Payload payload = new SecondaryExplosionType1Payload(
                                        mp.x(), mp.y(), mp.z(),
                                        i(ctx, "main_r1"), i(ctx, "main_g1"), i(ctx, "main_b1"),
                                        i(ctx, "main_r2"), i(ctx, "main_g2"), i(ctx, "main_b2"),
                                        d(ctx, "main_speed"), i(ctx, "main_particle_count"),
                                        d(ctx, "main_duration"), d(ctx, "main_lifetime"),
                                        b(ctx, "main_enable_tail_flicker"),
                                        d(ctx, "secondary_radius"), i(ctx, "secondary_particle_count"),
                                        d(ctx, "secondary_radial_speed"), d(ctx, "secondary_lifetime"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(),
                                        "Secondary explosion type 1 (singlelayer + expanding) spawned at "
                                                + fmt3(mp.x(), mp.y(), mp.z()));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                ))));

        mainLast.then(Commands.literal("singlelayer")
                .then(nest(chain(
                        rgb("secondary_r1"), rgb("secondary_g1"), rgb("secondary_b1"),
                        rgb("secondary_r2"), rgb("secondary_g2"), rgb("secondary_b2"),
                        dbl("secondary_speed"),
                        positiveInt("secondary_particle_count"),
                        dbl("secondary_duration"),
                        dbl("secondary_lifetime").executes(ctx -> {
                            try {
                                FinePosition mp = position(ctx, "main_position");
                                SecondaryExplosionType2Payload payload = new SecondaryExplosionType2Payload(
                                        mp.x(), mp.y(), mp.z(),
                                        i(ctx, "main_r1"), i(ctx, "main_g1"), i(ctx, "main_b1"),
                                        i(ctx, "main_r2"), i(ctx, "main_g2"), i(ctx, "main_b2"),
                                        d(ctx, "main_speed"), i(ctx, "main_particle_count"),
                                        d(ctx, "main_duration"), d(ctx, "main_lifetime"),
                                        b(ctx, "main_enable_tail_flicker"),
                                        i(ctx, "secondary_r1"), i(ctx, "secondary_g1"), i(ctx, "secondary_b1"),
                                        i(ctx, "secondary_r2"), i(ctx, "secondary_g2"), i(ctx, "secondary_b2"),
                                        d(ctx, "secondary_speed"), i(ctx, "secondary_particle_count"),
                                        d(ctx, "secondary_duration"), d(ctx, "secondary_lifetime"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(),
                                        "Secondary explosion type 2 (singlelayer + singlelayer) spawned at "
                                                + fmt3(mp.x(), mp.y(), mp.z()));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                ))));

        List<ArgumentBuilder<CommandSourceStack, ?>> mainChain = chain(
                position("main_position"),
                rgb("main_r1"), rgb("main_g1"), rgb("main_b1"),
                rgb("main_r2"), rgb("main_g2"), rgb("main_b2"),
                dbl("main_speed"),
                positiveInt("main_particle_count"),
                dbl("main_duration"), dbl("main_lifetime"),
                mainLast);

        return Commands.literal("secondaryexplosion")
                .then(Commands.literal("singlelayer")
                        .then(nest(mainChain)));
    }

    // ------------------------------------------------------------------ nebula

    private static ArgumentBuilder<CommandSourceStack, ?> nebula() {
        return Commands.literal("nebula")
                .then(nest(chain(
                        position("position"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2"),
                        positiveInt("particle_count"),
                        dbl("expansion_speed"), dbl("lifetime"), dbl("density_falloff")
                                .executes(ctx -> {
                                    try {
                                        FinePosition p = position(ctx, "position");
                                        NebulaFireworkPayload payload = new NebulaFireworkPayload(
                                                p.x(), p.y(), p.z(),
                                                i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                                                i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                                                i(ctx, "particle_count"),
                                                d(ctx, "expansion_speed"), d(ctx, "lifetime"),
                                                d(ctx, "density_falloff"));
                                        BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                        CmdUtil.spawnSuccess(ctx.getSource(), "Nebula firework spawned at "
                                                + fmt3(p.x(), p.y(), p.z())
                                                + " with " + i(ctx, "particle_count") + " particles, speed="
                                                + String.format("%.2f", d(ctx, "expansion_speed"))
                                                + ", lifetime=" + String.format("%.1f", d(ctx, "lifetime")) + "s, falloff="
                                                + String.format("%.1f", d(ctx, "density_falloff")));
                                        return 1;
                                    } catch (Exception e) {
                                        return CmdUtil.error(ctx.getSource(), e);
                                    }
                                })
                )));
    }

    // ------------------------------------------------------------------ spiral

    private static ArgumentBuilder<CommandSourceStack, ?> spiral() {
        // Hidden constants injected by the original server command.
        final double microOffsetStrength = 0.08;
        final double rangeX = 0.15;
        final double rangeY = 0.15;
        final double rangeZ = 0.15;
        return Commands.literal("spiral")
                .then(nest(chain(
                        dbl("x0"), dbl("y0"), dbl("z0"),
                        dbl("x1"), dbl("y1"), dbl("z1"),
                        dbl("duration"), dbl("k"), dbl("m0"), dbl("lifetime"),
                        dbl("spiral_radius"), dbl("spiral_speed"), dbl("shrink_exponent"),
                        positiveInt("particle_count"),
                        CmdUtil.bool("add_shell"),
                        rgb("shell_r"), rgb("shell_g"), rgb("shell_b"),
                        CmdUtil.arg("shell_size", DoubleArgumentType.doubleArg(0.1, 10.0))
                                .executes(ctx -> {
                                    try {
                                        double x0 = d(ctx, "x0"), y0 = d(ctx, "y0"), z0 = d(ctx, "z0");
                                        double x1 = d(ctx, "x1"), y1 = d(ctx, "y1"), z1 = d(ctx, "z1");
                                        SpiralTrajectoryPayload payload = new SpiralTrajectoryPayload(
                                                x0, y0, z0,
                                                x1, y1, z1,
                                                d(ctx, "k"), d(ctx, "m0"),
                                                d(ctx, "duration"),
                                                d(ctx, "lifetime"),
                                                d(ctx, "spiral_radius"),
                                                d(ctx, "spiral_speed"),
                                                d(ctx, "shrink_exponent"),
                                                i(ctx, "particle_count"),
                                                microOffsetStrength,
                                                rangeX, rangeY, rangeZ,
                                                b(ctx, "add_shell"),
                                                i(ctx, "shell_r"), i(ctx, "shell_g"), i(ctx, "shell_b"),
                                                d(ctx, "shell_size"));
                                        BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                        CmdUtil.spawnSuccess(ctx.getSource(), "Spiral trajectory spawned from "
                                                + fmt3(x0, y0, z0) + " to " + fmt3(x1, y1, z1)
                                                + String.format(" | radius=%.2f, speed=%.1f, shrink=%.1f, particles=%d",
                                                d(ctx, "spiral_radius"), d(ctx, "spiral_speed"),
                                                d(ctx, "shrink_exponent"), i(ctx, "particle_count")));
                                        return 1;
                                    } catch (Exception e) {
                                        return CmdUtil.error(ctx.getSource(), e);
                                    }
                                })
                )));
    }

    // ------------------------------------------------------------------ beam

    private static ArgumentBuilder<CommandSourceStack, ?> beam() {
        return Commands.literal("beam")
                .then(nest(chain(
                        position("position"),
                        rgb("startR"), rgb("startG"), rgb("startB"),
                        rgb("endR"), rgb("endG"), rgb("endB"),
                        dbl("minSpeed"), dbl("maxSpeed"),
                        dbl("horizontalAngle"), dbl("verticalAngle"), dbl("spreadAngle"),
                        positiveInt("beamCount"), positiveInt("particlesPerBeam"),
                        dbl("lifetime").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                BeamFireworkPayload payload = new BeamFireworkPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "startR"), i(ctx, "startG"), i(ctx, "startB"),
                                        i(ctx, "endR"), i(ctx, "endG"), i(ctx, "endB"),
                                        d(ctx, "minSpeed"), d(ctx, "maxSpeed"),
                                        d(ctx, "horizontalAngle"), d(ctx, "verticalAngle"), d(ctx, "spreadAngle"),
                                        i(ctx, "beamCount"), i(ctx, "particlesPerBeam"),
                                        d(ctx, "lifetime"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Beam firework spawned at " + fmt3(p.x(), p.y(), p.z())
                                        + String.format(" | beams=%d, particles/beam=%d, speed=%.1f-%.1f, angle=%.0f°/%.0f°±%.0f°",
                                        i(ctx, "beamCount"), i(ctx, "particlesPerBeam"),
                                        d(ctx, "minSpeed"), d(ctx, "maxSpeed"),
                                        d(ctx, "horizontalAngle"), d(ctx, "verticalAngle"), d(ctx, "spreadAngle")));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ spray

    private static ArgumentBuilder<CommandSourceStack, ?> spray() {
        return Commands.literal("spray")
                .then(nest(chain(
                        position("position"),
                        rgb("startR"), rgb("startG"), rgb("startB"),
                        rgb("endR"), rgb("endG"), rgb("endB"),
                        dbl("minSpeed"), dbl("maxSpeed"),
                        dbl("horizontalAngle"), dbl("verticalAngle"), dbl("coneAngle"),
                        positiveInt("sprayDuration"),
                        positiveInt("particlesPerTick"),
                        positiveInt("particleLifetime").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                ContinuousSprayPayload payload = new ContinuousSprayPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "startR"), i(ctx, "startG"), i(ctx, "startB"),
                                        i(ctx, "endR"), i(ctx, "endG"), i(ctx, "endB"),
                                        d(ctx, "minSpeed"), d(ctx, "maxSpeed"),
                                        d(ctx, "horizontalAngle"), d(ctx, "verticalAngle"), d(ctx, "coneAngle"),
                                        i(ctx, "sprayDuration"), i(ctx, "particlesPerTick"), i(ctx, "particleLifetime"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Continuous spray firework spawned at "
                                        + fmt3(p.x(), p.y(), p.z())
                                        + String.format(" | duration=%dticks, particles/tick=%d, lifetime=%dticks, speed=%.1f-%.1f, angle=%.0f°/%.0f°±%.0f°",
                                        i(ctx, "sprayDuration"), i(ctx, "particlesPerTick"), i(ctx, "particleLifetime"),
                                        d(ctx, "minSpeed"), d(ctx, "maxSpeed"),
                                        d(ctx, "horizontalAngle"), d(ctx, "verticalAngle"), d(ctx, "coneAngle")));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }

    // ------------------------------------------------------------------ combo_ec

    private static ArgumentBuilder<CommandSourceStack, ?> comboExpandingClustered() {
        return Commands.literal("combo_ec")
                .then(nest(chain(
                        position("position"),
                        rgb("clusteredStartR"), rgb("clusteredStartG"), rgb("clusteredStartB"),
                        rgb("clusteredEndR"), rgb("clusteredEndG"), rgb("clusteredEndB"),
                        dbl("clusteredSpeed"),
                        positiveInt("direction_count"), positiveInt("track_count"),
                        dbl("spread"), dbl("duration"), dbl("particle_lifetime"),
                        rgb("sphereStartR"), rgb("sphereStartG"), rgb("sphereStartB"),
                        rgb("sphereEndR"), rgb("sphereEndG"), rgb("sphereEndB"),
                        positiveInt("sphere_particle_count"),
                        CmdUtil.bool("enable_tail_flicker").executes(ctx -> {
                            try {
                                FinePosition p = position(ctx, "position");
                                ComboExpandingClusteredPayload payload = new ComboExpandingClusteredPayload(
                                        p.x(), p.y(), p.z(),
                                        i(ctx, "clusteredStartR"), i(ctx, "clusteredStartG"), i(ctx, "clusteredStartB"),
                                        i(ctx, "clusteredEndR"), i(ctx, "clusteredEndG"), i(ctx, "clusteredEndB"),
                                        d(ctx, "clusteredSpeed"),
                                        i(ctx, "direction_count"), i(ctx, "track_count"), d(ctx, "spread"),
                                        d(ctx, "duration"), d(ctx, "particle_lifetime"),
                                        i(ctx, "sphereStartR"), i(ctx, "sphereStartG"), i(ctx, "sphereStartB"),
                                        i(ctx, "sphereEndR"), i(ctx, "sphereEndG"), i(ctx, "sphereEndB"),
                                        i(ctx, "sphere_particle_count"),
                                        b(ctx, "enable_tail_flicker"));
                                BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
                                CmdUtil.spawnSuccess(ctx.getSource(), "Combo firework (Expanding+Clustered) spawned at "
                                        + fmt3(p.x(), p.y(), p.z())
                                        + String.format(" | directions=%d, tracks=%d, speed=%.2f, duration=%.1fs, lifetime=%.1fs, flicker=%s",
                                        i(ctx, "direction_count"), i(ctx, "track_count"),
                                        d(ctx, "clusteredSpeed"), d(ctx, "duration"), d(ctx, "particle_lifetime"),
                                        b(ctx, "enable_tail_flicker")));
                                return 1;
                            } catch (Exception e) {
                                return CmdUtil.error(ctx.getSource(), e);
                            }
                        })
                )));
    }
}
