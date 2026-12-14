package org.ladysnake.effective.mixin.water.integration.sodium;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import org.ladysnake.effective.world.WaterfallCloudGenerators;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 26.4 port: Sodium is not on the compile classpath (it could not be downloaded here), so this mixin targets Sodium's
 * fluid renderer by name and only reads the vanilla-typed arguments it needs. Checked against the Sodium source at tag
 * mc26.4-0.9.4: {@code DefaultFluidRenderer#render(LevelSlice, BlockState, FluidState, BlockPos, BlockPos,
 * TranslucentGeometryCollector, ChunkModelBuilder, Material, ColorProvider<FluidState>, FluidModel)}.
 * It is only applied when Sodium is loaded (see EffectiveMixinPlugin) and never fails hard if Sodium changes.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.DefaultFluidRenderer")
public class SodiumWaterfallGeneratorAdder {
	@Inject(method = "render", at = @At("HEAD"), require = 0)
	public void effective$generateWaterfall(CallbackInfo ci, @Local(argsOnly = true) FluidState fluidState, @Local(argsOnly = true, ordinal = 0) BlockPos blockPos) {
		WaterfallCloudGenerators.addGenerator(fluidState, blockPos.immutable());
	}
}
