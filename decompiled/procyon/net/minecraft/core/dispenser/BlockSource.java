// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core.dispenser;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

record BlockSource(ServerLevel level, BlockPos pos, BlockState state, DispenserBlockEntity blockEntity) {
    public Vec3 center() {
        return this.pos.getCenter();
    }
}
