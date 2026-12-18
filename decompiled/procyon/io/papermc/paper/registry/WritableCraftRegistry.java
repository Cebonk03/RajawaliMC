// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.WritableRegistry;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import java.util.Objects;
import io.papermc.paper.registry.data.util.Conversions;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.MappedRegistry;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import net.minecraft.core.RegistrationInfo;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.Keyed;

public class WritableCraftRegistry<M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> extends CraftRegistry<T, M>
{
    private static final RegistrationInfo FROM_PLUGIN;
    private final RegistryEntryMeta.Buildable<M, T, B> meta;
    private final MappedRegistry<M> registry;
    
    public WritableCraftRegistry(final MappedRegistry<M> registry, final RegistryEntryMeta.Buildable<M, T, B> meta) {
        super((RegistryEntryMeta.ServerSide<M, Keyed>)meta, registry);
        this.registry = registry;
        this.meta = meta;
    }
    
    public void register(final TypedKey<T> key, final Consumer<RegistryBuilderFactory<T, B>> value, final Conversions conversions) {
        final ResourceKey<M> resourceKey = PaperRegistries.toNms(key);
        this.registry.validateWrite(resourceKey);
        final ResourceKey<? extends net.minecraft.core.Registry<M>> key2 = this.registry.key();
        final PaperRegistryBuilder.Filler<M, T, B> builderFiller = this.meta.builderFiller();
        final MappedRegistry<M> registry = this.registry;
        Objects.requireNonNull(registry);
        final PaperRegistryBuilderFactory<M, T, B> builderFactory = new PaperRegistryBuilderFactory<M, T, B>((ResourceKey<? extends net.minecraft.core.Registry<Object>>)key2, conversions, (PaperRegistryBuilder.Filler<Object, Keyed, PaperRegistryBuilder>)builderFiller, (Function<ResourceKey<Object>, Optional<Object>>)registry::getValueForCopying);
        value.accept(builderFactory);
        PaperRegistryListenerManager.INSTANCE.registerWithListeners(this.registry, this.meta, resourceKey, builderFactory.requireBuilder(), WritableCraftRegistry.FROM_PLUGIN, conversions);
    }
    
    public io.papermc.paper.registry.event.WritableRegistry<T, B> createApiWritableRegistry(final Conversions conversions) {
        return new ApiWritableRegistry(conversions);
    }
    
    static {
        FROM_PLUGIN = new RegistrationInfo(Optional.empty(), Lifecycle.experimental());
    }
    
    public class ApiWritableRegistry implements WritableRegistry<T, B>
    {
        private final Conversions conversions;
        
        public ApiWritableRegistry(final Conversions conversions) {
            this.conversions = conversions;
        }
        
        @Override
        public void registerWith(final TypedKey<T> key, final Consumer<RegistryBuilderFactory<T, B>> value) {
            WritableCraftRegistry.this.register(key, value, this.conversions);
        }
    }
}
