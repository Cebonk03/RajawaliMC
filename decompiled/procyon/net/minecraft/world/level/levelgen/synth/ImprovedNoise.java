// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class ImprovedNoise
{
    private static final float SHIFT_UP_EPSILON = 1.0E-7f;
    private final byte[] p;
    public final double xo;
    public final double yo;
    public final double zo;
    private static final double[] FLAT_SIMPLEX_GRAD;
    
    public ImprovedNoise(final RandomSource random) {
        this.xo = random.nextDouble() * 256.0;
        this.yo = random.nextDouble() * 256.0;
        this.zo = random.nextDouble() * 256.0;
        this.p = new byte[256];
        for (int i = 0; i < 256; ++i) {
            this.p[i] = (byte)i;
        }
        for (int i = 0; i < 256; ++i) {
            final int randomInt = random.nextInt(256 - i);
            final byte b = this.p[i];
            this.p[i] = this.p[i + randomInt];
            this.p[i + randomInt] = b;
        }
    }
    
    public double noise(final double x, final double y, final double z) {
        return this.noise(x, y, z, 0.0, 0.0);
    }
    
    @Deprecated
    public double noise(final double x, final double y, final double z, final double yScale, final double yMax) {
        final double d = x + this.xo;
        final double d2 = y + this.yo;
        final double d3 = z + this.zo;
        final int floor = Mth.floor(d);
        final int floor2 = Mth.floor(d2);
        final int floor3 = Mth.floor(d3);
        final double d4 = d - floor;
        final double d5 = d2 - floor2;
        final double d6 = d3 - floor3;
        double d8;
        if (yScale != 0.0) {
            double d7;
            if (yMax >= 0.0 && yMax < d5) {
                d7 = yMax;
            }
            else {
                d7 = d5;
            }
            d8 = Mth.floor(d7 / yScale + 1.0000000116860974E-7) * yScale;
        }
        else {
            d8 = 0.0;
        }
        return this.sampleAndLerp(floor, floor2, floor3, d4, d5 - d8, d6, d5);
    }
    
    public double noiseWithDerivative(final double x, final double y, final double z, final double[] values) {
        final double d = x + this.xo;
        final double d2 = y + this.yo;
        final double d3 = z + this.zo;
        final int floor = Mth.floor(d);
        final int floor2 = Mth.floor(d2);
        final int floor3 = Mth.floor(d3);
        final double d4 = d - floor;
        final double d5 = d2 - floor2;
        final double d6 = d3 - floor3;
        return this.sampleWithDerivative(floor, floor2, floor3, d4, d5, d6, values);
    }
    
    private static double gradDot(final int gradIndex, final double xFactor, final double yFactor, final double zFactor) {
        return SimplexNoise.dot(SimplexNoise.GRADIENT[gradIndex & 0xF], xFactor, yFactor, zFactor);
    }
    
    private int p(final int index) {
        return this.p[index & 0xFF] & 0xFF;
    }
    
    private double sampleAndLerp(final int sectionX, final int sectionY, final int sectionZ, final double localX, final double localY, final double localZ, final double fadeLocalY) {
        final int var0 = sectionX & 0xFF;
        final int var2 = sectionX + 1 & 0xFF;
        final int var3 = this.p[var0] & 0xFF;
        final int var4 = this.p[var2] & 0xFF;
        final int var5 = var3 + sectionY & 0xFF;
        final int var6 = var4 + sectionY & 0xFF;
        final int var7 = var3 + sectionY + 1 & 0xFF;
        final int var8 = var4 + sectionY + 1 & 0xFF;
        final int var9 = this.p[var5] & 0xFF;
        final int var10 = this.p[var6] & 0xFF;
        final int var11 = this.p[var7] & 0xFF;
        final int var12 = this.p[var8] & 0xFF;
        final int var13 = var9 + sectionZ & 0xFF;
        final int var14 = var10 + sectionZ & 0xFF;
        final int var15 = var11 + sectionZ & 0xFF;
        final int var16 = var12 + sectionZ & 0xFF;
        final int var17 = var9 + sectionZ + 1 & 0xFF;
        final int var18 = var10 + sectionZ + 1 & 0xFF;
        final int var19 = var11 + sectionZ + 1 & 0xFF;
        final int var20 = var12 + sectionZ + 1 & 0xFF;
        final int var21 = (this.p[var13] & 0xF) << 2;
        final int var22 = (this.p[var14] & 0xF) << 2;
        final int var23 = (this.p[var15] & 0xF) << 2;
        final int var24 = (this.p[var16] & 0xF) << 2;
        final int var25 = (this.p[var17] & 0xF) << 2;
        final int var26 = (this.p[var18] & 0xF) << 2;
        final int var27 = (this.p[var19] & 0xF) << 2;
        final int var28 = (this.p[var20] & 0xF) << 2;
        final double var29 = localX - 1.0;
        final double var30 = localY - 1.0;
        final double var31 = localZ - 1.0;
        final double var32 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var21] * localX + ImprovedNoise.FLAT_SIMPLEX_GRAD[var21 | 0x1] * localY + ImprovedNoise.FLAT_SIMPLEX_GRAD[var21 | 0x2] * localZ;
        final double var33 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var22] * var29 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var22 | 0x1] * localY + ImprovedNoise.FLAT_SIMPLEX_GRAD[var22 | 0x2] * localZ;
        final double var34 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var23] * localX + ImprovedNoise.FLAT_SIMPLEX_GRAD[var23 | 0x1] * var30 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var23 | 0x2] * localZ;
        final double var35 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var24] * var29 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var24 | 0x1] * var30 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var24 | 0x2] * localZ;
        final double var36 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var25] * localX + ImprovedNoise.FLAT_SIMPLEX_GRAD[var25 | 0x1] * localY + ImprovedNoise.FLAT_SIMPLEX_GRAD[var25 | 0x2] * var31;
        final double var37 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var26] * var29 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var26 | 0x1] * localY + ImprovedNoise.FLAT_SIMPLEX_GRAD[var26 | 0x2] * var31;
        final double var38 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var27] * localX + ImprovedNoise.FLAT_SIMPLEX_GRAD[var27 | 0x1] * var30 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var27 | 0x2] * var31;
        final double var39 = ImprovedNoise.FLAT_SIMPLEX_GRAD[var28] * var29 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var28 | 0x1] * var30 + ImprovedNoise.FLAT_SIMPLEX_GRAD[var28 | 0x2] * var31;
        final double var40 = localX * 6.0 - 15.0;
        final double var41 = fadeLocalY * 6.0 - 15.0;
        final double var42 = localZ * 6.0 - 15.0;
        final double var43 = localX * var40 + 10.0;
        final double var44 = fadeLocalY * var41 + 10.0;
        final double var45 = localZ * var42 + 10.0;
        final double var46 = localX * localX * localX * var43;
        final double var47 = fadeLocalY * fadeLocalY * fadeLocalY * var44;
        final double var48 = localZ * localZ * localZ * var45;
        final double var49 = var32 + var46 * (var33 - var32);
        final double var50 = var38 + var46 * (var39 - var38);
        final double var51 = var36 + var46 * (var37 - var36);
        final double var52 = var34 + var46 * (var35 - var34);
        final double var53 = var50 - var51;
        final double var54 = var47 * (var52 - var49);
        final double var55 = var47 * var53;
        final double var56 = var49 + var54;
        final double var57 = var51 + var55;
        return var56 + var48 * (var57 - var56);
    }
    
    private double sampleWithDerivative(final int gridX, final int gridY, final int gridZ, final double deltaX, final double deltaY, final double deltaZ, final double[] noiseValues) {
        final int i = this.p(gridX);
        final int i2 = this.p(gridX + 1);
        final int i3 = this.p(i + gridY);
        final int i4 = this.p(i + gridY + 1);
        final int i5 = this.p(i2 + gridY);
        final int i6 = this.p(i2 + gridY + 1);
        final int i7 = this.p(i3 + gridZ);
        final int i8 = this.p(i5 + gridZ);
        final int i9 = this.p(i4 + gridZ);
        final int i10 = this.p(i6 + gridZ);
        final int i11 = this.p(i3 + gridZ + 1);
        final int i12 = this.p(i5 + gridZ + 1);
        final int i13 = this.p(i4 + gridZ + 1);
        final int i14 = this.p(i6 + gridZ + 1);
        final int[] ints = SimplexNoise.GRADIENT[i7 & 0xF];
        final int[] ints2 = SimplexNoise.GRADIENT[i8 & 0xF];
        final int[] ints3 = SimplexNoise.GRADIENT[i9 & 0xF];
        final int[] ints4 = SimplexNoise.GRADIENT[i10 & 0xF];
        final int[] ints5 = SimplexNoise.GRADIENT[i11 & 0xF];
        final int[] ints6 = SimplexNoise.GRADIENT[i12 & 0xF];
        final int[] ints7 = SimplexNoise.GRADIENT[i13 & 0xF];
        final int[] ints8 = SimplexNoise.GRADIENT[i14 & 0xF];
        final double d = SimplexNoise.dot(ints, deltaX, deltaY, deltaZ);
        final double d2 = SimplexNoise.dot(ints2, deltaX - 1.0, deltaY, deltaZ);
        final double d3 = SimplexNoise.dot(ints3, deltaX, deltaY - 1.0, deltaZ);
        final double d4 = SimplexNoise.dot(ints4, deltaX - 1.0, deltaY - 1.0, deltaZ);
        final double d5 = SimplexNoise.dot(ints5, deltaX, deltaY, deltaZ - 1.0);
        final double d6 = SimplexNoise.dot(ints6, deltaX - 1.0, deltaY, deltaZ - 1.0);
        final double d7 = SimplexNoise.dot(ints7, deltaX, deltaY - 1.0, deltaZ - 1.0);
        final double d8 = SimplexNoise.dot(ints8, deltaX - 1.0, deltaY - 1.0, deltaZ - 1.0);
        final double d9 = Mth.smoothstep(deltaX);
        final double d10 = Mth.smoothstep(deltaY);
        final double d11 = Mth.smoothstep(deltaZ);
        final double d12 = Mth.lerp3(d9, d10, d11, ints[0], ints2[0], ints3[0], ints4[0], ints5[0], ints6[0], ints7[0], ints8[0]);
        final double d13 = Mth.lerp3(d9, d10, d11, ints[1], ints2[1], ints3[1], ints4[1], ints5[1], ints6[1], ints7[1], ints8[1]);
        final double d14 = Mth.lerp3(d9, d10, d11, ints[2], ints2[2], ints3[2], ints4[2], ints5[2], ints6[2], ints7[2], ints8[2]);
        final double d15 = Mth.lerp2(d10, d11, d2 - d, d4 - d3, d6 - d5, d8 - d7);
        final double d16 = Mth.lerp2(d11, d9, d3 - d, d7 - d5, d4 - d2, d8 - d6);
        final double d17 = Mth.lerp2(d9, d10, d5 - d, d6 - d2, d7 - d3, d8 - d4);
        final double d18 = Mth.smoothstepDerivative(deltaX);
        final double d19 = Mth.smoothstepDerivative(deltaY);
        final double d20 = Mth.smoothstepDerivative(deltaZ);
        final double d21 = d12 + d18 * d15;
        final double d22 = d13 + d19 * d16;
        final double d23 = d14 + d20 * d17;
        final int n = 0;
        noiseValues[n] += d21;
        final int n2 = 1;
        noiseValues[n2] += d22;
        final int n3 = 2;
        noiseValues[n3] += d23;
        return Mth.lerp3(d9, d10, d11, d, d2, d3, d4, d5, d6, d7, d8);
    }
    
    @VisibleForTesting
    public void parityConfigString(final StringBuilder builder) {
        NoiseUtils.parityNoiseOctaveConfigString(builder, this.xo, this.yo, this.zo, this.p);
    }
    
    static {
        FLAT_SIMPLEX_GRAD = new double[] { 1.0, 1.0, 0.0, 0.0, -1.0, 1.0, 0.0, 0.0, 1.0, -1.0, 0.0, 0.0, -1.0, -1.0, 0.0, 0.0, 1.0, 0.0, 1.0, 0.0, -1.0, 0.0, 1.0, 0.0, 1.0, 0.0, -1.0, 0.0, -1.0, 0.0, -1.0, 0.0, 0.0, 1.0, 1.0, 0.0, 0.0, -1.0, 1.0, 0.0, 0.0, 1.0, -1.0, 0.0, 0.0, -1.0, -1.0, 0.0, 1.0, 1.0, 0.0, 0.0, 0.0, -1.0, 1.0, 0.0, -1.0, 1.0, 0.0, 0.0, 0.0, -1.0, -1.0, 0.0 };
    }
}
