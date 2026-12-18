// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.lang.invoke.CallSite;
import java.lang.reflect.UndeclaredThrowableException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.SwitchBootstraps;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles;
import net.minecraft.resources.ResourceKey;
import java.util.function.Function;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import org.bukkit.NamespacedKey;
import net.minecraft.resources.RegistryOps;
import com.google.gson.JsonObject;
import org.bukkit.Registry;
import com.mojang.datafixers.util.Pair;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import org.bukkit.craftbukkit.CraftRegistry;
import net.kyori.adventure.key.Key;
import java.util.Objects;
import io.papermc.paper.registry.RegistryAccess;
import org.bukkit.Keyed;
import io.papermc.paper.registry.RegistryKey;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import org.jspecify.annotations.NullMarked;
import org.bukkit.craftbukkit.util.Handleable;

@NullMarked
public interface Holderable<M> extends Handleable<M>
{
    Holder<M> getHolder();
    
    default M getHandle() {
        return this.getHolder().value();
    }
    
    default <T extends Keyed, M> T fromBukkitSerializationObject(final Object deserialized, final Codec<M> directCodec, final RegistryKey<T> registryKey) {
        final Registry<T> registry = RegistryAccess.registryAccess().getRegistry(registryKey);
        Objects.requireNonNull(deserialized);
        switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_15.invoke(deserialized, false)) {
            case 0: {
                final String string = (String)deserialized;
                final Keyed keyed = Key.parseable(string) ? ((T)registry.get(Key.key(string))) : null;
                return (T)keyed;
            }
            case 1: {
                final JsonObjectWrapper jsonObjectWrapper = (JsonObjectWrapper)deserialized;
                try {
                    final JsonObject element = jsonObjectWrapper.element();
                    if (registry instanceof final CraftRegistry craftRegistry2) {
                        final CraftRegistry<?, ?> craftRegistry = craftRegistry2;
                        if (craftRegistry.supportsDirectHolders()) {
                            final RegistryOps<JsonElement> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
                            final M holder = (M)directCodec.decode(ops, element).getOrThrow().getFirst();
                            final Keyed keyed = ((CraftRegistry)registry).createBukkit(Holder.direct(holder));
                            return (T)keyed;
                        }
                    }
                    throw new IllegalArgumentException("Cannot deserialize direct holders for " + String.valueOf(registry));
                }
                catch (final Throwable cause) {
                    throw new MatchException(cause.toString(), cause);
                }
                break;
            }
        }
    }
    
    default Object toBukkitSerializationObject(final Codec<? super M> directCodec) {
        final Holder<M> holder = this.getHolder();
        Objects.requireNonNull(holder);
        final Holder.Reference<M> reference2 = (Holder.Reference<M>)holder;
        return switch (/* invokedynamic(!) */ProcyonInvokeDynamicHelper_16.invoke(reference2, false)) {
            case 0 -> {
                final Holder.Direct<M> direct = (Holder.Direct<M>)reference2;
                final RegistryOps<JsonElement> ops = CraftRegistry.getMinecraftRegistry().createSerializationContext((DynamicOps<JsonElement>)JsonOps.INSTANCE);
                yield new JsonObjectWrapper(directCodec.encodeStart(ops, direct.value()).getOrThrow().getAsJsonObject());
            }
            case 1 -> {
                final Holder.Reference<M> reference = reference2;
                yield reference.key().identifier().toString();
            }
            default -> throw new IllegalArgumentException("Cannot serialize " + String.valueOf(this.getHolder()));
        };
    }
    
    default int implHashCode() {
        return this.getHolder().hashCode();
    }
    
    default boolean implEquals(final Object o) {
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final Holderable<?> that = (Holderable<?>)o;
        return this.getHolder().equals(that.getHolder());
    }
    
    default String implToString() {
        return "%s{holder=%s}".formatted(this.getClass().getSimpleName(), this.getHolder().toString());
    }
    
    default NamespacedKey getKeyOrNull() {
        return this.getHolder().unwrapKey().map((Function<? super ResourceKey<M>, ? extends NamespacedKey>)CraftNamespacedKey::fromResourceKey).orElse(null);
    }
    
    default NamespacedKey getKey() {
        return CraftNamespacedKey.fromResourceKey(this.getHolder().unwrapKey().orElseThrow(() -> new IllegalStateException("Cannot get key for this registry item, because it is not registered.")));
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_15
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_15.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_15.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_15.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_15.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_15.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), String.class, JsonObjectWrapper.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_15.fence = 1;
                ProcyonInvokeDynamicHelper_15.handle = handle;
                ProcyonInvokeDynamicHelper_15.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_15.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
    
    // This helper class was generated by Procyon to approximate the behavior of an
    // 'invokedynamic' instruction that it doesn't know how to interpret.
    private static final class ProcyonInvokeDynamicHelper_16
    {
        private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
        private static MethodHandle handle;
        private static volatile int fence;
        
        private static MethodHandle handle() {
            final MethodHandle handle = ProcyonInvokeDynamicHelper_16.handle;
            if (handle != null)
                return handle;
            return ProcyonInvokeDynamicHelper_16.ensureHandle();
        }
        
        private static MethodHandle ensureHandle() {
            ProcyonInvokeDynamicHelper_16.fence = 0;
            MethodHandle handle = ProcyonInvokeDynamicHelper_16.handle;
            if (handle == null) {
                MethodHandles.Lookup lookup = ProcyonInvokeDynamicHelper_16.LOOKUP;
                try {
                    handle = ((CallSite)SwitchBootstraps.typeSwitch(lookup, "typeSwitch", MethodType.methodType(int.class, Object.class, int.class), Holder.Direct.class, Holder.Reference.class)).dynamicInvoker();
                }
                catch (Throwable t) {
                    throw new UndeclaredThrowableException(t);
                }
                ProcyonInvokeDynamicHelper_16.fence = 1;
                ProcyonInvokeDynamicHelper_16.handle = handle;
                ProcyonInvokeDynamicHelper_16.fence = 0;
            }
            return handle;
        }
        
        private static int invoke(Object p0, int p1) {
            try {
                return ProcyonInvokeDynamicHelper_16.handle().invokeExact(p0, p1);
            }
            catch (Throwable t) {
                throw new UndeclaredThrowableException(t);
            }
        }
    }
}
