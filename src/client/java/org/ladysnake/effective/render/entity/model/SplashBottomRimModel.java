package org.ladysnake.effective.render.entity.model;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Unit;
import org.ladysnake.effective.Effective;

// 26.4 port: models are no longer entity models; the root (holding the single "splash_rim" part) is rendered as a whole
public class SplashBottomRimModel extends Model<Unit> {
	public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(Effective.id("splash_bottom_rim"), "main");

	public SplashBottomRimModel(ModelPart root) {
		super(root, RenderTypes::entityTranslucent);
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition modelData = new MeshDefinition();
		PartDefinition modelPartData = modelData.getRoot();

		modelPartData.addOrReplaceChild("splash_rim", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, 0.0F, -6.0F, 12.0F, 0.0F, 12.0F), PartPose.offset(0.0F, 0.0f, 0.0F));

		return LayerDefinition.create(modelData, 48, 28);
	}
}
