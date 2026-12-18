// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.synth;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.core.registries.Registries;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import java.util.function.Function;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Util;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder;
import com.mojang.serialization.Codec;
import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import net.minecraft.util.RandomSource;

public class NormalNoise
{
    private static final double INPUT_FACTOR = 1.0181268882175227;
    private static final double TARGET_DEVIATION = 0.3333333333333333;
    private final double valueFactor;
    private final PerlinNoise first;
    private final PerlinNoise second;
    private final double maxValue;
    private final NoiseParameters parameters;
    
    @Deprecated
    public static NormalNoise createLegacyNetherBiome(final RandomSource random, final NoiseParameters parameters) {
        return new NormalNoise(random, parameters, false);
    }
    
    public static NormalNoise create(final RandomSource random, final int firstOctave, final double... amplitudes) {
        return create(random, new NoiseParameters(firstOctave, new DoubleArrayList(amplitudes)));
    }
    
    public static NormalNoise create(final RandomSource random, final NoiseParameters parameters) {
        return new NormalNoise(random, parameters, true);
    }
    
    private NormalNoise(final RandomSource random, final NoiseParameters parameters, final boolean useNewFactory) {
        final int i = parameters.firstOctave;
        final DoubleList list = parameters.amplitudes;
        this.parameters = parameters;
        if (useNewFactory) {
            this.first = PerlinNoise.create(random, i, list);
            this.second = PerlinNoise.create(random, i, list);
        }
        else {
            this.first = PerlinNoise.createLegacyForLegacyNetherBiome(random, i, list);
            this.second = PerlinNoise.createLegacyForLegacyNetherBiome(random, i, list);
        }
        int i2 = Integer.MAX_VALUE;
        int i3 = Integer.MIN_VALUE;
        final DoubleListIterator doubleListIterator = list.iterator();
        while (doubleListIterator.hasNext()) {
            final int i4 = doubleListIterator.nextIndex();
            final double d = doubleListIterator.nextDouble();
            if (d != 0.0) {
                i2 = Math.min(i2, i4);
                i3 = Math.max(i3, i4);
            }
        }
        this.valueFactor = 0.16666666666666666 / expectedDeviation(i3 - i2);
        this.maxValue = (this.first.maxValue() + this.second.maxValue()) * this.valueFactor;
    }
    
    public double maxValue() {
        return this.maxValue;
    }
    
    private static double expectedDeviation(final int octaves) {
        return 0.1 * (1.0 + 1.0 / (octaves + 1));
    }
    
    public double getValue(final double x, final double y, final double z) {
        final double d = x * 1.0181268882175227;
        final double d2 = y * 1.0181268882175227;
        final double d3 = z * 1.0181268882175227;
        return (this.first.getValue(x, y, z) + this.second.getValue(d, d2, d3)) * this.valueFactor;
    }
    
    public NoiseParameters parameters() {
        return this.parameters;
    }
    
    @VisibleForTesting
    public void parityConfigString(final StringBuilder builder) {
        builder.append("NormalNoise {");
        builder.append("first: ");
        this.first.parityConfigString(builder);
        builder.append(", second: ");
        this.second.parityConfigString(builder);
        builder.append("}");
    }
    
    record NoiseParameters(int firstOctave, DoubleList amplitudes) {
        public static final Codec<NoiseParameters> DIRECT_CODEC;
        public static final Codec<Holder<NoiseParameters>> CODEC;
        
        public NoiseParameters(final int firstOctave, final List<Double> amplitudes) {
            this(firstOctave, new DoubleArrayList(amplitudes));
        }
        
        public NoiseParameters(final int firstOctave, final double amplitude, final double... otherAmplitudes) {
            this(firstOctave, Util.make(new DoubleArrayList(otherAmplitudes), list -> list.add(0, amplitude)));
        }
        
        static {
            DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("firstOctave").forGetter(NoiseParameters::firstOctave), Codec.DOUBLE.listOf().fieldOf("amplitudes").forGetter((Function<Object, List<Object>>)NoiseParameters::amplitudes)).apply(instance, NoiseParameters::new));
            CODEC = RegistryFileCodec.create(Registries.NOISE, NoiseParameters.DIRECT_CODEC);
        }
    }
}
