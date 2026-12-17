package com.betterdynfirework.paper.command;

import com.betterdynfirework.paper.BetterDynFireworkRuntime;
import com.betterdynfirework.paper.protocol.Channels;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/** {@code /betterdynfirework status|reload} - diagnostics for the companion-mod channel handshake and config. */
public final class DfAdminCommand {

    private static final String PROBE_CHANNEL = Channels.SINGLE_LAYER;

    private DfAdminCommand() {
    }

    public static void register(Commands commands) {
        commands.register(
                Commands.literal("betterdynfirework")
                        .requires(CmdUtil::allowed)
                        .then(Commands.literal("status").executes(ctx -> {
                            var settings = BetterDynFireworkRuntime.settings();
                            long modded = Bukkit.getOnlinePlayers().stream()
                                    .filter(p -> p.getListeningPluginChannels().contains(PROBE_CHANNEL))
                                    .count();
                            CmdUtil.success(ctx.getSource(), "BetterDynFirework status: radius="
                                    + settings.broadcastRadius()
                                    + " (<=0 unlimited), same-world-only=" + settings.sameWorldOnly()
                                    + ", require-companion-channel=" + settings.requireCompanionChannel()
                                    + ", max-batch-particles=" + settings.maxBatchParticles());
                            CmdUtil.success(ctx.getSource(), "Players with companion channels: " + modded
                                    + "/" + Bukkit.getOnlinePlayers().size()
                                    + " (probe " + PROBE_CHANNEL + ")");
                            CmdUtil.success(ctx.getSource(), "Last broadcast: "
                                    + BetterDynFireworkRuntime.dispatcher().lastBroadcastSummary());
                            if (ctx.getSource().getSender() instanceof Player self) {
                                long channels = self.getListeningPluginChannels().stream()
                                        .filter(c -> c.startsWith("better_dynfirework:"))
                                        .count();
                                CmdUtil.success(ctx.getSource(), "Your registered better_dynfirework:* channels: " + channels);
                            }
                            return 1;
                        }))
                        .then(Commands.literal("reload").executes(ctx -> {
                            BetterDynFireworkRuntime.settings().reload();
                            CmdUtil.success(ctx.getSource(), "BetterDynFirework configuration reloaded");
                            return 1;
                        }))
                        .build());
    }
}
