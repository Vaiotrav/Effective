package org.ladysnake.effective.cosmetics.render.entity.feature;

import org.ladysnake.effective.EffectiveConfig;
import org.ladysnake.effective.cosmetics.EffectiveCosmetics;
import org.ladysnake.effective.cosmetics.data.PlayerCosmeticData;
import org.ladysnake.effective.cosmetics.render.GlowyRenderLayer;
import org.ladysnake.effective.cosmetics.render.entity.model.hat.OverheadModel;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Player;

public class OverheadFeatureRenderer extends RenderLayer<AvatarRenderState, PlayerModel> {
	private final Map<String, ResolvedOverheadData> models;

	public OverheadFeatureRenderer(RenderLayerParent<AvatarRenderState, PlayerModel> featureRendererContext, EntityRendererProvider.Context loader) {
		super(featureRendererContext);
		this.models = EffectiveCosmetics.OVERHEADS_DATA.entrySet().stream()
			.collect(Collectors.toMap(Map.Entry::getKey, data -> new ResolvedOverheadData(data.getValue().getTexture(), data.getValue().createModel(loader))));
	}

	// 26.4 port: layers receive a render state instead of the player, so the player is looked up by its entity id;
	// the model is submitted with the parent head's current pose, as upstream copied it before rendering
	@Override
	public void submit(PoseStack matrices, SubmitNodeCollector submitNodeCollector, int light, AvatarRenderState state, float yRot, float xRot) {
		if (Minecraft.getInstance().level == null || !(Minecraft.getInstance().level.getEntity(state.id) instanceof Player entity)) {
			return;
		}

		PlayerCosmeticData cosmeticData = EffectiveCosmetics.getCosmeticData(entity);
		if (EffectiveConfig.shouldDisplayCosmetics() && cosmeticData != null && !state.isInvisible) {
			String playerOverhead = cosmeticData.getOverhead();
			if (playerOverhead != null) {
				ResolvedOverheadData resolvedOverheadData = this.models.get(playerOverhead);
				if (resolvedOverheadData != null) {
					Identifier texture = resolvedOverheadData.texture();
					OverheadModel model = resolvedOverheadData.model();

					ModelPart parentHead = this.getParentModel().head;
					OverheadModel.HeadPose pose = new OverheadModel.HeadPose(parentHead.x, parentHead.y, parentHead.xRot, parentHead.yRot);
					submitNodeCollector.submitModel(model, pose, matrices, GlowyRenderLayer.get(texture), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor);
				}
			}
		}
	}

	private record ResolvedOverheadData(Identifier texture, OverheadModel model) {
	}
}
