package org.ladysnake.effective.mixin.screenshake;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Warden.class)
public abstract class WardenRoarScreenshakeAdder extends Monster {
	//	public ScreenshakeInstance roarScreenShake;
//	public int ticksSinceAnimationStart = 0;
//
	protected WardenRoarScreenshakeAdder(EntityType<? extends Monster> entityType, Level world) {
		super(entityType, world);
	}
//
//	@Inject(method = "tick", at = @At("HEAD"))
//	public void tick(CallbackInfo ci) {
//		if (EffectiveConfig.wardenScreenShake && this.getPose().equals(EntityPose.ROARING)) {
//			ticksSinceAnimationStart++;
//			if (roarScreenShake == null) {
//				if (ticksSinceAnimationStart >= 20) {
//					roarScreenShake = new PositionedScreenshakeInstance(70, this.getPos(), 20f, 25f, Easing.CIRC_IN_OUT).setIntensity(0.0f, EffectiveConfig.screenShakeIntensity, 0.0f);
//					ScreenshakeHandler.addScreenshake(roarScreenShake);
//				}
//			}
//		} else {
//			roarScreenShake = null;
//			ticksSinceAnimationStart = 0;
//		}
//	}


}
