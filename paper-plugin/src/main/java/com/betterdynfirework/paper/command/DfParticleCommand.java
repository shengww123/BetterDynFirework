package com.betterdynfirework.paper.command;

import com.betterdynfirework.paper.BetterDynFireworkRuntime;
import com.betterdynfirework.paper.protocol.ConstantSizeParticlePayload;
import com.betterdynfirework.paper.protocol.ParticlePayload;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.math.FinePosition;

import static com.betterdynfirework.paper.command.CmdUtil.arg;
import static com.betterdynfirework.paper.command.CmdUtil.chain;
import static com.betterdynfirework.paper.command.CmdUtil.d;
import static com.betterdynfirework.paper.command.CmdUtil.dbl;
import static com.betterdynfirework.paper.command.CmdUtil.i;
import static com.betterdynfirework.paper.command.CmdUtil.nest;
import static com.betterdynfirework.paper.command.CmdUtil.position;
import static com.betterdynfirework.paper.command.CmdUtil.rgb;

/**
 * Ports {@code /dfp}, {@code /dfp constant} and {@code /dfparticle}.
 * All three broadcast to players in the command source's world (see PayloadDispatcher).
 */
public final class DfParticleCommand {

    private DfParticleCommand() {
    }

    public static void register(Commands commands) {
        commands.register(buildDfp().build());
        commands.register(buildDfparticle().build());
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildDfp() {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("dfp")
                .requires(CmdUtil::allowed);
        root.then(Commands.literal("constant")
                .then(nest(chain(
                        position("position"),
                        rgb("r1"), rgb("g1"), rgb("b1"),
                        rgb("r2"), rgb("g2"), rgb("b2"),
                        dbl("vx"), dbl("vy"), dbl("vz"),
                        arg("lifetime", IntegerArgumentType.integer(1, 1200)),
                        arg("size", DoubleArgumentType.doubleArg(0.1, 10.0)),
                        arg("mass", DoubleArgumentType.doubleArg(0.01, 100.0)),
                        arg("airResistance", DoubleArgumentType.doubleArg(0.01, 100.0)),
                        arg("gravity", DoubleArgumentType.doubleArg(0.0, 100.0))
                                .executes(DfParticleCommand::executeConstant)
                ))));
        root.then(nest(particleChain()));
        return root;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> buildDfparticle() {
        return Commands.literal("dfparticle")
                .requires(CmdUtil::allowed)
                .then(nest(particleChain()));
    }

    private static java.util.List<com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?>> particleChain() {
        return chain(
                position("position"),
                rgb("r1"), rgb("g1"), rgb("b1"),
                rgb("r2"), rgb("g2"), rgb("b2"),
                dbl("vx"), dbl("vy"), dbl("vz"),
                arg("lifetime", IntegerArgumentType.integer(1, 1200))
                        .executes(DfParticleCommand::executeParticle)
        );
    }

    private static int executeParticle(CommandContext<CommandSourceStack> ctx) {
        try {
            FinePosition pos = position(ctx, "position");
            ParticlePayload payload = new ParticlePayload(
                    pos.x(), pos.y(), pos.z(),
                    i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                    i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                    d(ctx, "vx"), d(ctx, "vy"), d(ctx, "vz"),
                    i(ctx, "lifetime"));
            BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
            return 1;
        } catch (Exception e) {
            return CmdUtil.error(ctx.getSource(), e);
        }
    }

    private static int executeConstant(CommandContext<CommandSourceStack> ctx) {
        try {
            FinePosition pos = position(ctx, "position");
            // Command order is size, mass, airResistance, gravity - the payload order differs.
            ConstantSizeParticlePayload payload = new ConstantSizeParticlePayload(
                    pos.x(), pos.y(), pos.z(),
                    i(ctx, "r1"), i(ctx, "g1"), i(ctx, "b1"),
                    i(ctx, "r2"), i(ctx, "g2"), i(ctx, "b2"),
                    d(ctx, "vx"), d(ctx, "vy"), d(ctx, "vz"),
                    i(ctx, "lifetime"),
                    d(ctx, "mass"),
                    d(ctx, "airResistance"),
                    d(ctx, "gravity"),
                    d(ctx, "size"));
            BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), payload);
            return 1;
        } catch (Exception e) {
            return CmdUtil.error(ctx.getSource(), e);
        }
    }
}
