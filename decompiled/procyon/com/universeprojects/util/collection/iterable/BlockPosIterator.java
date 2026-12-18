// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.iterable;

import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.NullMarked;
import net.minecraft.core.BlockPos;
import com.google.common.collect.AbstractIterator;

@NullMarked
public final class BlockPosIterator extends AbstractIterator<BlockPos>
{
    private final int startX;
    private final int startY;
    private final int startZ;
    private final int endX;
    private final int endY;
    private final int endZ;
    private BlockPos.MutableBlockPos pos;
    
    public static Iterable<BlockPos> iterable(final AABB bb) {
        return () -> new BlockPosIterator(bb);
    }
    
    public static Iterable<BlockPos> traverseArea(final Vec3 vec, final AABB boundingBox) {
        final double toTravel = Math.min(16.0 / vec.length(), 1.0);
        final Vec3 movement = vec.scale(toTravel);
        final AABB fromBB = boundingBox.move(-vec.x, -vec.y, -vec.z);
        final AABB searchArea = fromBB.expandTowards(movement);
        return iterable(searchArea);
    }
    
    public BlockPosIterator(final AABB bb) {
        this.pos = null;
        this.startX = Mth.floor(bb.minX);
        this.startY = Mth.floor(bb.minY);
        this.startZ = Mth.floor(bb.minZ);
        this.endX = Mth.floor(bb.maxX);
        this.endY = Mth.floor(bb.maxY);
        this.endZ = Mth.floor(bb.maxZ);
    }
    
    @Override
    protected BlockPos computeNext() {
        final BlockPos.MutableBlockPos pos = this.pos;
        if (pos == null) {
            return this.pos = new BlockPos.MutableBlockPos(this.startX, this.startY, this.startZ);
        }
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();
        if (y < this.endY) {
            ++y;
        }
        else if (x < this.endX) {
            ++x;
            y = this.startY;
        }
        else {
            if (z >= this.endZ) {
                return this.endOfData();
            }
            ++z;
            x = this.startX;
            y = this.startY;
        }
        pos.set(x, y, z);
        return pos;
    }
}
