/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

public interface BoundingBoxRenderable {
    public Mode renderMode();

    public RenderableBox getRenderableBox();

    public record RenderableBox(BlockPos localPos, Vec3i size) {
        private static transient /* synthetic */ String dSGQNmNwZf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static RenderableBox fromCorners(int x1, int y1, int z1, int x2, int y2, int z2) {
            int min = Math.min(x1, x2);
            int min1 = Math.min(y1, y2);
            int min2 = Math.min(z1, z2);
            return new RenderableBox(new BlockPos(min, min1, min2), new Vec3i(Math.max(x1, x2) - min, Math.max(y1, y2) - min1, Math.max(z1, z2) - min2));
        }
    }

    public static enum Mode {
        NONE,
        BOX,
        BOX_AND_INVISIBLE_BLOCKS;

    }
}

