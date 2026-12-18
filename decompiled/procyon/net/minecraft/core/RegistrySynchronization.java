// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import net.minecraft.network.codec.ByteBufCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import net.minecraft.server.RegistryLayer;
import java.util.stream.Stream;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.function.Function;
import java.util.ArrayList;
import net.minecraft.resources.RegistryDataLoader;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.server.packs.repository.KnownPack;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.resources.ResourceKey;
import java.util.Set;

public class RegistrySynchronization
{
    private static final Set<ResourceKey<? extends Registry<?>>> NETWORKABLE_REGISTRIES;
    
    public static void packRegistries(final DynamicOps<Tag> ops, final RegistryAccess registryAccess, final Set<KnownPack> packs, final BiConsumer<ResourceKey<? extends Registry<?>>, List<PackedRegistryEntry>> packetSender) {
        RegistryDataLoader.SYNCHRONIZED_REGISTRIES.forEach(registryData -> packRegistry(ops, (RegistryDataLoader.RegistryData<Object>)registryData, registryAccess, packs, packetSender));
    }
    
    private static <T> void packRegistry(final DynamicOps<Tag> ops, final RegistryDataLoader.RegistryData<T> registryData, final RegistryAccess registryAccess, final Set<KnownPack> packs, final BiConsumer<ResourceKey<? extends Registry<?>>, List<PackedRegistryEntry>> packetSender) {
        registryAccess.lookup((ResourceKey<? extends Registry<?>>)registryData.key()).ifPresent(registry -> {
            final List<PackedRegistryEntry> list = new ArrayList<PackedRegistryEntry>(registry.size());
            registry.listElements().forEach(value -> {
                registry.registrationInfo(value.key()).flatMap(RegistrationInfo::knownPackInfo);
                Objects.requireNonNull(packs);
                final Optional<Object> optional2;
                final boolean isPresent = optional2.filter(packs::contains).isPresent();
                Optional<Tag> optional;
                if (isPresent) {
                    optional = Optional.empty();
                }
                else {
                    final Tag tag = (Tag)registryData.elementCodec().encodeStart(ops, value.value()).getOrThrow(string -> new IllegalArgumentException("Failed to serialize " + String.valueOf(value.key()) + ": " + string));
                    optional = Optional.of(tag);
                }
                list.add(new PackedRegistryEntry(value.key().identifier(), optional));
                return;
            });
            packetSender.accept(registry.key(), list);
        });
    }
    
    private static Stream<RegistryAccess.RegistryEntry<?>> ownedNetworkableRegistries(final RegistryAccess registryAccess) {
        return registryAccess.registries().filter(registry -> isNetworkable(registry.key()));
    }
    
    public static Stream<RegistryAccess.RegistryEntry<?>> networkedRegistries(final LayeredRegistryAccess<RegistryLayer> registryAccess) {
        return ownedNetworkableRegistries(registryAccess.getAccessFrom(RegistryLayer.WORLDGEN));
    }
    
    public static Stream<RegistryAccess.RegistryEntry<?>> networkSafeRegistries(final LayeredRegistryAccess<RegistryLayer> registryAccess) {
        final Stream<RegistryAccess.RegistryEntry<?>> stream = registryAccess.getLayer(RegistryLayer.STATIC).registries();
        final Stream<RegistryAccess.RegistryEntry<?>> stream2 = networkedRegistries(registryAccess);
        return Stream.concat((Stream<? extends RegistryAccess.RegistryEntry<?>>)stream2, (Stream<? extends RegistryAccess.RegistryEntry<?>>)stream);
    }
    
    public static boolean isNetworkable(final ResourceKey<? extends Registry<?>> registryKey) {
        return RegistrySynchronization.NETWORKABLE_REGISTRIES.contains(registryKey);
    }
    
    static {
        NETWORKABLE_REGISTRIES = RegistryDataLoader.SYNCHRONIZED_REGISTRIES.stream().map((Function<? super Object, ?>)RegistryDataLoader.RegistryData::key).collect((Collector<? super Object, ?, Set<ResourceKey<? extends Registry<?>>>>)Collectors.toUnmodifiableSet());
    }
    
    record PackedRegistryEntry(Identifier id, Optional<Tag> data) {
        public static final StreamCodec<ByteBuf, PackedRegistryEntry> STREAM_CODEC;
        
        static {
            STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Identifier>)Identifier.STREAM_CODEC, PackedRegistryEntry::id, (StreamCodec<? super ByteBuf, Optional>)ByteBufCodecs.TAG.apply(ByteBufCodecs::optional), PackedRegistryEntry::data, PackedRegistryEntry::new);
        }
    }
}
