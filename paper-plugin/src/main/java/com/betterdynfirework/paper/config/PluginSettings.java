package com.betterdynfirework.paper.config;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/** Typed view over {@code config.yml}; reloadable at runtime via {@code /betterdynfirework reload}. */
public final class PluginSettings {

    private final JavaPlugin plugin;

    private volatile double broadcastRadius;
    private volatile boolean sameWorldOnly;
    private volatile boolean requireCompanionChannel;
    private volatile int maxBatchParticles;
    private volatile boolean debug;

    public PluginSettings(JavaPlugin plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        plugin.reloadConfig();
        FileConfiguration config = plugin.getConfig();
        this.broadcastRadius = config.getDouble("broadcast.radius", 0.0);
        this.sameWorldOnly = config.getBoolean("broadcast.same-world-only", true);
        this.requireCompanionChannel = config.getBoolean("broadcast.require-companion-channel", true);
        this.maxBatchParticles = Math.max(1, config.getInt("limits.max-batch-particles", 4096));
        this.debug = config.getBoolean("debug", false);
    }

    /** Broadcast radius in blocks; {@code <= 0} means unlimited. */
    public double broadcastRadius() {
        return broadcastRadius;
    }

    /** Whether payloads are restricted to players in the command source's world. */
    public boolean sameWorldOnly() {
        return sameWorldOnly;
    }

    /** Whether a recipient must have advertised the payload channel (companion mod installed). */
    public boolean requireCompanionChannel() {
        return requireCompanionChannel;
    }

    public int maxBatchParticles() {
        return maxBatchParticles;
    }

    public boolean debug() {
        return debug;
    }
}
