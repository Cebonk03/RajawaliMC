/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util.collection.iterable;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.Iterator;
import net.minecraft.core.BlockPos;

public class LongList2BlockPosMutableIterable
implements Iterable<BlockPos> {
    private final LongList positions;
    private final int xOffset;
    private final int yOffset;
    private final int zOffset;
    private static transient /* synthetic */ String hPZFVqgSZx = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LongList2BlockPosMutableIterable(BlockPos offset, LongList posList) {
        this.xOffset = offset.getX();
        this.yOffset = offset.getY();
        this.zOffset = offset.getZ();
        this.positions = posList;
    }

    @Override
    public Iterator<BlockPos> iterator() {
        return new Iterator<BlockPos>(){
            private final LongIterator it;
            private final BlockPos.MutableBlockPos pos;
            private static transient /* synthetic */ String HfqRBkwObY = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
            {
                this.it = LongList2BlockPosMutableIterable.this.positions.iterator();
                this.pos = new BlockPos.MutableBlockPos();
            }

            @Override
            public boolean hasNext() {
                return this.it.hasNext();
            }

            @Override
            public BlockPos next() {
                long nextPos = this.it.nextLong();
                return this.pos.set(LongList2BlockPosMutableIterable.this.xOffset + BlockPos.getX(nextPos), LongList2BlockPosMutableIterable.this.yOffset + BlockPos.getY(nextPos), LongList2BlockPosMutableIterable.this.zOffset + BlockPos.getZ(nextPos));
            }
        };
    }
}

