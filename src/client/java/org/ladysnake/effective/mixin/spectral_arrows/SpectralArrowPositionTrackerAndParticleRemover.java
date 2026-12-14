package org.ladysnake.effective.mixin.spectral_arrows;


import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.level.Level;
import org.ladysnake.effective.EffectiveConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SpectralArrow.class)
public abstract class SpectralArrowPositionTrackerAndParticleRemover extends AbstractArrow {
//	@Unique
//	public final TrailPointBuilder trailPointBuilder = TrailPointBuilder.create(20);

	protected SpectralArrowPositionTrackerAndParticleRemover(EntityType<? extends AbstractArrow> entityType, Level world) {
		super(entityType, world);
	}

	@Inject(method = "tick", at = @At("HEAD"))
	public void tick(CallbackInfo ci) {
		if (EffectiveConfig.spectralArrowTrails != EffectiveConfig.TrailOptions.NONE) {
//			Vec3d position = this.getCameraPosVec(MinecraftClient.getInstance().getRenderTime()).add(0, -.1f, 0f);
//			trailPointBuilder.addTrailPoint(position);
//			trailPointBuilder.tickTrailPoints();
		}
	}

	@WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	public void tick(Level world, ParticleOptions parameters, double x, double y, double z, double velocityX, double velocityY, double velocityZ, Operation<Void> voidOperation) {
		if (EffectiveConfig.spectralArrowTrails == EffectiveConfig.TrailOptions.NONE) {
			voidOperation.call(world, parameters, x, y, z, velocityX, velocityY, velocityZ);
		}
	}

//	@Override
//	public List<TrailPoint> getPastPositions() {
//		return trailPointBuilder.getTrailPoints();
//	}
}
