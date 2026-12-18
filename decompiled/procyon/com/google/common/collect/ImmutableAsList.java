// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
abstract class ImmutableAsList<E> extends ImmutableList<E>
{
    abstract ImmutableCollection<E> delegateCollection();
    
    @Override
    public boolean contains(final Object target) {
        return this.delegateCollection().contains(target);
    }
    
    @Override
    public int size() {
        return this.delegateCollection().size();
    }
    
    @Override
    public boolean isEmpty() {
        return this.delegateCollection().isEmpty();
    }
    
    @Override
    boolean isPartialView() {
        return this.delegateCollection().isPartialView();
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Use SerializedForm");
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    @Override
    Object writeReplace() {
        return new ImmutableAsList.SerializedForm((ImmutableCollection)this.delegateCollection());
    }
}
