// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.graph;

import java.util.Collection;
import com.google.common.base.Preconditions;
import java.util.Set;
import com.google.common.base.Supplier;
import com.google.common.collect.ForwardingSet;

final class InvalidatableSet<E> extends ForwardingSet<E>
{
    private final Supplier<Boolean> validator;
    private final Set<E> delegate;
    private final Supplier<String> errorMessage;
    
    static <E> InvalidatableSet<E> of(final Set<E> delegate, final Supplier<Boolean> validator, final Supplier<String> errorMessage) {
        return new InvalidatableSet<E>(Preconditions.checkNotNull(delegate), Preconditions.checkNotNull(validator), Preconditions.checkNotNull(errorMessage));
    }
    
    @Override
    protected Set<E> delegate() {
        this.validate();
        return this.delegate;
    }
    
    private InvalidatableSet(final Set<E> delegate, final Supplier<Boolean> validator, final Supplier<String> errorMessage) {
        this.delegate = delegate;
        this.validator = validator;
        this.errorMessage = errorMessage;
    }
    
    @Override
    public int hashCode() {
        return this.delegate.hashCode();
    }
    
    private void validate() {
        if (!this.validator.get()) {
            throw new IllegalStateException(this.errorMessage.get());
        }
    }
}
