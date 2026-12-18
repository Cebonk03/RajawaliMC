// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.debug;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.core.registries.Registries;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.util.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class DebugSubscription<T>
{
    public static final int DOES_NOT_EXPIRE = 0;
    final StreamCodec<? super RegistryFriendlyByteBuf, T> valueStreamCodec;
    private final int expireAfterTicks;
    
    public DebugSubscription(final StreamCodec<? super RegistryFriendlyByteBuf, T> valueStreamCodec, final int expireAfterTicks) {
        this.valueStreamCodec = valueStreamCodec;
        this.expireAfterTicks = expireAfterTicks;
    }
    
    public DebugSubscription(final StreamCodec<? super RegistryFriendlyByteBuf, T> valueStreamCodec) {
        this(valueStreamCodec, 0);
    }
    
    public Update<T> packUpdate(final T value) {
        return new Update<T>(this, Optional.ofNullable(value));
    }
    
    public Update<T> emptyUpdate() {
        return new Update<T>(this, Optional.empty());
    }
    
    public Event<T> packEvent(final T value) {
        return new Event<T>(this, value);
    }
    
    @Override
    public String toString() {
        return Util.getRegisteredName(BuiltInRegistries.DEBUG_SUBSCRIPTION, this);
    }
    
    public StreamCodec<? super RegistryFriendlyByteBuf, T> valueStreamCodec() {
        return this.valueStreamCodec;
    }
    
    public int expireAfterTicks() {
        return this.expireAfterTicks;
    }
    
    record Event<T>(DebugSubscription<T> subscription, T value) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Event<?>> STREAM_CODEC;
        
        private static <T> StreamCodec<? super RegistryFriendlyByteBuf, Event<T>> streamCodec(final DebugSubscription<T> subscription) {
            return Objects.requireNonNull(subscription.valueStreamCodec).map(object -> new Event(subscription, object), (Function<? super Event<T>, ? extends T>)Event::value);
        }
        
        static {
            STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DEBUG_SUBSCRIPTION).dispatch((Function<? super Event<?>, ?>)Event::subscription, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends Event<?>>>)Event::streamCodec);
        }
    }
    
    record Update<T>(DebugSubscription<T> subscription, Optional<T> value) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Update<?>> STREAM_CODEC;
        
        private static <T> StreamCodec<? super RegistryFriendlyByteBuf, Update<T>> streamCodec(final DebugSubscription<T> subscription) {
            return ByteBufCodecs.optional((StreamCodec<? super ByteBuf, Object>)Objects.requireNonNull((StreamCodec<? super B, V>)subscription.valueStreamCodec)).map(optional -> new Update(subscription, optional), (Function<? super Update<T>, ? extends Optional<Object>>)Update::value);
        }
        
        static {
            STREAM_CODEC = ByteBufCodecs.registry((ResourceKey<? extends Registry<Object>>)Registries.DEBUG_SUBSCRIPTION).dispatch((Function<? super Update<?>, ?>)Update::subscription, (Function<? super Object, ? extends StreamCodec<? super RegistryFriendlyByteBuf, ? extends Update<?>>>)Update::streamCodec);
        }
    }
}
