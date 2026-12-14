package org.ladysnake.effective.cosmetics.render;

import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

// 26.4 port: upstream built this render type through Satin (energy swirl shader, translucent, no culling, unlit),
// which has no 26.4 build; vanilla's translucent emissive entity type is the closest equivalent
public class GlowyRenderLayer {
	public static RenderType get(Identifier texture) {
		return RenderTypes.entityTranslucentEmissive(texture);
	}
}
