package org.ladysnake.effective.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ParryScreen extends Screen {
	public ParryScreen() {
		super(Component.literal(""));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context) {
		context.fillGradient(0, 0, this.width, this.height, 0xAAFFFFFF, 0xAAFFFFFF);

		super.extractRenderState(context);
	}

}
