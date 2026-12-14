package org.ladysnake.effective.mixin.water;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.ladysnake.effective.world.WaterfallCloudGenerators;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 26.4 port: LiquidBlockRenderer#tesselate became FluidRenderer#tesselate(BlockAndTintGetter, BlockPos, Output, BlockState, FluidState)
@Mixin(FluidRenderer.class)
public class WaterfallGeneratorAdder {
	@Inject(method = "tesselate", at = @At("HEAD"))
	public void effective$generateWaterfall(BlockAndTintGetter world, BlockPos pos, FluidRenderer.Output output, BlockState blockState, FluidState fluidState, CallbackInfo ci) {
		WaterfallCloudGenerators.addGenerator(fluidState, pos.immutable());
	}
}
