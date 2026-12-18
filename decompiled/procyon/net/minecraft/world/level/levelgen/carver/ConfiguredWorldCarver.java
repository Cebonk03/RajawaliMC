// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.carver;

import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.SharedConstants;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.BlockPos;
import java.util.function.Function;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;

record ConfiguredWorldCarver<WC extends CarverConfiguration>(WorldCarver<WC> worldCarver, WC config) {
    public static final Codec<ConfiguredWorldCarver<?>> DIRECT_CODEC;
    public static final Codec<Holder<ConfiguredWorldCarver<?>>> CODEC;
    public static final Codec<HolderSet<ConfiguredWorldCarver<?>>> LIST_CODEC;
    
    public boolean isStartChunk(final RandomSource random) {
        return this.worldCarver.isStartChunk(this.config, random);
    }
    
    public boolean carve(final CarvingContext context, final ChunkAccess chunk, final Function<BlockPos, Holder<Biome>> biomeAccessor, final RandomSource random, final Aquifer aquifer, final ChunkPos chunkPos, final CarvingMask carvingMask) {
        return !SharedConstants.debugVoidTerrain(chunk.getPos()) && this.worldCarver.carve(context, this.config, chunk, biomeAccessor, random, aquifer, chunkPos, carvingMask);
    }
    
    static {
        DIRECT_CODEC = BuiltInRegistries.CARVER.byNameCodec().dispatch(carver -> carver.worldCarver, (Function<? super WorldCarver<?>, ? extends MapCodec<? extends ConfiguredWorldCarver<?>>>)WorldCarver::configuredCodec);
        CODEC = RegistryFileCodec.create(Registries.CONFIGURED_CARVER, ConfiguredWorldCarver.DIRECT_CODEC);
        LIST_CODEC = RegistryCodecs.homogeneousList(Registries.CONFIGURED_CARVER, ConfiguredWorldCarver.DIRECT_CODEC);
    }
}
