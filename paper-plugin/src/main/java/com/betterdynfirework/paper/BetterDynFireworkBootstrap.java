package com.betterdynfirework.paper;

import com.betterdynfirework.paper.command.DfAdminCommand;
import com.betterdynfirework.paper.command.DfBatchCommand;
import com.betterdynfirework.paper.command.DfParticleCommand;
import com.betterdynfirework.paper.command.DfShowCommand;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;

/**
 * Paper bootstrap entrypoint.
 * <p>
 * Commands are registered here (instead of {@code JavaPlugin#onEnable}) because Minecraft 26.4
 * validates datapack functions when the function library is loaded at server startup, which happens
 * <b>before</b> regular plugins are enabled. Paper fires {@code LifecycleEvents.COMMANDS} for
 * bootstrappers before that validation, so these commands can be used inside {@code .mcfunction}
 * files (e.g. {@code /function firework:0}) right after boot and after {@code /reload}.
 * <p>
 * Executors resolve the plugin runtime lazily through {@link BetterDynFireworkRuntime}, since the
 * {@code JavaPlugin} instance only exists once the plugin is enabled.
 */
public final class BetterDynFireworkBootstrap implements PluginBootstrap {

    @Override
    public void bootstrap(BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            DfParticleCommand.register(commands);
            DfBatchCommand.register(commands);
            DfShowCommand.register(commands);
            DfAdminCommand.register(commands);
        });
    }
}
