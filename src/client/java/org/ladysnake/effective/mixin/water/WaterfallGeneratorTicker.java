package org.ladysnake.effective.mixin.water;

import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.world.Waterfall;
import org.ladysnake.effective.world.WaterfallCloudGenerators;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.ladysnake.effective.utils.EffectiveUtils;

@Mixin(BlockBehaviour.class)
public class WaterfallGeneratorTicker {
	// 26.4 port: updateShape now takes (state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random)
	@Inject(method = "updateShape", at = @At("HEAD"))
	protected void effective$forceParticles(BlockState state, LevelReader world, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random, CallbackInfoReturnable<BlockState> cir) {
		if (neighborState.getBlock() == Blocks.LAPIS_BLOCK && state.getBlock() == Blocks.WATER) {
			float chance = EffectiveConfig.lapisBlockUpdateParticleChance;
			if (chance > 0f) {
				gatherWater(new HashSet<>(), world, new BlockPos.MutableBlockPos().set(pos)).forEach(waterPos -> {
					if (random.nextFloat() * 10f < chance) {
						WaterfallCloudGenerators.scheduleParticleTick(new Waterfall(waterPos, state.getFluidState().getOwnHeight(), true, new Color(0xFFFFFF)), 1);
					}
				});
			}
		}
	}

	@Unique
	private Set<BlockPos> gatherWater(Set<BlockPos> flowingWater, LevelReader world, BlockPos.MutableBlockPos pos) {
		if (flowingWater.size() < 1024) {
			int originalX = pos.getX(), originalY = pos.getY(), originalZ = pos.getZ();
			for (Direction direction : Direction.values()) {
				FluidState state = world.getFluidState(pos.set(originalX + direction.getStepX(), originalY + direction.getStepY(), originalZ + direction.getStepZ()));
				if (!flowingWater.contains(pos) && EffectiveUtils.isFlowingWater(state)) {
					flowingWater.add(pos.immutable());
					gatherWater(flowingWater, world, pos);
				}
			}
		}
		return flowingWater;
	}
}
