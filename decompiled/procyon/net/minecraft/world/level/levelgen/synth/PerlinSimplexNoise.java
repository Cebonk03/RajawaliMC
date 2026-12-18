// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.synth;

import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.Collection;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import java.util.List;
import net.minecraft.util.RandomSource;

public class PerlinSimplexNoise
{
    private final SimplexNoise[] noiseLevels;
    private final double highestFreqValueFactor;
    private final double highestFreqInputFactor;
    
    public PerlinSimplexNoise(final RandomSource random, final List<Integer> octaves) {
        this(random, new IntRBTreeSet(octaves));
    }
    
    private PerlinSimplexNoise(final RandomSource random, final IntSortedSet octaves) {
        if (octaves.isEmpty()) {
            throw new IllegalArgumentException("Need some octaves!");
        }
        final int i = -octaves.firstInt();
        final int i2 = octaves.lastInt();
        final int i3 = i + i2 + 1;
        if (i3 < 1) {
            throw new IllegalArgumentException("Total number of octaves needs to be >= 1");
        }
        final SimplexNoise simplexNoise = new SimplexNoise(random);
        final int i4 = i2;
        this.noiseLevels = new SimplexNoise[i3];
        if (i2 >= 0 && i2 < i3 && octaves.contains(0)) {
            this.noiseLevels[i2] = simplexNoise;
        }
        for (int i5 = i2 + 1; i5 < i3; ++i5) {
            if (i5 >= 0 && octaves.contains(i4 - i5)) {
                this.noiseLevels[i5] = new SimplexNoise(random);
            }
            else {
                random.consumeCount(262);
            }
        }
        if (i2 > 0) {
            final long l = (long)(simplexNoise.getValue(simplexNoise.xo, simplexNoise.yo, simplexNoise.zo) * 9.223372036854776E18);
            final RandomSource randomSource = new WorldgenRandom(new LegacyRandomSource(l));
            for (int i6 = i4 - 1; i6 >= 0; --i6) {
                if (i6 < i3 && octaves.contains(i4 - i6)) {
                    this.noiseLevels[i6] = new SimplexNoise(randomSource);
                }
                else {
                    randomSource.consumeCount(262);
                }
            }
        }
        this.highestFreqInputFactor = Math.pow(2.0, i2);
        this.highestFreqValueFactor = 1.0 / (Math.pow(2.0, i3) - 1.0);
    }
    
    public double getValue(final double x, final double y, final boolean useNoiseOffsets) {
        double d = 0.0;
        double d2 = this.highestFreqInputFactor;
        double d3 = this.highestFreqValueFactor;
        for (final SimplexNoise simplexNoise : this.noiseLevels) {
            if (simplexNoise != null) {
                d += simplexNoise.getValue(x * d2 + (useNoiseOffsets ? simplexNoise.xo : 0.0), y * d2 + (useNoiseOffsets ? simplexNoise.yo : 0.0)) * d3;
            }
            d2 /= 2.0;
            d3 *= 2.0;
        }
        return d;
    }
}
