package com.betterdynfirework.paper;

import com.betterdynfirework.paper.config.PluginSettings;
import com.betterdynfirework.paper.dispatch.PayloadDispatcher;
import com.betterdynfirework.paper.protocol.Channels;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;

/**
 * BetterDynFirework Paper plugin (Minecraft 26.4).
 * <p>
 * Server half of the BetterDynFirework protocol: encodes the 20 clientbound payload bodies exactly like the
 * original Fabric mod and delivers them to clients running the BetterDynFirework Fabric companion mod.
 * All particle simulation and rendering happens on the client mod.
 * <p>
 * Commands are registered earlier, in {@link BetterDynFireworkBootstrap}, so datapack functions can call
 * them. This class only sets up the runtime (config, dispatcher, outgoing plugin-message channels).
 */
public final class BetterDynFireworkPlugin extends JavaPlugin {

    private PluginSettings settings;
    private PayloadDispatcher dispatcher;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.settings = new PluginSettings(this);
        this.dispatcher = new PayloadDispatcher(this);
        BetterDynFireworkRuntime.bind(this);

        Messenger messenger = getServer().getMessenger();
        for (String channel : Channels.ALL) {
            messenger.registerOutgoingPluginChannel(this, channel);
        }

        getLogger().info("BetterDynFirework enabled: " + Channels.ALL.size()
                + " outgoing channels registered; commands /dfp, /dfpbatch, /df <type>, /betterdynfirework");
    }

    @Override
    public void onDisable() {
        Messenger messenger = getServer().getMessenger();
        for (String channel : Channels.ALL) {
            messenger.unregisterOutgoingPluginChannel(this, channel);
        }
        BetterDynFireworkRuntime.unbind(this);
    }

    public PluginSettings settings() {
        return settings;
    }

    public PayloadDispatcher dispatcher() {
        return dispatcher;
    }
}
