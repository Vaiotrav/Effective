package org.ladysnake.effective.cosmetics.particle.aura;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;
import java.util.Random;

public class SculkTendrilParticle extends SingleQuadParticle {
	private static final Random RANDOM = new Random();
	private final SpriteSet provider;
	private boolean wasOnGround = false;

	public SculkTendrilParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x + (RANDOM.nextFloat() * 2f - 1.0f), y, z + (RANDOM.nextFloat() * 2f - 1.0f), velocityX, velocityY, velocityZ, spriteProvider.get(0, 1));
		this.setSprite(spriteProvider.get(0, 1));
		provider = spriteProvider;
		this.lifetime = 100;

		this.quadSize = 0f;
		this.hasPhysics = true;
	}

	// 26.4 port: upstream drew this quad by hand, turned to the camera around the vertical axis only; the same quad in
	// vanilla's vertex order is turned by a further 180 degrees around Y
	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		this.extractRotatedQuad(state, camera, new Quaternionf().rotateXYZ(0f, (float) Math.toRadians(-camera.yRot()), 0f).rotateY((float) Math.PI), tickDelta);
	}

	@Override
	protected int getLightCoords(float tickDelta) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	@Override
	public void tick() {
		if (!this.onGround) {
			this.move(0, -1D, 0);
			wasOnGround = false;
			return;
		}
		if (!wasOnGround) {
			this.setLocationFromBoundingbox();
			wasOnGround = true;
		}
		if (this.age++ < this.lifetime) {
			if (this.quadSize == 0f) {
				this.y -= 0.4f;
			}
			if (this.quadSize < 0.4f) {
				this.quadSize = Math.min(0.4f, this.quadSize + 0.05f);
				this.y += 0.05f;
			}
			if (this.age == 75) {
				this.setSprite(provider.get(1, 1));
			}
		}
		this.setBoundingBox(this.getBoundingBox().inflate(0, 1, 0));


		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		this.oRoll = this.roll;

		if (this.age >= this.lifetime) {
			this.quadSize = Math.max(0f, this.quadSize - 0.05f);
			this.y -= 0.05f;

			if (this.quadSize <= 0f) {
				this.remove();
			}
		}
	}

	@Override
	protected void setLocationFromBoundingbox() {
		AABB box = this.getBoundingBox();
		this.x = (box.minX + box.maxX) / 2.0D;
		this.y = box.minY + 0.4D;
		this.z = (box.minZ + box.maxZ) / 2.0D;
	}


	public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public DefaultFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
			return new SculkTendrilParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
		}
	}
}
