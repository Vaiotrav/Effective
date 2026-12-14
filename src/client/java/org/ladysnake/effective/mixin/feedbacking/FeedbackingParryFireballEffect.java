package org.ladysnake.effective.mixin.feedbacking;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.AbstractHurtingProjectile;
import org.ladysnake.effective.Effective;
import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.index.EffectiveSounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class FeedbackingParryFireballEffect {
	@Shadow
	public abstract boolean isLocalPlayer();

	@Inject(method = "attack", at = @At("HEAD"))
	public void attack(Entity target, CallbackInfo ci) {
		if (EffectiveConfig.ultrakill && this.isLocalPlayer() && target instanceof AbstractHurtingProjectile) {
			Minecraft.getInstance().player.playSound(EffectiveSounds.ENTITY_PARRY);

			Effective.freezeFrames = 5;
		}
	}
}
