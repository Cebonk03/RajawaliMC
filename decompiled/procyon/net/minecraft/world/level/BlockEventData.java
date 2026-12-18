// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;

record BlockEventData(BlockPos pos, Block block, int paramA, int paramB) {
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o instanceof final BlockEventData other) {
            return this.paramA == other.paramA && this.paramB == other.paramB && this.pos.equals(other.pos) && this.block.equals(other.block);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        int result = this.pos.hashCode();
        result = 31 * result + this.block.hashCode();
        result = 31 * result + this.paramA;
        result = 31 * result + this.paramB;
        return result;
    }
}
