// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.npc.villager;

import net.minecraft.util.Util;
import com.google.common.collect.Maps;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.world.level.biome.Biomes;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceKey;

public final class VillagerType
{
    public static final ResourceKey<VillagerType> DESERT;
    public static final ResourceKey<VillagerType> JUNGLE;
    public static final ResourceKey<VillagerType> PLAINS;
    public static final ResourceKey<VillagerType> SAVANNA;
    public static final ResourceKey<VillagerType> SNOW;
    public static final ResourceKey<VillagerType> SWAMP;
    public static final ResourceKey<VillagerType> TAIGA;
    public static final Codec<Holder<VillagerType>> CODEC;
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<VillagerType>> STREAM_CODEC;
    private static final Map<ResourceKey<Biome>, ResourceKey<VillagerType>> BY_BIOME;
    
    private static ResourceKey<VillagerType> createKey(final String name) {
        return ResourceKey.create((ResourceKey<? extends Registry<VillagerType>>)Registries.VILLAGER_TYPE, Identifier.withDefaultNamespace(name));
    }
    
    private static VillagerType register(final Registry<VillagerType> registry, final ResourceKey<VillagerType> key) {
        return Registry.register(registry, key, new VillagerType());
    }
    
    public static VillagerType bootstrap(final Registry<VillagerType> registry) {
        register(registry, VillagerType.DESERT);
        register(registry, VillagerType.JUNGLE);
        register(registry, VillagerType.PLAINS);
        register(registry, VillagerType.SAVANNA);
        register(registry, VillagerType.SNOW);
        register(registry, VillagerType.SWAMP);
        return register(registry, VillagerType.TAIGA);
    }
    
    public static ResourceKey<VillagerType> byBiome(final Holder<Biome> biome) {
        final Optional<ResourceKey<Biome>> unwrapKey = biome.unwrapKey();
        final Map<ResourceKey<Biome>, ResourceKey<VillagerType>> by_BIOME = VillagerType.BY_BIOME;
        Objects.requireNonNull(by_BIOME);
        return unwrapKey.map((Function<? super ResourceKey<Biome>, ?>)by_BIOME::get).orElse(VillagerType.PLAINS);
    }
    
    static {
        DESERT = createKey("desert");
        JUNGLE = createKey("jungle");
        PLAINS = createKey("plains");
        SAVANNA = createKey("savanna");
        SNOW = createKey("snow");
        SWAMP = createKey("swamp");
        TAIGA = createKey("taiga");
        CODEC = RegistryFixedCodec.create((ResourceKey<? extends Registry<Object>>)Registries.VILLAGER_TYPE);
        STREAM_CODEC = ByteBufCodecs.holderRegistry((ResourceKey<? extends Registry<VillagerType>>)Registries.VILLAGER_TYPE);
        BY_BIOME = Util.make((Map<ResourceKey<Biome>, ResourceKey<VillagerType>>)Maps.newHashMap(), map -> {
            map.put(Biomes.BADLANDS, VillagerType.DESERT);
            map.put(Biomes.DESERT, VillagerType.DESERT);
            map.put(Biomes.ERODED_BADLANDS, VillagerType.DESERT);
            map.put(Biomes.WOODED_BADLANDS, VillagerType.DESERT);
            map.put(Biomes.BAMBOO_JUNGLE, VillagerType.JUNGLE);
            map.put(Biomes.JUNGLE, VillagerType.JUNGLE);
            map.put(Biomes.SPARSE_JUNGLE, VillagerType.JUNGLE);
            map.put(Biomes.SAVANNA_PLATEAU, VillagerType.SAVANNA);
            map.put(Biomes.SAVANNA, VillagerType.SAVANNA);
            map.put(Biomes.WINDSWEPT_SAVANNA, VillagerType.SAVANNA);
            map.put(Biomes.DEEP_FROZEN_OCEAN, VillagerType.SNOW);
            map.put(Biomes.FROZEN_OCEAN, VillagerType.SNOW);
            map.put(Biomes.FROZEN_RIVER, VillagerType.SNOW);
            map.put(Biomes.ICE_SPIKES, VillagerType.SNOW);
            map.put(Biomes.SNOWY_BEACH, VillagerType.SNOW);
            map.put(Biomes.SNOWY_TAIGA, VillagerType.SNOW);
            map.put(Biomes.SNOWY_PLAINS, VillagerType.SNOW);
            map.put(Biomes.GROVE, VillagerType.SNOW);
            map.put(Biomes.SNOWY_SLOPES, VillagerType.SNOW);
            map.put(Biomes.FROZEN_PEAKS, VillagerType.SNOW);
            map.put(Biomes.JAGGED_PEAKS, VillagerType.SNOW);
            map.put(Biomes.SWAMP, VillagerType.SWAMP);
            map.put(Biomes.MANGROVE_SWAMP, VillagerType.SWAMP);
            map.put(Biomes.OLD_GROWTH_SPRUCE_TAIGA, VillagerType.TAIGA);
            map.put(Biomes.OLD_GROWTH_PINE_TAIGA, VillagerType.TAIGA);
            map.put(Biomes.WINDSWEPT_GRAVELLY_HILLS, VillagerType.TAIGA);
            map.put(Biomes.WINDSWEPT_HILLS, VillagerType.TAIGA);
            map.put(Biomes.TAIGA, VillagerType.TAIGA);
            map.put(Biomes.WINDSWEPT_FOREST, VillagerType.TAIGA);
        });
    }
}
