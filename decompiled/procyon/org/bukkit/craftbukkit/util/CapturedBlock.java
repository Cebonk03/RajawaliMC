// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NullMarked;

@NullMarked
record CapturedBlock(BlockState state, @Block.UpdateFlags int flags, BlockEntity blockEntity) {
    @Block.UpdateFlags
    public int flags() {
        return this.flags;
    }
}
