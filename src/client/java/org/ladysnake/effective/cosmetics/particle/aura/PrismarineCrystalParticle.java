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

public class PrismarineCrystalParticle extends SingleQuadParticle {
	private static final Random RANDOM = new Random();
	protected final float rotationFactor;
	private final int variant = RANDOM.nextInt(3);
	private final SpriteSet spriteProvider;
	private final float groundOffset;

	public PrismarineCrystalParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.first());
		this.spriteProvider = spriteProvider;

		this.quadSize *= 1f + RANDOM.nextFloat();
		this.lifetime = ThreadLocalRandom.current().nextInt(400, 1201); // live between 20 seconds and one minute
		this.hasPhysics = true;
		this.setSprite(spriteProvider.get(variant, 2));

		if (velocityY == 0f && velocityX == 0f && velocityZ == 0f) {
			this.alpha = 0f;
		}

		this.xd = random.nextFloat() * 0.01d;
		this.yd = -random.nextFloat() * 0.01d;
		this.zd = random.nextFloat() * 0.01d;

		this.groundOffset = RANDOM.nextFloat() / 100f + 0.001f;

		this.rotationFactor = ((float) Math.random() - 0.5F) * 0.01F;
		this.roll = random.nextFloat() * 360f;
	}

	@Override
	protected int getLightCoords(float tickDelta) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	// 26.4 port: upstream drew this quad by hand. In the air it faces the camera; its vertex order is mirrored and
	// back-face culled under the 1.20.5+ camera, so the vanilla camera-facing quad is used, which looks as intended.
	// On the ground upstream rotated it by a non-unit quaternion (which JOML normalises); that orientation is kept, turned
	// by 180 degrees around Y for vanilla's vertex order.
	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		Vec3 vec3d = camera.position();
		float f = (float) (Mth.lerp(tickDelta, this.xo, this.x) - vec3d.x());
		float g = (float) (Mth.lerp(tickDelta, this.yo, this.y) - vec3d.y());
		float h = (float) (Mth.lerp(tickDelta, this.zo, this.z) - vec3d.z());
		Quaternionf quaternion2 = new Quaternionf(camera.rotation());
		if (this.roll != 0.0F) {
			quaternion2.rotateZ(Mth.lerp(tickDelta, this.oRoll, this.roll));
		}

		if (this.onGround) {
			quaternion2 = new Quaternionf(90f, 0f, quaternion2.z(), 0).normalize().rotateY((float) Math.PI);
		}

		this.extractRotatedQuad(state, quaternion2, f, g + this.groundOffset, h, tickDelta);
	}

	public void tick() {
		if (this.age++ < this.lifetime) {
			this.alpha = Math.min(1f, this.alpha + 0.01f);
		}

		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		if (this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is(FluidTags.WATER)) {
			this.move(this.xd, this.yd, this.zd);
		} else {
			this.move(this.xd, this.yd, this.zd);
			this.xd *= 0.9D;
			this.yd = -0.9D;
			this.zd *= 0.9D;
		}

		if (this.age >= this.lifetime) {
			this.alpha = Math.max(0f, this.alpha - 0.01f);

			if (this.alpha <= 0f) {
				this.remove();
			}
		}

		this.rCol = 0.8f + (float) Math.sin(this.age / 100f) * 0.2f;
//        this.blue = 0.9f + (float) Math.cos(this.age/100f) * 0.1f;

		this.oRoll = this.roll;
		if (this.onGround) {
			this.xd = 0;
			this.yd = 0;
			this.zd = 0;
		}

		if (this.yd != 0) {
			this.roll += Math.PI * Math.sin(rotationFactor * this.age) / 2;
		}
	}


	public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public DefaultFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
			return new PrismarineCrystalParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
		}
	}

}
