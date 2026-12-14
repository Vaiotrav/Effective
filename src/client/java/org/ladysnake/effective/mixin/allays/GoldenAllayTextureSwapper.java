package org.ladysnake.effective.mixin.allays;

import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.AllayRenderer;
import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.animal.allay.Allay;
import org.ladysnake.effective.Effective;
import org.ladysnake.effective.EffectiveConfig;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// 26.4: entity rendering is render-state based, so the texture is chosen from an AllayRenderState instead of the
// Allay itself. The "golden" choice (same UUID-hash rule as upstream) is copied onto the render state with Fabric's
// render state data API when the state is extracted.
@Mixin(AllayRenderer.class)
public class GoldenAllayTextureSwapper {
	@Unique
	private static final Identifier GOLDEN_TEXTURE = Effective.id("textures/entity/golden_allay.png");
	@Unique
	private static final RenderStateDataKey<Boolean> GOLDEN = RenderStateDataKey.create(() -> "effective:golden_allay");

	@Shadow
	@Final
	private static Identifier ALLAY_TEXTURE;

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/animal/allay/Allay;Lnet/minecraft/client/renderer/entity/state/AllayRenderState;F)V", at = @At("TAIL"))
	public void effective$extractGolden(Allay allayEntity, AllayRenderState renderState, float tickDelta, CallbackInfo ci) {
		((FabricRenderState) renderState).setData(GOLDEN, allayEntity.getUUID().hashCode() % 2 == 0);
	}

	@Inject(method = "getTextureLocation(Lnet/minecraft/client/renderer/entity/state/AllayRenderState;)Lnet/minecraft/resources/Identifier;", at = @At("RETURN"), cancellable = true)
	public void getTexture(AllayRenderState renderState, CallbackInfoReturnable<Identifier> cir) {
		cir.setReturnValue(((FabricRenderState) renderState).getDataOrDefault(GOLDEN, false) && EffectiveConfig.goldenAllays ? GOLDEN_TEXTURE : ALLAY_TEXTURE);
	}
}
