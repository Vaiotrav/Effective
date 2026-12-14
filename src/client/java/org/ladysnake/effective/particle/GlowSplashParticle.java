package org.ladysnake.effective.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.particle.types.SplashParticleType;

import java.awt.*;

public class GlowSplashParticle extends SplashParticle {
	protected GlowSplashParticle(ClientLevel world, double x, double y, double z) {
		super(world, x, y, z);
	}

	@Override
	public int getRimBrightness(float tickDelta) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	@Override
	public int getRimColor(BlockPos pos) {
		float redAndGreen = Math.min(1, level.getBrightness(LightLayer.BLOCK, pos) / 15f);
		// 26.4 port: particles no longer have a blue colour field; it was always 1 here
		return new Color(redAndGreen, redAndGreen, 1.0f, 1.0f).getRGB();
	}

	@Override
	public ParticleOptions getDropletParticle() {
		return EffectiveParticles.GLOW_DROPLET;
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		public Factory(SpriteSet ignored) {
		}

		@Nullable
		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			GlowSplashParticle instance = new GlowSplashParticle(world, x, y, z);
			if (parameters instanceof SplashParticleType splashParameters && splashParameters.initialData != null) {
				final float width = (float) splashParameters.initialData.width() * 2;
				instance.widthMultiplier = width;
				instance.heightMultiplier = (float) splashParameters.initialData.velocityY() * width;
				instance.wave1End = 10 + Math.round(width * 1.2f);
				instance.wave2Start = 6 + Math.round(width * 0.7f);
				instance.wave2End = 20 + Math.round(width * 2.4f);
			}
			return instance;
		}
	}
}
