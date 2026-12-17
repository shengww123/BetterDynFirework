package com.betterdynfirework.paper;

import com.betterdynfirework.paper.config.PluginSettings;
import com.betterdynfirework.paper.dispatch.PayloadDispatcher;

/**
 * Lazy bridge between commands registered early (during the Paper bootstrap phase, so that they are
 * visible to datapack functions at server start) and the plugin runtime objects created in
 * {@link BetterDynFireworkPlugin#onEnable()}.
 */
public final class BetterDynFireworkRuntime {

    private static volatile BetterDynFireworkPlugin plugin;

    private BetterDynFireworkRuntime() {
    }

    static void bind(BetterDynFireworkPlugin instance) {
        plugin = instance;
    }

    static void unbind(BetterDynFireworkPlugin instance) {
        if (plugin == instance) {
            plugin = null;
        }
    }

    public static BetterDynFireworkPlugin plugin() {
        BetterDynFireworkPlugin instance = plugin;
        if (instance == null) {
            throw new IllegalStateException("BetterDynFirework is not enabled");
        }
        return instance;
    }

    public static PluginSettings settings() {
        return plugin().settings();
    }

    public static PayloadDispatcher dispatcher() {
        return plugin().dispatcher();
    }
}
