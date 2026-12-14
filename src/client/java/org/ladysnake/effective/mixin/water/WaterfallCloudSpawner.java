package org.ladysnake.effective.mixin.water;

import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.world.Waterfall;
import org.ladysnake.effective.world.WaterfallCloudGenerators;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.ladysnake.effective.utils.EffectiveUtils;

@Mixin(Level.class)
public abstract class WaterfallCloudSpawner {
	@Shadow
	public abstract FluidState getFluidState(BlockPos pos);

	@Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("RETURN"))
	private void effective$flowingWaterCascade(BlockPos pos, BlockState state, int flags, int maxUpdateDepth, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValueZ() && EffectiveConfig.shouldFlowingWaterSpawnParticlesOnFirstTick && EffectiveUtils.isFlowingWater(getFluidState(pos))) {
			WaterfallCloudGenerators.addWaterfallCloud(Level.class.cast(this), new Waterfall(pos, getFluidState(pos).getOwnHeight() / 2f, true, new Color(0xFFFFFF)));
		}
	}
}
