/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.iterable;

import com.google.common.collect.AbstractIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class BlockPosIterator
extends AbstractIterator<BlockPos> {
    private final int startX;
    private final int startY;
    private final int startZ;
    private final int endX;
    private final int endY;
    private final int endZ;
    private @Nullable BlockPos.MutableBlockPos pos = null;
    private static transient /* synthetic */ String mTDwGERUOJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Iterable<BlockPos> iterable(AABB bb) {
        return () -> new BlockPosIterator(bb);
    }

    public static Iterable<BlockPos> traverseArea(Vec3 vec, AABB boundingBox) {
        double toTravel = Math.min(16.0 / vec.length(), 1.0);
        Vec3 movement = vec.scale(toTravel);
        AABB fromBB = boundingBox.move(-vec.x, -vec.y, -vec.z);
        AABB searchArea = fromBB.expandTowards(movement);
        return BlockPosIterator.iterable(searchArea);
    }

    public BlockPosIterator(AABB bb) {
        this.startX = Mth.floor(bb.minX);
        this.startY = Mth.floor(bb.minY);
        this.startZ = Mth.floor(bb.minZ);
        this.endX = Mth.floor(bb.maxX);
        this.endY = Mth.floor(bb.maxY);
        this.endZ = Mth.floor(bb.maxZ);
    }

    @Override
    protected BlockPos computeNext() {
        BlockPos.MutableBlockPos pos = this.pos;
        if (pos == null) {
            this.pos = new BlockPos.MutableBlockPos(this.startX, this.startY, this.startZ);
            return this.pos;
        }
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (y < this.endY) {
            ++y;
        } else if (x < this.endX) {
            ++x;
            y = this.startY;
        } else if (z < this.endZ) {
            ++z;
            x = this.startX;
            y = this.startY;
        } else {
            return (BlockPos)this.endOfData();
        }
        pos.set(x, y, z);
        return pos;
    }
}

