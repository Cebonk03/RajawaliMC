// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.synth;

import java.util.Locale;

public class NoiseUtils
{
    public static double biasTowardsExtreme(final double value, final double bias) {
        return value + Math.sin(3.141592653589793 * value) * bias / 3.141592653589793;
    }
    
    public static void parityNoiseOctaveConfigString(final StringBuilder builder, final double xo, final double yo, final double zo, final byte[] p) {
        builder.append(String.format(Locale.ROOT, "xo=%.3f, yo=%.3f, zo=%.3f, p0=%d, p255=%d", (float)xo, (float)yo, (float)zo, p[0], p[255]));
    }
    
    public static void parityNoiseOctaveConfigString(final StringBuilder builder, final double xo, final double yo, final double zo, final int[] p) {
        builder.append(String.format(Locale.ROOT, "xo=%.3f, yo=%.3f, zo=%.3f, p0=%d, p255=%d", (float)xo, (float)yo, (float)zo, p[0], p[255]));
    }
}
