package org.ladysnake.effective.utils;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoubleBlockCombiner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.ladysnake.effective.Effective;
import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.index.EffectiveParticles;

import java.awt.*;

public class EffectiveUtils {
	public static boolean isGoingFast(Allay allayEntity) {
		Vec3 velocity = allayEntity.getDeltaMovement();
		float speedRequired = 0.1f;

		return (velocity.x() >= speedRequired || velocity.x() <= -speedRequired)
			|| (velocity.y() >= speedRequired || velocity.y() <= -speedRequired)
			|| (velocity.z() >= speedRequired || velocity.z() <= -speedRequired);
	}

	/**
	 * chooses between spawning a normal droplet / ripple / waterfall cloud or glow one depending on biome
	 */
	public static void spawnWaterEffect(Level world, Vec3 pos, double velocityX, double velocityY, double velocityZ, WaterEffectType waterEffect) {
		SimpleParticleType particle = switch (waterEffect) {
			case DROPLET -> EffectiveParticles.DROPLET;
			case RIPPLE -> EffectiveParticles.RIPPLE;
		};
		if (isGlowingWater(world, pos)) {
			particle = switch (waterEffect) {
				case DROPLET -> EffectiveParticles.GLOW_DROPLET;
				case RIPPLE -> EffectiveParticles.GLOW_RIPPLE;
			};
		}

		world.addParticle(particle, pos.x(), pos.y(), pos.z(), velocityX, velocityY, velocityZ);
	}

	public static boolean isGlowingWater(Level world, Vec3 pos) {
		return isGlowingWater(world, BlockPos.containing(pos));
	}

	public static boolean isGlowingWater(Level world, BlockPos pos) {
		return EffectiveConfig.glowingPlankton && Effective.isNightTime(world) && world.getBiome(pos).is(Biomes.WARM_OCEAN);
	}

	public static Color getGlowingWaterColor(Level world, BlockPos pos) {
		return new Color(Math.min(1, world.getRandom().nextFloat() / 5f + world.getBrightness(LightLayer.BLOCK, pos) / 15f), Math.min(1, world.getRandom().nextFloat() / 5f + world.getBrightness(LightLayer.BLOCK, pos) / 15f), 1f);
	}

	public static boolean isNightTime(ClientLevel world) {
		return Effective.isNightTime(world);
	}

	public enum WaterEffectType {
		DROPLET,
		RIPPLE,
	}

	public static boolean isInCave(Level world, BlockPos pos) {
		return pos.getY() < world.getSeaLevel() && EffectiveUtils.hasStoneAbove(world, pos);
	}

	public static boolean isInOverworld(Level world, BlockPos pos) {
		return world.getBiome(pos).is(ConventionalBiomeTags.IS_OVERWORLD);
	}

	// method to check if the player has a stone material type block above them, more reliable to detect caves compared to isSkyVisible
	// (okay nvm they removed materials we're using pickaxe mineable instead lmao oh god this is gonna be so unreliable)
	public static boolean hasStoneAbove(Level world, BlockPos pos) {
		BlockPos.MutableBlockPos mutable = pos.mutable();
		int startY = mutable.getY();
		for (int y = startY; y <= startY + 100; y++) {
			mutable.setY(y);
			if (world.getBlockState(mutable).isRedstoneConductor(world, pos) && world.getBlockState(mutable).is(BlockTags.MINEABLE_WITH_PICKAXE)) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 26.4 merged the old {@code Fluids.FLOWING_WATER} into {@code Fluids.WATER} (with a SOURCE property),
	 * so "flowing water" is now water that is not a source.
	 */
	public static boolean isFlowingWater(FluidState fluidState) {
		return fluidState.getType() == Fluids.WATER && !fluidState.isSource();
	}

	public static float getRandomFloatOrNegative(RandomSource random) {
		return random.nextFloat() * 2f - 1f;
	}


	public static void doUnderwaterChestLogic(Level world, BlockEntity blockEntity) {
		if (blockEntity instanceof LidBlockEntity lidOpenable) {
			BlockState blockState = blockEntity.getBlockState();
			ChestType chestType = blockState.hasProperty(ChestBlock.TYPE) ? blockState.getValue(ChestBlock.TYPE) : ChestType.SINGLE;
			Direction facing = blockState.hasProperty(ChestBlock.FACING) ? blockState.getValue(ChestBlock.FACING) : Direction.NORTH;
			Block block = blockState.getBlock();
			if (block instanceof AbstractChestBlock && world.isWaterAt(blockEntity.getBlockPos()) && world.isWaterAt(blockEntity.getBlockPos().relative(Direction.UP, 1))) {
				AbstractChestBlock<?> abstractChestBlock = (AbstractChestBlock) block;
				boolean doubleChest = chestType != ChestType.SINGLE;

				DoubleBlockCombiner.NeighborCombineResult<? extends ChestBlockEntity> propertySource;
				propertySource = abstractChestBlock.combine(blockState, world, blockEntity.getBlockPos(), true);

				float openFactor = propertySource.apply(ChestBlock.opennessCombiner(lidOpenable)).get(1.0f);

				if (openFactor > 0) {
					if (doubleChest) {
						if (chestType == ChestType.LEFT) {
							float xOffset = 0f;
							float zOffset = 0f;
							float xOffsetRand = 0f;
							float zOffsetRand = 0f;

							if (facing == Direction.NORTH) {
								xOffset = 1f;
								zOffset = .5f;
								xOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .8f;
								zOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .3f;
							} else if (facing == Direction.SOUTH) {
								xOffset = 0f;
								zOffset = .5f;
								xOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .8f;
								zOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .3f;
							} else if (facing == Direction.EAST) {
								xOffset = .5f;
								zOffset = 1f;
								xOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .3f;
								zOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .8f;
							} else if (facing == Direction.WEST) {
								xOffset = .5f;
								zOffset = 0f;
								xOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .3f;
								zOffsetRand = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .8f;
							}

							for (int i = 0; i < 1 + world.getRandom().nextInt(3); i++) {
								spawnBubble(world, blockEntity.getBlockPos().getX() + xOffset + xOffsetRand, blockEntity.getBlockPos().getY() + .5f, blockEntity.getBlockPos().getZ() + zOffset + zOffsetRand, block == Blocks.ENDER_CHEST);
							}

							if (openFactor <= .6f) {
								spawnClosingBubble(world, blockEntity.getBlockPos().getX() + xOffset, blockEntity.getBlockPos().getY() + .5f, blockEntity.getBlockPos().getZ() + zOffset, facing, true, block == Blocks.ENDER_CHEST);
							}
						}
					} else {
						for (int i = 0; i < 1 + world.getRandom().nextInt(3); i++) {
							spawnBubble(world, blockEntity.getBlockPos().getX() + .5f + (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .3f, blockEntity.getBlockPos().getY() + .5f, blockEntity.getBlockPos().getZ() + .5f + (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * .3f, block == Blocks.ENDER_CHEST);
						}

						if (openFactor <= .6f) {
							spawnClosingBubble(world, blockEntity.getBlockPos().getX() + .5f, blockEntity.getBlockPos().getY() + .5f, blockEntity.getBlockPos().getZ() + .5f, facing, false, block == Blocks.ENDER_CHEST);
						}
					}
				}
			}
		}
	}

	public static void spawnBubble(Level world, float x, float y, float z, boolean endChest) {
		world.addParticle(endChest ? EffectiveParticles.END_BUBBLE : EffectiveParticles.BUBBLE, x, y, z, 0f, .05f + world.getRandom().nextFloat() * .05f, 0f);
	}

	public static void spawnClosingBubble(Level world, float x, float y, float z, Direction direction, boolean doubleChest, boolean endChest) {
		for (int i = 0; i < (doubleChest ? 10 : 5); i++) {
			float velX = .5f;
			float velZ = .5f;
			if (direction == Direction.NORTH) {
				velX = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) / (doubleChest ? 2.5f : 5f);
				velZ = -.05f - (world.getRandom().nextFloat() / 5f);
			} else if (direction == Direction.SOUTH) {
				velX = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) / (doubleChest ? 2.5f : 5f);
				velZ = .05f + (world.getRandom().nextFloat() / 5f);
			} else if (direction == Direction.EAST) {
				velX = .05f + (world.getRandom().nextFloat() / 5f);
				velZ = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) / (doubleChest ? 2.5f : 5f);
			} else if (direction == Direction.WEST) {
				velX = -.05f - (world.getRandom().nextFloat() / 5f);
				velZ = (world.getRandom().nextFloat() - world.getRandom().nextFloat()) / (doubleChest ? 2.5f : 5f);
			}
			world.addParticle(endChest ? EffectiveParticles.END_BUBBLE : EffectiveParticles.BUBBLE, x, y, z, velX, .1f - (world.getRandom().nextFloat() * .1f), velZ);
		}
	}

	public static int getAllayColor(Allay allayEntity) {
		return allayEntity.getUUID().hashCode() % 2 == 0 && EffectiveConfig.goldenAllays ? 0xFFC200 : 0x22CFFF;
	}
}
