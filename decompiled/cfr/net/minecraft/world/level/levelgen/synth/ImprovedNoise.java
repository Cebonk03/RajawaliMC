/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.NoiseUtils;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

public final class ImprovedNoise {
    private static final float SHIFT_UP_EPSILON = 1.0E-7f;
    private final byte[] p;
    public final double xo;
    public final double yo;
    public final double zo;
    private static final double[] FLAT_SIMPLEX_GRAD = new double[]{1.0, 1.0, 0.0, 0.0, -1.0, 1.0, 0.0, 0.0, 1.0, -1.0, 0.0, 0.0, -1.0, -1.0, 0.0, 0.0, 1.0, 0.0, 1.0, 0.0, -1.0, 0.0, 1.0, 0.0, 1.0, 0.0, -1.0, 0.0, -1.0, 0.0, -1.0, 0.0, 0.0, 1.0, 1.0, 0.0, 0.0, -1.0, 1.0, 0.0, 0.0, 1.0, -1.0, 0.0, 0.0, -1.0, -1.0, 0.0, 1.0, 1.0, 0.0, 0.0, 0.0, -1.0, 1.0, 0.0, -1.0, 1.0, 0.0, 0.0, 0.0, -1.0, -1.0, 0.0};
    private static transient /* synthetic */ String vGqrKveGqe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public ImprovedNoise(RandomSource random) {
        int i;
        this.xo = random.nextDouble() * 256.0;
        this.yo = random.nextDouble() * 256.0;
        this.zo = random.nextDouble() * 256.0;
        this.p = new byte[256];
        for (i = 0; i < 256; ++i) {
            this.p[i] = (byte)i;
        }
        for (i = 0; i < 256; ++i) {
            int randomInt = random.nextInt(256 - i);
            byte b = this.p[i];
            this.p[i] = this.p[i + randomInt];
            this.p[i + randomInt] = b;
        }
    }

    public double noise(double x, double y, double z) {
        return this.noise(x, y, z, 0.0, 0.0);
    }

    @Deprecated
    public double noise(double x, double y, double z, double yScale, double yMax) {
        double d7;
        double d = x + this.xo;
        double d1 = y + this.yo;
        double d2 = z + this.zo;
        int floor = Mth.floor(d);
        int floor1 = Mth.floor(d1);
        int floor2 = Mth.floor(d2);
        double d3 = d - (double)floor;
        double d4 = d1 - (double)floor1;
        double d5 = d2 - (double)floor2;
        if (yScale != 0.0) {
            double d6 = yMax >= 0.0 && yMax < d4 ? yMax : d4;
            d7 = (double)Mth.floor(d6 / yScale + (double)1.0E-7f) * yScale;
        } else {
            d7 = 0.0;
        }
        return this.sampleAndLerp(floor, floor1, floor2, d3, d4 - d7, d5, d4);
    }

    public double noiseWithDerivative(double x, double y, double z, double[] values) {
        double d = x + this.xo;
        double d1 = y + this.yo;
        double d2 = z + this.zo;
        int floor = Mth.floor(d);
        int floor1 = Mth.floor(d1);
        int floor2 = Mth.floor(d2);
        double d3 = d - (double)floor;
        double d4 = d1 - (double)floor1;
        double d5 = d2 - (double)floor2;
        return this.sampleWithDerivative(floor, floor1, floor2, d3, d4, d5, values);
    }

    private static double gradDot(int gradIndex, double xFactor, double yFactor, double zFactor) {
        return SimplexNoise.dot(SimplexNoise.GRADIENT[gradIndex & 0xF], xFactor, yFactor, zFactor);
    }

    private int p(int index) {
        return this.p[index & 0xFF] & 0xFF;
    }

    private double sampleAndLerp(int sectionX, int sectionY, int sectionZ, double localX, double localY, double localZ, double fadeLocalY) {
        int var0 = sectionX & 0xFF;
        int var1 = sectionX + 1 & 0xFF;
        int var2 = this.p[var0] & 0xFF;
        int var3 = this.p[var1] & 0xFF;
        int var4 = var2 + sectionY & 0xFF;
        int var5 = var3 + sectionY & 0xFF;
        int var6 = var2 + sectionY + 1 & 0xFF;
        int var7 = var3 + sectionY + 1 & 0xFF;
        int var8 = this.p[var4] & 0xFF;
        int var9 = this.p[var5] & 0xFF;
        int var10 = this.p[var6] & 0xFF;
        int var11 = this.p[var7] & 0xFF;
        int var12 = var8 + sectionZ & 0xFF;
        int var13 = var9 + sectionZ & 0xFF;
        int var14 = var10 + sectionZ & 0xFF;
        int var15 = var11 + sectionZ & 0xFF;
        int var16 = var8 + sectionZ + 1 & 0xFF;
        int var17 = var9 + sectionZ + 1 & 0xFF;
        int var18 = var10 + sectionZ + 1 & 0xFF;
        int var19 = var11 + sectionZ + 1 & 0xFF;
        int var20 = (this.p[var12] & 0xF) << 2;
        int var21 = (this.p[var13] & 0xF) << 2;
        int var22 = (this.p[var14] & 0xF) << 2;
        int var23 = (this.p[var15] & 0xF) << 2;
        int var24 = (this.p[var16] & 0xF) << 2;
        int var25 = (this.p[var17] & 0xF) << 2;
        int var26 = (this.p[var18] & 0xF) << 2;
        int var27 = (this.p[var19] & 0xF) << 2;
        double var60 = localX - 1.0;
        double var61 = localY - 1.0;
        double var62 = localZ - 1.0;
        double var87 = FLAT_SIMPLEX_GRAD[var20] * localX + FLAT_SIMPLEX_GRAD[var20 | 1] * localY + FLAT_SIMPLEX_GRAD[var20 | 2] * localZ;
        double var88 = FLAT_SIMPLEX_GRAD[var21] * var60 + FLAT_SIMPLEX_GRAD[var21 | 1] * localY + FLAT_SIMPLEX_GRAD[var21 | 2] * localZ;
        double var89 = FLAT_SIMPLEX_GRAD[var22] * localX + FLAT_SIMPLEX_GRAD[var22 | 1] * var61 + FLAT_SIMPLEX_GRAD[var22 | 2] * localZ;
        double var90 = FLAT_SIMPLEX_GRAD[var23] * var60 + FLAT_SIMPLEX_GRAD[var23 | 1] * var61 + FLAT_SIMPLEX_GRAD[var23 | 2] * localZ;
        double var91 = FLAT_SIMPLEX_GRAD[var24] * localX + FLAT_SIMPLEX_GRAD[var24 | 1] * localY + FLAT_SIMPLEX_GRAD[var24 | 2] * var62;
        double var92 = FLAT_SIMPLEX_GRAD[var25] * var60 + FLAT_SIMPLEX_GRAD[var25 | 1] * localY + FLAT_SIMPLEX_GRAD[var25 | 2] * var62;
        double var93 = FLAT_SIMPLEX_GRAD[var26] * localX + FLAT_SIMPLEX_GRAD[var26 | 1] * var61 + FLAT_SIMPLEX_GRAD[var26 | 2] * var62;
        double var94 = FLAT_SIMPLEX_GRAD[var27] * var60 + FLAT_SIMPLEX_GRAD[var27 | 1] * var61 + FLAT_SIMPLEX_GRAD[var27 | 2] * var62;
        double var95 = localX * 6.0 - 15.0;
        double var96 = fadeLocalY * 6.0 - 15.0;
        double var97 = localZ * 6.0 - 15.0;
        double var98 = localX * var95 + 10.0;
        double var99 = fadeLocalY * var96 + 10.0;
        double var100 = localZ * var97 + 10.0;
        double var101 = localX * localX * localX * var98;
        double var102 = fadeLocalY * fadeLocalY * fadeLocalY * var99;
        double var103 = localZ * localZ * localZ * var100;
        double var113 = var87 + var101 * (var88 - var87);
        double var114 = var93 + var101 * (var94 - var93);
        double var115 = var91 + var101 * (var92 - var91);
        double var116 = var89 + var101 * (var90 - var89);
        double var117 = var114 - var115;
        double var118 = var102 * (var116 - var113);
        double var119 = var102 * var117;
        double var120 = var113 + var118;
        double var121 = var115 + var119;
        return var120 + var103 * (var121 - var120);
    }

    private double sampleWithDerivative(int gridX, int gridY, int gridZ, double deltaX, double deltaY, double deltaZ, double[] noiseValues) {
        int i = this.p(gridX);
        int i1 = this.p(gridX + 1);
        int i2 = this.p(i + gridY);
        int i3 = this.p(i + gridY + 1);
        int i4 = this.p(i1 + gridY);
        int i5 = this.p(i1 + gridY + 1);
        int i6 = this.p(i2 + gridZ);
        int i7 = this.p(i4 + gridZ);
        int i8 = this.p(i3 + gridZ);
        int i9 = this.p(i5 + gridZ);
        int i10 = this.p(i2 + gridZ + 1);
        int i11 = this.p(i4 + gridZ + 1);
        int i12 = this.p(i3 + gridZ + 1);
        int i13 = this.p(i5 + gridZ + 1);
        int[] ints = SimplexNoise.GRADIENT[i6 & 0xF];
        int[] ints1 = SimplexNoise.GRADIENT[i7 & 0xF];
        int[] ints2 = SimplexNoise.GRADIENT[i8 & 0xF];
        int[] ints3 = SimplexNoise.GRADIENT[i9 & 0xF];
        int[] ints4 = SimplexNoise.GRADIENT[i10 & 0xF];
        int[] ints5 = SimplexNoise.GRADIENT[i11 & 0xF];
        int[] ints6 = SimplexNoise.GRADIENT[i12 & 0xF];
        int[] ints7 = SimplexNoise.GRADIENT[i13 & 0xF];
        double d = SimplexNoise.dot(ints, deltaX, deltaY, deltaZ);
        double d1 = SimplexNoise.dot(ints1, deltaX - 1.0, deltaY, deltaZ);
        double d2 = SimplexNoise.dot(ints2, deltaX, deltaY - 1.0, deltaZ);
        double d3 = SimplexNoise.dot(ints3, deltaX - 1.0, deltaY - 1.0, deltaZ);
        double d4 = SimplexNoise.dot(ints4, deltaX, deltaY, deltaZ - 1.0);
        double d5 = SimplexNoise.dot(ints5, deltaX - 1.0, deltaY, deltaZ - 1.0);
        double d6 = SimplexNoise.dot(ints6, deltaX, deltaY - 1.0, deltaZ - 1.0);
        double d7 = SimplexNoise.dot(ints7, deltaX - 1.0, deltaY - 1.0, deltaZ - 1.0);
        double d8 = Mth.smoothstep(deltaX);
        double d9 = Mth.smoothstep(deltaY);
        double d10 = Mth.smoothstep(deltaZ);
        double d11 = Mth.lerp3(d8, d9, d10, ints[0], ints1[0], ints2[0], ints3[0], ints4[0], ints5[0], ints6[0], ints7[0]);
        double d12 = Mth.lerp3(d8, d9, d10, ints[1], ints1[1], ints2[1], ints3[1], ints4[1], ints5[1], ints6[1], ints7[1]);
        double d13 = Mth.lerp3(d8, d9, d10, ints[2], ints1[2], ints2[2], ints3[2], ints4[2], ints5[2], ints6[2], ints7[2]);
        double d14 = Mth.lerp2(d9, d10, d1 - d, d3 - d2, d5 - d4, d7 - d6);
        double d15 = Mth.lerp2(d10, d8, d2 - d, d6 - d4, d3 - d1, d7 - d5);
        double d16 = Mth.lerp2(d8, d9, d4 - d, d5 - d1, d6 - d2, d7 - d3);
        double d17 = Mth.smoothstepDerivative(deltaX);
        double d18 = Mth.smoothstepDerivative(deltaY);
        double d19 = Mth.smoothstepDerivative(deltaZ);
        double d20 = d11 + d17 * d14;
        double d21 = d12 + d18 * d15;
        double d22 = d13 + d19 * d16;
        noiseValues[0] = noiseValues[0] + d20;
        noiseValues[1] = noiseValues[1] + d21;
        noiseValues[2] = noiseValues[2] + d22;
        return Mth.lerp3(d8, d9, d10, d, d1, d2, d3, d4, d5, d6, d7);
    }

    @VisibleForTesting
    public void parityConfigString(StringBuilder builder) {
        NoiseUtils.parityNoiseOctaveConfigString(builder, this.xo, this.yo, this.zo, this.p);
    }
}

