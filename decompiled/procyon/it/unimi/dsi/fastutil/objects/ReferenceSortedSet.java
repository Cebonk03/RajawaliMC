// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.Size64;
import java.util.SortedSet;

public interface ReferenceSortedSet<K> extends ReferenceSet<K>, SortedSet<K>, ObjectBidirectionalIterable<K>
{
    ObjectBidirectionalIterator<K> iterator(final K p0);
    
    ObjectBidirectionalIterator<K> iterator();
    
    default ObjectSpliterator<K> spliterator() {
        return ObjectSpliterators.asSpliteratorFromSorted((ObjectIterator<? extends K>)this.iterator(), Size64.sizeOf(this), 85, this.comparator());
    }
    
    ReferenceSortedSet<K> subSet(final K p0, final K p1);
    
    ReferenceSortedSet<K> headSet(final K p0);
    
    ReferenceSortedSet<K> tailSet(final K p0);
}
