/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.registry;

import com.google.common.base.Preconditions;
import com.mojang.serialization.Lifecycle;
import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.entrypoint.Entrypoint;
import io.papermc.paper.plugin.entrypoint.LaunchEntryPointHandler;
import io.papermc.paper.plugin.lifecycle.event.LifecycleEventRunner;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEventType;
import io.papermc.paper.registry.PaperRegistries;
import io.papermc.paper.registry.PaperRegistryAccess;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.RegistryBuilder;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.WritableCraftRegistry;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.entry.RegistryEntry;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import io.papermc.paper.registry.event.RegistryComposeEvent;
import io.papermc.paper.registry.event.RegistryComposeEventImpl;
import io.papermc.paper.registry.event.RegistryEntryAddEvent;
import io.papermc.paper.registry.event.RegistryEntryAddEventImpl;
import io.papermc.paper.registry.event.RegistryEventMap;
import io.papermc.paper.registry.event.RegistryEventProvider;
import io.papermc.paper.registry.event.type.RegistryEntryAddEventType;
import io.papermc.paper.registry.event.type.RegistryEntryAddEventTypeImpl;
import io.papermc.paper.registry.event.type.RegistryLifecycleEventType;
import java.util.Optional;
import net.kyori.adventure.key.Key;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.bukkit.Keyed;
import org.jspecify.annotations.Nullable;

public class PaperRegistryListenerManager {
    public static final PaperRegistryListenerManager INSTANCE = new PaperRegistryListenerManager();
    public final RegistryEventMap valueAddEventTypes = new RegistryEventMap("value add");
    public final RegistryEventMap composeEventType = new RegistryEventMap("compose");
    private static transient /* synthetic */ String wWLpLMrRyp = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private PaperRegistryListenerManager() {
    }

    public <M> M registerWithListeners(Registry<M> registry, String id, M nms) {
        return this.registerWithListeners(registry, Identifier.withDefaultNamespace(id), nms);
    }

    public <M> M registerWithListeners(Registry<M> registry, Identifier loc, M nms) {
        return this.registerWithListeners(registry, ResourceKey.create(registry.key(), loc), nms);
    }

    public <M> M registerWithListeners(Registry<M> registry, ResourceKey<M> key, M nms) {
        return (M)this.registerWithListeners(registry, key, nms, RegistrationInfo.BUILT_IN, PaperRegistryListenerManager::registerWithInstance, BuiltInRegistries.STATIC_ACCESS_CONVERSIONS);
    }

    public <M> Holder.Reference<M> registerForHolderWithListeners(Registry<M> registry, Identifier loc, M nms) {
        return this.registerForHolderWithListeners(registry, ResourceKey.create(registry.key(), loc), nms);
    }

    public <M> Holder.Reference<M> registerForHolderWithListeners(Registry<M> registry, ResourceKey<M> key, M nms) {
        return this.registerWithListeners(registry, key, nms, RegistrationInfo.BUILT_IN, WritableRegistry::register, BuiltInRegistries.STATIC_ACCESS_CONVERSIONS);
    }

    public <M> void registerWithListeners(Registry<M> registry, ResourceKey<M> key, M nms, RegistrationInfo registrationInfo, Conversions conversions) {
        this.registerWithListeners(registry, key, nms, registrationInfo, WritableRegistry::register, conversions);
    }

    public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>, R> R registerWithListeners(Registry<M> registry, ResourceKey<M> key, M nms, RegistrationInfo registrationInfo, RegisterMethod<M, R> registerMethod, Conversions conversions) {
        Preconditions.checkState(LaunchEntryPointHandler.INSTANCE.hasEntered(Entrypoint.BOOTSTRAPPER), String.valueOf(registry.key()) + " tried to run modification listeners before bootstrappers have been called");
        RegistryEntry entry = PaperRegistries.getEntry(registry.key());
        if (entry == null || !entry.meta().modificationApiSupport().canModify() || !this.valueAddEventTypes.hasHandlers(entry.apiKey())) {
            return registerMethod.register((WritableRegistry)registry, key, nms, registrationInfo);
        }
        RegistryEntryMeta.Buildable modifiableEntry = (RegistryEntryMeta.Buildable)entry.meta();
        Object builder = modifiableEntry.builderFiller().fill(conversions, nms);
        return this.registerWithListeners(registry, modifiableEntry, key, nms, builder, registrationInfo, registerMethod, conversions);
    }

    <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> void registerWithListeners(WritableRegistry<M> registry, RegistryEntryMeta.Buildable<M, T, B> entry, ResourceKey<M> key, B builder, RegistrationInfo registrationInfo, Conversions conversions) {
        if (!entry.modificationApiSupport().canModify() || !this.valueAddEventTypes.hasHandlers(entry.apiKey())) {
            registry.register(key, builder.build(), registrationInfo);
            return;
        }
        this.registerWithListeners(registry, entry, key, null, builder, registrationInfo, WritableRegistry::register, conversions);
    }

    public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>, R> R registerWithListeners(Registry<M> registry, RegistryEntryMeta.Buildable<M, T, B> entry, ResourceKey<M> key, @Nullable M oldNms, B builder, RegistrationInfo registrationInfo, RegisterMethod<M, R> registerMethod, Conversions conversions) {
        Identifier beingAdded = key.identifier();
        TypedKey<T> typedKey = TypedKey.create(entry.apiKey(), Key.key(beingAdded.getNamespace(), beingAdded.getPath()));
        RegistryEntryAddEventImpl<T, B> event = entry.createEntryAddEvent(typedKey, builder, conversions);
        LifecycleEventRunner.INSTANCE.callEvent(this.valueAddEventTypes.getEventType(entry.apiKey()), event);
        if (oldNms != null) {
            ((MappedRegistry)registry).clearIntrusiveHolder(oldNms);
        }
        Object newNms = ((PaperRegistryBuilder)event.builder()).build();
        if (oldNms != null && !newNms.equals(oldNms)) {
            registrationInfo = new RegistrationInfo(Optional.empty(), Lifecycle.experimental());
        }
        return registerMethod.register((WritableRegistry)registry, key, newNms, registrationInfo);
    }

    private static <M> M registerWithInstance(WritableRegistry<M> writableRegistry, ResourceKey<M> key, M value, RegistrationInfo registrationInfo) {
        writableRegistry.register(key, value, registrationInfo);
        return value;
    }

    public <M, T extends Keyed, B extends PaperRegistryBuilder<M, T>> void runFreezeListeners(ResourceKey<? extends Registry<M>> resourceKey, Conversions conversions) {
        RegistryEntry entry = PaperRegistries.getEntry(resourceKey);
        if (entry == null || !entry.meta().modificationApiSupport().canAdd() || !this.composeEventType.hasHandlers(entry.apiKey())) {
            return;
        }
        RegistryEntryMeta.Buildable writableEntry = (RegistryEntryMeta.Buildable)entry.meta();
        WritableCraftRegistry writableRegistry = PaperRegistryAccess.instance().getWritableRegistry(entry.apiKey());
        RegistryComposeEventImpl event = writableEntry.createPostLoadEvent(writableRegistry, conversions);
        LifecycleEventRunner.INSTANCE.callEvent(this.composeEventType.getEventType(entry.apiKey()), event);
    }

    public <T, B extends RegistryBuilder<T>> RegistryEntryAddEventType<T, B> getRegistryValueAddEventType(RegistryEventProvider<T, B> type) {
        RegistryEntry entry = PaperRegistries.getEntry(type.registryKey());
        if (entry == null || !entry.meta().modificationApiSupport().canModify()) {
            throw new IllegalArgumentException(String.valueOf(type.registryKey()) + " does not support " + RegistryEntryAddEvent.class.getSimpleName());
        }
        return this.valueAddEventTypes.getOrCreate(type.registryKey(), RegistryEntryAddEventTypeImpl::new);
    }

    public <T, B extends RegistryBuilder<T>> LifecycleEventType.Prioritizable<BootstrapContext, RegistryComposeEvent<T, B>> getRegistryComposeEventType(RegistryEventProvider<T, B> type) {
        RegistryEntry entry = PaperRegistries.getEntry(type.registryKey());
        if (entry == null || !entry.meta().modificationApiSupport().canAdd()) {
            throw new IllegalArgumentException(String.valueOf(type.registryKey()) + " does not support " + RegistryComposeEvent.class.getSimpleName());
        }
        return this.composeEventType.getOrCreate(type.registryKey(), RegistryLifecycleEventType::new);
    }

    @FunctionalInterface
    public static interface RegisterMethod<M, R> {
        public R register(WritableRegistry<M> var1, ResourceKey<M> var2, M var3, RegistrationInfo var4);
    }
}

