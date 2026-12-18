/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import com.google.common.base.Suppliers;
import io.papermc.paper.registry.legacy.DelayedRegistry;
import io.papermc.paper.registry.legacy.DelayedRegistryEntry;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import org.bukkit.Keyed;

public interface RegistryHolder<B extends Keyed> {
    public org.bukkit.Registry<B> get();

    public static final class Delayed<B extends Keyed, R extends org.bukkit.Registry<B>>
    implements RegistryHolder<B> {
        private final DelayedRegistry<B, R> delayedRegistry = new DelayedRegistry();
        private static transient /* synthetic */ String lKCUoqgZvS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public DelayedRegistry<B, R> get() {
            return this.delayedRegistry;
        }

        <M> void loadFrom(DelayedRegistryEntry<M, B> delayedEntry, Registry<M> registry) {
            RegistryHolder<B> delegateHolder = delayedEntry.delegate().createRegistryHolder(registry);
            if (!(delegateHolder instanceof Memoized)) {
                throw new IllegalArgumentException(String.valueOf(delegateHolder) + " must be a memoized holder");
            }
            this.delayedRegistry.load(((Memoized)delegateHolder).memoizedSupplier);
        }
    }

    public static final class Memoized<B extends Keyed, R extends org.bukkit.Registry<B>>
    implements RegistryHolder<B> {
        private final Supplier<R> memoizedSupplier = Suppliers.memoize(supplier::get);
        private static transient /* synthetic */ String RVNsxNjlLF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public Memoized(Supplier<? extends R> supplier) {
        }

        @Override
        public org.bukkit.Registry<B> get() {
            return (org.bukkit.Registry)this.memoizedSupplier.get();
        }
    }
}

