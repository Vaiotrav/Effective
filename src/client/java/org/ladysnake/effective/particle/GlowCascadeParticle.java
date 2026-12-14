package org.ladysnake.effective.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import net.minecraft.util.LightCoordsUtil;
import org.ladysnake.effective.utils.EffectiveUtils;

import java.awt.*;

public class GlowCascadeParticle extends CascadeParticle {
	private GlowCascadeParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider);

		Color glowingWaterColor = EffectiveUtils.getGlowingWaterColor(world, BlockPos.containing(x, y, z));
		this.rCol = glowingWaterColor.getRed() / 255f;
		this.gCol = glowingWaterColor.getGreen() / 255f;
		this.bCol = glowingWaterColor.getBlue() / 255f;
	}

	@Override
	protected int getLightCoords(float tint) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			return new GlowCascadeParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteProvider);
		}
	}
}
