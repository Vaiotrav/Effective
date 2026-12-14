package org.ladysnake.effective.render.particle;

import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.ParticleRenderPipelineVariant;

/**
 * 26.4 stand-in for upstream's soft particle sheet. Like upstream, these particles never write to the depth buffer,
 * so a big, mostly transparent quad (the waterfall mist) cannot hide the particles, clouds and rain drawn after it.
 * Vanilla's translucent particles do write depth when "Improved Transparency" is off. With it on, vanilla's
 * order-independent transparency never writes depth, so vanilla's translucent pipelines are used as they are.
 * Upstream's depth-fade shader is not ported: the edges are not softened where the quad meets geometry.
 */
public final class SoftParticleRenderType {
	private static final ParticleRenderPipelineVariant NO_DEPTH_WRITE = new ParticleRenderPipelineVariant(
		"effective_soft",
		new ColorTargetState(BlendFunction.TRANSLUCENT),
		new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false),
		true,
		true
	);

	public static final SingleQuadParticle.Layer SOFT_PARTICLE = new SingleQuadParticle.Layer(
		true,
		SingleQuadParticle.Layer.TRANSLUCENT.textureAtlasLocation(),
		oitStage -> oitStage == null
			? RenderPipelines.particle(new RenderPipelines.ParticleParameters(NO_DEPTH_WRITE, null))
			: SingleQuadParticle.Layer.TRANSLUCENT.pipelineProvider().apply(oitStage)
	);

	private SoftParticleRenderType() {
	}
}
