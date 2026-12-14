package org.ladysnake.effective.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.joml.Quaternionf;

import java.util.Random;

public class RippleParticle extends SingleQuadParticle {
	public final SpriteSet spriteProvider;

	public RippleParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.first());

		this.spriteProvider = spriteProvider;
		this.setSpriteFromAge(spriteProvider);

		this.xd = 0;
		this.yd = 0;
		this.zd = 0;

		int scaleAgeModifier = 1 + new Random().nextInt(10);
		this.quadSize *= 2f + random.nextFloat() / 10f * scaleAgeModifier;
		this.lifetime = 10 + new Random().nextInt(scaleAgeModifier);
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	@Override
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		if (this.age++ >= this.lifetime) {
			this.remove();
		}

		this.setSpriteFromAge(spriteProvider);
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		Quaternionf quaternionf = new Quaternionf();
		quaternionf.rotateX((float) Math.toRadians(-90f));
		this.extractRotatedQuad(state, camera, quaternionf, tickDelta);
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			return new RippleParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteProvider);
		}
	}
}
