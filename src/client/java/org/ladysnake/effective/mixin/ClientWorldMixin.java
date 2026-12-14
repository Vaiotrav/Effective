package org.ladysnake.effective.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import org.ladysnake.effective.index.EffectiveAmbientConditions;
import org.ladysnake.effective.sound.AmbientCondition;
import org.ladysnake.effective.sound.BiomeAmbientLoop;
import org.ladysnake.effective.Effective;
import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.particle.FireflyParticle;
import org.ladysnake.effective.settings.SpawnSettings;
import org.ladysnake.effective.settings.data.FireflySpawnSetting;
import org.ladysnake.effective.utils.EffectiveUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.time.LocalDate;
import java.time.Month;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;

@Mixin(ClientLevel.class)
public abstract class ClientWorldMixin extends Level {
	@Shadow
	@Final
	private Minecraft minecraft;

	protected ClientWorldMixin(WritableLevelData properties, ResourceKey<Level> registryRef, RegistryAccess registryManager, Holder<DimensionType> dimensionEntry, boolean isClient, int maxChainedNeighborUpdates) {
		super(properties, registryRef, registryManager, dimensionEntry, isClient, maxChainedNeighborUpdates);
	}

	@ModifyConstant(method = "animateTick(III)V", constant = @Constant(intValue = 667))
	public int effective$multiplyRandomBlockDisplayTicksFrequency(int constant) {
		return Math.round(667 * EffectiveConfig.randomBlockDisplayTicksFrequencyMultiplier);
	}

	@ModifyConstant(method = "animateTick(III)V", constant = @Constant(intValue = 16))
	public int effective$overwriteRandomBlockDisplayTicksDistanceClose(int constant) {
		return EffectiveConfig.randomBlockDisplayTicksDistanceClose;
	}

	@ModifyConstant(method = "animateTick(III)V", constant = @Constant(intValue = 32))
	public int effective$overwriteRandomBlockDisplayTicksDistanceFar(int constant) {
		return EffectiveConfig.randomBlockDisplayTicksDistanceFar;
	}

	@WrapWithCondition(method = "animateTick(III)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;doAnimateTick(IIIILnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos$MutableBlockPos;)V", ordinal = 0))
	public boolean effective$cancelRandomBlockDisplayTicksClose(ClientLevel instance, int centerX, int centerY, int centerZ, int radius, RandomSource random, Block block, BlockPos.MutableBlockPos pos) {
		return EffectiveConfig.randomBlockDisplayTicksDistanceClose > 0;
	}

	@WrapWithCondition(method = "animateTick(III)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;doAnimateTick(IIIILnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/core/BlockPos$MutableBlockPos;)V", ordinal = 1))
	public boolean effective$cancelRandomBlockDisplayTicksFar(ClientLevel instance, int centerX, int centerY, int centerZ, int radius, RandomSource random, Block block, BlockPos.MutableBlockPos pos) {
		return EffectiveConfig.randomBlockDisplayTicksDistanceFar > 0;
	}

	// 26.4: biome ambient particles moved from Biome#getAmbientParticle().ifPresent(...) to the AMBIENT_PARTICLES
	// environment attribute; inject at that lookup, which sits in the same "not a full block" branch as before.
	@Inject(method = "doAnimateTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/attribute/EnvironmentAttributeSystem;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/core/BlockPos;)Ljava/lang/Object;", ordinal = 0))
	private void effective$spawnEffectsFromRandomBlockDisplayTicks(int centerX, int centerY, int centerZ, int radius, RandomSource random, Block block, BlockPos.MutableBlockPos blockPos, CallbackInfo ci) {
		BlockPos.MutableBlockPos pos = blockPos.offset(Mth.floor(EffectiveUtils.getRandomFloatOrNegative(this.random) * 50), Mth.floor(EffectiveUtils.getRandomFloatOrNegative(this.random) * 10), Mth.floor(EffectiveUtils.getRandomFloatOrNegative(this.random) * 50)).mutable();
		BlockPos.MutableBlockPos pos2 = pos.mutable();
		Holder<Biome> biome = this.getBiome(pos);

		// FIREFLIES
		if (EffectiveConfig.fireflyDensity > 0 && EffectiveUtils.isNightTime((ClientLevel) (Object) this)) {
			FireflySpawnSetting fireflySpawnSetting = SpawnSettings.FIREFLIES.get(biome.unwrapKey().get());
			if (fireflySpawnSetting != null) {
				if (random.nextFloat() * 500f <= fireflySpawnSetting.spawnChance() * EffectiveConfig.fireflyDensity && pos.getY() > this.getSeaLevel()) {
					for (int y = this.getSeaLevel(); y <= this.getSeaLevel() * 2; y++) {
						pos.setY(y);
						pos2.setY(y - 1);
						boolean canSpawnFirefly = FireflyParticle.canFlyThroughBlock(this, pos, this.getBlockState(pos)) && !FireflyParticle.canFlyThroughBlock(this, pos2, this.getBlockState(pos2));

						if (canSpawnFirefly) {
							this.addParticle(EffectiveParticles.FIREFLY, pos.getX() + random.nextFloat(), pos.getY() + random.nextFloat() * 5f, pos.getZ() + random.nextFloat(), 0, 0, 0);
							break;
						}
					}
				}
			}
		}

		pos = blockPos.offset(Mth.floor(EffectiveUtils.getRandomFloatOrNegative(this.random) * 50), Mth.floor(EffectiveUtils.getRandomFloatOrNegative(this.random) * 25), Mth.floor(EffectiveUtils.getRandomFloatOrNegative(this.random) * 50)).mutable();

		// WILL O' WISP
		if (EffectiveConfig.willOWispDensity > 0) {
			if (biome.is(Biomes.SOUL_SAND_VALLEY)) {
				if (random.nextFloat() * 100f <= 0.01f * EffectiveConfig.willOWispDensity) {
					if (this.getBlockState(pos).is(BlockTags.SOUL_FIRE_BASE_BLOCKS)) {
						this.addParticle(Effective.WILL_O_WISP, pos.getX(), pos.getY(), pos.getZ(), 0, 0, 0);
					}
				}
			}
		}

		// EYES IN THE DARK
		if ((EffectiveConfig.eyesInTheDark == EffectiveConfig.EyesInTheDarkOptions.ALWAYS || (EffectiveConfig.eyesInTheDark == EffectiveConfig.EyesInTheDarkOptions.HALLOWEEN && LocalDate.now().getMonth() == Month.OCTOBER))
			&& random.nextFloat() <= 0.00002f) {
			this.addParticle(Effective.EYES, (double) pos.getX() + 0.5, (double) pos.getY() + 0.5, (double) pos.getZ() + 0.5, 0.0D, 0.0D, 0.0D);
		}
	}

	@Inject(method = "tick", at = @At(value = "HEAD"))
	private void effective$playAmbience(CallbackInfo ci) {
		LocalPlayer clientPlayerEntity = minecraft.player;
		if (clientPlayerEntity != null) {
			for (AmbientCondition ambientCondition : EffectiveAmbientConditions.INSTANCE) {
				if (ambientCondition.predicate().shouldPlay(minecraft.level, minecraft.player.blockPosition(), minecraft.player)) {
					boolean allow = true;
					for (TickableSoundInstance tickingSound : minecraft.getSoundManager().soundEngine.tickingSounds) {
						if (tickingSound != null && tickingSound.getIdentifier().equals(ambientCondition.event().location())) {
							allow = false;
							break;
						}
					}
					if (allow) {
						minecraft.getSoundManager().play(new BiomeAmbientLoop(clientPlayerEntity, ambientCondition.event(), ambientCondition));
					}
				}
			}
		}
	}
}
