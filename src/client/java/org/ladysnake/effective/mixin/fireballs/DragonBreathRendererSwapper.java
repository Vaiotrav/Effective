package org.ladysnake.effective.mixin.fireballs;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.ladysnake.effective.EffectiveConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AreaEffectCloud.class)
public abstract class DragonBreathRendererSwapper extends Entity {
	public DragonBreathRendererSwapper(EntityType<?> type, Level world) {
		super(type, world);
	}

	// 26.4: the cloud particles moved from tick() to clientTick().
	// Upstream 1.21.1 had this whole body commented out (its Lodestone replacement particles were removed), which
	// made every area effect cloud, lingering potions included, render no particles at all. The port keeps the
	// intent of that commented-out code: only dragon breath is hidden when improvedDragonFireballsAndBreath is on,
	// like the dragon phase swappers do; every other cloud keeps its vanilla particles.
	@WrapOperation(method = "clientTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addAlwaysVisibleParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void effective$swapDragonBreathParticles(Level world, ParticleOptions parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, Operation<Void> voidOperation) {
		if (!(EffectiveConfig.improvedDragonFireballsAndBreath && parameters.getType() == ParticleTypes.DRAGON_BREATH)) {
			voidOperation.call(world, parameters, x, y, z, velocityX, velocityY, velocityZ);
		}
	}
}
