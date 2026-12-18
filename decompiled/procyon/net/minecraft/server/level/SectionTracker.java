// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import net.minecraft.core.SectionPos;
import net.minecraft.world.level.lighting.DynamicGraphMinFixedPoint;

public abstract class SectionTracker extends DynamicGraphMinFixedPoint
{
    protected SectionTracker(final int firstQueuedLevel, final int width, final int height) {
        super(firstQueuedLevel, width, height);
    }
    
    @Override
    protected void checkNeighborsAfterUpdate(final long pos, final int level, final boolean isDecreasing) {
        if (!isDecreasing || level < super.levelCount - 2) {
            for (int i = -1; i <= 1; ++i) {
                for (int i2 = -1; i2 <= 1; ++i2) {
                    for (int i3 = -1; i3 <= 1; ++i3) {
                        final long l = SectionPos.offset(pos, i, i2, i3);
                        if (l != pos) {
                            this.checkNeighbor(pos, l, level, isDecreasing);
                        }
                    }
                }
            }
        }
    }
    
    @Override
    protected int getComputedLevel(final long pos, final long excludedSourcePos, final int level) {
        int i = level;
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    long l = SectionPos.offset(pos, i2, i3, i4);
                    if (l == pos) {
                        l = Long.MAX_VALUE;
                    }
                    if (l != excludedSourcePos) {
                        final int i5 = this.computeLevelFromNeighbor(l, pos, this.getLevel(l));
                        if (i > i5) {
                            i = i5;
                        }
                        if (i == 0) {
                            return i;
                        }
                    }
                }
            }
        }
        return i;
    }
    
    @Override
    protected int computeLevelFromNeighbor(final long startPos, final long endPos, final int startLevel) {
        return this.isSource(startPos) ? this.getLevelFromSource(endPos) : (startLevel + 1);
    }
    
    protected abstract int getLevelFromSource(final long p0);
    
    public void update(final long pos, final int level, final boolean isDecreasing) {
        this.checkEdge(Long.MAX_VALUE, pos, level, isDecreasing);
    }
}
