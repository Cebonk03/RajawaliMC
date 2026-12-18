// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.block_counting;

import it.unimi.dsi.fastutil.shorts.ShortArrayList;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public interface BlockCountingBitStorage
{
    Int2ObjectOpenHashMap<ShortArrayList> moonrise$countEntries();
}
