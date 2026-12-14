package org.ladysnake.effective.cosmetics.particle.pet;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.ARGB;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.ladysnake.effective.utils.EffectiveUtils;

public class JackoParticle extends PetParticle {
	private float glow;

	public JackoParticle(ClientLevel world, double x, double y, double z, SpriteSet spriteProvider) {
		super(world, x, y, z, spriteProvider);

		this.glow = 0;
	}

	// 26.4 port: upstream drew two camera-facing quads by hand, the pumpkin (top half of the texture, world light)
	// and its glow (bottom half, full bright); these are the same two quads in the 26.4 particle render state
	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		Quaternionf rotation = new Quaternionf();
		this.getFacingCameraMode().setRotation(rotation, camera, tickDelta);
		Vec3 vec3d = camera.position();
		float f = (float) (Mth.lerp(tickDelta, this.xo, this.x) - vec3d.x());
		float g = (float) (Mth.lerp(tickDelta, this.yo, this.y) - vec3d.y());
		float h = (float) (Mth.lerp(tickDelta, this.zo, this.z) - vec3d.z());
		float j = this.getQuadSize(tickDelta);

		float minU = this.getU0();
		float maxU = this.getU1();
		float minV = this.getV0();
		float maxV = this.getV1();
		float midV = minV + (maxV - minV) / 2.0F;
		int p = this.getWorldLightCoords(tickDelta);
		int l = LightCoordsUtil.FULL_BRIGHT;
		float a = Math.min(1f, Math.max(0f, this.alpha));
		float gl = Math.min(1f, Math.max(0f, this.glow));

		// pumpkin
		state.add(this.getLayer(), f, g, h, rotation.x, rotation.y, rotation.z, rotation.w, j, minU, maxU, minV, midV, ARGB.colorFromFloat(a, 1f, 1f, 1f), p);
		// pumpkin glow
		state.add(this.getLayer(), f, g, h, rotation.x, rotation.y, rotation.z, rotation.w, j, minU, maxU, midV, maxV, ARGB.colorFromFloat(gl, 1f, 1f, 1f), l);
	}

	@Override
	public void tick() {
		super.tick();

		if (owner != null) {
			// if night or dark enough
			if (EffectiveUtils.isNightTime(level) || (this.level.getMaxLocalRawBrightness(BlockPos.containing(this.x, this.y, this.z)) < 10)) {
				glow = 1;
			} else {
				glow = 0;
			}
		}
	}


	public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public DefaultFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
			return new JackoParticle(clientWorld, d, e, f, this.spriteProvider);
		}
	}

}
