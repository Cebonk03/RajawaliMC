// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;

public interface BoundingBoxRenderable
{
    Mode renderMode();
    
    RenderableBox getRenderableBox();
    
    public enum Mode
    {
        NONE, 
        BOX, 
        BOX_AND_INVISIBLE_BLOCKS;
    }
    
    record RenderableBox(BlockPos localPos, Vec3i size) {
        public static RenderableBox fromCorners(final int x1, final int y1, final int z1, final int x2, final int y2, final int z2) {
            final int min = Math.min(x1, x2);
            final int min2 = Math.min(y1, y2);
            final int min3 = Math.min(z1, z2);
            return new RenderableBox(new BlockPos(min, min2, min3), new Vec3i(Math.max(x1, x2) - min, Math.max(y1, y2) - min2, Math.max(z1, z2) - min3));
        }
    }
}
