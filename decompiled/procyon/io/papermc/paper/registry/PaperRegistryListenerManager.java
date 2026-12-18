// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry;

import io.papermc.paper.registry.event.type.RegistryLifecycleEventType;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import java.util.function.BiFunction;
import io.papermc.paper.registry.event.type.RegistryEntryAddEventTypeImpl;
import io.papermc.paper.registry.event.RegistryEntryAddEvent;
import io.papermc.paper.registry.event.type.RegistryEntryAddEventType;
import io.papermc.paper.registry.event.RegistryEventProvider;
import io.papermc.paper.registry.event.RegistryComposeEventImpl;
import io.papermc.paper.registry.event.RegistryEntryAddEventImpl;
import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import net.minecraft.core.MappedRegistry;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import net.kyori.adventure.key.Key;
import io.papermc.paper.registry.entry.RegistryEntry;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import com.google.common.base.Preconditions;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import org.bukkit.Keyed;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Registry;
import io.papermc.paper.registry.event.RegistryEventMap;

public class PaperRegistryListenerManager
{
    public static final PaperRegistryListenerManager INSTANCE;
    public final RegistryEventMap valueAddEventTypes;
    public final RegistryEventMap composeEventType;
    
    private PaperRegistryListenerManager() {
        this.valueAddEventTypes = new RegistryEventMap("value add");
        this.composeEventType = new RegistryEventMap("compose");
    }
    
    public <M> M registerWithListeners(final Registry<M> registry, final String id, final M nms) {
        return this.registerWithListeners(registry, Identifier.withDefaultNamespace(id), nms);
    }
    
    public <M> M registerWithListeners(final Registry<M> registry, final Identifier loc, final M nms) {
        return this.registerWithListeners(registry, ResourceKey.create(registry.key(), loc), nms);
    }
    
    public <M> M registerWithListeners(final Registry<M> registry, final ResourceKey<M> key, final M nms) {
        return this.registerWithListeners(registry, key, nms, RegistrationInfo.BUILT_IN, PaperRegistryListenerManager::registerWithInstance, BuiltInRegistries.STATIC_ACCESS_CONVERSIONS);
    }
    
    public <M> Holder.Reference<M> registerForHolderWithListeners(final Registry<M> registry, final Identifier loc, final M nms) {
        return this.registerForHolderWithListeners(registry, ResourceKey.create(registry.key(), loc), nms);
    }
    
    public <M> Holder.Reference<M> registerForHolderWithListeners(final Registry<M> registry, final ResourceKey<M> key, final M nms) {
        return this.registerWithListeners(registry, key, nms, RegistrationInfo.BUILT_IN, WritableRegistry::register, BuiltInRegistries.STATIC_ACCESS_CONVERSIONS);
    }
    
    public <M> void registerWithListeners(final Registry<M> registry, final ResourceKey<M> key, final M nms, final RegistrationInfo registrationInfo, final Conversions conversions) {
        this.registerWithListeners(registry, key, nms, registrationInfo, WritableRegistry::register, conversions);
    }
    
    public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>, R> R registerWithListeners(final Registry<M> registry, final ResourceKey<M> key, final M nms, final RegistrationInfo registrationInfo, final RegisterMethod<M, R> registerMethod, final Conversions conversions) {
        Preconditions.checkState(LaunchEntryPointHandler.INSTANCE.hasEntered(Entrypoint.BOOTSTRAPPER), String.valueOf(registry.key()) + " tried to run modification listeners before bootstrappers have been called");
        final RegistryEntry<M, T> entry = PaperRegistries.getEntry(registry.key());
        if (entry == null || !entry.meta().modificationApiSupport().canModify() || !this.valueAddEventTypes.hasHandlers(entry.apiKey())) {
            return registerMethod.register((WritableRegistry)registry, key, nms, registrationInfo);
        }
        final RegistryEntryMeta.Buildable<M, T, B> modifiableEntry = (RegistryEntryMeta.Buildable)entry.meta();
        final B builder = modifiableEntry.builderFiller().fill(conversions, nms);
        return this.registerWithListeners(registry, modifiableEntry, key, nms, builder, registrationInfo, registerMethod, conversions);
    }
    
     <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> void registerWithListeners(final WritableRegistry<M> registry, final RegistryEntryMeta.Buildable<M, T, B> entry, final ResourceKey<M> key, final B builder, final RegistrationInfo registrationInfo, final Conversions conversions) {
        if (!entry.modificationApiSupport().canModify() || !this.valueAddEventTypes.hasHandlers(entry.apiKey())) {
            registry.register(key, ((PaperRegistryBuilder<M, T>)builder).build(), registrationInfo);
            return;
        }
        this.registerWithListeners(registry, entry, key, (M)null, builder, registrationInfo, WritableRegistry::register, conversions);
    }
    
    public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>, R> R registerWithListeners(final Registry<M> registry, final RegistryEntryMeta.Buildable<M, T, B> entry, final ResourceKey<M> key, final M oldNms, final B builder, RegistrationInfo registrationInfo, final RegisterMethod<M, R> registerMethod, final Conversions conversions) {
        final Identifier beingAdded = key.identifier();
        final TypedKey<T> typedKey = TypedKey.create(entry.apiKey(), Key.key(beingAdded.getNamespace(), beingAdded.getPath()));
        final RegistryEntryAddEventImpl<T, B> event = entry.createEntryAddEvent(typedKey, builder, conversions);
        LifecycleEventRunner.INSTANCE.callEvent(this.valueAddEventTypes.getEventType(entry.apiKey()), event);
        if (oldNms != null) {
            ((MappedRegistry)registry).clearIntrusiveHolder(oldNms);
        }
        final M newNms = ((PaperRegistryBuilder<M, T>)event.builder()).build();
        if (oldNms != null && !newNms.equals(oldNms)) {
            registrationInfo = new RegistrationInfo(Optional.empty(), Lifecycle.experimental());
        }
        return registerMethod.register((WritableRegistry)registry, key, newNms, registrationInfo);
    }
    
    private static <M> M registerWithInstance(final WritableRegistry<M> writableRegistry, final ResourceKey<M> key, final M value, final RegistrationInfo registrationInfo) {
        writableRegistry.register(key, value, registrationInfo);
        return value;
    }
    
    public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> void runFreezeListeners(final ResourceKey<? extends Registry<M>> resourceKey, final Conversions conversions) {
        final RegistryEntry<M, T> entry = PaperRegistries.getEntry(resourceKey);
        if (entry == null || !entry.meta().modificationApiSupport().canAdd() || !this.composeEventType.hasHandlers(entry.apiKey())) {
            return;
        }
        final RegistryEntryMeta.Buildable<M, T, B> writableEntry = (RegistryEntryMeta.Buildable)entry.meta();
        final WritableCraftRegistry<M, T, B> writableRegistry = PaperRegistryAccess.instance().getWritableRegistry(entry.apiKey());
        final RegistryComposeEventImpl<T, B> event = writableEntry.createPostLoadEvent(writableRegistry, conversions);
        LifecycleEventRunner.INSTANCE.callEvent(this.composeEventType.getEventType(entry.apiKey()), event);
    }
    
    public <T, B extends RegistryBuilder<T>> RegistryEntryAddEventType<T, B> getRegistryValueAddEventType(final RegistryEventProvider<T, B> type) {
        final RegistryEntry<?, ?> entry = PaperRegistries.getEntry((RegistryKey<?>)type.registryKey());
        if (entry == null || !entry.meta().modificationApiSupport().canModify()) {
            throw new IllegalArgumentException(String.valueOf(type.registryKey()) + " does not support " + RegistryEntryAddEvent.class.getSimpleName());
        }
        return this.valueAddEventTypes.getOrCreate(type.registryKey(), RegistryEntryAddEventTypeImpl::new);
    }
    
    public <T, B extends RegistryBuilder<T>> LifecycleEventType.Prioritizable<BootstrapContext, RegistryComposeEvent<T, B>> getRegistryComposeEventType(final RegistryEventProvider<T, B> type) {
        final RegistryEntry<?, ?> entry = PaperRegistries.getEntry((RegistryKey<?>)type.registryKey());
        if (entry == null || !entry.meta().modificationApiSupport().canAdd()) {
            throw new IllegalArgumentException(String.valueOf(type.registryKey()) + " does not support " + RegistryComposeEvent.class.getSimpleName());
        }
        return this.composeEventType.getOrCreate(type.registryKey(), RegistryLifecycleEventType::new);
    }
    
    static {
        INSTANCE = new PaperRegistryListenerManager();
    }
    
    @FunctionalInterface
    public interface RegisterMethod<M, R>
    {
        R register(final WritableRegistry<M> p0, final ResourceKey<M> p1, final M p2, final RegistrationInfo p3);
    }
}
