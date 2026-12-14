package org.ladysnake.effective.particle;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.cosmetics.EffectiveCosmetics;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class EyesParticle extends SingleQuadParticle {
	private static final Random RANDOM = new Random();
	private final SpriteSet spriteProvider;
	public EyesParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.first());
		this.spriteProvider = spriteProvider;
		// upstream drew this quad with a hand-written 1.20-style vertex order; since the 1.20.5 camera change that
		// order is mirrored and back-facing, so the port uses the vanilla quad (the orientation it was drawn for)
		this.setSprite(spriteProvider.get(0, 3));

		this.quadSize *= 1f + new Random().nextFloat();
		this.lifetime = ThreadLocalRandom.current().nextInt(400, 1201); // live between   seconds and one minute
		this.hasPhysics = true;

		this.rCol = 1f;
		this.gCol = 1f;
		this.bCol = 1f;
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		// disable if night vision or config is set to disabled
		if (camera.entity() instanceof LivingEntity && ((LivingEntity) camera.entity()).hasEffect(MobEffects.NIGHT_VISION) || EffectiveConfig.eyesInTheDark == EffectiveConfig.EyesInTheDarkOptions.NEVER) {
			this.remove();
		}

		super.extract(state, camera, tickDelta);
	}

	@Override
	protected int getLightCoords(float tint) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	public void tick() {
		if (this.age++ < this.lifetime) {
			if (this.age < 1) {
				this.setSprite(spriteProvider.get(0, 3));
			} else if (this.age < 2) {
				this.setSprite(spriteProvider.get(1, 3));
			} else if (this.age < 3) {
				this.setSprite(spriteProvider.get(2, 3));
			} else {
				this.setSprite(spriteProvider.get(3, 3));
			}
		} else {
			if (this.age < this.lifetime + 1) {
				this.setSprite(spriteProvider.get(2, 3));
			} else if (this.age < this.lifetime + 2) {
				this.setSprite(spriteProvider.get(1, 3));
			} else if (this.age < this.lifetime + 3) {
				this.setSprite(spriteProvider.get(0, 3));
			} else {
				this.remove();
			}
		}

		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		// disappear if light or if player gets too close
		if (this.lifetime > this.age && (level.getMaxLocalRawBrightness(BlockPos.containing(x, y, z)) > 0 || level.getNearestPlayer(x, y, z, EffectiveCosmetics.EYES_VANISHING_DISTANCE, false) != null)) {
			this.lifetime = this.age;
		}
	}


	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
			return new EyesParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
		}
	}

}
