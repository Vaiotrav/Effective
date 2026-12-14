package org.ladysnake.effective.render.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.model.Model;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Unit;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 26.4 port: particles can no longer draw directly to a vertex consumer (upstream used {@code ParticleRenderType.CUSTOM}
 * and rendered entity models from {@code Particle#render}). Particles that draw models now use this group, which
 * collects their model submissions during render state extraction and submits them like vanilla's elder guardian
 * particle group does, using vanilla render types only (no custom shaders).
 */
public class ModelParticleGroup extends ParticleGroup<Particle> {
	public static final ParticleRenderType TYPE = new ParticleRenderType("effective:model_particles", "EFFECTIVE_MODEL");

	public ModelParticleGroup(ParticleEngine engine) {
		super(engine);
	}

	@Override
	public ParticleGroupRenderState extractRenderState(Frustum frustum, Camera camera, float tickDelta) {
		List<ModelSubmission> submissions = new ArrayList<>();
		for (Particle particle : this.particles) {
			if (particle instanceof ModelParticle modelParticle) {
				modelParticle.extractModels(submissions::add, camera, tickDelta);
			}
		}
		return new State(submissions);
	}

	/**
	 * A particle rendered by {@link ModelParticleGroup}; its {@code getGroup()} must return {@link ModelParticleGroup#TYPE}.
	 */
	public interface ModelParticle {
		/**
		 * @param output    receives the models to draw this frame
		 * @param camera    the camera; pose stacks are relative to its position, like upstream's particle rendering
		 * @param tickDelta partial tick
		 */
		void extractModels(Consumer<ModelSubmission> output, Camera camera, float tickDelta);
	}

	public record ModelSubmission(Model<Unit> model, PoseStack poseStack, RenderType renderType, int light, int color) {
	}

	private record State(List<ModelSubmission> submissions) implements ParticleGroupRenderState {
		@Override
		public void submit(SubmitNodeCollector collector, CameraRenderState cameraState) {
			for (ModelSubmission submission : this.submissions) {
				collector.submitModel(submission.model(), Unit.INSTANCE, submission.poseStack(), submission.renderType(), submission.light(), OverlayTexture.NO_OVERLAY, submission.color(), null, 0);
			}
		}
	}
}
