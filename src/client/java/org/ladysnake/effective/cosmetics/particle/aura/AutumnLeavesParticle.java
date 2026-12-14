package org.ladysnake.effective.cosmetics.particle.aura;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import java.util.Random;

public class AutumnLeavesParticle extends SingleQuadParticle {
	private static final Random RANDOM = new Random();
	private final int variant = RANDOM.nextInt(6);
	private final SpriteSet spriteProvider;

	private final double beginX;
	private final double beginY;
	private final double beginZ;

	public AutumnLeavesParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y + 0.05F, z, velocityX, velocityY, velocityZ, spriteProvider.first());
		this.spriteProvider = spriteProvider;

		this.quadSize *= 0.5F + RANDOM.nextFloat() / 2.0F;
		this.lifetime = 30 + RANDOM.nextInt(60);
		this.hasPhysics = true;
		this.setSprite(spriteProvider.get(this.variant % 3, 2));

		this.gCol = RANDOM.nextFloat() / 2f + 0.5f;
		this.bCol = 0f;

		beginX = x;
		beginY = y;
		beginZ = z;
		this.roll = random.nextFloat() * 360f;
		// upstream drew the roll without interpolation; vanilla interpolates from oRoll
		this.oRoll = this.roll;
	}

	// 26.4 port: upstream drew this camera-facing quad by hand (full bright, rotated by its fixed roll); its vertex order
	// is mirrored and back-face culled under the 1.20.5+ camera, so the port uses the vanilla quad, which looks as intended
	@Override
	protected int getLightCoords(float tickDelta) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	public void tick() {
		if (this.age++ < this.lifetime - 10) {
			this.alpha = Math.min(1f, this.alpha + 0.1f);
		}

		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		this.gCol *= 0.98;

		float fraction = this.age / (float) this.lifetime;
		this.x = Mth.cos(this.age / 15.0F + 1.0471973f * (variant + 0.5f)) * fraction + beginX;
		this.z = Mth.sin(this.age / 15.0F + 1.0471973f * (variant + 0.5f)) * fraction + beginZ;
		this.y = this.age / 34.0F + beginY + 0.05F;

		if (this.age >= this.lifetime - 10) {

			this.alpha = Math.max(0f, this.alpha - 0.1f);

			if (this.alpha <= 0f) {
				this.remove();
			}
		}
	}


	public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public DefaultFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
			return new AutumnLeavesParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
		}
	}
}
