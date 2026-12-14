/// Made with Model Converter by Globox_Z
/// Generate all required imports
/// Made with Blockbench 3.8.4
/// Exported for Minecraft version 1.15
/// Paste this class into your mod and generate all required imports
package org.ladysnake.effective.cosmetics.render.entity.model.pet;

import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Unit;
import org.ladysnake.effective.cosmetics.EffectiveCosmetics;
import org.ladysnake.effective.cosmetics.render.GlowyRenderLayer;

// 26.4 port: models are no longer entity models; the root (holding only the part upstream rendered) is rendered as a whole
public class PrideHeartModel extends Model<Unit> {
	public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(Identifier.fromNamespaceAndPath(EffectiveCosmetics.MODID, "pride_heart"), "main");

	private final ModelPart head;

	public PrideHeartModel(ModelPart root) {
		super(root, GlowyRenderLayer::get);
		this.head = root.getChild("heart");
	}

	public static LayerDefinition getTexturedModelData() {
		MeshDefinition modelData = new MeshDefinition();
		PartDefinition modelPartData = modelData.getRoot();

		modelPartData.addOrReplaceChild("heart", CubeListBuilder.create(),
			PartPose.offset(0.0F, 16.0F, 0.0F)
		);

		modelPartData.getChild("heart").addOrReplaceChild("cube1", CubeListBuilder.create()
				.texOffs(22, 0)
				.addBox(1.0F, -4.0F, -1.5F, 0.0F, 3.0F, 3.0F),
			PartPose.rotation(0.0F, 0.0F, -0.7854F));

		modelPartData.getChild("heart").addOrReplaceChild("cube2", CubeListBuilder.create()
				.texOffs(22, 0)
				.addBox(-1.0F, -4.0F, -1.5F, 0.0F, 3.0F, 3.0F)
				.texOffs(0, 0)
				.addBox(-4.0F, -4.0F, -1.5F, 8.0F, 8.0F, 3.0F),
			PartPose.rotation(0.0F, 0.0F, 0.7854F));

		return LayerDefinition.create(modelData, 32, 32);
	}
}
