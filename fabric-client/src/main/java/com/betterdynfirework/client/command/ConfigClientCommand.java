package com.betterdynfirework.client.command;

import com.betterdynfirework.client.config.BetterDynFireworkConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.commands.arguments.DoubleArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.network.chat.Component;

/**
 * BetterDynFirework客户端配置命令
 * 
 * 命令格式：
 * - /dfconfig particlespacing <value> - 设置粒子间距（0.01~1.0格）
 * - /dfconfig particlespacing - 查看当前粒子间距
 * - /dfconfig maxparticles <value> - 设置粒子上限（1000~100000个）
 * - /dfconfig maxparticles - 查看当前粒子上限
 * - /dfconfig reset - 重置所有配置为默认值
 */
public class ConfigClientCommand {
    
    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        dispatcher.register(
            ClientCommands.literal("dfconfig")
                // 粒子间距配置
                .then(ClientCommands.literal("particlespacing")
                    // 查看当前值
                    .executes(context -> showParticleSpacing(context))
                    // 设置新值
                    .then(ClientCommands.argument("spacing", DoubleArgument.doubleArg(0.01, 1.0))
                        .executes(context -> setParticleSpacing(context))
                    )
                )
                // 粒子上限配置
                .then(ClientCommands.literal("maxparticles")
                    // 查看当前值
                    .executes(context -> showMaxParticles(context))
                    // 设置新值
                    .then(ClientCommands.argument("max", IntegerArgument.integer(1000, 100000))
                        .executes(context -> setMaxParticles(context))
                    )
                )
                // 重置配置
                .then(ClientCommands.literal("reset")
                    .executes(context -> resetConfig(context))
                )
                // 显示所有配置
                .executes(context -> showAllConfig(context))
        );
    }
    
    /**
     * 显示当前粒子间距
     */
    private static int showParticleSpacing(CommandContext<FabricClientCommandSource> context) {
        double spacing = BetterDynFireworkConfig.getInstance().getParticleSpacing();
        context.getSource().sendFeedback(Component.literal(
            String.format("§a当前粒子间距: §e%.3f §a格/粒子", spacing)
        ));
        context.getSource().sendFeedback(Component.literal(
            String.format("§7(值越小粒子越密集，建议范围: 0.05 ~ 0.5)")
        ));
        return 1;
    }
    
    /**
     * 设置粒子间距
     */
    private static int setParticleSpacing(CommandContext<FabricClientCommandSource> context) {
        double spacing = DoubleArgument.getDouble(context, "spacing");
        boolean success = BetterDynFireworkConfig.getInstance().setParticleSpacing(spacing);
        
        if (success) {
            context.getSource().sendFeedback(Component.literal(
                String.format("§a粒子间距已设置为: §e%.3f §a格/粒子", spacing)
            ));
            context.getSource().sendFeedback(Component.literal(
                "§7(配置已保存，重新生成烟花时生效)"
            ));
        } else {
            context.getSource().sendError(Component.literal(
                "§c设置失败！值必须在 0.01 ~ 1.0 之间"
            ));
        }
        
        return success ? 1 : 0;
    }
    
    /**
     * 显示当前粒子上限
     */
    private static int showMaxParticles(CommandContext<FabricClientCommandSource> context) {
        int max = BetterDynFireworkConfig.getInstance().getMaxParticles();
        context.getSource().sendFeedback(Component.literal(
            String.format("§a当前粒子上限: §e%d §a个", max)
        ));
        context.getSource().sendFeedback(Component.literal(
            String.format("§7(MC原版: 16384，默认: 65536，建议范围: 16384 ~ 200000)")
        ));
        return 1;
    }
    
    /**
     * 设置粒子上限
     */
    private static int setMaxParticles(CommandContext<FabricClientCommandSource> context) {
        int max = IntegerArgument.getInteger(context, "max");
        boolean success = BetterDynFireworkConfig.getInstance().setMaxParticles(max);
        
        if (success) {
            context.getSource().sendFeedback(Component.literal(
                String.format("§a粒子上限已设置为: §e%d §a个", max)
            ));
            context.getSource().sendFeedback(Component.literal(
                "§7(配置已保存，重启游戏后生效)"
            ));
            
            // 性能警告
            if (max > 100000) {
                context.getSource().sendFeedback(Component.literal(
                    "§e⚠ 警告: 粒子上限过高可能影响游戏性能"
                ));
            }
        } else {
            context.getSource().sendError(Component.literal(
                "§c设置失败！值必须在 1000 ~ 1000000 之间"
            ));
        }
        
        return success ? 1 : 0;
    }
    
    /**
     * 重置配置
     */
    private static int resetConfig(CommandContext<FabricClientCommandSource> context) {
        BetterDynFireworkConfig.getInstance().reset();
        context.getSource().sendFeedback(Component.literal(
            "§a配置已重置为默认值"
        ));
        context.getSource().sendFeedback(Component.literal(
            "§7粒子间距: §e0.1 §7格/粒子"
        ));
        context.getSource().sendFeedback(Component.literal(
            "§7粒子上限: §e65536 §7个"
        ));
        return 1;
    }
    
    /**
     * 显示所有配置
     */
    private static int showAllConfig(CommandContext<FabricClientCommandSource> context) {
        double spacing = BetterDynFireworkConfig.getInstance().getParticleSpacing();
        int maxParticles = BetterDynFireworkConfig.getInstance().getMaxParticles();
        
        context.getSource().sendFeedback(Component.literal("§6=== BetterDynFirework 客户端配置 ==="));
        context.getSource().sendFeedback(Component.literal(
            String.format("§a粒子间距: §e%.3f §a格/粒子", spacing)
        ));
        context.getSource().sendFeedback(Component.literal(
            String.format("§a粒子上限: §e%d §a个", maxParticles)
        ));
        context.getSource().sendFeedback(Component.literal("§7"));
        context.getSource().sendFeedback(Component.literal("§7可用命令:"));
        context.getSource().sendFeedback(Component.literal("§7  /dfconfig particlespacing <值> §f- 设置粒子间距"));
        context.getSource().sendFeedback(Component.literal("§7  /dfconfig maxparticles <值> §f- 设置粒子上限"));
        context.getSource().sendFeedback(Component.literal("§7  /dfconfig reset §f- 重置为默认值"));
        
        return 1;
    }
}


