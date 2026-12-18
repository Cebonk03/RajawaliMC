// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.placement;

import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Iterator;
import net.minecraft.world.level.levelgen.feature.FeatureCountTracker;
import net.minecraft.SharedConstants;
import org.apache.commons.lang3.mutable.MutableBoolean;
import java.util.stream.Stream;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.core.Holder;

record PlacedFeature(Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> placement) {
    public static final Codec<PlacedFeature> DIRECT_CODEC;
    public static final Codec<Holder<PlacedFeature>> CODEC;
    public static final Codec<HolderSet<PlacedFeature>> LIST_CODEC;
    public static final Codec<List<HolderSet<PlacedFeature>>> LIST_OF_LISTS_CODEC;
    
    public boolean place(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos pos) {
        return this.placeWithContext(new PlacementContext(level, generator, Optional.empty()), random, pos);
    }
    
    public boolean placeWithBiomeCheck(final WorldGenLevel level, final ChunkGenerator generator, final RandomSource random, final BlockPos pos) {
        return this.placeWithContext(new PlacementContext(level, generator, Optional.of(this)), random, pos);
    }
    
    private boolean placeWithContext(final PlacementContext context, final RandomSource source, final BlockPos pos) {
        Stream<BlockPos> stream = Stream.of(pos);
        for (final PlacementModifier placementModifier : this.placement) {
            stream = stream.flatMap(blockPos -> placementModifier.getPositions(context, source, blockPos));
        }
        final ConfiguredFeature<?, ?> configuredFeature = this.feature.value();
        final MutableBoolean mutableBoolean = new MutableBoolean();
        stream.forEach(blockPos -> {
            if (configuredFeature.place(context.getLevel(), context.generator(), source, blockPos)) {
                mutableBoolean.setTrue();
                if (SharedConstants.DEBUG_FEATURE_COUNT) {
                    FeatureCountTracker.featurePlaced(context.getLevel().getLevel(), configuredFeature, context.topFeature());
                }
            }
            return;
        });
        return mutableBoolean.isTrue();
    }
    
    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return this.feature.value().getFeatures();
    }
    
    @Override
    public String toString() {
        return "Placed " + String.valueOf(this.feature);
    }
    
    static {
        DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(ConfiguredFeature.CODEC.fieldOf("feature").forGetter(feature -> feature.feature), PlacementModifier.CODEC.listOf().fieldOf("placement").forGetter(feature -> feature.placement)).apply(instance, PlacedFeature::new));
        CODEC = RegistryFileCodec.create(Registries.PLACED_FEATURE, PlacedFeature.DIRECT_CODEC);
        LIST_CODEC = RegistryCodecs.homogeneousList(Registries.PLACED_FEATURE, PlacedFeature.DIRECT_CODEC);
        LIST_OF_LISTS_CODEC = RegistryCodecs.homogeneousList(Registries.PLACED_FEATURE, PlacedFeature.DIRECT_CODEC, true).listOf();
    }
}
