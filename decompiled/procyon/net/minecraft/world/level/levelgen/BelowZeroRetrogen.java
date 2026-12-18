// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.world.level.biome.Biomes;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.stream.LongStream;
import com.mojang.serialization.DataResult;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.core.Holder;
import java.util.function.Predicate;
import java.util.Objects;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import java.util.Optional;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.resources.ResourceKey;
import java.util.Set;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import com.mojang.serialization.Codec;
import java.util.BitSet;

public final class BelowZeroRetrogen
{
    private static final BitSet EMPTY;
    private static final Codec<BitSet> BITSET_CODEC;
    private static final Codec<ChunkStatus> NON_EMPTY_CHUNK_STATUS;
    public static final Codec<BelowZeroRetrogen> CODEC;
    private static final Set<ResourceKey<Biome>> RETAINED_RETROGEN_BIOMES;
    public static final LevelHeightAccessor UPGRADE_HEIGHT_ACCESSOR;
    private final ChunkStatus targetStatus;
    private final BitSet missingBedrock;
    
    private BelowZeroRetrogen(final ChunkStatus targetStatus, final Optional<BitSet> missingBedrock) {
        this.targetStatus = targetStatus;
        this.missingBedrock = missingBedrock.orElse(BelowZeroRetrogen.EMPTY);
    }
    
    public static void replaceOldBedrock(final ProtoChunk chunk) {
        final int i = 4;
        BlockPos.betweenClosed(0, 0, 0, 15, 4, 15).forEach(blockPos -> {
            if (chunk.getBlockState(blockPos).is(Blocks.BEDROCK)) {
                chunk.setBlockState(blockPos, Blocks.DEEPSLATE.defaultBlockState());
            }
        });
    }
    
    public void applyBedrockMask(final ProtoChunk chunk) {
        final LevelHeightAccessor heightAccessorForGeneration = chunk.getHeightAccessorForGeneration();
        final int minY = heightAccessorForGeneration.getMinY();
        final int maxY = heightAccessorForGeneration.getMaxY();
        for (int i = 0; i < 16; ++i) {
            for (int i2 = 0; i2 < 16; ++i2) {
                if (this.hasBedrockHole(i, i2)) {
                    BlockPos.betweenClosed(i, minY, i2, i, maxY, i2).forEach(blockPos -> chunk.setBlockState(blockPos, Blocks.AIR.defaultBlockState()));
                }
            }
        }
    }
    
    public ChunkStatus targetStatus() {
        return this.targetStatus;
    }
    
    public boolean hasBedrockHoles() {
        return !this.missingBedrock.isEmpty();
    }
    
    public boolean hasBedrockHole(final int x, final int z) {
        return this.missingBedrock.get((z & 0xF) * 16 + (x & 0xF));
    }
    
    public static BiomeResolver getBiomeResolver(final BiomeResolver resolver, final ChunkAccess chunk) {
        if (!chunk.isUpgrading()) {
            return resolver;
        }
        final Set<ResourceKey<Biome>> retained_RETROGEN_BIOMES = BelowZeroRetrogen.RETAINED_RETROGEN_BIOMES;
        Objects.requireNonNull(retained_RETROGEN_BIOMES);
        final Predicate<ResourceKey<Biome>> predicate = (Predicate<ResourceKey<Biome>>)retained_RETROGEN_BIOMES::contains;
        return (x, y, z, sampler) -> {
            final Holder<Biome> noiseBiome = resolver.getNoiseBiome(x, y, z, sampler);
            return noiseBiome.is(predicate) ? noiseBiome : chunk.getNoiseBiome(x, 0, z);
        };
    }
    
    static {
        EMPTY = new BitSet(0);
        BITSET_CODEC = Codec.LONG_STREAM.xmap(bitset -> BitSet.valueOf(bitset.toArray()), bitset -> LongStream.of(bitset.toLongArray()));
        NON_EMPTY_CHUNK_STATUS = BuiltInRegistries.CHUNK_STATUS.byNameCodec().comapFlatMap(chunkStatus -> (chunkStatus == ChunkStatus.EMPTY) ? DataResult.error(() -> "target_status cannot be empty") : DataResult.success(chunkStatus), (Function<? super ChunkStatus, ?>)Function.identity());
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BelowZeroRetrogen.NON_EMPTY_CHUNK_STATUS.fieldOf("target_status").forGetter(BelowZeroRetrogen::targetStatus), BelowZeroRetrogen.BITSET_CODEC.lenientOptionalFieldOf("missing_bedrock").forGetter(belowZeroRetrogen -> belowZeroRetrogen.missingBedrock.isEmpty() ? Optional.empty() : Optional.of(belowZeroRetrogen.missingBedrock))).apply(instance, BelowZeroRetrogen::new));
        RETAINED_RETROGEN_BIOMES = Set.of(Biomes.LUSH_CAVES, Biomes.DRIPSTONE_CAVES, Biomes.DEEP_DARK);
        UPGRADE_HEIGHT_ACCESSOR = new LevelHeightAccessor() {
            @Override
            public int getHeight() {
                return 64;
            }
            
            @Override
            public int getMinY() {
                return -64;
            }
        };
    }
}
