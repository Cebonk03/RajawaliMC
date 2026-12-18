// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.iterable;

import it.unimi.dsi.fastutil.longs.LongIterator;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.LongList;
import net.minecraft.core.BlockPos;

public class LongList2BlockPosMutableIterable implements Iterable<BlockPos>
{
    private final LongList positions;
    private final int xOffset;
    private final int yOffset;
    private final int zOffset;
    
    public LongList2BlockPosMutableIterable(final BlockPos offset, final LongList posList) {
        this.xOffset = offset.getX();
        this.yOffset = offset.getY();
        this.zOffset = offset.getZ();
        this.positions = posList;
    }
    
    @Override
    public Iterator<BlockPos> iterator() {
        return new Iterator<BlockPos>() {
            private final LongIterator it = LongList2BlockPosMutableIterable.this.positions.iterator();
            private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            
            @Override
            public boolean hasNext() {
                return this.it.hasNext();
            }
            
            @Override
            public BlockPos next() {
                final long nextPos = this.it.nextLong();
                return this.pos.set(LongList2BlockPosMutableIterable.this.xOffset + BlockPos.getX(nextPos), LongList2BlockPosMutableIterable.this.yOffset + BlockPos.getY(nextPos), LongList2BlockPosMutableIterable.this.zOffset + BlockPos.getZ(nextPos));
            }
        };
    }
}
