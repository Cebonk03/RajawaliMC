// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import com.mojang.serialization.Codec;
import com.mojang.serialization.Lifecycle;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.core.QuartPos;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.util.VisibleForDebug;
import java.util.Optional;
import net.minecraft.resources.ResourceKey;
import java.util.function.Function;
import com.mojang.datafixers.util.Pair;
import java.util.stream.Stream;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import com.mojang.serialization.MapCodec;

public class MultiNoiseBiomeSource extends BiomeSource
{
    private static final MapCodec<Holder<Biome>> ENTRY_CODEC;
    public static final MapCodec<Climate.ParameterList<Holder<Biome>>> DIRECT_CODEC;
    private static final MapCodec<Holder<MultiNoiseBiomeSourceParameterList>> PRESET_CODEC;
    public static final MapCodec<MultiNoiseBiomeSource> CODEC;
    private final Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters;
    
    private MultiNoiseBiomeSource(final Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>> parameters) {
        this.parameters = parameters;
    }
    
    public static MultiNoiseBiomeSource createFromList(final Climate.ParameterList<Holder<Biome>> parameters) {
        return new MultiNoiseBiomeSource(Either.left(parameters));
    }
    
    public static MultiNoiseBiomeSource createFromPreset(final Holder<MultiNoiseBiomeSourceParameterList> parameters) {
        return new MultiNoiseBiomeSource(Either.right(parameters));
    }
    
    private Climate.ParameterList<Holder<Biome>> parameters() {
        return this.parameters.map(parameters -> parameters, parameterListHolder -> parameterListHolder.value().parameters());
    }
    
    @Override
    protected Stream<Holder<Biome>> collectPossibleBiomes() {
        return this.parameters().values().stream().map((Function<? super Object, ? extends Holder<Biome>>)Pair::getSecond);
    }
    
    @Override
    protected MapCodec<? extends BiomeSource> codec() {
        return MultiNoiseBiomeSource.CODEC;
    }
    
    public boolean stable(final ResourceKey<MultiNoiseBiomeSourceParameterList> resourceKey) {
        final Optional<Holder<MultiNoiseBiomeSourceParameterList>> optional = this.parameters.right();
        return optional.isPresent() && optional.get().is(resourceKey);
    }
    
    @Override
    public Holder<Biome> getNoiseBiome(final int x, final int y, final int z, final Climate.Sampler sampler) {
        return this.getNoiseBiome(sampler.sample(x, y, z));
    }
    
    @VisibleForDebug
    public Holder<Biome> getNoiseBiome(final Climate.TargetPoint targetPoint) {
        return this.parameters().findValue(targetPoint);
    }
    
    @Override
    public void addDebugInfo(final List<String> info, final BlockPos pos, final Climate.Sampler sampler) {
        final int quartPosX = QuartPos.fromBlock(pos.getX());
        final int quartPosY = QuartPos.fromBlock(pos.getY());
        final int quartPosZ = QuartPos.fromBlock(pos.getZ());
        final Climate.TargetPoint targetPoint = sampler.sample(quartPosX, quartPosY, quartPosZ);
        final float f = Climate.unquantizeCoord(targetPoint.continentalness());
        final float f2 = Climate.unquantizeCoord(targetPoint.erosion());
        final float f3 = Climate.unquantizeCoord(targetPoint.temperature());
        final float f4 = Climate.unquantizeCoord(targetPoint.humidity());
        final float f5 = Climate.unquantizeCoord(targetPoint.weirdness());
        final double d = NoiseRouterData.peaksAndValleys(f5);
        final OverworldBiomeBuilder overworldBiomeBuilder = new OverworldBiomeBuilder();
        info.add("Biome builder PV: " + OverworldBiomeBuilder.getDebugStringForPeaksAndValleys(d) + " C: " + overworldBiomeBuilder.getDebugStringForContinentalness(f) + " E: " + overworldBiomeBuilder.getDebugStringForErosion(f2) + " T: " + overworldBiomeBuilder.getDebugStringForTemperature(f3) + " H: " + overworldBiomeBuilder.getDebugStringForHumidity(f4));
    }
    
    static {
        ENTRY_CODEC = Biome.CODEC.fieldOf("biome");
        DIRECT_CODEC = Climate.ParameterList.codec(MultiNoiseBiomeSource.ENTRY_CODEC).fieldOf("biomes");
        PRESET_CODEC = MultiNoiseBiomeSourceParameterList.CODEC.fieldOf("preset").withLifecycle(Lifecycle.stable());
        CODEC = Codec.mapEither(MultiNoiseBiomeSource.DIRECT_CODEC, MultiNoiseBiomeSource.PRESET_CODEC).xmap((Function<? super Either<Climate.ParameterList<Holder<Biome>>, Holder<MultiNoiseBiomeSourceParameterList>>, ? extends MultiNoiseBiomeSource>)MultiNoiseBiomeSource::new, biomeSource -> biomeSource.parameters);
    }
}
