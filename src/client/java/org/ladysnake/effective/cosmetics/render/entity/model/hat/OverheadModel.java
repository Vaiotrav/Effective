package org.ladysnake.effective.cosmetics.render.entity.model.hat;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.ladysnake.effective.cosmetics.render.GlowyRenderLayer;

// 26.4 port: models are rendered later from submitted state, so the player's head pose is passed as that state
// (HeadPose) and applied in setupAnim; the root holds only the "head" part upstream rendered
public abstract class OverheadModel extends Model<OverheadModel.HeadPose> {
	public final ModelPart head;

	public OverheadModel(EntityRendererProvider.Context ctx, ModelLayerLocation entityModelLayer) {
		super(ctx.bakeLayer(entityModelLayer), GlowyRenderLayer::get);
		this.head = this.root().getChild("head");
	}

	// does not call super: Model#setupAnim resets every part to its baked pose, which would undo the part rotations
	// the hat models set in their constructors
	@Override
	public void setupAnim(HeadPose pose) {
		this.head.x = pose.x();
		this.head.y = pose.y();
		this.head.xRot = pose.xRot();
		this.head.yRot = pose.yRot();
	}

	public record HeadPose(float x, float y, float xRot, float yRot) {
	}
}
