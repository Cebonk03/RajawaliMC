// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.context;

import com.google.common.base.Joiner;
import com.google.common.collect.Sets;
import java.util.Collection;
import java.util.Set;

public class ContextKeySet
{
    private final Set<ContextKey<?>> required;
    private final Set<ContextKey<?>> allowed;
    
    ContextKeySet(final Set<ContextKey<?>> required, final Set<ContextKey<?>> allowed) {
        this.required = Set.copyOf((Collection<? extends ContextKey<?>>)required);
        this.allowed = Set.copyOf((Collection<? extends ContextKey<?>>)Sets.union((Set<?>)required, (Set<?>)allowed));
    }
    
    public Set<ContextKey<?>> required() {
        return this.required;
    }
    
    public Set<ContextKey<?>> allowed() {
        return this.allowed;
    }
    
    @Override
    public String toString() {
        return "[" + Joiner.on(", ").join(this.allowed.stream().map(key -> (this.required.contains(key) ? "!" : "") + String.valueOf(key.name())).iterator());
    }
    
    public static class Builder
    {
        private final Set<ContextKey<?>> required;
        private final Set<ContextKey<?>> optional;
        
        public Builder() {
            this.required = Sets.newIdentityHashSet();
            this.optional = Sets.newIdentityHashSet();
        }
        
        public Builder required(final ContextKey<?> key) {
            if (this.optional.contains(key)) {
                throw new IllegalArgumentException("Parameter " + String.valueOf(key.name()) + " is already optional");
            }
            this.required.add(key);
            return this;
        }
        
        public Builder optional(final ContextKey<?> key) {
            if (this.required.contains(key)) {
                throw new IllegalArgumentException("Parameter " + String.valueOf(key.name()) + " is already required");
            }
            this.optional.add(key);
            return this;
        }
        
        public ContextKeySet build() {
            return new ContextKeySet(this.required, this.optional);
        }
    }
}
