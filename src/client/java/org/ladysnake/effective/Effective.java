package org.ladysnake.effective;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import org.ladysnake.effective.gui.ParryScreen;
import org.ladysnake.effective.index.EffectiveAmbientConditions;
import org.ladysnake.effective.index.EffectiveParticles;
import org.ladysnake.effective.index.EffectiveSounds;
import org.ladysnake.effective.particle.EyesParticle;
import org.ladysnake.effective.particle.WillOWispParticle;
import org.ladysnake.effective.render.entity.model.SplashBottomModel;
import org.ladysnake.effective.render.entity.model.SplashBottomRimModel;
import org.ladysnake.effective.render.entity.model.SplashModel;
import org.ladysnake.effective.render.entity.model.SplashRimModel;
import org.ladysnake.effective.render.particle.ModelParticleGroup;
import org.ladysnake.effective.world.WaterfallCloudGenerators;

/*
 * 26.4 port notes:
 * - Satin is not available: the jeb_ rainbow glow squid shader and the glow squid hypnosis post-processing shader are removed.
 * - Veil is not available: the albedo buffer, the particle transparency shader pre-processor (replaced by a resource
 *   override of the vanilla particle shader) and the dynamic lights are removed.
 * - The soft particle core shader is removed; cascades and mist use the vanilla translucent particle layer.
 */
public class Effective implements ClientModInitializer {
	public static final String MODID = "effective";

	// freeze frames for feedbacking
	public static int freezeFrames = -1;

	// particle types
	public static SimpleParticleType EYES;
	public static SimpleParticleType WILL_O_WISP;

	public static boolean isNightTime(Level world) {
		// 26.4: the time of day is driven by world clocks and timelines; the sun angle (degrees) replaces the old sky angle
		float sunAngle = world.environmentAttributes().getDimensionValue(EnvironmentAttributes.SUN_ANGLE);
		float skyAngle = ((sunAngle % 360f) + 360f) % 360f / 360f;
		return skyAngle >= 0.25965086 && skyAngle <= 0.7403491;
	}

	public static Identifier id(String string) {
		return Identifier.fromNamespaceAndPath(MODID, string);
	}

	@Override
	public void onInitializeClient() {
		EffectiveAmbientConditions.initialize();

		// Load config
		EffectiveConfig.init(MODID, EffectiveConfig.class);

		// Register splash model layers
		ModelLayerRegistry.registerModelLayer(SplashModel.MODEL_LAYER, SplashModel::getTexturedModelData);
		ModelLayerRegistry.registerModelLayer(SplashBottomModel.MODEL_LAYER, SplashBottomModel::getTexturedModelData);
		ModelLayerRegistry.registerModelLayer(SplashRimModel.MODEL_LAYER, SplashRimModel::getTexturedModelData);
		ModelLayerRegistry.registerModelLayer(SplashBottomRimModel.MODEL_LAYER, SplashBottomRimModel::getTexturedModelData);

		// particles that render models (splashes) are drawn by their own particle group
		ParticleGroupRegistry.register(ModelParticleGroup.TYPE, ModelParticleGroup::new);

		// Initialize particles and systems
		EffectiveParticles.initialize();
		EffectiveSounds.initialize();

		// Particles
		EYES = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Effective.id("eyes"), FabricParticleTypes.simple(true));
		ParticleProviderRegistry.getInstance().register(EYES, EyesParticle.Factory::new);
		WILL_O_WISP = Registry.register(BuiltInRegistries.PARTICLE_TYPE, Effective.id("will_o_wisp"), FabricParticleTypes.simple(true));
		ParticleProviderRegistry.getInstance().register(WILL_O_WISP, fabricSpriteProvider -> new WillOWispParticle.Factory(fabricSpriteProvider, Effective.id("textures/entity/will_o_wisp.png"), 0.1f, 0.75f, 1.0f, 0.0f, 0.1f, 1.0f));

		// events
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			WaterfallCloudGenerators.tick();
		});
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			WaterfallCloudGenerators.generators.clear();
			WaterfallCloudGenerators.particlesToSpawn.clear();
		});

		// tick freeze frames for feedbacking
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (freezeFrames > 0) {
				freezeFrames--;

				boolean bl = client.hasSingleplayerServer() && !client.getSingleplayerServer().isPublished();
				if (bl) {
					client.gui.setScreen(new ParryScreen());
				}
			} else if (freezeFrames == 0) {
				client.gui.setScreen(null);
				freezeFrames = -1;
			}
		});
	}
}
