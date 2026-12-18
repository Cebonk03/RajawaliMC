// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.core.BlockPos;

public class BlockDestructionProgress implements Comparable<BlockDestructionProgress>
{
    private final int id;
    private final BlockPos pos;
    private int progress;
    private int updatedRenderTick;
    
    public BlockDestructionProgress(final int id, final BlockPos pos) {
        this.id = id;
        this.pos = pos;
    }
    
    public int getId() {
        return this.id;
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    public void setProgress(int damage) {
        if (damage > 10) {
            damage = 10;
        }
        this.progress = damage;
    }
    
    public int getProgress() {
        return this.progress;
    }
    
    public void updateTick(final int createdAtCloudUpdateTick) {
        this.updatedRenderTick = createdAtCloudUpdateTick;
    }
    
    public int getUpdatedRenderTick() {
        return this.updatedRenderTick;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final BlockDestructionProgress blockDestructionProgress = (BlockDestructionProgress)other;
            return this.id == blockDestructionProgress.id;
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(this.id);
    }
    
    @Override
    public int compareTo(final BlockDestructionProgress other) {
        return (this.progress != other.progress) ? Integer.compare(this.progress, other.progress) : Integer.compare(this.id, other.id);
    }
}
