// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.entry;

import net.minecraft.core.MappedRegistry;
import io.papermc.paper.registry.event.RegistryComposeEventImpl;
import io.papermc.paper.registry.WritableCraftRegistry;
import io.papermc.paper.registry.event.RegistryEntryAddEventImpl;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.PaperRegistryBuilder;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.NamespacedKey;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import io.papermc.paper.registry.RegistryKey;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;

public sealed interface RegistryEntryMeta<M, A extends Keyed> permits ApiOnly, ServerSide
{
    ResourceKey<? extends Registry<M>> mcKey();
    
    RegistryKey<A> apiKey();
    
    org.bukkit.Registry<A> createApiRegistry(final Registry<M> p0);
    
    default RegistryModificationApiSupport modificationApiSupport() {
        return RegistryModificationApiSupport.NONE;
    }
    
    record ApiOnly<M, A extends Keyed>(ResourceKey<? extends Registry<M>> mcKey, RegistryKey<A> apiKey, Supplier<org.bukkit.Registry<A>> registrySupplier) implements RegistryEntryMeta<M, A> {
        @Override
        public org.bukkit.Registry<A> createApiRegistry(final Registry<M> nmsRegistry) {
            return this.registrySupplier.get();
        }
    }
    
    public sealed interface ServerSide<M, A extends Keyed> extends RegistryEntryMeta<M, A> permits Craft, Buildable
    {
        Class<?> classToPreload();
        
        RegistryTypeMapper<M, A> registryTypeMapper();
        
        BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater();
        
        default org.bukkit.Registry<A> createApiRegistry(final Registry<M> nmsRegistry) {
            return new CraftRegistry<A, Object>(this, nmsRegistry);
        }
    }
    
    record Craft<M, A extends Keyed>(ResourceKey<? extends Registry<M>> mcKey, RegistryKey<A> apiKey, Class<?> classToPreload, RegistryTypeMapper<M, A> registryTypeMapper, BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater) implements ServerSide<M, A> {
        public Craft {
            Preconditions.checkArgument(!classToPreload.getPackageName().startsWith("net.minecraft"), "%s should not be in the net.minecraft package as the class-to-preload", classToPreload);
        }
    }
    
    public enum RegistryModificationApiSupport
    {
        NONE, 
        ADDABLE, 
        MODIFIABLE, 
        WRITABLE;
        
        public boolean canAdd() {
            return this != RegistryModificationApiSupport.MODIFIABLE && this != RegistryModificationApiSupport.NONE;
        }
        
        public boolean canModify() {
            return this != RegistryModificationApiSupport.ADDABLE && this != RegistryModificationApiSupport.NONE;
        }
    }
    
    record Buildable<M, A extends Keyed, B extends PaperRegistryBuilder<M, A>>(ResourceKey<? extends Registry<M>> mcKey, RegistryKey<A> apiKey, Class<?> classToPreload, RegistryTypeMapper<M, A> registryTypeMapper, BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater, PaperRegistryBuilder.Filler<M, A, B> builderFiller, RegistryModificationApiSupport modificationApiSupport) implements ServerSide<M, A> {
        public RegistryEntryAddEventImpl<A, B> createEntryAddEvent(final TypedKey<A> key, final B initialBuilder, final Conversions conversions) {
            return new RegistryEntryAddEventImpl<A, B>(key, initialBuilder, this.apiKey(), conversions);
        }
        
        public RegistryComposeEventImpl<A, B> createPostLoadEvent(final WritableCraftRegistry<M, A, B> writableRegistry, final Conversions conversions) {
            return new RegistryComposeEventImpl<A, B>(this.apiKey(), writableRegistry.createApiWritableRegistry(conversions), conversions);
        }
        
        @Override
        public org.bukkit.Registry<A> createApiRegistry(final Registry<M> nmsRegistry) {
            if (this.modificationApiSupport.canAdd()) {
                return (org.bukkit.Registry<A>)new WritableCraftRegistry((MappedRegistry)nmsRegistry, (Buildable<Object, Keyed, PaperRegistryBuilder>)this);
            }
            return super.createApiRegistry(nmsRegistry);
        }
    }
}
