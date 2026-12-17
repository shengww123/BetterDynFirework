package com.betterdynfirework.paper.dispatch;

import com.betterdynfirework.paper.BetterDynFireworkPlugin;
import com.betterdynfirework.paper.protocol.DfPayload;
import com.betterdynfirework.paper.protocol.PayloadWriter;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

import java.util.Collection;

/**
 * Encodes a payload once and sends the identical byte body to every eligible player as a
 * clientbound plugin message on {@code payload.channel()}.
 * <p>
 * A player is eligible when:
 * <ul>
 *     <li>the client advertised the channel via {@code minecraft:register} (Fabric companion mod),
 *     when {@code broadcast.require-companion-channel} is enabled. Paper's
 *     {@code CraftPlayer#sendPluginMessage} itself silently drops messages to clients that never
 *     registered the channel, so this check is both an optimisation and the mod-presence test;</li>
 *     <li>the player is in the same world as the command source (when {@code broadcast.same-world-only});</li>
 *     <li>the player is within {@code broadcast.radius} blocks of the <b>effect position</b> carried by
 *     the payload ({@code <= 0} = unlimited). The distance is intentionally measured from the
 *     firework/particle coordinates rather than from the command source: datapack functions run via
 *     {@code /function} / {@code /schedule} execute with a server-level command source located at the
 *     world spawn, which has nothing to do with where the effect or the viewers are.</li>
 * </ul>
 */
public final class PayloadDispatcher {

    private final BetterDynFireworkPlugin plugin;

    private volatile String lastChannel = "none";
    private volatile int lastSent;
    private volatile int lastCandidates;
    private volatile int lastWithChannel;

    public PayloadDispatcher(BetterDynFireworkPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Broadcasts {@code payload} to eligible players and returns how many players were sent to.
     */
    public int broadcast(CommandSourceStack source, DfPayload payload) {
        byte[] body = PayloadWriter.toBytes(payload);
        String channel = payload.channel();

        Location sourceLocation = source.getLocation();
        World sourceWorld = sourceLocation != null ? sourceLocation.getWorld() : null;
        double radius = plugin.settings().broadcastRadius();
        boolean sameWorldOnly = plugin.settings().sameWorldOnly() && sourceWorld != null;
        boolean requireCompanion = plugin.settings().requireCompanionChannel();

        Collection<? extends Player> pool = sameWorldOnly
                ? sourceWorld.getPlayers()
                : Bukkit.getOnlinePlayers();

        int sent = 0;
        int withChannel = 0;
        for (Player player : pool) {
            boolean hasChannel = player.getListeningPluginChannels().contains(channel);
            if (hasChannel) {
                withChannel++;
            }
            if (requireCompanion && !hasChannel) {
                continue;
            }
            if (radius > 0) {
                Location playerLocation = player.getLocation();
                if (sourceWorld != null && !playerLocation.getWorld().equals(sourceWorld)) {
                    continue;
                }
                double distSq = payload.distanceSquaredTo(playerLocation.x(), playerLocation.y(), playerLocation.z());
                if (distSq < 0) {
                    // Payload has no world position: fall back to the command source position.
                    distSq = sourceLocation != null ? playerLocation.distanceSquared(sourceLocation) : 0.0;
                }
                if (distSq > radius * radius) {
                    continue;
                }
            }
            player.sendPluginMessage(plugin, channel, body);
            sent++;
        }

        this.lastChannel = channel;
        this.lastSent = sent;
        this.lastCandidates = pool.size();
        this.lastWithChannel = withChannel;

        if (plugin.settings().debug()) {
            plugin.getLogger().info("Broadcast " + channel + " (" + body.length + " bytes): sent=" + sent
                    + ", candidates=" + pool.size() + ", with-channel=" + withChannel);
        }
        return sent;
    }

    /** Human readable summary of the most recent broadcast, shown by {@code /betterdynfirework status}. */
    public String lastBroadcastSummary() {
        return lastChannel + " -> sent=" + lastSent + ", candidates=" + lastCandidates
                + ", with-channel=" + lastWithChannel;
    }
}
