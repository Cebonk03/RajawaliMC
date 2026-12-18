// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util.collection.lists;

import java.util.Collection;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class BlockEntityTickersList extends ObjectArrayList<TickingBlockEntity>
{
    private final IntOpenHashSet toRemove;
    private int startSearchFromIndex;
    
    public BlockEntityTickersList() {
        this.toRemove = new IntOpenHashSet();
        this.startSearchFromIndex = -1;
    }
    
    public BlockEntityTickersList(final Collection<? extends TickingBlockEntity> c) {
        super(c);
        this.toRemove = new IntOpenHashSet();
        this.startSearchFromIndex = -1;
    }
    
    public void markAsRemoved(final int index) {
        if (this.startSearchFromIndex == -1) {
            this.startSearchFromIndex = index;
        }
        this.toRemove.add(index);
    }
    
    public void removeMarkedEntries() {
        if (this.startSearchFromIndex == -1) {
            return;
        }
        this.removeAllByIndex(this.startSearchFromIndex, this.toRemove);
        this.toRemove.clear();
        this.startSearchFromIndex = -1;
    }
    
    private void removeAllByIndex(final int startSearchFromIndex, final IntOpenHashSet c) {
        final int requiredMatches = c.size();
        if (requiredMatches == 0) {
            return;
        }
        final Object[] a = this.a;
        int writeIndex = startSearchFromIndex;
        int lastCopyIndex = startSearchFromIndex;
        int matches = 0;
        for (int readIndex = startSearchFromIndex; readIndex < this.size; ++readIndex) {
            if (c.contains(readIndex)) {
                ++matches;
                final int blockLength = readIndex - lastCopyIndex;
                if (blockLength > 0) {
                    System.arraycopy(a, lastCopyIndex, a, writeIndex, blockLength);
                    writeIndex += blockLength;
                }
                lastCopyIndex = readIndex + 1;
                if (matches == requiredMatches) {
                    break;
                }
            }
        }
        final int finalBlockLength = this.size - lastCopyIndex;
        if (finalBlockLength > 0) {
            System.arraycopy(a, lastCopyIndex, a, writeIndex, finalBlockLength);
            writeIndex += finalBlockLength;
        }
        if (writeIndex < this.size) {
            for (int itr = writeIndex; itr < this.size; ++itr) {
                a[itr] = null;
            }
        }
        this.size = writeIndex;
    }
}
