// 
// Decompiled by Procyon v0.6.0
// 

package net.kyori.adventure.pointer;

import java.util.Objects;
import java.util.HashMap;
import org.jetbrains.annotations.NotNull;
import java.util.function.Function;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

final class PointersSupplierImpl<T> implements PointersSupplier<T>
{
    @Nullable
    private final PointersSupplier<? super T> parent;
    private final Map<Pointer<?>, Function<T, ?>> resolvers;
    
    PointersSupplierImpl(@NotNull final BuilderImpl<T> builder) {
        this.parent = ((BuilderImpl<Object>)builder).parent;
        this.resolvers = new HashMap<Pointer<?>, Function<T, ?>>(((BuilderImpl<Object>)builder).resolvers);
    }
    
    @NotNull
    @Override
    public Pointers view(@NotNull final T instance) {
        return (Pointers)new PointersSupplierImpl.ForwardingPointers((Object)instance, this);
    }
    
    @Override
    public <P> boolean supports(@NotNull final Pointer<P> pointer) {
        return this.resolvers.containsKey(Objects.requireNonNull(pointer, "pointer")) || (this.parent != null && this.parent.supports(pointer));
    }
    
    @Nullable
    @Override
    public <P> Function<? super T, P> resolver(@NotNull final Pointer<P> pointer) {
        final Function<? super T, ?> resolver = this.resolvers.get(Objects.requireNonNull(pointer, "pointer"));
        if (resolver != null) {
            return (Function<? super T, P>)resolver;
        }
        if (this.parent == null) {
            return null;
        }
        return this.parent.resolver(pointer);
    }
    
    static final class BuilderImpl<T> implements Builder<T>
    {
        @Nullable
        private PointersSupplier<? super T> parent;
        private final Map<Pointer<?>, Function<T, ?>> resolvers;
        
        BuilderImpl() {
            this.parent = null;
            this.resolvers = new HashMap<Pointer<?>, Function<T, ?>>();
        }
        
        @NotNull
        @Override
        public Builder<T> parent(@Nullable final PointersSupplier<? super T> parent) {
            this.parent = parent;
            return this;
        }
        
        @NotNull
        @Override
        public <P> Builder<T> resolving(@NotNull final Pointer<P> pointer, @NotNull final Function<T, P> resolver) {
            this.resolvers.put(pointer, resolver);
            return this;
        }
        
        @NotNull
        @Override
        public PointersSupplier<T> build() {
            return new PointersSupplierImpl<T>(this);
        }
    }
}
