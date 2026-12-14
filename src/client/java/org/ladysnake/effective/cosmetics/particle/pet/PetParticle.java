package org.ladysnake.effective.cosmetics.particle.pet;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.ladysnake.effective.cosmetics.EffectiveCosmetics;
import java.util.Random;

public class PetParticle extends SingleQuadParticle {
	private static final Random RANDOM = new Random();
	protected final Player owner;
	private final SpriteSet spriteProvider;

	public PetParticle(ClientLevel world, double x, double y, double z, SpriteSet spriteProvider) {
		super(world, x, y, z, spriteProvider.first());
		this.spriteProvider = spriteProvider;
		this.setSpriteFromAge(spriteProvider);

		this.alpha = 0;
		this.lifetime = 40;
		this.owner = EffectiveCosmetics.getNearestPlayer(world, this.x, this.y, this.z);

		this.quadSize = 0.2f;

		if (this.owner == null) {
			this.remove();
		}
	}

	// 26.4 port: upstream drew this camera-facing quad by hand (white, full bright, with alpha); its vertex order is
	// mirrored and back-face culled under the 1.20.5+ camera, so the port uses the vanilla quad, which looks as intended
	@Override
	protected int getLightCoords(float tickDelta) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	protected int getWorldLightCoords(float tickDelta) {
		return super.getLightCoords(tickDelta);
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	@Override
	public void tick() {
		if (this.age > 10) {
			alpha = 1;
		} else {
			alpha = 0;
		}

		if (owner != null) {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;

			// die if old enough
			if (this.age++ >= this.lifetime) {
				this.remove();
			}

			this.setPos(owner.getX() + Math.cos(owner.yBodyRot / 50) * 0.5, owner.getY() + owner.getBbHeight() + 0.5f + Math.sin(owner.tickCount / 12f) / 12f, owner.getZ() - Math.cos(owner.yBodyRot / 50) * 0.5);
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
			return new PetParticle(clientWorld, d, e, f, this.spriteProvider);
		}
	}

}
