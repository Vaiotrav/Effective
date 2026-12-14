package org.ladysnake.effective.cosmetics.particle.aura;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class ConfettiParticle extends SingleQuadParticle {

	private static final Random RANDOM = new Random();
	private final double rotationXmod;
	private final double rotationYmod;
	private final double rotationZmod;
	private final float groundOffset;
	private float rotationX;
	private float rotationY;
	private float rotationZ;

	public ConfettiParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.first());

		this.quadSize *= 0.1f + new Random().nextFloat() * 0.5f;
		this.hasPhysics = true;
		this.setSpriteFromAge(spriteProvider);
		this.alpha = 1f;

		this.lifetime = ThreadLocalRandom.current().nextInt(400, 420); // live approx 20s
		this.rCol = RANDOM.nextFloat();
		this.bCol = RANDOM.nextFloat();
		this.gCol = RANDOM.nextFloat();

		this.gravity = 0.1f;
		this.xd = velocityX * 10f;
		this.yd = velocityY * 10f;
		this.zd = velocityZ * 10f;
		this.friction = 0.5f;

		this.rotationX = RANDOM.nextFloat() * 360f;
		this.rotationY = RANDOM.nextFloat() * 360f;
		this.rotationZ = RANDOM.nextFloat() * 360f;
		this.rotationXmod = RANDOM.nextFloat() * 10f * (random.nextBoolean() ? -1 : 1);
		this.rotationYmod = RANDOM.nextFloat() * 10f * (random.nextBoolean() ? -1 : 1);
		this.rotationZmod = RANDOM.nextFloat() * 10f * (random.nextBoolean() ? -1 : 1);

		this.groundOffset = RANDOM.nextFloat() / 100f + 0.001f;

		this.setPos(this.x + TwilightLegacyFireflyParticle.getWanderingDistance(this.random), this.y + random.nextFloat() * 2d, this.z + TwilightLegacyFireflyParticle.getWanderingDistance(this.random));
	}

	@Override
	protected int getLightCoords(float tickDelta) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	// 26.4 port: upstream drew this quad by hand twice, once per winding, so it shows from both sides; with the vanilla
	// quad, its front is the vanilla quad turned by 180 degrees around Y and its back is the vanilla quad turned by
	// -90 degrees around Z (same corners, UVs and spin)
	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		Vec3 vec3d = camera.position();
		float f = (float) (Mth.lerp(tickDelta, this.xo, this.x) - vec3d.x());
		float g = (float) (Mth.lerp(tickDelta, this.yo, this.y) - vec3d.y());
		float h = (float) (Mth.lerp(tickDelta, this.zo, this.z) - vec3d.z());

		if (!this.onGround) {
			rotationX += rotationXmod;
			rotationY += rotationYmod;
			rotationZ += rotationZmod;
		} else {
			rotationX = 90f;
			rotationY = 0;
			g += this.groundOffset;
		}

		Quaternionf rotation = new Quaternionf().rotateXYZ((float) Math.toRadians(rotationX), (float) Math.toRadians(rotationY), (float) Math.toRadians(rotationZ));
		this.extractRotatedQuad(state, new Quaternionf(rotation).rotateY((float) Math.PI), f, g, h, tickDelta);
		this.extractRotatedQuad(state, new Quaternionf(rotation).rotateZ((float) (-Math.PI / 2)), f, g, h, tickDelta);
	}

	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		if (this.age++ >= this.lifetime) {
			this.remove();
		} else {
			if (this.level.getFluidState(BlockPos.containing(this.x, this.y + 0.2, this.z)).isEmpty()) {
				if (this.level.getFluidState(BlockPos.containing(this.x, this.y - 0.01, this.z)).is(FluidTags.WATER)) {
					this.onGround = true;
					this.yd = 0;
				} else {
					this.yd -= 0.04D * (double) this.gravity;
					this.move(this.xd, this.yd, this.zd);
					if (this.speedUpWhenYMotionIsBlocked && this.y == this.yo) {
						this.xd *= 1.1D;
						this.zd *= 1.1D;
					}

					this.xd *= this.friction;
					this.yd *= this.friction;
					this.zd *= this.friction;

					this.friction = Math.min(0.98f, this.friction * 1.15f);

					if (this.onGround) {
						this.xd *= 0.699999988079071D;
						this.zd *= 0.699999988079071D;
					}
				}
			} else {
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
			return new ConfettiParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
		}
	}
}
