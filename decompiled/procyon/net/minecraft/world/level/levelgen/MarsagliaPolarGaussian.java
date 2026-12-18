// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class MarsagliaPolarGaussian
{
    public final RandomSource randomSource;
    private double nextNextGaussian;
    private boolean haveNextNextGaussian;
    
    public MarsagliaPolarGaussian(final RandomSource randomSource) {
        this.randomSource = randomSource;
    }
    
    public void reset() {
        this.haveNextNextGaussian = false;
    }
    
    public double nextGaussian() {
        if (this.haveNextNextGaussian) {
            this.haveNextNextGaussian = false;
            return this.nextNextGaussian;
        }
        double d2;
        double d3;
        double d4;
        do {
            d3 = 2.0 * this.randomSource.nextDouble() - 1.0;
            d4 = 2.0 * this.randomSource.nextDouble() - 1.0;
            d2 = Mth.square(d3) + Mth.square(d4);
        } while (d2 >= 1.0 || d2 == 0.0);
        final double squareRoot = Math.sqrt(-2.0 * Math.log(d2) / d2);
        this.nextNextGaussian = d4 * squareRoot;
        this.haveNextNextGaussian = true;
        return d3 * squareRoot;
    }
}
