// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.entry;

import io.papermc.paper.registry.PaperRegistryBuilder;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.NamespacedKey;
import java.util.function.BiFunction;
import net.minecraft.core.Holder;
import java.util.function.Function;
import java.util.function.Supplier;
import io.papermc.paper.registry.RegistryKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;

public class RegistryEntryBuilder<M, A extends Keyed>
{
    protected final ResourceKey<? extends Registry<M>> mcKey;
    protected final RegistryKey<A> apiKey;
    
    public static <M, A extends Keyed> RegistryEntryBuilder<M, A> start(final ResourceKey<? extends Registry<M>> mcKey, final RegistryKey<A> apiKey) {
        return new RegistryEntryBuilder<M, A>(mcKey, apiKey);
    }
    
    private RegistryEntryBuilder(final ResourceKey<? extends Registry<M>> mcKey, final RegistryKey<A> apiKey) {
        this.mcKey = mcKey;
        this.apiKey = apiKey;
    }
    
    public RegistryEntry<M, A> apiOnly(final Supplier<org.bukkit.Registry<A>> apiRegistrySupplier) {
        return new RegistryEntryImpl<M, A>(new RegistryEntryMeta.ApiOnly<M, A>(this.mcKey, this.apiKey, apiRegistrySupplier));
    }
    
    public CraftStage<M, A> craft(final Class<?> classToPreload, final Function<Holder<M>, ? extends A> minecraftToBukkit) {
        return this.craft(classToPreload, minecraftToBukkit, false);
    }
    
    public CraftStage<M, A> craft(final Class<?> classToPreload, final Function<Holder<M>, ? extends A> minecraftToBukkit, final boolean allowDirect) {
        return new CraftStage<M, A>(this.mcKey, this.apiKey, classToPreload, new RegistryTypeMapper<M, A>(minecraftToBukkit, allowDirect));
    }
    
    public static final class CraftStage<M, A extends Keyed> extends RegistryEntryBuilder<M, A>
    {
        private static final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> EMPTY;
        private final Class<?> classToPreload;
        private final RegistryTypeMapper<M, A> minecraftToBukkit;
        private BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater;
        
        private CraftStage(final ResourceKey<? extends Registry<M>> mcKey, final RegistryKey<A> apiKey, final Class<?> classToPreload, final RegistryTypeMapper<M, A> minecraftToBukkit) {
            super((ResourceKey<? extends Registry<Object>>)mcKey, apiKey);
            this.serializationUpdater = CraftStage.EMPTY;
            this.classToPreload = classToPreload;
            this.minecraftToBukkit = minecraftToBukkit;
        }
        
        public CraftStage<M, A> serializationUpdater(final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater) {
            this.serializationUpdater = serializationUpdater;
            return this;
        }
        
        public RegistryEntry<M, A> build() {
            return new RegistryEntryImpl<M, A>(new RegistryEntryMeta.Craft<M, A>(super.mcKey, super.apiKey, this.classToPreload, this.minecraftToBukkit, this.serializationUpdater));
        }
        
        public <B extends PaperRegistryBuilder<M, A>> RegistryEntry<M, A> modifiable(final PaperRegistryBuilder.Filler<M, A, B> filler) {
            return this.create(filler, RegistryEntryMeta.RegistryModificationApiSupport.MODIFIABLE);
        }
        
        public <B extends PaperRegistryBuilder<M, A>> RegistryEntry<M, A> addable(final PaperRegistryBuilder.Filler<M, A, B> filler) {
            return this.create(filler, RegistryEntryMeta.RegistryModificationApiSupport.ADDABLE);
        }
        
        public <B extends PaperRegistryBuilder<M, A>> RegistryEntry<M, A> writable(final PaperRegistryBuilder.Filler<M, A, B> filler) {
            return this.create(filler, RegistryEntryMeta.RegistryModificationApiSupport.WRITABLE);
        }
        
        public <B extends PaperRegistryBuilder<M, A>> RegistryEntry<M, A> create(final PaperRegistryBuilder.Filler<M, A, B> filler, final RegistryEntryMeta.RegistryModificationApiSupport support) {
            return new RegistryEntryImpl<M, A>(new RegistryEntryMeta.Buildable<M, A, Object>(super.mcKey, super.apiKey, this.classToPreload, this.minecraftToBukkit, this.serializationUpdater, filler, support));
        }
        
        static {
            EMPTY = ((namespacedKey, apiVersion) -> namespacedKey);
        }
    }
}
