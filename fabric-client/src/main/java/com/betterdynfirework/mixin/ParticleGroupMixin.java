package com.betterdynfirework.mixin;

import com.betterdynfirework.client.config.BetterDynFireworkConfig;
import net.minecraft.client.particle.ParticleGroup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Raises the per-render-type particle cap (vanilla hard limit 16384 in {@link ParticleGroup#add}).
 * <p>
 * In Minecraft 26.x the old {@code ParticleManager} EvictingQueue cap no longer exists: the limit lives
 * in {@code ParticleGroup.add(Particle)}, which checks {@code size >= 16384} and then applies a
 * probabilistic reservoir between 12288 and 16384. The first {@code 16384} constant in that method is
 * the hard cap; the second is the reservoir numerator ({@code 16384 - size}) and is left untouched so
 * the existing probability curve between 12288 and 16384 is preserved. When the configured limit is
 * above 16384 the reservoir check always passes beyond 16384, so the configured value acts as the
 * effective hard cap.
 * <p>
 * Config: {@code .minecraft/config/better-dynfirework-client.json} → {@code maxParticles}.
 */
@Mixin(ParticleGroup.class)
public class ParticleGroupMixin {

    @ModifyConstant(
            method = "add",
            constant = @Constant(intValue = 16384, ordinal = 0)
    )
    private int betterDynFirework$modifyMaxParticles(int original) {
        return BetterDynFireworkConfig.getInstance().getMaxParticles();
    }
}
