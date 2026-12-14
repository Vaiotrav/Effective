package org.ladysnake.effective.cosmetics.data;

import org.ladysnake.effective.cosmetics.EffectiveCosmetics;
import org.ladysnake.effective.cosmetics.render.entity.model.hat.OverheadModel;

import java.util.function.Function;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class OverheadData {
	private final Function<EntityRendererProvider.Context, OverheadModel> model;
	private final Identifier texture;

	public OverheadData(Function<EntityRendererProvider.Context, OverheadModel> model, String textureName) {
		this.model = model;
		this.texture = Identifier.fromNamespaceAndPath(EffectiveCosmetics.MODID, "textures/entity/" + textureName + ".png");
	}

	public OverheadModel createModel(EntityRendererProvider.Context ctx) {
		return model.apply(ctx);
	}

	public Identifier getTexture() {
		return texture;
	}
}
