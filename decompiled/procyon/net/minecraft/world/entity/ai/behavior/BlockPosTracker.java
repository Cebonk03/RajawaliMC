// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;

public class BlockPosTracker implements PositionTracker
{
    private final BlockPos blockPos;
    private final Vec3 centerPosition;
    
    public BlockPosTracker(final BlockPos blockPos) {
        this.blockPos = blockPos.immutable();
        this.centerPosition = Vec3.atCenterOf(blockPos);
    }
    
    public BlockPosTracker(final Vec3 centerPosition) {
        this.blockPos = BlockPos.containing(centerPosition);
        this.centerPosition = centerPosition;
    }
    
    @Override
    public Vec3 currentPosition() {
        return this.centerPosition;
    }
    
    @Override
    public BlockPos currentBlockPosition() {
        return this.blockPos;
    }
    
    @Override
    public boolean isVisibleBy(final LivingEntity entity) {
        return true;
    }
    
    @Override
    public String toString() {
        return "BlockPosTracker{blockPos=" + String.valueOf(this.blockPos) + ", centerPosition=" + String.valueOf(this.centerPosition);
    }
}
