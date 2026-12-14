package org.ladysnake.effective.mixin.chorus_petals;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.utils.EffectiveUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 26.4: block destroy particles moved from ParticleEngine#destroy to ClientLevel#addDestroyBlockEffect
@Mixin(ClientLevel.class)
public abstract class BrokenChorusFlowerPetalSpawner {
	@Inject(method = "addDestroyBlockEffect", at = @At(value = "RETURN"))
	public void addBlockBreakParticles(BlockPos pos, BlockState state, CallbackInfo ci) {
		if (state.getBlock() == Blocks.CHORUS_FLOWER) {
			ClientLevel level = (ClientLevel) (Object) this;
			RandomSource random = level.getRandom();
			for (int i = 0; i < (6 - state.getValue(ChorusFlowerBlock.AGE)) * (EffectiveConfig.chorusPetalDensity * 10f); i++) {
				level.addParticle(EffectiveParticles.CHORUS_PETAL, (double) pos.getX() + 0.5, (double) pos.getY() + 0.5, (double) pos.getZ() + 0.5, EffectiveUtils.getRandomFloatOrNegative(random) / 10f, EffectiveUtils.getRandomFloatOrNegative(random) / 10f, EffectiveUtils.getRandomFloatOrNegative(random) / 10f);
			}
		}
	}
}
