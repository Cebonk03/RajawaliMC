// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SimplexNoise
{
    protected static final int[][] GRADIENT;
    private static final double SQRT_3;
    private static final double F2;
    private static final double G2;
    private final int[] p;
    public final double xo;
    public final double yo;
    public final double zo;
    
    public SimplexNoise(final RandomSource random) {
        this.p = new int[512];
        this.xo = random.nextDouble() * 256.0;
        this.yo = random.nextDouble() * 256.0;
        this.zo = random.nextDouble() * 256.0;
        for (int i = 0; i < 256; this.p[i] = i++) {}
        for (int ix = 0; ix < 256; ++ix) {
            final int randomInt = random.nextInt(256 - ix);
            final int i2 = this.p[ix];
            this.p[ix] = this.p[randomInt + ix];
            this.p[randomInt + ix] = i2;
        }
    }
    
    private int p(final int index) {
        return this.p[index & 0xFF];
    }
    
    protected static double dot(final int[] gradient, final double x, final double y, final double z) {
        return gradient[0] * x + gradient[1] * y + gradient[2] * z;
    }
    
    private double getCornerNoise3D(final int gradientIndex, final double x, final double y, final double z, final double offset) {
        double d = offset - x * x - y * y - z * z;
        double d2;
        if (d < 0.0) {
            d2 = 0.0;
        }
        else {
            d *= d;
            d2 = d * d * dot(SimplexNoise.GRADIENT[gradientIndex], x, y, z);
        }
        return d2;
    }
    
    public double getValue(final double x, final double y) {
        final double d = (x + y) * SimplexNoise.F2;
        final int floor = Mth.floor(x + d);
        final int floor2 = Mth.floor(y + d);
        final double d2 = (floor + floor2) * SimplexNoise.G2;
        final double d3 = floor - d2;
        final double d4 = floor2 - d2;
        final double d5 = x - d3;
        final double d6 = y - d4;
        int i;
        int i2;
        if (d5 > d6) {
            i = 1;
            i2 = 0;
        }
        else {
            i = 0;
            i2 = 1;
        }
        final double d7 = d5 - i + SimplexNoise.G2;
        final double d8 = d6 - i2 + SimplexNoise.G2;
        final double d9 = d5 - 1.0 + 2.0 * SimplexNoise.G2;
        final double d10 = d6 - 1.0 + 2.0 * SimplexNoise.G2;
        final int i3 = floor & 0xFF;
        final int i4 = floor2 & 0xFF;
        final int i5 = this.p(i3 + this.p(i4)) % 12;
        final int i6 = this.p(i3 + i + this.p(i4 + i2)) % 12;
        final int i7 = this.p(i3 + 1 + this.p(i4 + 1)) % 12;
        final double cornerNoise3D = this.getCornerNoise3D(i5, d5, d6, 0.0, 0.5);
        final double cornerNoise3D2 = this.getCornerNoise3D(i6, d7, d8, 0.0, 0.5);
        final double cornerNoise3D3 = this.getCornerNoise3D(i7, d9, d10, 0.0, 0.5);
        return 70.0 * (cornerNoise3D + cornerNoise3D2 + cornerNoise3D3);
    }
    
    public double getValue(final double x, final double y, final double z) {
        final double d = 0.3333333333333333;
        final double d2 = (x + y + z) * 0.3333333333333333;
        final int floor = Mth.floor(x + d2);
        final int floor2 = Mth.floor(y + d2);
        final int floor3 = Mth.floor(z + d2);
        final double d3 = 0.16666666666666666;
        final double d4 = (floor + floor2 + floor3) * 0.16666666666666666;
        final double d5 = floor - d4;
        final double d6 = floor2 - d4;
        final double d7 = floor3 - d4;
        final double d8 = x - d5;
        final double d9 = y - d6;
        final double d10 = z - d7;
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        int i6;
        if (d8 >= d9) {
            if (d9 >= d10) {
                i = 1;
                i2 = 0;
                i3 = 0;
                i4 = 1;
                i5 = 1;
                i6 = 0;
            }
            else if (d8 >= d10) {
                i = 1;
                i2 = 0;
                i3 = 0;
                i4 = 1;
                i5 = 0;
                i6 = 1;
            }
            else {
                i = 0;
                i2 = 0;
                i3 = 1;
                i4 = 1;
                i5 = 0;
                i6 = 1;
            }
        }
        else if (d9 < d10) {
            i = 0;
            i2 = 0;
            i3 = 1;
            i4 = 0;
            i5 = 1;
            i6 = 1;
        }
        else if (d8 < d10) {
            i = 0;
            i2 = 1;
            i3 = 0;
            i4 = 0;
            i5 = 1;
            i6 = 1;
        }
        else {
            i = 0;
            i2 = 1;
            i3 = 0;
            i4 = 1;
            i5 = 1;
            i6 = 0;
        }
        final double d11 = d8 - i + 0.16666666666666666;
        final double d12 = d9 - i2 + 0.16666666666666666;
        final double d13 = d10 - i3 + 0.16666666666666666;
        final double d14 = d8 - i4 + 0.3333333333333333;
        final double d15 = d9 - i5 + 0.3333333333333333;
        final double d16 = d10 - i6 + 0.3333333333333333;
        final double d17 = d8 - 1.0 + 0.5;
        final double d18 = d9 - 1.0 + 0.5;
        final double d19 = d10 - 1.0 + 0.5;
        final int i7 = floor & 0xFF;
        final int i8 = floor2 & 0xFF;
        final int i9 = floor3 & 0xFF;
        final int i10 = this.p(i7 + this.p(i8 + this.p(i9))) % 12;
        final int i11 = this.p(i7 + i + this.p(i8 + i2 + this.p(i9 + i3))) % 12;
        final int i12 = this.p(i7 + i4 + this.p(i8 + i5 + this.p(i9 + i6))) % 12;
        final int i13 = this.p(i7 + 1 + this.p(i8 + 1 + this.p(i9 + 1))) % 12;
        final double cornerNoise3D = this.getCornerNoise3D(i10, d8, d9, d10, 0.6);
        final double cornerNoise3D2 = this.getCornerNoise3D(i11, d11, d12, d13, 0.6);
        final double cornerNoise3D3 = this.getCornerNoise3D(i12, d14, d15, d16, 0.6);
        final double cornerNoise3D4 = this.getCornerNoise3D(i13, d17, d18, d19, 0.6);
        return 32.0 * (cornerNoise3D + cornerNoise3D2 + cornerNoise3D3 + cornerNoise3D4);
    }
    
    static {
        GRADIENT = new int[][] { { 1, 1, 0 }, { -1, 1, 0 }, { 1, -1, 0 }, { -1, -1, 0 }, { 1, 0, 1 }, { -1, 0, 1 }, { 1, 0, -1 }, { -1, 0, -1 }, { 0, 1, 1 }, { 0, -1, 1 }, { 0, 1, -1 }, { 0, -1, -1 }, { 1, 1, 0 }, { 0, -1, 1 }, { -1, 1, 0 }, { 0, -1, -1 } };
        SQRT_3 = Math.sqrt(3.0);
        F2 = 0.5 * (SimplexNoise.SQRT_3 - 1.0);
        G2 = (3.0 - SimplexNoise.SQRT_3) / 6.0;
    }
}
