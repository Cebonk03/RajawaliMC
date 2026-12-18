// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import org.apache.commons.lang3.math.Fraction;
import org.joml.Quaternionf;
import java.util.Locale;
import java.util.stream.IntStream;
import java.util.function.IntPredicate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.UUID;
import net.minecraft.core.Vec3i;
import org.apache.commons.lang3.math.NumberUtils;
import org.joml.Vector3f;

public class Mth
{
    private static final long UUID_VERSION = 61440L;
    private static final long UUID_VERSION_TYPE_4 = 16384L;
    private static final long UUID_VARIANT = -4611686018427387904L;
    private static final long UUID_VARIANT_2 = Long.MIN_VALUE;
    public static final float PI = 3.1415927f;
    public static final float HALF_PI = 1.5707964f;
    public static final float TWO_PI = 6.2831855f;
    public static final float DEG_TO_RAD = 0.017453292f;
    public static final float RAD_TO_DEG = 57.295776f;
    public static final float EPSILON = 1.0E-5f;
    public static final float SQRT_OF_TWO;
    public static final Vector3f Y_AXIS;
    public static final Vector3f X_AXIS;
    public static final Vector3f Z_AXIS;
    private static final int SIN_QUANTIZATION = 65536;
    private static final int SIN_MASK = 65535;
    private static final int COS_OFFSET = 16384;
    private static final double SIN_SCALE = 10430.378350470453;
    private static final float[] SIN;
    private static final RandomSource RANDOM;
    private static final int[] MULTIPLY_DE_BRUIJN_BIT_POSITION;
    private static final double ONE_SIXTH = 0.16666666666666666;
    private static final int FRAC_EXP = 8;
    private static final int LUT_SIZE = 257;
    private static final double FRAC_BIAS;
    private static final double[] ASIN_TAB;
    private static final double[] COS_TAB;
    
    public static float sin(final double value) {
        return Mth.SIN[(int)((long)(value * 10430.378350470453) & 0xFFFFL)];
    }
    
    public static float cos(final double value) {
        return Mth.SIN[(int)((long)(value * 10430.378350470453 + 16384.0) & 0xFFFFL)];
    }
    
    public static float sqrt(final float value) {
        return (float)Math.sqrt(value);
    }
    
    public static int floor(final float value) {
        final int i = (int)value;
        return (value < i) ? (i - 1) : i;
    }
    
    public static int floor(final double value) {
        final int i = (int)value;
        return (value < i) ? (i - 1) : i;
    }
    
    public static long lfloor(final double value) {
        final long l = (long)value;
        return (value < l) ? (l - 1L) : l;
    }
    
    public static float abs(final float value) {
        return Math.abs(value);
    }
    
    public static int abs(final int value) {
        return Math.abs(value);
    }
    
    public static int ceil(final float value) {
        final int i = (int)value;
        return (value > i) ? (i + 1) : i;
    }
    
    public static int ceil(final double value) {
        final int i = (int)value;
        return (value > i) ? (i + 1) : i;
    }
    
    public static long ceilLong(final double value) {
        final long l = (long)value;
        return (value > l) ? (l + 1L) : l;
    }
    
    public static int clamp(final int value, final int min, final int max) {
        return Math.min(Math.max(value, min), max);
    }
    
    public static long clamp(final long value, final long min, final long max) {
        return Math.min(Math.max(value, min), max);
    }
    
    public static float clamp(final float value, final float min, final float max) {
        return (value < min) ? min : Math.min(value, max);
    }
    
    public static double clamp(final double value, final double min, final double max) {
        return (value < min) ? min : Math.min(value, max);
    }
    
    public static double clampedLerp(final double start, final double end, final double delta) {
        if (start < 0.0) {
            return end;
        }
        return (start > 1.0) ? delta : lerp(start, end, delta);
    }
    
    public static float clampedLerp(final float start, final float end, final float delta) {
        if (start < 0.0f) {
            return end;
        }
        return (start > 1.0f) ? delta : lerp(start, end, delta);
    }
    
    public static int absMax(final int i, final int i1) {
        return Math.max(Math.abs(i), Math.abs(i1));
    }
    
    public static float absMax(final float f, final float f1) {
        return Math.max(Math.abs(f), Math.abs(f1));
    }
    
    public static double absMax(final double x, final double y) {
        return Math.max(Math.abs(x), Math.abs(y));
    }
    
    public static int chessboardDistance(final int i, final int i1, final int i2, final int i3) {
        return absMax(i2 - i, i3 - i1);
    }
    
    public static int floorDiv(final int dividend, final int divisor) {
        return Math.floorDiv(dividend, divisor);
    }
    
    public static int nextInt(final RandomSource random, final int minimum, final int maximum) {
        return (minimum >= maximum) ? minimum : (random.nextInt(maximum - minimum + 1) + minimum);
    }
    
    public static float nextFloat(final RandomSource random, final float minimum, final float maximum) {
        return (minimum >= maximum) ? minimum : (random.nextFloat() * (maximum - minimum) + minimum);
    }
    
    public static double nextDouble(final RandomSource random, final double minimum, final double maximum) {
        return (minimum >= maximum) ? minimum : (random.nextDouble() * (maximum - minimum) + minimum);
    }
    
    public static boolean equal(final float x, final float y) {
        return Math.abs(y - x) < 1.0E-5f;
    }
    
    public static boolean equal(final double x, final double y) {
        return Math.abs(y - x) < 9.999999747378752E-6;
    }
    
    public static int positiveModulo(final int x, final int y) {
        return Math.floorMod(x, y);
    }
    
    public static float positiveModulo(final float numerator, final float denominator) {
        return (numerator % denominator + denominator) % denominator;
    }
    
    public static double positiveModulo(final double numerator, final double denominator) {
        return (numerator % denominator + denominator) % denominator;
    }
    
    public static boolean isMultipleOf(final int number, final int multiple) {
        return number % multiple == 0;
    }
    
    public static byte packDegrees(final float degrees) {
        return (byte)floor(degrees * 256.0f / 360.0f);
    }
    
    public static float unpackDegrees(final byte degrees) {
        return degrees * 360 / 256.0f;
    }
    
    public static int wrapDegrees(final int angle) {
        int i = angle % 360;
        if (i >= 180) {
            i -= 360;
        }
        if (i < -180) {
            i += 360;
        }
        return i;
    }
    
    public static float wrapDegrees(final long angle) {
        float f = (float)(angle % 360L);
        if (f >= 180.0f) {
            f -= 360.0f;
        }
        if (f < -180.0f) {
            f += 360.0f;
        }
        return f;
    }
    
    public static float wrapDegrees(final float value) {
        final int intDegrees = (int)value;
        int wrappedDegrees = intDegrees % 360;
        if (wrappedDegrees >= 180) {
            wrappedDegrees -= 360;
        }
        else if (wrappedDegrees < -180) {
            wrappedDegrees += 360;
        }
        return wrappedDegrees + (value - intDegrees);
    }
    
    public static double wrapDegrees(final double value) {
        double d = value % 360.0;
        if (d >= 180.0) {
            d -= 360.0;
        }
        if (d < -180.0) {
            d += 360.0;
        }
        return d;
    }
    
    public static float degreesDifference(final float start, final float end) {
        return wrapDegrees(end - start);
    }
    
    public static float degreesDifferenceAbs(final float start, final float end) {
        return abs(degreesDifference(start, end));
    }
    
    public static float rotateIfNecessary(final float rotationToAdjust, final float actualRotation, final float maxDifference) {
        final float f = degreesDifference(rotationToAdjust, actualRotation);
        final float f2 = clamp(f, -maxDifference, maxDifference);
        return actualRotation - f2;
    }
    
    public static float approach(final float value, final float limit, float stepSize) {
        stepSize = abs(stepSize);
        return (value < limit) ? clamp(value + stepSize, value, limit) : clamp(value - stepSize, limit, value);
    }
    
    public static float approachDegrees(final float angle, final float limit, final float stepSize) {
        final float f = degreesDifference(angle, limit);
        return approach(angle, angle + f, stepSize);
    }
    
    public static int getInt(final String value, final int defaultValue) {
        return NumberUtils.toInt(value, defaultValue);
    }
    
    public static int smallestEncompassingPowerOfTwo(final int value) {
        int i = value - 1;
        i |= i >> 1;
        i |= i >> 2;
        i |= i >> 4;
        i |= i >> 8;
        i |= i >> 16;
        return i + 1;
    }
    
    public static int smallestSquareSide(final int itemCount) {
        if (itemCount < 0) {
            throw new IllegalArgumentException("itemCount must be greater than or equal to zero");
        }
        return ceil(Math.sqrt(itemCount));
    }
    
    public static boolean isPowerOfTwo(final int value) {
        return value != 0 && (value & value - 1) == 0x0;
    }
    
    public static int ceillog2(int value) {
        value = (isPowerOfTwo(value) ? value : smallestEncompassingPowerOfTwo(value));
        return Mth.MULTIPLY_DE_BRUIJN_BIT_POSITION[(int)(value * 125613361L >> 27) & 0x1F];
    }
    
    public static int log2(final int value) {
        return ceillog2(value) - (isPowerOfTwo(value) ? 0 : 1);
    }
    
    public static float frac(final float number) {
        return number - floor(number);
    }
    
    public static double frac(final double number) {
        return number - lfloor(number);
    }
    
    @Deprecated
    public static long getSeed(final Vec3i pos) {
        return getSeed(pos.getX(), pos.getY(), pos.getZ());
    }
    
    @Deprecated
    public static long getSeed(final int x, final int y, final int z) {
        long l = (long)(x * 3129871) ^ z * 116129781L ^ (long)y;
        l = l * l * 42317861L + l * 11L;
        return l >> 16;
    }
    
    public static UUID createInsecureUUID(final RandomSource random) {
        final long l = (random.nextLong() & 0xFFFFFFFFFFFF0FFFL) | 0x4000L;
        final long l2 = (random.nextLong() & 0x3FFFFFFFFFFFFFFFL) | Long.MIN_VALUE;
        return new UUID(l, l2);
    }
    
    public static UUID createInsecureUUID() {
        return createInsecureUUID(Mth.RANDOM);
    }
    
    public static double inverseLerp(final double delta, final double start, final double end) {
        return (delta - start) / (end - start);
    }
    
    public static float inverseLerp(final float delta, final float start, final float end) {
        return (delta - start) / (end - start);
    }
    
    public static boolean rayIntersectsAABB(final Vec3 start, final Vec3 end, final AABB boundingBox) {
        final double d = (boundingBox.minX + boundingBox.maxX) * 0.5;
        final double d2 = (boundingBox.maxX - boundingBox.minX) * 0.5;
        final double d3 = start.x - d;
        if (Math.abs(d3) > d2 && d3 * end.x >= 0.0) {
            return false;
        }
        final double d4 = (boundingBox.minY + boundingBox.maxY) * 0.5;
        final double d5 = (boundingBox.maxY - boundingBox.minY) * 0.5;
        final double d6 = start.y - d4;
        if (Math.abs(d6) > d5 && d6 * end.y >= 0.0) {
            return false;
        }
        final double d7 = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
        final double d8 = (boundingBox.maxZ - boundingBox.minZ) * 0.5;
        final double d9 = start.z - d7;
        if (Math.abs(d9) > d8 && d9 * end.z >= 0.0) {
            return false;
        }
        final double abs = Math.abs(end.x);
        final double abs2 = Math.abs(end.y);
        final double abs3 = Math.abs(end.z);
        double d10 = end.y * d9 - end.z * d6;
        if (Math.abs(d10) > d5 * abs3 + d8 * abs2) {
            return false;
        }
        d10 = end.z * d3 - end.x * d9;
        if (Math.abs(d10) > d2 * abs3 + d8 * abs) {
            return false;
        }
        d10 = end.x * d6 - end.y * d3;
        return Math.abs(d10) < d2 * abs2 + d5 * abs;
    }
    
    public static double atan2(double y, double x) {
        final double d = x * x + y * y;
        if (Double.isNaN(d)) {
            return Double.NaN;
        }
        final boolean flag = y < 0.0;
        if (flag) {
            y = -y;
        }
        final boolean flag2 = x < 0.0;
        if (flag2) {
            x = -x;
        }
        final boolean flag3 = y > x;
        if (flag3) {
            final double d2 = x;
            x = y;
            y = d2;
        }
        final double d2 = fastInvSqrt(d);
        x *= d2;
        y *= d2;
        final double d3 = Mth.FRAC_BIAS + y;
        final int i = (int)Double.doubleToRawLongBits(d3);
        final double d4 = Mth.ASIN_TAB[i];
        final double d5 = Mth.COS_TAB[i];
        final double d6 = d3 - Mth.FRAC_BIAS;
        final double d7 = y * d5 - x * d6;
        final double d8 = (6.0 + d7 * d7) * d7 * 0.16666666666666666;
        double d9 = d4 + d8;
        if (flag3) {
            d9 = 1.5707963267948966 - d9;
        }
        if (flag2) {
            d9 = 3.141592653589793 - d9;
        }
        if (flag) {
            d9 = -d9;
        }
        return d9;
    }
    
    public static float invSqrt(final float number) {
        return org.joml.Math.invsqrt(number);
    }
    
    public static double invSqrt(final double number) {
        return org.joml.Math.invsqrt(number);
    }
    
    @Deprecated
    public static double fastInvSqrt(double number) {
        final double d = 0.5 * number;
        long l = Double.doubleToRawLongBits(number);
        l = 6910469410427058090L - (l >> 1);
        number = Double.longBitsToDouble(l);
        return number * (1.5 - d * number * number);
    }
    
    public static float fastInvCubeRoot(final float number) {
        int i = Float.floatToIntBits(number);
        i = 1419967116 - i / 3;
        float f = Float.intBitsToFloat(i);
        f = 0.6666667f * f + 1.0f / (3.0f * f * f * number);
        return 0.6666667f * f + 1.0f / (3.0f * f * f * number);
    }
    
    public static int hsvToRgb(final float hue, final float saturation, final float value) {
        return hsvToArgb(hue, saturation, value, 0);
    }
    
    public static int hsvToArgb(final float hue, final float saturation, final float value, final int alpha) {
        final int i = (int)(hue * 6.0f) % 6;
        final float f = hue * 6.0f - i;
        final float f2 = value * (1.0f - saturation);
        final float f3 = value * (1.0f - f * saturation);
        final float f4 = value * (1.0f - (1.0f - f) * saturation);
        float f5 = 0.0f;
        float f6 = 0.0f;
        float f7 = 0.0f;
        switch (i) {
            case 0: {
                f5 = value;
                f6 = f4;
                f7 = f2;
                break;
            }
            case 1: {
                f5 = f3;
                f6 = value;
                f7 = f2;
                break;
            }
            case 2: {
                f5 = f2;
                f6 = value;
                f7 = f4;
                break;
            }
            case 3: {
                f5 = f2;
                f6 = f3;
                f7 = value;
                break;
            }
            case 4: {
                f5 = f4;
                f6 = f2;
                f7 = value;
                break;
            }
            case 5: {
                f5 = value;
                f6 = f2;
                f7 = f3;
                break;
            }
            default: {
                throw new RuntimeException("Something went wrong when converting from HSV to RGB. Input was " + hue + ", " + saturation + ", " + value);
            }
        }
        return ARGB.color(alpha, clamp((int)(f5 * 255.0f), 0, 255), clamp((int)(f6 * 255.0f), 0, 255), clamp((int)(f7 * 255.0f), 0, 255));
    }
    
    public static int murmurHash3Mixer(int input) {
        input ^= input >>> 16;
        input *= -2048144789;
        input ^= input >>> 13;
        input *= -1028477387;
        return input ^ input >>> 16;
    }
    
    public static int binarySearch(int min, final int max, final IntPredicate isTargetBeforeOrAt) {
        int i = max - min;
        while (i > 0) {
            final int i2 = i / 2;
            final int i3 = min + i2;
            if (isTargetBeforeOrAt.test(i3)) {
                i = i2;
            }
            else {
                min = i3 + 1;
                i -= i2 + 1;
            }
        }
        return min;
    }
    
    public static int lerpInt(final float delta, final int start, final int end) {
        return start + floor(delta * (end - start));
    }
    
    public static int lerpDiscrete(final float delta, final int start, final int end) {
        final int i = end - start;
        return start + floor(delta * (i - 1)) + ((delta > 0.0f) ? 1 : 0);
    }
    
    public static float lerp(final float delta, final float start, final float end) {
        return start + delta * (end - start);
    }
    
    public static Vec3 lerp(final double delta, final Vec3 start, final Vec3 end) {
        return new Vec3(lerp(delta, start.x, end.x), lerp(delta, start.y, end.y), lerp(delta, start.z, end.z));
    }
    
    public static double lerp(final double delta, final double start, final double end) {
        return start + delta * (end - start);
    }
    
    public static double lerp2(final double delta1, final double delta2, final double start1, final double end1, final double start2, final double end2) {
        return lerp(delta2, lerp(delta1, start1, end1), lerp(delta1, start2, end2));
    }
    
    public static double lerp3(final double delta1, final double delta2, final double delta3, final double start1, final double end1, final double start2, final double end2, final double start3, final double end3, final double start4, final double end4) {
        return lerp(delta3, lerp2(delta1, delta2, start1, end1, start2, end2), lerp2(delta1, delta2, start3, end3, start4, end4));
    }
    
    public static float catmullrom(final float delta, final float controlPoint1, final float controlPoint2, final float controlPoint3, final float controlPoint4) {
        return 0.5f * (2.0f * controlPoint2 + (controlPoint3 - controlPoint1) * delta + (2.0f * controlPoint1 - 5.0f * controlPoint2 + 4.0f * controlPoint3 - controlPoint4) * delta * delta + (3.0f * controlPoint2 - controlPoint1 - 3.0f * controlPoint3 + controlPoint4) * delta * delta * delta);
    }
    
    public static double smoothstep(final double input) {
        return input * input * input * (input * (input * 6.0 - 15.0) + 10.0);
    }
    
    public static double smoothstepDerivative(final double input) {
        return 30.0 * input * input * (input - 1.0) * (input - 1.0);
    }
    
    public static int sign(final double x) {
        if (x == 0.0) {
            return 0;
        }
        return (x > 0.0) ? 1 : -1;
    }
    
    public static float rotLerp(final float delta, final float start, final float end) {
        return start + delta * wrapDegrees(end - start);
    }
    
    public static double rotLerp(final double delta, final double start, final double end) {
        return start + delta * wrapDegrees(end - start);
    }
    
    public static float rotLerpRad(final float delta, final float start, final float end) {
        float f;
        for (f = end - start; f < -3.1415927f; f += 6.2831855f) {}
        while (f >= 3.1415927f) {
            f -= 6.2831855f;
        }
        return start + delta * f;
    }
    
    public static float triangleWave(final float input, final float period) {
        return (Math.abs(input % period - period * 0.5f) - period * 0.25f) / (period * 0.25f);
    }
    
    public static float square(final float value) {
        return value * value;
    }
    
    public static float cube(final float value) {
        return value * value * value;
    }
    
    public static double square(final double value) {
        return value * value;
    }
    
    public static int square(final int value) {
        return value * value;
    }
    
    public static long square(final long value) {
        return value * value;
    }
    
    public static double clampedMap(final double input, final double inputMin, final double inputMax, final double outputMin, final double outputMax) {
        return clampedLerp(inverseLerp(input, inputMin, inputMax), outputMin, outputMax);
    }
    
    public static float clampedMap(final float input, final float inputMin, final float inputMax, final float outputMin, final float outputMax) {
        return clampedLerp(inverseLerp(input, inputMin, inputMax), outputMin, outputMax);
    }
    
    public static double map(final double input, final double inputMin, final double inputMax, final double outputMin, final double outputMax) {
        return lerp(inverseLerp(input, inputMin, inputMax), outputMin, outputMax);
    }
    
    public static float map(final float input, final float inputMin, final float inputMax, final float outputMin, final float outputMax) {
        return lerp(inverseLerp(input, inputMin, inputMax), outputMin, outputMax);
    }
    
    public static double wobble(final double input) {
        return input + (2.0 * RandomSource.create(floor(input * 3000.0)).nextDouble() - 1.0) * 1.0E-7 / 2.0;
    }
    
    public static int roundToward(final int value, final int factor) {
        return positiveCeilDiv(value, factor) * factor;
    }
    
    public static int positiveCeilDiv(final int x, final int y) {
        return -Math.floorDiv(-x, y);
    }
    
    public static int randomBetweenInclusive(final RandomSource random, final int minInclusive, final int maxInclusive) {
        return random.nextInt(maxInclusive - minInclusive + 1) + minInclusive;
    }
    
    public static float randomBetween(final RandomSource random, final float minInclusive, final float maxExclusive) {
        return random.nextFloat() * (maxExclusive - minInclusive) + minInclusive;
    }
    
    public static float normal(final RandomSource random, final float mean, final float deviation) {
        return mean + (float)random.nextGaussian() * deviation;
    }
    
    public static double lengthSquared(final double xDistance, final double yDistance) {
        return xDistance * xDistance + yDistance * yDistance;
    }
    
    public static double length(final double xDistance, final double yDistance) {
        return Math.sqrt(lengthSquared(xDistance, yDistance));
    }
    
    public static float length(final float xDistance, final float yDistance) {
        return (float)Math.sqrt(lengthSquared(xDistance, yDistance));
    }
    
    public static double lengthSquared(final double xDistance, final double yDistance, final double zDistance) {
        return xDistance * xDistance + yDistance * yDistance + zDistance * zDistance;
    }
    
    public static double length(final double xDistance, final double yDistance, final double zDistance) {
        return Math.sqrt(lengthSquared(xDistance, yDistance, zDistance));
    }
    
    public static float lengthSquared(final float xDistance, final float yDistance, final float zDistance) {
        return xDistance * xDistance + yDistance * yDistance + zDistance * zDistance;
    }
    
    public static int quantize(final double value, final int factor) {
        return floor(value / factor) * factor;
    }
    
    public static IntStream outFromOrigin(final int input, final int lowerBound, final int upperBound) {
        return outFromOrigin(input, lowerBound, upperBound, 1);
    }
    
    public static IntStream outFromOrigin(final int input, final int lowerBound, final int upperBound, final int steps) {
        if (lowerBound > upperBound) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "upperBound %d expected to be > lowerBound %d", upperBound, lowerBound));
        }
        if (steps < 1) {
            throw new IllegalArgumentException(String.format(Locale.ROOT, "step size expected to be >= 1, was %d", steps));
        }
        final int i = clamp(input, lowerBound, upperBound);
        return IntStream.iterate(i, i1 -> {
            final int abs = Math.abs(i - i1);
            return i - abs >= lowerBound || i + abs <= upperBound;
        }, i1 -> {
            final boolean flag = i1 <= i;
            final int abs2 = Math.abs(i - i1);
            final boolean flag2 = i + abs2 + steps <= upperBound;
            if (!flag || !flag2) {
                final int i2 = i - abs2 - (flag ? steps : 0);
                if (i2 >= lowerBound) {
                    return i2;
                }
            }
            return i + abs2 + steps;
        });
    }
    
    public static Quaternionf rotationAroundAxis(final Vector3f axis, final Quaternionf cameraOrientation, final Quaternionf output) {
        final float f = axis.dot(cameraOrientation.x, cameraOrientation.y, cameraOrientation.z);
        return output.set(axis.x * f, axis.y * f, axis.z * f, cameraOrientation.w).normalize();
    }
    
    public static int mulAndTruncate(final Fraction fraction, final int factor) {
        return fraction.getNumerator() * factor / fraction.getDenominator();
    }
    
    static {
        SQRT_OF_TWO = sqrt(2.0f);
        Y_AXIS = new Vector3f(0.0f, 1.0f, 0.0f);
        X_AXIS = new Vector3f(1.0f, 0.0f, 0.0f);
        Z_AXIS = new Vector3f(0.0f, 0.0f, 1.0f);
        SIN = Util.make(new float[65536], floats -> {
            for (int i2 = 0; i2 < floats.length; ++i2) {
                floats[i2] = (float)Math.sin(i2 / 10430.378350470453);
            }
            return;
        });
        RANDOM = RandomSource.createThreadSafe();
        MULTIPLY_DE_BRUIJN_BIT_POSITION = new int[] { 0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9 };
        FRAC_BIAS = Double.longBitsToDouble(4805340802404319232L);
        ASIN_TAB = new double[257];
        COS_TAB = new double[257];
        for (int i = 0; i < 257; ++i) {
            final double d = i / 256.0;
            final double asin = Math.asin(d);
            Mth.COS_TAB[i] = Math.cos(asin);
            Mth.ASIN_TAB[i] = asin;
        }
    }
}
