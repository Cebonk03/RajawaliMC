// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import io.papermc.paper.registry.legacy.DelayedRegistryEntry;
import io.papermc.paper.registry.legacy.DelayedRegistry;
import com.google.common.base.Suppliers;
import java.util.Objects;
import java.util.function.Supplier;
import org.bukkit.Registry;
import org.bukkit.Keyed;

public interface RegistryHolder<B extends Keyed>
{
    Registry<B> get();
    
    public static final class Memoized<B extends Keyed, R extends Registry<B>> implements RegistryHolder<B>
    {
        private final Supplier<R> memoizedSupplier;
        
        public Memoized(final Supplier<? extends R> supplier) {
            Objects.requireNonNull(supplier);
            this.memoizedSupplier = (Supplier<R>)Suppliers.memoize(supplier::get);
        }
        
        @Override
        public Registry<B> get() {
            return this.memoizedSupplier.get();
        }
    }
    
    public static final class Delayed<B extends Keyed, R extends Registry<B>> implements RegistryHolder<B>
    {
        private final DelayedRegistry<B, R> delayedRegistry;
        
        public Delayed() {
            this.delayedRegistry = new DelayedRegistry<B, R>();
        }
        
        @Override
        public DelayedRegistry<B, R> get() {
            return this.delayedRegistry;
        }
        
         <M> void loadFrom(final DelayedRegistryEntry<M, B> delayedEntry, final net.minecraft.core.Registry<M> registry) {
            final RegistryHolder<B> delegateHolder = delayedEntry.delegate().createRegistryHolder(registry);
            if (!(delegateHolder instanceof Memoized)) {
                throw new IllegalArgumentException(String.valueOf(delegateHolder) + " must be a memoized holder");
            }
            this.delayedRegistry.load((Supplier<? extends R>)((Memoized)delegateHolder).memoizedSupplier);
        }
    }
}
