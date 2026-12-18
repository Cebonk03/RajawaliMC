// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.Size64;
import java.util.Set;

public interface ReferenceSet<K> extends ReferenceCollection<K>, Set<K>
{
    ObjectIterator<K> iterator();
    
    default ObjectSpliterator<K> spliterator() {
        return ObjectSpliterators.asSpliterator(this.iterator(), Size64.sizeOf(this), 65);
    }
    
    default <K> ReferenceSet<K> of() {
        return ReferenceSets.UNMODIFIABLE_EMPTY_SET;
    }
    
    default <K> ReferenceSet<K> of(final K e) {
        return ReferenceSets.singleton((Object)e);
    }
    
    default <K> ReferenceSet<K> of(final K e0, final K e1) {
        final ReferenceArraySet<K> innerSet = (ReferenceArraySet<K>)new ReferenceArraySet(2);
        innerSet.add((Object)e0);
        if (!innerSet.add((Object)e1)) {
            throw new IllegalArgumentException("Duplicate element: " + e1);
        }
        return ReferenceSets.unmodifiable((ReferenceSet)innerSet);
    }
    
    default <K> ReferenceSet<K> of(final K e0, final K e1, final K e2) {
        final ReferenceArraySet<K> innerSet = (ReferenceArraySet<K>)new ReferenceArraySet(3);
        innerSet.add((Object)e0);
        if (!innerSet.add((Object)e1)) {
            throw new IllegalArgumentException("Duplicate element: " + e1);
        }
        if (!innerSet.add((Object)e2)) {
            throw new IllegalArgumentException("Duplicate element: " + e2);
        }
        return ReferenceSets.unmodifiable((ReferenceSet)innerSet);
    }
    
    @SafeVarargs
    default <K> ReferenceSet<K> of(final K... a) {
        switch (a.length) {
            case 0: {
                return of();
            }
            case 1: {
                return of(a[0]);
            }
            case 2: {
                return of(a[0], a[1]);
            }
            case 3: {
                return of(a[0], a[1], a[2]);
            }
            default: {
                final ReferenceSet<K> innerSet = (ReferenceSet<K>)((a.length <= 4) ? new ReferenceArraySet(a.length) : new ReferenceOpenHashSet<K>(a.length));
                for (final K element : a) {
                    if (!innerSet.add(element)) {
                        throw new IllegalArgumentException("Duplicate element: " + element);
                    }
                }
                return ReferenceSets.unmodifiable((ReferenceSet)innerSet);
            }
        }
    }
}
