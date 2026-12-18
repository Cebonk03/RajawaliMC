/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

public record BlockEventData(BlockPos pos, Block block, int paramA, int paramB) {
    private static transient /* synthetic */ String cJuqxiPdwk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof BlockEventData)) {
            return false;
        }
        BlockEventData other = (BlockEventData)o;
        return this.paramA == other.paramA && this.paramB == other.paramB && this.pos.equals(other.pos) && this.block.equals(other.block);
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

