package org.ladysnake.effective.world;

import java.awt.*;
import net.minecraft.core.BlockPos;

public record Waterfall(BlockPos blockPos, float strength, boolean isSilent, Color mistColor) {
}
