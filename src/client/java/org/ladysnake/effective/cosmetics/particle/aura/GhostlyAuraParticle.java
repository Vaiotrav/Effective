package org.ladysnake.effective.cosmetics.particle.aura;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;
import org.ladysnake.effective.cosmetics.EffectiveCosmetics;
import java.util.Random;

public class GhostlyAuraParticle extends SingleQuadParticle {
	private static final Random RANDOM = new Random();
	private final float MAXIMUM_ALPHA = 0.02f;
	private final Player owner;
	private final int variant = RANDOM.nextInt(4);
	private final SpriteSet spriteProvider;
	protected float offsetX = RANDOM.nextFloat() * .7f - 0.35f;
	protected float offsetZ = RANDOM.nextFloat() * .7f - 0.35f;
	protected float offsetY = 0;

	public GhostlyAuraParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.first());
		// 26.4 port: upstream declared its own alpha field (starting at 0) that hid Particle's; the inherited one is used now
		this.alpha = 0f;
		this.spriteProvider = spriteProvider;
		this.owner = EffectiveCosmetics.getNearestPlayer(world, this.x, this.y, this.z);

		this.quadSize *= 1f + RANDOM.nextFloat();
		this.lifetime = RANDOM.nextInt(5) + 8;
		this.hasPhysics = true;
		this.setSprite(spriteProvider.get(variant, 3));

		if (this.owner != null) {
			this.rCol = 1f;
			this.gCol = 1f;
			this.bCol = 1f;
			this.setPos(owner.getX() + offsetX, owner.getY() + offsetY, owner.getZ() + offsetZ);
		} else {
			this.remove();
		}
	}

	// 26.4 port: upstream drew this quad by hand as an upright rectangle facing the camera, narrower and taller as it
	// rises (width / (1 + offsetY^2), height * offsetY). The 26.4 particle quad only supports rotation and uniform
	// scale, so it is approximated by an upright camera-facing square with the same area.
	@Override
	public void extract(QuadParticleRenderState state, Camera camera, float tickDelta) {
		this.extractRotatedQuad(state, camera, new Quaternionf().rotationY((float) Math.PI - (float) Math.toRadians(camera.yRot())), tickDelta);
	}

	@Override
	public float getQuadSize(float tickDelta) {
		return super.getQuadSize(tickDelta) * Mth.sqrt(this.offsetY / (1 + this.offsetY * this.offsetY));
	}

	@Override
	protected int getLightCoords(float tickDelta) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	public void tick() {
		if (owner != null) {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;

			if (age++ < lifetime) {
				alpha += 0.01;
			} else {
				alpha -= 0.01;
				if (alpha <= 0) {
					this.remove();
				}
			}

			offsetY += 0.1;
			this.setPos(owner.getX() + offsetX, owner.getY() + offsetY, owner.getZ() + offsetZ);
		} else {
			this.remove();
		}
	}


	public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public DefaultFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType SimpleParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, RandomSource random) {
			return new GhostlyAuraParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
		}
	}

}
