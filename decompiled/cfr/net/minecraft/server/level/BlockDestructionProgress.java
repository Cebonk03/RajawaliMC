/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.level;

import net.minecraft.core.BlockPos;

public class BlockDestructionProgress
implements Comparable<BlockDestructionProgress> {
    private final int id;
    private final BlockPos pos;
    private int progress;
    private int updatedRenderTick;
    private static transient /* synthetic */ String AyDJzgzHBn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public BlockDestructionProgress(int id, BlockPos pos) {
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

    public void updateTick(int createdAtCloudUpdateTick) {
        this.updatedRenderTick = createdAtCloudUpdateTick;
    }

    public int getUpdatedRenderTick() {
        return this.updatedRenderTick;
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            BlockDestructionProgress blockDestructionProgress = (BlockDestructionProgress)other;
            return this.id == blockDestructionProgress.id;
        }
        return false;
    }

    public int hashCode() {
        return Integer.hashCode(this.id);
    }

    @Override
    public int compareTo(BlockDestructionProgress other) {
        return this.progress != other.progress ? Integer.compare(this.progress, other.progress) : Integer.compare(this.id, other.id);
    }
}

