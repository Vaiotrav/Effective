package org.ladysnake.effective.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import org.ladysnake.effective.render.particle.SoftParticleRenderType;

public class MistParticle extends SingleQuadParticle {
	public MistParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.first());

		this.xd = velocityX;
		this.yd = velocityY;
		this.zd = velocityZ;

		this.setSpriteFromAge(spriteProvider);

		this.quadSize = 10f + world.getRandom().nextFloat() * 5f;
		this.lifetime = 300;
		this.alpha = 0.0001f;

		this.friction = 0.999f;
	}

	@Override
	protected Layer getLayer() {
		return SoftParticleRenderType.SOFT_PARTICLE;
	}

	@Override
	public void tick() {
		super.tick();

		if (this.age <= 20) {
			this.alpha = Mth.lerp(this.age / 20f, 0.0f, 0.2f);
		} else {
			this.alpha = Mth.lerp((this.age - 20f) / this.lifetime, 0.2f, 0.0f);
		}
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			return new MistParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteProvider);
		}
	}
}
