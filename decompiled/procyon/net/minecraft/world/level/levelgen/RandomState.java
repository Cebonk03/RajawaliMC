// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import java.util.function.Function;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import java.util.Map;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.core.HolderGetter;

public final class RandomState
{
    final PositionalRandomFactory random;
    private final HolderGetter<NormalNoise.NoiseParameters> noises;
    private final NoiseRouter router;
    private final Climate.Sampler sampler;
    private final SurfaceSystem surfaceSystem;
    private final PositionalRandomFactory aquiferRandom;
    private final PositionalRandomFactory oreRandom;
    private final Map<ResourceKey<NormalNoise.NoiseParameters>, NormalNoise> noiseIntances;
    private final Map<Identifier, PositionalRandomFactory> positionalRandoms;
    
    public static RandomState create(final HolderGetter.Provider registries, final ResourceKey<NoiseGeneratorSettings> settingsKey, final long levelSeed) {
        return create(registries.lookupOrThrow((ResourceKey<? extends Registry<? extends NoiseGeneratorSettings>>)Registries.NOISE_SETTINGS).getOrThrow(settingsKey).value(), registries.lookupOrThrow((ResourceKey<? extends Registry<? extends NormalNoise.NoiseParameters>>)Registries.NOISE), levelSeed);
    }
    
    public static RandomState create(final NoiseGeneratorSettings settings, final HolderGetter<NormalNoise.NoiseParameters> noiseParametersGetter, final long levelSeed) {
        return new RandomState(settings, noiseParametersGetter, levelSeed);
    }
    
    private RandomState(final NoiseGeneratorSettings settings, final HolderGetter<NormalNoise.NoiseParameters> noiseParametersGetter, final long levelSeed) {
        this.random = settings.getRandomSource().newInstance(levelSeed).forkPositional();
        this.noises = noiseParametersGetter;
        this.aquiferRandom = this.random.fromHashOf(Identifier.withDefaultNamespace("aquifer")).forkPositional();
        this.oreRandom = this.random.fromHashOf(Identifier.withDefaultNamespace("ore")).forkPositional();
        this.noiseIntances = new ConcurrentHashMap<ResourceKey<NormalNoise.NoiseParameters>, NormalNoise>();
        this.positionalRandoms = new ConcurrentHashMap<Identifier, PositionalRandomFactory>();
        this.surfaceSystem = new SurfaceSystem(this, settings.defaultBlock(), settings.seaLevel(), this.random);
        final boolean useLegacyRandomSource = settings.useLegacyRandomSource();
        this.router = settings.noiseRouter().mapAll(new NoiseWiringHelper(levelSeed, useLegacyRandomSource));
        final DensityFunction.Visitor visitor = new DensityFunction.Visitor(this) {
            private final Map<DensityFunction, DensityFunction> wrapped = new HashMap<DensityFunction, DensityFunction>();
            
            private DensityFunction wrapNew(final DensityFunction densityFunction) {
                if (densityFunction instanceof final DensityFunctions.HolderHolder holderHolder) {
                    return holderHolder.function().value();
                }
                DensityFunction wrapped;
                if (densityFunction instanceof final DensityFunctions.Marker marker) {
                    wrapped = marker.wrapped();
                }
                else {
                    wrapped = densityFunction;
                }
                return wrapped;
            }
            
            @Override
            public DensityFunction apply(final DensityFunction densityFunction) {
                return this.wrapped.computeIfAbsent(densityFunction, this::wrapNew);
            }
        };
        this.sampler = new Climate.Sampler(this.router.temperature().mapAll(visitor), this.router.vegetation().mapAll(visitor), this.router.continents().mapAll(visitor), this.router.erosion().mapAll(visitor), this.router.depth().mapAll(visitor), this.router.ridges().mapAll(visitor), settings.spawnTarget());
    }
    
    public NormalNoise getOrCreateNoise(final ResourceKey<NormalNoise.NoiseParameters> resourceKey) {
        return this.noiseIntances.computeIfAbsent(resourceKey, resourceKey1 -> Noises.instantiate(this.noises, this.random, resourceKey));
    }
    
    public PositionalRandomFactory getOrCreateRandomFactory(final Identifier location) {
        return this.positionalRandoms.computeIfAbsent(location, identifier -> this.random.fromHashOf(location).forkPositional());
    }
    
    public NoiseRouter router() {
        return this.router;
    }
    
    public Climate.Sampler sampler() {
        return this.sampler;
    }
    
    public SurfaceSystem surfaceSystem() {
        return this.surfaceSystem;
    }
    
    public PositionalRandomFactory aquiferRandom() {
        return this.aquiferRandom;
    }
    
    public PositionalRandomFactory oreRandom() {
        return this.oreRandom;
    }
}
