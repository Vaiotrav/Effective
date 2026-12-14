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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.utils.EffectiveUtils;
import java.util.Random;

public class ChorusPetalParticle extends SingleQuadParticle {
	private static final Random RANDOM = new Random();
	protected final float rotationFactor;
	private final float groundOffset;
	private boolean isInAir = true;

	public ChorusPetalParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.first());

		this.quadSize *= 1f + RANDOM.nextFloat();
		this.lifetime = 300 + random.nextInt(60);
		this.hasPhysics = true;
		int variant = RANDOM.nextInt(3);
		this.setSprite(spriteProvider.get(variant, 2));

		if (velocityY == 0f && velocityX == 0f && velocityZ == 0f) {
			this.alpha = 0f;
		}

		this.yd = velocityY - 0.15D - random.nextFloat() / 10;
		this.xd = velocityX - 0.05D - random.nextFloat() / 10;
		this.zd = velocityZ - 0.05D - random.nextFloat() / 10;

		this.rotationFactor = EffectiveUtils.getRandomFloatOrNegative(world.getRandom()) * 0.1F;
		this.roll = random.nextFloat() * 360f;

		this.groundOffset = RANDOM.nextFloat() / 100f + 0.01f;
	}

	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		if (this.isInAir) {
			super.extract(state, camera, tickDelta);
		} else {
			Quaternionf quaternionf = new Quaternionf();
			quaternionf.rotationYXZ(0f, (float) Math.toRadians(-90f), this.roll);
			this.extractRotatedQuad(state, camera, quaternionf, tickDelta);
		}
	}

	@Override
	protected void extractRotatedQuad(QuadParticleRenderState state, Camera camera, Quaternionf quaternionf, float f) {
		Vec3 vec3d = camera.position();
		float g = (float) (Mth.lerp(f, this.xo, this.x) - vec3d.x());
		float h = (float) (Mth.lerp(f, this.yo, this.y) - vec3d.y()) + groundOffset;
		float i = (float) (Mth.lerp(f, this.zo, this.z) - vec3d.z());
		this.extractRotatedQuad(state, quaternionf, g, h, i, f);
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
			this.alpha = Math.min(1f, this.alpha + 0.1f);
		}

		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		this.move(this.xd, this.yd, this.zd);
		this.xd *= 0.99D;
		this.yd *= 0.99D;
		this.zd *= 0.99D;

		this.gCol /= 1.002f;
		this.rCol = Math.max(this.gCol / 1.001f, 0.3f);

		if (this.age >= this.lifetime) {
			this.alpha = Math.max(0f, this.alpha - 0.1f);

			if (this.alpha <= 0f) {
				this.remove();
			}
		}

		this.oRoll = this.roll;
		if (this.onGround || this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).is(FluidTags.WATER)) {
			if (this.isInAir) {
				if (this.level.getBlockState(BlockPos.containing(this.x, this.y, this.z)).getBlock() == Blocks.WATER) {
					for (int i = 0; i > -10; i--) {
						BlockPos pos = BlockPos.containing(this.x, Math.round(this.y) + i, this.z);
						if (this.level.getBlockState(pos).getBlock() == Blocks.WATER && this.level.getBlockState(BlockPos.containing(this.x, Math.round(this.y) + i, this.z)).getFluidState().isSource() && this.level.getBlockState(BlockPos.containing(this.x, Math.round(this.y) + i + 1, this.z)).isAir()) {
							this.level.addParticle(EffectiveParticles.RIPPLE, this.x, Math.round(this.y) + i + 0.9f, this.z, 0, 0, 0);
							break;
						}
					}
				}

				this.xd = 0;
				this.yd = 0;
				this.zd = 0;
				this.isInAir = false;
			}
		}

		if (this.yd != 0) {
			this.roll = (float) (Math.PI * rotationFactor * this.age);
		}
	}

	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
			return new ChorusPetalParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
		}
	}

}
