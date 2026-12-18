// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.resources.Identifier;
import java.util.Collection;
import io.papermc.paper.registry.set.NamedRegistryKeySetImpl;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.registry.tag.TagKey;
import java.util.Iterator;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;
import java.util.stream.Stream;
import net.minecraft.core.HolderOwner;
import java.util.HashMap;
import io.papermc.paper.registry.entry.RegistryEntryMeta;
import org.bukkit.Particle;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.entity.EntityType;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.util.Holderable;
import org.bukkit.craftbukkit.util.Handleable;
import java.util.Objects;
import java.util.Optional;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.Holder;
import io.papermc.paper.registry.PaperRegistries;
import net.minecraft.resources.ResourceKey;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.util.ApiVersion;
import java.util.function.BiFunction;
import io.papermc.paper.registry.entry.RegistryTypeMapper;
import org.bukkit.NamespacedKey;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import org.bukkit.Registry;
import org.bukkit.Keyed;

public class CraftRegistry<B extends Keyed, M> implements Registry<B>
{
    private static RegistryAccess registry;
    private final Class<?> bukkitClass;
    private final Map<NamespacedKey, B> cache;
    private final net.minecraft.core.Registry<M> minecraftRegistry;
    private final RegistryTypeMapper<M, B> minecraftToBukkit;
    private final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater;
    private final InvalidHolderOwner invalidHolderOwner;
    private boolean lockReferenceHolders;
    
    public static void setMinecraftRegistry(final RegistryAccess registry) {
        Preconditions.checkState(CraftRegistry.registry == null, (Object)"Registry already set");
        CraftRegistry.registry = registry;
    }
    
    public static RegistryAccess getMinecraftRegistry() {
        return CraftRegistry.registry;
    }
    
    public static <E> net.minecraft.core.Registry<E> getMinecraftRegistry(final ResourceKey<? extends net.minecraft.core.Registry<E>> key) {
        return getMinecraftRegistry().lookupOrThrow((ResourceKey<? extends net.minecraft.core.Registry<? extends E>>)key);
    }
    
    public static <B extends Keyed, M> B minecraftToBukkit(final M minecraft, final ResourceKey<? extends net.minecraft.core.Registry<M>> registryKey) {
        Preconditions.checkArgument(minecraft != null);
        final net.minecraft.core.Registry<M> registry = getMinecraftRegistry(registryKey);
        final Registry<B> bukkitRegistry = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(PaperRegistries.registryFromNms((ResourceKey<? extends net.minecraft.core.Registry<Object>>)registryKey));
        final Optional<ResourceKey<M>> resourceKey = registry.getResourceKey(minecraft);
        if (resourceKey.isEmpty() && bukkitRegistry instanceof CraftRegistry) {
            final CraftRegistry<?, ?> craftRegistry = (CraftRegistry)bukkitRegistry;
            if (craftRegistry.supportsDirectHolders()) {
                return ((CraftRegistry)bukkitRegistry).createBukkit(Holder.direct(minecraft));
            }
        }
        if (resourceKey.isEmpty()) {
            throw new IllegalStateException(String.format("Cannot convert '%s' to bukkit representation, since it is not registered.", minecraft));
        }
        final B bukkit = bukkitRegistry.get(CraftNamespacedKey.fromMinecraft(resourceKey.get().identifier()));
        Preconditions.checkArgument(bukkit != null);
        return bukkit;
    }
    
    public static <B extends Keyed, M> B minecraftHolderToBukkit(final Holder<M> minecraft, final ResourceKey<? extends net.minecraft.core.Registry<M>> registryKey) {
        Preconditions.checkArgument(minecraft != null);
        final Registry<B> bukkitRegistry = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(PaperRegistries.registryFromNms((ResourceKey<? extends net.minecraft.core.Registry<Object>>)registryKey));
        Objects.requireNonNull(minecraft);
        final B bukkit = switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_62.invoke(minecraft, false)) {
            case 0 -> {
                final Holder.Direct<M> direct = (Holder.Direct)minecraft;
                if (bukkitRegistry instanceof final CraftRegistry craftRegistry2) {
                    final CraftRegistry<?, ?> craftRegistry = craftRegistry2;
                    if (craftRegistry.supportsDirectHolders()) {
                        yield ((CraftRegistry)bukkitRegistry).createBukkit(direct);
                    }
                }
                throw new IllegalArgumentException("Cannot convert direct holder to bukkit representation");
            }
            case 1 -> {
                final Holder.Reference<M> reference = (Holder.Reference)minecraft;
                yield bukkitRegistry.get(CraftNamespacedKey.fromResourceKey(reference.key()));
            }
            default -> throw new IllegalArgumentException("Unknown holder: " + String.valueOf(minecraft));
        };
        Preconditions.checkArgument(bukkit != null);
        return bukkit;
    }
    
    public static <B extends Keyed, M> M bukkitToMinecraft(final B bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return ((Handleable)bukkit).getHandle();
    }
    
    public static <B extends Keyed, M> Holder<M> bukkitToMinecraftHolder(final B bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return ((Holderable)bukkit).getHolder();
    }
    
    public static <T extends Keyed, M> Optional<T> unwrapAndConvertHolder(final RegistryKey<T> registryKey, final Holder<M> value) {
        final Registry<T> registry = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(registryKey);
        if (registry instanceof final CraftRegistry craftRegistry2) {
            final CraftRegistry<?, ?> craftRegistry = craftRegistry2;
            if (craftRegistry.supportsDirectHolders() && value.kind() == Holder.Kind.DIRECT) {
                return Optional.of(((CraftRegistry)registry).createBukkit(value));
            }
        }
        return value.unwrapKey().map(key -> registry.get(CraftNamespacedKey.fromMinecraft(key.identifier())));
    }
    
    public static <B extends Keyed> B get(final RegistryKey<B> bukkitKey, final NamespacedKey namespacedKey, final ApiVersion apiVersion) {
        final Registry<B> bukkit = io.papermc.paper.registry.RegistryAccess.registryAccess().getRegistry(bukkitKey);
        if (bukkit instanceof final CraftRegistry craftRegistry) {
            final CraftRegistry<B, ?> craft = craftRegistry;
            return craft.get(craft.serializationUpdater.apply(namespacedKey, apiVersion));
        }
        if (bukkit instanceof final SimpleRegistry simpleRegistry) {
            final SimpleRegistry<?> simple = simpleRegistry;
            final Class<?> bClass = simple.getType();
            if (bClass == EntityType.class) {
                return bukkit.get(FieldRename.ENTITY_TYPE_RENAME.apply(namespacedKey, apiVersion));
            }
            if (bClass == Particle.class) {
                return bukkit.get(FieldRename.PARTICLE_TYPE_RENAME.apply(namespacedKey, apiVersion));
            }
        }
        return bukkit.get(namespacedKey);
    }
    
    public CraftRegistry(final Class<?> bukkitClass, final net.minecraft.core.Registry<M> minecraftRegistry, final BiFunction<? super NamespacedKey, M, B> minecraftToBukkit, final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater) {
        this(bukkitClass, minecraftRegistry, (RegistryTypeMapper)new RegistryTypeMapper(minecraftToBukkit), serializationUpdater);
    }
    
    public CraftRegistry(final RegistryEntryMeta.ServerSide<M, B> meta, final net.minecraft.core.Registry<M> minecraftRegistry) {
        this(meta.classToPreload(), minecraftRegistry, meta.registryTypeMapper(), meta.serializationUpdater());
    }
    
    public CraftRegistry(final Class<?> bukkitClass, final net.minecraft.core.Registry<M> minecraftRegistry, final RegistryTypeMapper<M, B> minecraftToBukkit, final BiFunction<NamespacedKey, ApiVersion, NamespacedKey> serializationUpdater) {
        this.cache = new HashMap<NamespacedKey, B>();
        this.invalidHolderOwner = new InvalidHolderOwner();
        this.bukkitClass = bukkitClass;
        this.minecraftRegistry = minecraftRegistry;
        this.minecraftToBukkit = minecraftToBukkit;
        this.serializationUpdater = serializationUpdater;
        this.lockReferenceHolders = !this.minecraftToBukkit.constructorUsesHolder();
    }
    
    public void lockReferenceHolders() {
        Preconditions.checkState(this.cache.isEmpty(), "Registry %s is already loaded", this.minecraftRegistry.key());
        try {
            Class.forName(this.bukkitClass.getName());
        }
        catch (final ClassNotFoundException e) {
            throw new IllegalStateException("Failed to load class " + this.bukkitClass.getSimpleName(), (Throwable)e);
        }
        if (!this.minecraftToBukkit.constructorUsesHolder()) {
            return;
        }
        Preconditions.checkState(!this.lockReferenceHolders, (Object)"Reference holders are already locked");
        this.lockReferenceHolders = true;
    }
    
    @Override
    public B get(final NamespacedKey namespacedKey) {
        final B cached = this.cache.get(namespacedKey);
        if (cached != null) {
            return cached;
        }
        final Optional<Holder.Reference<M>> holderOptional = this.minecraftRegistry.get(CraftNamespacedKey.toResourceKey(this.minecraftRegistry.key(), namespacedKey));
        Holder.Reference<M> holder;
        if (holderOptional.isPresent()) {
            holder = holderOptional.get();
        }
        else {
            if (this.lockReferenceHolders || !this.minecraftToBukkit.constructorUsesHolder()) {
                return null;
            }
            holder = Holder.Reference.createStandAlone(this.invalidHolderOwner, CraftNamespacedKey.toResourceKey(this.minecraftRegistry.key(), namespacedKey));
        }
        final B bukkit = this.createBukkit(holder);
        this.cache.put(namespacedKey, bukkit);
        return bukkit;
    }
    
    @NotNull
    @Override
    public Stream<B> stream() {
        return this.minecraftRegistry.keySet().stream().map(minecraftKey -> this.get(CraftNamespacedKey.fromMinecraft(minecraftKey)));
    }
    
    @NotNull
    @Override
    public Stream<NamespacedKey> keyStream() {
        return this.minecraftRegistry.keySet().stream().map((Function<? super Object, ? extends NamespacedKey>)CraftNamespacedKey::fromMinecraft);
    }
    
    @Override
    public int size() {
        return this.minecraftRegistry.size();
    }
    
    @Override
    public Iterator<B> iterator() {
        return this.stream().iterator();
    }
    
    public B createBukkit(final Holder<M> minecraft) {
        return this.minecraftToBukkit.createBukkit(minecraft);
    }
    
    public boolean supportsDirectHolders() {
        return this.minecraftToBukkit.supportsDirectHolders();
    }
    
    @Override
    public NamespacedKey getKey(final B value) {
        if (value instanceof Holderable) {
            final Holderable<?> holderable = (Holderable<?>)value;
            return holderable.getKeyOrNull();
        }
        return value.getKey();
    }
    
    @Override
    public boolean hasTag(final TagKey<B> key) {
        return this.minecraftRegistry.get(net.minecraft.tags.TagKey.create(this.minecraftRegistry.key(), PaperAdventure.asVanilla(key.key()))).isPresent();
    }
    
    @Override
    public Tag<B> getTag(final TagKey<B> key) {
        final HolderSet.Named<M> namedHolderSet = this.minecraftRegistry.get(PaperRegistries.toNms(key)).orElseThrow();
        return new NamedRegistryKeySetImpl<B, Object>(key, namedHolderSet);
    }
    
    @Override
    public Collection<Tag<B>> getTags() {
        return (Collection<Tag<B>>)this.minecraftRegistry.getTags().map((Function<? super HolderSet.Named<M>, ?>)NamedRegistryKeySetImpl::new).toList();
    }
    
    final class InvalidHolderOwner implements HolderOwner<M>
    {
        InvalidHolderOwner(final CraftRegistry this$0) {
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_62
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_62.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_62.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_62.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_62.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_62.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), Holder.Direct.class, Holder.Reference.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_62.fence = 1;
                ProcyonInvokeDynamicHelper_62.handle = handle;
                ProcyonInvokeDynamicHelper_62.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_62.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
