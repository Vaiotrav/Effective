package org.ladysnake.effective.cosmetics.particle.pet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.ladysnake.effective.cosmetics.EffectiveCosmetics;
import org.ladysnake.effective.cosmetics.render.entity.model.pet.LanternModel;

public class PlayerLanternParticle extends Particle {
	public final Identifier texture;
	final RenderType layer;
	// 26.4 port: colour and alpha moved from Particle to SingleQuadParticle, so they are declared here
	protected float rCol = 1.0F;
	protected float gCol = 1.0F;
	protected float bCol = 1.0F;
	protected float alpha = 1.0F;
	public float yaw;
	public float pitch;
	public float prevYaw;
	public float prevPitch;
	protected Player owner;
	Model<?> model;

	protected PlayerLanternParticle(ClientLevel world, double x, double y, double z, Identifier texture, float red, float green, float blue) {
		super(world, x, y, z);
		this.texture = texture;
		this.model = new LanternModel(Minecraft.getInstance().getEntityModels().bakeLayer(LanternModel.MODEL_LAYER));
		this.layer = RenderTypes.entityTranslucent(texture);
		this.gravity = 0.0F;

		this.lifetime = 35;
		this.owner = EffectiveCosmetics.getNearestPlayer(world, this.x, this.y, this.z);

		if (this.owner == null) {
			this.remove();
		}

		this.rCol = red;
		this.gCol = green;
		this.bCol = blue;
		this.alpha = 0;
	}

	@Override
	public ParticleRenderType getGroup() {
		// 26.4 port: upstream's render method had its model draw call commented out, so nothing was drawn
		return ParticleRenderType.NO_RENDER;
	}

	@Override
	public void tick() {
		if (this.age > 10) {
			this.alpha = 1f;
		} else {
			this.alpha = 0;
		}

		if (owner != null) {
			this.xo = this.x;
			this.yo = this.y;
			this.zo = this.z;

			// die if old enough
			if (this.age++ >= this.lifetime) {
				this.remove();
			}

			this.setPos(owner.getX() + Math.cos(owner.yBodyRot / 50) * 0.5, owner.getY() + owner.getBbHeight() + 0.5f + Math.sin(owner.tickCount / 12f) / 12f, owner.getZ() - Math.cos(owner.yBodyRot / 50) * 0.5);

			this.prevYaw = this.yaw;
			this.yaw = owner.tickCount * 2;
		} else {
			this.remove();
		}
	}


	public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
		private final Identifier texture;
		private final float red;
		private final float green;
		private final float blue;

		public DefaultFactory(SpriteSet spriteProvider, Identifier texture, float red, float green, float blue) {
			this.texture = texture;
			this.red = red;
			this.green = green;
			this.blue = blue;
		}

		@Nullable
		@Override
		public Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, RandomSource random) {
			return new PlayerLanternParticle(world, x, y, z, this.texture, this.red, this.green, this.blue);
		}
	}
}
