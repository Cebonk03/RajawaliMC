// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import java.util.Locale;
import net.minecraft.util.Mth;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import java.util.List;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import java.util.Collection;
import java.util.stream.IntStream;
import net.minecraft.util.RandomSource;
import it.unimi.dsi.fastutil.doubles.DoubleList;

public class PerlinNoise
{
    private static final int ROUND_OFF = 33554432;
    private final ImprovedNoise[] noiseLevels;
    private final int firstOctave;
    private final DoubleList amplitudes;
    private final double lowestFreqValueFactor;
    private final double lowestFreqInputFactor;
    private final double maxValue;
    private final int octaveSamplersCount;
    private final double[] amplitudesArray;
    
    @Deprecated
    public static PerlinNoise createLegacyForBlendedNoise(final RandomSource random, final IntStream octaves) {
        return new PerlinNoise(random, makeAmplitudes(new IntRBTreeSet((Collection<? extends Integer>)octaves.boxed().collect((Collector<? super Integer, ?, ImmutableList<? super Integer>>)ImmutableList.toImmutableList()))), false);
    }
    
    @Deprecated
    public static PerlinNoise createLegacyForLegacyNetherBiome(final RandomSource random, final int firstOctave, final DoubleList amplitudes) {
        return new PerlinNoise(random, Pair.of(firstOctave, amplitudes), false);
    }
    
    public static PerlinNoise create(final RandomSource random, final IntStream octaves) {
        return create(random, (List<Integer>)octaves.boxed().collect((Collector<? super Integer, ?, ImmutableList<? super Integer>>)ImmutableList.toImmutableList()));
    }
    
    public static PerlinNoise create(final RandomSource random, final List<Integer> octaves) {
        return new PerlinNoise(random, makeAmplitudes(new IntRBTreeSet(octaves)), true);
    }
    
    public static PerlinNoise create(final RandomSource random, final int firstOctave, final double firstAmplitude, final double... amplitudes) {
        final DoubleArrayList list = new DoubleArrayList(amplitudes);
        list.add(0, firstAmplitude);
        return new PerlinNoise(random, (Pair<Integer, DoubleList>)Pair.of(firstOctave, list), true);
    }
    
    public static PerlinNoise create(final RandomSource random, final int firstOctave, final DoubleList amplitudes) {
        return new PerlinNoise(random, Pair.of(firstOctave, amplitudes), true);
    }
    
    private static Pair<Integer, DoubleList> makeAmplitudes(final IntSortedSet octaves) {
        if (octaves.isEmpty()) {
            throw new IllegalArgumentException("Need some octaves!");
        }
        final int i = -octaves.firstInt();
        final int i2 = octaves.lastInt();
        final int i3 = i + i2 + 1;
        if (i3 < 1) {
            throw new IllegalArgumentException("Total number of octaves needs to be >= 1");
        }
        final DoubleList list = new DoubleArrayList(new double[i3]);
        final IntBidirectionalIterator intBidirectionalIterator = octaves.iterator();
        while (intBidirectionalIterator.hasNext()) {
            final int i4 = intBidirectionalIterator.nextInt();
            list.set(i4 + i, 1.0);
        }
        return Pair.of(-i, list);
    }
    
    protected PerlinNoise(final RandomSource random, final Pair<Integer, DoubleList> octavesAndAmplitudes, final boolean useNewFactory) {
        this.firstOctave = octavesAndAmplitudes.getFirst();
        this.amplitudes = octavesAndAmplitudes.getSecond();
        final int size = this.amplitudes.size();
        final int i = -this.firstOctave;
        this.noiseLevels = new ImprovedNoise[size];
        if (useNewFactory) {
            final PositionalRandomFactory positionalRandomFactory = random.forkPositional();
            for (int i2 = 0; i2 < size; ++i2) {
                if (this.amplitudes.getDouble(i2) != 0.0) {
                    final int i3 = this.firstOctave + i2;
                    this.noiseLevels[i2] = new ImprovedNoise(positionalRandomFactory.fromHashOf("octave_" + i3));
                }
            }
        }
        else {
            final ImprovedNoise improvedNoise = new ImprovedNoise(random);
            if (i >= 0 && i < size) {
                final double _double = this.amplitudes.getDouble(i);
                if (_double != 0.0) {
                    this.noiseLevels[i] = improvedNoise;
                }
            }
            for (int i1x = i - 1; i1x >= 0; --i1x) {
                if (i1x < size) {
                    final double _double2 = this.amplitudes.getDouble(i1x);
                    if (_double2 != 0.0) {
                        this.noiseLevels[i1x] = new ImprovedNoise(random);
                    }
                    else {
                        skipOctave(random);
                    }
                }
                else {
                    skipOctave(random);
                }
            }
            int nonNullCount = 0;
            int nonZeroAmplitudeCount = 0;
            for (final ImprovedNoise noiseLevel : this.noiseLevels) {
                if (noiseLevel != null) {
                    ++nonNullCount;
                }
            }
            for (final double amplitude : this.amplitudes) {
                if (amplitude != 0.0) {
                    ++nonZeroAmplitudeCount;
                }
            }
            if (nonNullCount != nonZeroAmplitudeCount) {
                throw new IllegalStateException("Failed to create correct number of noise levels for given non-zero amplitudes");
            }
            if (i < size - 1) {
                throw new IllegalArgumentException("Positive octaves are temporarily disabled");
            }
        }
        this.lowestFreqInputFactor = Math.pow(2.0, -i);
        this.lowestFreqValueFactor = Math.pow(2.0, size - 1) / (Math.pow(2.0, size) - 1.0);
        this.maxValue = this.edgeValue(2.0);
        this.octaveSamplersCount = this.noiseLevels.length;
        this.amplitudesArray = this.amplitudes.toDoubleArray();
    }
    
    protected double maxValue() {
        return this.maxValue;
    }
    
    private static void skipOctave(final RandomSource random) {
        random.consumeCount(262);
    }
    
    public double getValue(final double x, final double y, final double z) {
        double d = 0.0;
        double e = this.lowestFreqInputFactor;
        double f = this.lowestFreqValueFactor;
        for (int i = 0; i < this.octaveSamplersCount; ++i) {
            final ImprovedNoise perlinNoiseSampler = this.noiseLevels[i];
            if (perlinNoiseSampler != null) {
                final double g = perlinNoiseSampler.noise(wrap(x * e), wrap(y * e), wrap(z * e), 0.0, 0.0);
                d += this.amplitudesArray[i] * g * f;
            }
            e *= 2.0;
            f /= 2.0;
        }
        return d;
    }
    
    @Deprecated
    public double getValue(final double x, final double y, final double z, final double yScale, final double yMax, final boolean useFixedY) {
        double d = 0.0;
        double d2 = this.lowestFreqInputFactor;
        double d3 = this.lowestFreqValueFactor;
        for (int i = 0; i < this.noiseLevels.length; ++i) {
            final ImprovedNoise improvedNoise = this.noiseLevels[i];
            if (improvedNoise != null) {
                final double d4 = improvedNoise.noise(wrap(x * d2), useFixedY ? (-improvedNoise.yo) : wrap(y * d2), wrap(z * d2), yScale * d2, yMax * d2);
                d += this.amplitudes.getDouble(i) * d4 * d3;
            }
            d2 *= 2.0;
            d3 /= 2.0;
        }
        return d;
    }
    
    public double maxBrokenValue(final double yMultiplier) {
        return this.edgeValue(yMultiplier + 2.0);
    }
    
    private double edgeValue(final double multiplier) {
        double d = 0.0;
        double d2 = this.lowestFreqValueFactor;
        for (int i = 0; i < this.noiseLevels.length; ++i) {
            final ImprovedNoise improvedNoise = this.noiseLevels[i];
            if (improvedNoise != null) {
                d += this.amplitudes.getDouble(i) * multiplier * d2;
            }
            d2 /= 2.0;
        }
        return d;
    }
    
    public ImprovedNoise getOctaveNoise(final int octave) {
        return this.noiseLevels[this.noiseLevels.length - 1 - octave];
    }
    
    public static double wrap(final double value) {
        return value - Mth.lfloor(value / 3.3554432E7 + 0.5) * 3.3554432E7;
    }
    
    protected int firstOctave() {
        return this.firstOctave;
    }
    
    protected DoubleList amplitudes() {
        return this.amplitudes;
    }
    
    @VisibleForTesting
    public void parityConfigString(final StringBuilder builder) {
        builder.append("PerlinNoise{");
        final List<String> list = this.amplitudes.stream().map(amplitude -> String.format(Locale.ROOT, "%.2f", amplitude)).toList();
        builder.append("first octave: ").append(this.firstOctave).append(", amplitudes: ").append(list).append(", noise levels: [");
        for (int i = 0; i < this.noiseLevels.length; ++i) {
            builder.append(i).append(": ");
            final ImprovedNoise improvedNoise = this.noiseLevels[i];
            if (improvedNoise == null) {
                builder.append("null");
            }
            else {
                improvedNoise.parityConfigString(builder);
            }
            builder.append(", ");
        }
        builder.append("]");
        builder.append("}");
    }
}
