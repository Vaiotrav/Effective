package org.ladysnake.effective.particle;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.settings.SpawnSettings;
import org.ladysnake.effective.settings.data.FireflySpawnSetting;
import org.ladysnake.effective.utils.EffectiveUtils;

import java.awt.*;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;

public class FireflyParticle extends SingleQuadParticle {
	protected static final float BLINK_STEP = 0.05f;
	protected float nextAlphaGoal = 0f;
	protected double xTarget;
	protected double yTarget;
	protected double zTarget;
	protected int maxHeight;
	private BlockPos lightTarget;


	public FireflyParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
		super(world, x, y, z, velocityX, velocityY, velocityZ, spriteProvider.get(world.getRandom()));

		this.lifetime = ThreadLocalRandom.current().nextInt(400, 1200); // live between 20 seconds and one minute
		this.maxHeight = 4;
		this.alpha = 0f;
		this.hasPhysics = false;
		this.quadSize = 0.02f + random.nextFloat() * 0.02f;

		Color color = Color.GREEN;
		Holder<Biome> biome = world.getBiome(BlockPos.containing(x, y, z));
		if (biome.unwrapKey().isPresent()) {
			FireflySpawnSetting fireflySpawnSetting = SpawnSettings.FIREFLIES.get(biome.unwrapKey().get());
			if (fireflySpawnSetting != null) {
				color = fireflySpawnSetting.color();
			}
		}
		this.rCol = color.getRed() / 255f;
		this.gCol = color.getGreen() / 255f;
		this.bCol = color.getBlue() / 255f;

		// 26.4 port: the Veil point light (fireflyDynamicLights) is not available, so fireflies no longer light up their surroundings
	}

	@Override
	protected int getLightCoords(float tint) {
		return LightCoordsUtil.FULL_BRIGHT;
	}

	public static boolean canFlyThroughBlock(Level world, BlockPos blockPos, BlockState blockState) {
		return !blockState.isSuffocating(world, blockPos) && blockState.getFluidState().isEmpty();
	}

	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		// fade and die on daytime or if old enough unless fireflies can spawn any time of day
		if (!EffectiveUtils.isNightTime(level) || this.age++ >= this.lifetime) {
			nextAlphaGoal = 0;
			if (this.alpha <= 0.01f) {
				this.remove();
			}
		}

		// blinking
		if (this.alpha > nextAlphaGoal - BLINK_STEP && this.alpha < nextAlphaGoal + BLINK_STEP) {
			nextAlphaGoal = random.nextFloat();
		} else {
			if (nextAlphaGoal > this.alpha) {
				this.alpha = Math.min(this.alpha + BLINK_STEP, 1f);
			} else if (nextAlphaGoal < this.alpha) {
				this.alpha = Math.max(this.alpha - BLINK_STEP, 0f);
			}
		}

//		this.targetChangeCooldown -= (new Vec3d(x, y, z).squaredDistanceTo(prevPosX, prevPosY, prevPosZ) < 0.0125) ? 10 : 1;

		if (random.nextInt(20) == 0 || (xTarget == 0 && yTarget == 0 && zTarget == 0) || new Vec3(x, y, z).distanceToSqr(xTarget, yTarget, zTarget) < 9) {
			selectBlockTarget();
		}

		Vec3 targetVector = new Vec3(this.xTarget - this.x, this.yTarget - this.y, this.zTarget - this.z);
		double length = targetVector.length();
		targetVector = targetVector.scale(0.1 / length);

		BlockPos blockPos = BlockPos.containing(this.x, this.y - 0.1, this.z);
		if (!canFlyThroughBlock(this.level, blockPos, this.level.getBlockState(blockPos))) {
			xd = (0.9) * xd + (0.1) * targetVector.x;
			yd = 0.05;
			zd = (0.9) * zd + (0.1) * targetVector.z;
		} else {
			xd = (0.9) * xd + (0.1) * targetVector.x;
			yd = (0.9) * yd + (0.1) * targetVector.y;
			zd = (0.9) * zd + (0.1) * targetVector.z;
		}
		if (!BlockPos.containing(x, y, z).equals(this.getTargetPosition())) {
			this.move(xd, yd, zd);
		}
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	private void selectBlockTarget() {
		if (this.lightTarget == null) {
			// Behaviour
			double groundLevel = 0;
			for (int i = 0; i < 20; i++) {
				BlockPos checkedPos = BlockPos.containing(this.x, this.y - i, this.z);
				BlockState checkedBlock = this.level.getBlockState(checkedPos);
				if (canFlyThroughBlock(this.level, checkedPos, checkedBlock)) {
					groundLevel = this.y - i;
				}
				if (groundLevel != 0) break;
			}

			this.xTarget = this.x + EffectiveUtils.getRandomFloatOrNegative(this.random) * 10;
			this.yTarget = Math.min(Math.max(this.y + EffectiveUtils.getRandomFloatOrNegative(this.random) * 2, groundLevel), groundLevel + maxHeight);
			this.zTarget = this.z + EffectiveUtils.getRandomFloatOrNegative(this.random) * 10;

			BlockPos targetPos = BlockPos.containing(this.xTarget, this.yTarget, this.zTarget);
			if (!canFlyThroughBlock(this.level, targetPos, this.level.getBlockState(targetPos))) {
				this.yTarget += 1;
			}

			this.lightTarget = getMostLitBlockAround();
		} else {
			this.xTarget = this.lightTarget.getX() + EffectiveUtils.getRandomFloatOrNegative(this.random);
			this.yTarget = this.lightTarget.getY() + EffectiveUtils.getRandomFloatOrNegative(this.random);
			this.zTarget = this.lightTarget.getZ() + EffectiveUtils.getRandomFloatOrNegative(this.random);

			if (this.level.getBrightness(LightLayer.BLOCK, BlockPos.containing(x, y, z)) > 0 && !this.level.isBrightOutside()) {
				this.lightTarget = getMostLitBlockAround();
			} else {
				this.lightTarget = null;
			}
		}

//		targetChangeCooldown = random.nextInt() % 100;
	}

	public BlockPos getTargetPosition() {
		return BlockPos.containing(this.xTarget, this.yTarget + 0.5, this.zTarget);
	}

	private BlockPos getMostLitBlockAround() {
		HashMap<BlockPos, Integer> randBlocks = new HashMap<>();

		// get blocks adjacent to the fly
		for (int x = -1; x <= 1; x++) {
			for (int y = -1; y <= 1; y++) {
				for (int z = -1; z <= 1; z++) {
					BlockPos bp = BlockPos.containing(this.x + x, this.y + y, this.z + z);
					randBlocks.put(bp, this.level.getBrightness(LightLayer.BLOCK, bp));
				}
			}
		}

		// get other random blocks to find a different light source
		for (int i = 0; i < 15; i++) {
			BlockPos randBP = BlockPos.containing(this.x + EffectiveUtils.getRandomFloatOrNegative(this.random) * 10, this.y + EffectiveUtils.getRandomFloatOrNegative(this.random) * 10, this.z + EffectiveUtils.getRandomFloatOrNegative(this.random) * 10);
			randBlocks.put(randBP, this.level.getBrightness(LightLayer.BLOCK, randBP));
		}

		return randBlocks.entrySet().stream().max((entry1, entry2) -> entry1.getValue() > entry2.getValue() ? 1 : -1).get().getKey();
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			return new FireflyParticle(world, x, y, z, velocityX, velocityY, velocityZ, this.spriteProvider);
		}
	}
}
