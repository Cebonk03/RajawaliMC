// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.tags;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.HolderSet;
import java.util.stream.IntStream;
import java.util.stream.Collector;
import java.util.stream.Stream;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.Objects;
import java.util.List;
import java.util.Iterator;
import net.minecraft.core.Holder;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.resources.Identifier;
import java.util.HashMap;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.RegistrySynchronization;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.server.RegistryLayer;
import net.minecraft.core.LayeredRegistryAccess;

public class TagNetworkSerialization
{
    public static Map<ResourceKey<? extends Registry<?>>, NetworkPayload> serializeTagsToNetwork(final LayeredRegistryAccess<RegistryLayer> registryAccess) {
        return RegistrySynchronization.networkSafeRegistries(registryAccess).map(registry -> Pair.of(registry.key(), serializeToNetwork(registry.value()))).filter(pair -> !pair.getSecond().isEmpty()).collect(Collectors.toMap((Function<? super Object, ? extends ResourceKey<? extends Registry<?>>>)Pair::getFirst, (Function<? super Object, ? extends NetworkPayload>)Pair::getSecond));
    }
    
    private static <T> NetworkPayload serializeToNetwork(final Registry<T> registry) {
        final Map<Identifier, IntList> map = new HashMap<Identifier, IntList>();
        registry.getTags().forEach(named -> {
            final IntList list = new IntArrayList(named.size());
            named.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Holder<T> holder = iterator.next();
                if (holder.kind() != Holder.Kind.REFERENCE) {
                    throw new IllegalStateException("Can't serialize unregistered value " + String.valueOf(holder));
                }
                else {
                    list.add(registry.getId(holder.value()));
                }
            }
            map.put(named.key().location(), list);
            return;
        });
        return new NetworkPayload(map);
    }
    
    static <T> TagLoader.LoadResult<T> deserializeTagsFromNetwork(final Registry<T> registry, final NetworkPayload payload) {
        final ResourceKey<? extends Registry<T>> resourceKey = registry.key();
        final Map<TagKey<T>, List<Holder<T>>> map = new HashMap<TagKey<T>, List<Holder<T>>>();
        payload.tags.forEach((identifier, list) -> {
            final TagKey<T> tagKey = TagKey.create((ResourceKey<? extends Registry<T>>)resourceKey, identifier);
            list.intStream();
            Objects.requireNonNull(registry);
            final IntStream intStream;
            final List<Holder<T>> list2 = intStream.mapToObj((IntFunction<?>)registry::get).flatMap((Function<? super Object, ? extends Stream<?>>)Optional::stream).collect((Collector<? super Object, ?, List<Holder<T>>>)Collectors.toUnmodifiableList());
            map.put(tagKey, list2);
            return;
        });
        return new TagLoader.LoadResult<T>(resourceKey, map);
    }
    
    public static final class NetworkPayload
    {
        public static final NetworkPayload EMPTY;
        final Map<Identifier, IntList> tags;
        
        NetworkPayload(final Map<Identifier, IntList> tags) {
            this.tags = tags;
        }
        
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeMap(this.tags, FriendlyByteBuf::writeIdentifier, FriendlyByteBuf::writeIntIdList);
        }
        
        public static NetworkPayload read(final FriendlyByteBuf buffer) {
            return new NetworkPayload(buffer.readMap(FriendlyByteBuf::readIdentifier, FriendlyByteBuf::readIntIdList));
        }
        
        public boolean isEmpty() {
            return this.tags.isEmpty();
        }
        
        public int size() {
            return this.tags.size();
        }
        
        public <T> TagLoader.LoadResult<T> resolve(final Registry<T> registry) {
            return TagNetworkSerialization.deserializeTagsFromNetwork(registry, this);
        }
        
        static {
            EMPTY = new NetworkPayload(Map.of());
        }
    }
}
