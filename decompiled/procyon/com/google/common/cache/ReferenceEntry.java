// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.cache;

import com.google.common.annotations.GwtIncompatible;

@GwtIncompatible
interface ReferenceEntry<K, V>
{
    LocalCache.ValueReference<K, V> getValueReference();
    
    void setValueReference(final LocalCache.ValueReference<K, V> valueReference);
    
    ReferenceEntry<K, V> getNext();
    
    int getHash();
    
    K getKey();
    
    long getAccessTime();
    
    void setAccessTime(final long time);
    
    ReferenceEntry<K, V> getNextInAccessQueue();
    
    void setNextInAccessQueue(final ReferenceEntry<K, V> next);
    
    ReferenceEntry<K, V> getPreviousInAccessQueue();
    
    void setPreviousInAccessQueue(final ReferenceEntry<K, V> previous);
    
    long getWriteTime();
    
    void setWriteTime(final long time);
    
    ReferenceEntry<K, V> getNextInWriteQueue();
    
    void setNextInWriteQueue(final ReferenceEntry<K, V> next);
    
    ReferenceEntry<K, V> getPreviousInWriteQueue();
    
    void setPreviousInWriteQueue(final ReferenceEntry<K, V> previous);
}
