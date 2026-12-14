package org.ladysnake.effective.particle;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.ladysnake.effective.Effective;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.particle.types.SplashParticleType;
import org.ladysnake.effective.render.entity.model.SplashBottomModel;
import org.ladysnake.effective.render.entity.model.SplashBottomRimModel;
import org.ladysnake.effective.render.entity.model.SplashModel;
import org.ladysnake.effective.render.entity.model.SplashRimModel;
import org.ladysnake.effective.render.particle.ModelParticleGroup;
import org.ladysnake.effective.utils.EffectiveUtils;

import java.awt.*;
import java.util.function.Consumer;

// 26.4 port: rendered through ModelParticleGroup (vanilla entityTranslucent render types) instead of ParticleRenderType.CUSTOM
public class SplashParticle extends Particle implements ModelParticleGroup.ModelParticle {
	static final int MAX_FRAME = 12;
	public float widthMultiplier;
	public float heightMultiplier;
	public int wave1End;
	public int wave2Start;
	public int wave2End;
	public int waterColor = -1;
	Model<Unit> waveModel;
	Model<Unit> waveBottomModel;
	Model<Unit> waveRimModel;
	Model<Unit> waveBottomRimModel;
	BlockPos blockPos;

	protected SplashParticle(ClientLevel world, double x, double y, double z) {
		super(world, x, y, z);
		this.waveModel = new SplashModel(Minecraft.getInstance().getEntityModels().bakeLayer(SplashModel.MODEL_LAYER));
		this.waveBottomModel = new SplashBottomModel(Minecraft.getInstance().getEntityModels().bakeLayer(SplashBottomModel.MODEL_LAYER));
		this.waveRimModel = new SplashRimModel(Minecraft.getInstance().getEntityModels().bakeLayer(SplashRimModel.MODEL_LAYER));
		this.waveBottomRimModel = new SplashBottomRimModel(Minecraft.getInstance().getEntityModels().bakeLayer(SplashBottomRimModel.MODEL_LAYER));
		this.gravity = 0.0F;
		this.widthMultiplier = 0f;
		this.heightMultiplier = 0f;

		this.wave1End = 12;
		this.wave2Start = 7;
		this.wave2End = 24;

		this.blockPos = BlockPos.containing(x, y, z);
	}

	@Override
	public ParticleRenderType getGroup() {
		return ModelParticleGroup.TYPE;
	}

	@Override
	public void extractModels(Consumer<ModelParticleGroup.ModelSubmission> output, Camera camera, float tickDelta) {
		// first splash
		if (age <= this.wave1End) {
			drawSplash(output, Math.round((this.age / (float) this.wave1End) * MAX_FRAME), camera, tickDelta);
		}

		// second splash
		if (age >= this.wave2Start) {
			drawSplash(output, Math.round(((float) (this.age - wave2Start) / (float) (this.wave2End - this.wave2Start)) * MAX_FRAME), camera, tickDelta, new Vector3f(0.5f, 2, 0.5f));
		}
	}

	private void drawSplash(Consumer<ModelParticleGroup.ModelSubmission> output, int frame, Camera camera, float tickDelta, Vector3f multiplier) {
		if (waterColor == -1) {
			waterColor = BiomeColors.getAverageWaterColor(level, BlockPos.containing(this.x, this.y, this.z));
		}

		float r = (float) (waterColor >> 16 & 0xFF) / 255.0f;
		float g = (float) (waterColor >> 8 & 0xFF) / 255.0f;
		float b = (float) (waterColor & 0xFF) / 255.0f;
		waterColor = new Color(r, g, b, 1.0f).getRGB();

		Identifier texture = Effective.id("textures/entity/splash/splash_" + Math.clamp(frame, 0, MAX_FRAME) + ".png");
		RenderType layer = RenderTypes.entityTranslucent(texture);
		Identifier rimTexture = Effective.id("textures/entity/splash/splash_rim_" + Math.clamp(frame, 0, MAX_FRAME) + ".png");
		RenderType rimLayer = RenderTypes.entityTranslucent(rimTexture);

		// splash matrices
		PoseStack modelMatrix = getMatrixStackFromCamera(camera, tickDelta);
		modelMatrix.scale(widthMultiplier * multiplier.x(), -heightMultiplier * multiplier.y(), widthMultiplier * multiplier.z());
		modelMatrix.translate(0, -1, 0);

		PoseStack modelBottomMatrix = getMatrixStackFromCamera(camera, tickDelta);
		modelBottomMatrix.scale(widthMultiplier * multiplier.x(), heightMultiplier * multiplier.y(), widthMultiplier * multiplier.z());
		modelBottomMatrix.translate(0, 0.001, 0);

		// splash bottom matrices
		PoseStack modelRimMatrix = getMatrixStackFromCamera(camera, tickDelta);
		modelRimMatrix.scale(widthMultiplier * multiplier.x(), -heightMultiplier * multiplier.y(), widthMultiplier * multiplier.z());
		modelRimMatrix.translate(0, -1, 0);

		PoseStack modelRimBottomMatrix = getMatrixStackFromCamera(camera, tickDelta);
		modelRimBottomMatrix.scale(widthMultiplier * multiplier.x(), heightMultiplier * multiplier.y(), widthMultiplier * multiplier.z());
		modelRimBottomMatrix.translate(0, 0.001, 0);

		int light = this.getLightCoords(tickDelta);
		int rimLight = this.getRimBrightness(tickDelta);

		output.accept(new ModelParticleGroup.ModelSubmission(this.waveModel, modelMatrix, layer, light, waterColor));
		output.accept(new ModelParticleGroup.ModelSubmission(this.waveBottomModel, modelBottomMatrix, layer, light, waterColor));

		int rimColor = this.getRimColor(this.blockPos);
		output.accept(new ModelParticleGroup.ModelSubmission(this.waveRimModel, modelRimMatrix, rimLayer, rimLight, rimColor));
		output.accept(new ModelParticleGroup.ModelSubmission(this.waveBottomRimModel, modelRimBottomMatrix, rimLayer, rimLight, rimColor));
	}

	private void drawSplash(Consumer<ModelParticleGroup.ModelSubmission> output, int frame, Camera camera, float tickDelta) {
		drawSplash(output, frame, camera, tickDelta, new Vector3f(1, 1, 1));
	}

	private PoseStack getMatrixStackFromCamera(Camera camera, float tickDelta) {
		Vec3 cameraPos = camera.position();
		float x = (float) (Mth.lerp(tickDelta, this.xo, this.x) - cameraPos.x());
		float y = (float) (Mth.lerp(tickDelta, this.yo, this.y) - cameraPos.y());
		float z = (float) (Mth.lerp(tickDelta, this.zo, this.z) - cameraPos.z());

		PoseStack matrixStack = new PoseStack();
		matrixStack.translate(x, y, z);
		return matrixStack;
	}

	@Override
	public void tick() {
		if (this.widthMultiplier == 0f) {
			this.remove();
		}

		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		this.widthMultiplier *= 1.03f;

		if (this.age++ >= this.wave2End) {
			this.remove();
		}

		if (this.age == 1) {
			for (int i = 0; i < this.widthMultiplier * 10f; i++) {
				this.level.addParticle(this.getDropletParticle(), this.x + (EffectiveUtils.getRandomFloatOrNegative(this.random) * this.widthMultiplier / 5f), this.y, this.z + (EffectiveUtils.getRandomFloatOrNegative(this.random) * this.widthMultiplier / 5f), EffectiveUtils.getRandomFloatOrNegative(this.random) / 5f * this.widthMultiplier / 2.5f, random.nextFloat() / 10f + this.heightMultiplier / 2.8f, EffectiveUtils.getRandomFloatOrNegative(this.random) / 10f * this.widthMultiplier / 2.5f);
			}
		} else if (this.age == wave2Start) {
			for (int i = 0; i < this.widthMultiplier * 5f; i++) {
				this.level.addParticle(this.getDropletParticle(), this.x + (EffectiveUtils.getRandomFloatOrNegative(this.random) * this.widthMultiplier / 5f * .5f), this.y, this.z + (EffectiveUtils.getRandomFloatOrNegative(this.random) * this.widthMultiplier / 5f * .5f), EffectiveUtils.getRandomFloatOrNegative(this.random) / 10f * this.widthMultiplier / 5f, random.nextFloat() / 10f + this.heightMultiplier / 2.2f, EffectiveUtils.getRandomFloatOrNegative(this.random) / 10f * this.widthMultiplier / 5f);
			}
		}
	}

	public int getRimBrightness(float tickDelta) {
		return this.getLightCoords(tickDelta);
	}

	public int getRimColor(BlockPos pos) {
		return 0xFFFFFFFF;
	}

	public ParticleOptions getDropletParticle() {
		return EffectiveParticles.DROPLET;
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		public Factory(SpriteSet ignored) {
		}

		@Nullable
		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			SplashParticle instance = new SplashParticle(world, x, y, z);
			if (parameters instanceof SplashParticleType splashParameters && splashParameters.initialData != null) {
				final float width = (float) splashParameters.initialData.width() * 2;
				instance.widthMultiplier = width;
				instance.heightMultiplier = (float) splashParameters.initialData.velocityY() * width;
				instance.wave1End = 10 + Math.round(width * 1.2f);
				instance.wave2Start = 6 + Math.round(width * 0.7f);
				instance.wave2End = 20 + Math.round(width * 2.4f);
			}
			return instance;
		}
	}
}
