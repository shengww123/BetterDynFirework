package com.betterdynfirework.paper.command;

import com.betterdynfirework.paper.BetterDynFireworkRuntime;
import com.betterdynfirework.paper.protocol.ParticleBatchPayload;
import com.betterdynfirework.paper.protocol.ParticleBatchPayload.ParticleData;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;

import java.util.ArrayList;
import java.util.List;

/**
 * Ports {@code /dfpbatch <json>}.
 * <p>
 * Accepted JSON formats:
 * <ol>
 *     <li>compact arrays: {@code [[x,y,z,r1,g1,b1,r2,g2,b2,vx,vy,vz,lifetime,delay], ...]}</li>
 *     <li>objects: {@code [{"x":..,"y":..,...,"delay":..}, ...]}</li>
 * </ol>
 * Every particle receives the original command's fixed defaults (mass 0.02, airResistance 3.0,
 * gravity 9.8, particleType NORMAL, size 0.3, trajectoryTime 0.0).
 * <p>
 * Returns the number of particles as the Brigadier result (preserves {@code /execute store result}).
 */
public final class DfBatchCommand {

    private DfBatchCommand() {
    }

    public static void register(Commands commands) {
        commands.register(
                Commands.literal("dfpbatch")
                        .requires(CmdUtil::allowed)
                        .then(Commands.argument("json", StringArgumentType.greedyString())
                                .executes(DfBatchCommand::executeBatch))
                        .build());
    }

    private static int executeBatch(CommandContext<CommandSourceStack> ctx) {
        try {
            String json = StringArgumentType.getString(ctx, "json");
            List<ParticleData> particles = parseJsonToParticles(json);
            if (particles.isEmpty()) {
                CmdUtil.failure(ctx.getSource(), "No valid particles in batch");
                return 0;
            }
            int max = BetterDynFireworkRuntime.settings().maxBatchParticles();
            if (particles.size() > max) {
                CmdUtil.failure(ctx.getSource(),
                        "Batch too large: " + particles.size() + " particles (max " + max + ")");
                return 0;
            }
            BetterDynFireworkRuntime.dispatcher().broadcast(ctx.getSource(), new ParticleBatchPayload(particles));
            return particles.size();
        } catch (Exception e) {
            CmdUtil.failure(ctx.getSource(), "Error parsing batch: " + e.getMessage());
            return 0;
        }
    }

    static List<ParticleData> parseJsonToParticles(String jsonString) {
        List<ParticleData> particles = new ArrayList<>();
        try {
            JsonArray array = JsonParser.parseString(jsonString).getAsJsonArray();
            for (JsonElement element : array) {
                if (element.isJsonArray()) {
                    JsonArray arr = element.getAsJsonArray();
                    if (arr.size() != 14) {
                        throw new IllegalArgumentException("Array format requires exactly 14 elements");
                    }
                    particles.add(ParticleBatchPayload.defaultParticle(
                            arr.get(0).getAsDouble(),
                            arr.get(1).getAsDouble(),
                            arr.get(2).getAsDouble(),
                            arr.get(3).getAsInt(),
                            arr.get(4).getAsInt(),
                            arr.get(5).getAsInt(),
                            arr.get(6).getAsInt(),
                            arr.get(7).getAsInt(),
                            arr.get(8).getAsInt(),
                            arr.get(9).getAsDouble(),
                            arr.get(10).getAsDouble(),
                            arr.get(11).getAsDouble(),
                            arr.get(12).getAsInt(),
                            arr.get(13).getAsInt()));
                } else {
                    JsonObject obj = element.getAsJsonObject();
                    particles.add(ParticleBatchPayload.defaultParticle(
                            obj.get("x").getAsDouble(),
                            obj.get("y").getAsDouble(),
                            obj.get("z").getAsDouble(),
                            obj.get("r1").getAsInt(),
                            obj.get("g1").getAsInt(),
                            obj.get("b1").getAsInt(),
                            obj.get("r2").getAsInt(),
                            obj.get("g2").getAsInt(),
                            obj.get("b2").getAsInt(),
                            obj.get("vx").getAsDouble(),
                            obj.get("vy").getAsDouble(),
                            obj.get("vz").getAsDouble(),
                            obj.get("lifetime").getAsInt(),
                            obj.get("delay").getAsInt()));
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON format: " + e.getMessage(), e);
        }
        return particles;
    }
}
