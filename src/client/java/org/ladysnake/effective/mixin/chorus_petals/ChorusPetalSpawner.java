package org.ladysnake.effective.mixin.chorus_petals;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.mixin.BlockMixin;
import org.ladysnake.effective.utils.EffectiveUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChorusFlowerBlock.class)
public abstract class ChorusPetalSpawner extends BlockMixin {
	@Override
	protected void effective$injectIntoRandomDisplayTick(BlockState state, Level world, BlockPos pos, RandomSource random, CallbackInfo ci) {
		for (int i = 0; i < (6 - state.getValue(ChorusFlowerBlock.AGE)) * EffectiveConfig.chorusPetalDensity; i++) {
			world.addParticle(EffectiveParticles.CHORUS_PETAL, true, false, pos.getX() + 0.5 + EffectiveUtils.getRandomFloatOrNegative(random) * 5, pos.getY() + 0.5 + EffectiveUtils.getRandomFloatOrNegative(random) * 5, pos.getZ() + 0.5 + EffectiveUtils.getRandomFloatOrNegative(random) * 5, 0f, 0f, 0f);
		}
	}
}
