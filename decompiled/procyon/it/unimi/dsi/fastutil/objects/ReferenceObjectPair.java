// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import it.unimi.dsi.fastutil.Pair;

public interface ReferenceObjectPair<K, V> extends Pair<K, V>
{
    default <K, V> ReferenceObjectPair<K, V> of(final K left, final V right) {
        return (ReferenceObjectPair<K, V>)new ReferenceObjectImmutablePair((Object)left, (Object)right);
    }
}
