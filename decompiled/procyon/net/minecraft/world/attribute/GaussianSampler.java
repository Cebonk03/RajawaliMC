// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class GaussianSampler
{
    private static final int GAUSSIAN_SAMPLE_RADIUS = 2;
    private static final int GAUSSIAN_SAMPLE_BREADTH = 6;
    private static final double[] GAUSSIAN_SAMPLE_KERNEL;
    
    public static <V> void sample(Vec3 pos, final Sampler<V> sampler, final Accumulator<V> accumulator) {
        pos = pos.subtract(0.5, 0.5, 0.5);
        final int floor = Mth.floor(pos.x());
        final int floor2 = Mth.floor(pos.y());
        final int floor3 = Mth.floor(pos.z());
        final double d = pos.x() - floor;
        final double d2 = pos.y() - floor2;
        final double d3 = pos.z() - floor3;
        for (int i = 0; i < 6; ++i) {
            final double d4 = Mth.lerp(d3, GaussianSampler.GAUSSIAN_SAMPLE_KERNEL[i + 1], GaussianSampler.GAUSSIAN_SAMPLE_KERNEL[i]);
            final int i2 = floor3 - 2 + i;
            for (int i3 = 0; i3 < 6; ++i3) {
                final double d5 = Mth.lerp(d, GaussianSampler.GAUSSIAN_SAMPLE_KERNEL[i3 + 1], GaussianSampler.GAUSSIAN_SAMPLE_KERNEL[i3]);
                final int i4 = floor - 2 + i3;
                for (int i5 = 0; i5 < 6; ++i5) {
                    final double d6 = Mth.lerp(d2, GaussianSampler.GAUSSIAN_SAMPLE_KERNEL[i5 + 1], GaussianSampler.GAUSSIAN_SAMPLE_KERNEL[i5]);
                    final int i6 = floor2 - 2 + i5;
                    final double d7 = d5 * d6 * d4;
                    final V object = sampler.get(i4, i6, i2);
                    accumulator.accumulate(d7, object);
                }
            }
        }
    }
    
    static {
        GAUSSIAN_SAMPLE_KERNEL = new double[] { 0.0, 1.0, 4.0, 6.0, 4.0, 1.0, 0.0 };
    }
    
    @FunctionalInterface
    public interface Sampler<V>
    {
        V get(final int p0, final int p1, final int p2);
    }
    
    @FunctionalInterface
    public interface Accumulator<V>
    {
        void accumulate(final double p0, final V p1);
    }
}
