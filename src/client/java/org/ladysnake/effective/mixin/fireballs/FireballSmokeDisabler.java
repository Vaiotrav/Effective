package org.ladysnake.effective.mixin.fireballs;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.hurtingprojectile.DragonFireball;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import net.minecraft.world.level.Level;
import org.ladysnake.effective.EffectiveConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractHurtingProjectile.class)
public class FireballSmokeDisabler {
	// 26.4: the trail particle (ordinal 1 in 1.21.1 tick) moved to createParticleTrail
	@WrapOperation(method = "createParticleTrail", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void effective$disableSmokeParticles(Level world, ParticleOptions particleEffect, double x, double y, double z, double velX, double velY, double velZ, Operation<Void> voidOperation) {
		if ((!EffectiveConfig.improvedFireballs && (Object) this instanceof Fireball) || (!EffectiveConfig.improvedDragonFireballsAndBreath && (Object) this instanceof DragonFireball)) {
			voidOperation.call(world, particleEffect, x, y, z, velX, velY, velZ);
		}
	}
}
