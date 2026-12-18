// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.data.worldgen;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.NoiseRouterData;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.BoundedFloatFunction;

public class TerrainProvider
{
    private static final float DEEP_OCEAN_CONTINENTALNESS = -0.51f;
    private static final float OCEAN_CONTINENTALNESS = -0.4f;
    private static final float PLAINS_CONTINENTALNESS = 0.1f;
    private static final float BEACH_CONTINENTALNESS = -0.15f;
    private static final BoundedFloatFunction<Float> NO_TRANSFORM;
    private static final BoundedFloatFunction<Float> AMPLIFIED_OFFSET;
    private static final BoundedFloatFunction<Float> AMPLIFIED_FACTOR;
    private static final BoundedFloatFunction<Float> AMPLIFIED_JAGGEDNESS;
    
    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> overworldOffset(final I continents, final I erosion, final I ridgesFolded, final boolean amplified) {
        final BoundedFloatFunction<Float> boundedFloatFunction = amplified ? TerrainProvider.AMPLIFIED_OFFSET : TerrainProvider.NO_TRANSFORM;
        final CubicSpline<C, I> cubicSpline = buildErosionOffsetSpline(erosion, ridgesFolded, -0.15f, 0.0f, 0.0f, 0.1f, 0.0f, -0.03f, false, false, boundedFloatFunction);
        final CubicSpline<C, I> cubicSpline2 = buildErosionOffsetSpline(erosion, ridgesFolded, -0.1f, 0.03f, 0.1f, 0.1f, 0.01f, -0.03f, false, false, boundedFloatFunction);
        final CubicSpline<C, I> cubicSpline3 = buildErosionOffsetSpline(erosion, ridgesFolded, -0.1f, 0.03f, 0.1f, 0.7f, 0.01f, -0.03f, true, true, boundedFloatFunction);
        final CubicSpline<C, I> cubicSpline4 = buildErosionOffsetSpline(erosion, ridgesFolded, -0.05f, 0.03f, 0.1f, 1.0f, 0.01f, 0.01f, true, true, boundedFloatFunction);
        return CubicSpline.builder(continents, boundedFloatFunction).addPoint(-1.1f, 0.044f).addPoint(-1.02f, -0.2222f).addPoint(-0.51f, -0.2222f).addPoint(-0.44f, -0.12f).addPoint(-0.18f, -0.12f).addPoint(-0.16f, cubicSpline).addPoint(-0.15f, cubicSpline).addPoint(-0.1f, cubicSpline2).addPoint(0.25f, cubicSpline3).addPoint(1.0f, cubicSpline4).build();
    }
    
    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> overworldFactor(final I continents, final I erosion, final I ridges, final I ridgesFolded, final boolean amplified) {
        final BoundedFloatFunction<Float> boundedFloatFunction = amplified ? TerrainProvider.AMPLIFIED_FACTOR : TerrainProvider.NO_TRANSFORM;
        return CubicSpline.builder(continents, TerrainProvider.NO_TRANSFORM).addPoint(-0.19f, 3.95f).addPoint(-0.15f, getErosionFactor(erosion, ridges, ridgesFolded, 6.25f, true, TerrainProvider.NO_TRANSFORM)).addPoint(-0.1f, getErosionFactor(erosion, ridges, ridgesFolded, 5.47f, true, boundedFloatFunction)).addPoint(0.03f, getErosionFactor(erosion, ridges, ridgesFolded, 5.08f, true, boundedFloatFunction)).addPoint(0.06f, getErosionFactor(erosion, ridges, ridgesFolded, 4.69f, false, boundedFloatFunction)).build();
    }
    
    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> overworldJaggedness(final I continents, final I erosion, final I ridges, final I ridgesFolded, final boolean amplified) {
        final BoundedFloatFunction<Float> boundedFloatFunction = amplified ? TerrainProvider.AMPLIFIED_JAGGEDNESS : TerrainProvider.NO_TRANSFORM;
        final float f = 0.65f;
        return CubicSpline.builder(continents, boundedFloatFunction).addPoint(-0.11f, 0.0f).addPoint(0.03f, buildErosionJaggednessSpline(erosion, ridges, ridgesFolded, 1.0f, 0.5f, 0.0f, 0.0f, boundedFloatFunction)).addPoint(0.65f, buildErosionJaggednessSpline(erosion, ridges, ridgesFolded, 1.0f, 1.0f, 1.0f, 0.0f, boundedFloatFunction)).build();
    }
    
    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildErosionJaggednessSpline(final I erosion, final I ridges, final I ridgesFolded, final float highErosionHighWeirdness, final float lowErosionHighWeirdness, final float highErosionMidWeirdness, final float lowErosionMidWeirdness, final BoundedFloatFunction<Float> transform) {
        final float f = -0.5775f;
        final CubicSpline<C, I> cubicSpline = buildRidgeJaggednessSpline(ridges, ridgesFolded, highErosionHighWeirdness, highErosionMidWeirdness, transform);
        final CubicSpline<C, I> cubicSpline2 = buildRidgeJaggednessSpline(ridges, ridgesFolded, lowErosionHighWeirdness, lowErosionMidWeirdness, transform);
        return CubicSpline.builder(erosion, transform).addPoint(-1.0f, cubicSpline).addPoint(-0.78f, cubicSpline2).addPoint(-0.5775f, cubicSpline2).addPoint(-0.375f, 0.0f).build();
    }
    
    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildRidgeJaggednessSpline(final I ridges, final I ridgesFolded, final float highWeirdnessMagnitude, final float midWeirdnessMagnitude, final BoundedFloatFunction<Float> transform) {
        final float f = NoiseRouterData.peaksAndValleys(0.4f);
        final float f2 = NoiseRouterData.peaksAndValleys(0.56666666f);
        final float f3 = (f + f2) / 2.0f;
        final CubicSpline.Builder<C, I> builder = CubicSpline.builder(ridgesFolded, transform);
        builder.addPoint(f, 0.0f);
        if (midWeirdnessMagnitude > 0.0f) {
            builder.addPoint(f3, buildWeirdnessJaggednessSpline(ridges, midWeirdnessMagnitude, transform));
        }
        else {
            builder.addPoint(f3, 0.0f);
        }
        if (highWeirdnessMagnitude > 0.0f) {
            builder.addPoint(1.0f, buildWeirdnessJaggednessSpline(ridges, highWeirdnessMagnitude, transform));
        }
        else {
            builder.addPoint(1.0f, 0.0f);
        }
        return builder.build();
    }
    
    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildWeirdnessJaggednessSpline(final I ridges, final float magnitude, final BoundedFloatFunction<Float> transform) {
        final float f = 0.63f * magnitude;
        final float f2 = 0.3f * magnitude;
        return CubicSpline.builder(ridges, transform).addPoint(-0.01f, f).addPoint(0.01f, f2).build();
    }
    
    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> getErosionFactor(final I erosion, final I ridges, final I ridgesFolded, final float value, final boolean higherValues, final BoundedFloatFunction<Float> transform) {
        final CubicSpline<C, I> cubicSpline = CubicSpline.builder(ridges, transform).addPoint(-0.2f, 6.3f).addPoint(0.2f, value).build();
        final CubicSpline.Builder<C, I> builder = CubicSpline.builder(erosion, transform).addPoint(-0.6f, cubicSpline).addPoint(-0.5f, CubicSpline.builder(ridges, transform).addPoint(-0.05f, 6.3f).addPoint(0.05f, 2.67f).build()).addPoint(-0.35f, cubicSpline).addPoint(-0.25f, cubicSpline).addPoint(-0.1f, CubicSpline.builder(ridges, transform).addPoint(-0.05f, 2.67f).addPoint(0.05f, 6.3f).build()).addPoint(0.03f, cubicSpline);
        if (higherValues) {
            final CubicSpline<C, I> cubicSpline2 = CubicSpline.builder(ridges, transform).addPoint(0.0f, value).addPoint(0.1f, 0.625f).build();
            final CubicSpline<C, I> cubicSpline3 = CubicSpline.builder(ridgesFolded, transform).addPoint(-0.9f, value).addPoint(-0.69f, cubicSpline2).build();
            builder.addPoint(0.35f, value).addPoint(0.45f, cubicSpline3).addPoint(0.55f, cubicSpline3).addPoint(0.62f, value);
        }
        else {
            final CubicSpline<C, I> cubicSpline2 = CubicSpline.builder(ridgesFolded, transform).addPoint(-0.7f, cubicSpline).addPoint(-0.15f, 1.37f).build();
            final CubicSpline<C, I> cubicSpline3 = CubicSpline.builder(ridgesFolded, transform).addPoint(0.45f, cubicSpline).addPoint(0.7f, 1.56f).build();
            builder.addPoint(0.05f, cubicSpline3).addPoint(0.4f, cubicSpline3).addPoint(0.45f, cubicSpline2).addPoint(0.55f, cubicSpline2).addPoint(0.58f, value);
        }
        return builder.build();
    }
    
    private static float calculateSlope(final float y1, final float y2, final float x1, final float x2) {
        return (y2 - y1) / (x2 - x1);
    }
    
    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildMountainRidgeSplineWithPoints(final I ridgesFolded, final float magnitude, final boolean useMaxSlope, final BoundedFloatFunction<Float> transform) {
        final CubicSpline.Builder<C, I> builder = CubicSpline.builder(ridgesFolded, transform);
        final float f = -0.7f;
        final float f2 = -1.0f;
        final float f3 = mountainContinentalness(-1.0f, magnitude, -0.7f);
        final float f4 = 1.0f;
        final float f5 = mountainContinentalness(1.0f, magnitude, -0.7f);
        final float f6 = calculateMountainRidgeZeroContinentalnessPoint(magnitude);
        final float f7 = -0.65f;
        if (-0.65f < f6 && f6 < 1.0f) {
            final float f8 = mountainContinentalness(-0.65f, magnitude, -0.7f);
            final float f9 = -0.75f;
            final float f10 = mountainContinentalness(-0.75f, magnitude, -0.7f);
            final float f11 = calculateSlope(f3, f10, -1.0f, -0.75f);
            builder.addPoint(-1.0f, f3, f11);
            builder.addPoint(-0.75f, f10);
            builder.addPoint(-0.65f, f8);
            final float f12 = mountainContinentalness(f6, magnitude, -0.7f);
            final float f13 = calculateSlope(f12, f5, f6, 1.0f);
            final float f14 = 0.01f;
            builder.addPoint(f6 - 0.01f, f12);
            builder.addPoint(f6, f12, f13);
            builder.addPoint(1.0f, f5, f13);
        }
        else {
            final float f8 = calculateSlope(f3, f5, -1.0f, 1.0f);
            if (useMaxSlope) {
                builder.addPoint(-1.0f, Math.max(0.2f, f3));
                builder.addPoint(0.0f, Mth.lerp(0.5f, f3, f5), f8);
            }
            else {
                builder.addPoint(-1.0f, f3, f8);
            }
            builder.addPoint(1.0f, f5, f8);
        }
        return builder.build();
    }
    
    private static float mountainContinentalness(final float heightFactor, final float magnitude, final float cutoffHeight) {
        final float f = 1.17f;
        final float f2 = 0.46082947f;
        final float f3 = 1.0f - (1.0f - magnitude) * 0.5f;
        final float f4 = 0.5f * (1.0f - magnitude);
        final float f5 = (heightFactor + 1.17f) * 0.46082947f;
        final float f6 = f5 * f3 - f4;
        return (heightFactor < cutoffHeight) ? Math.max(f6, -0.2222f) : Math.max(f6, 0.0f);
    }
    
    private static float calculateMountainRidgeZeroContinentalnessPoint(final float input) {
        final float f = 1.17f;
        final float f2 = 0.46082947f;
        final float f3 = 1.0f - (1.0f - input) * 0.5f;
        final float f4 = 0.5f * (1.0f - input);
        return f4 / (0.46082947f * f3) - 1.17f;
    }
    
    public static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> buildErosionOffsetSpline(final I erosion, final I ridgesFolded, final float ridgeBaseOffset, final float ridgeMidOffset, final float ridgePeakOffset, final float magnitude, final float ridgeInnerOffset, final float ridgeOuterOffset, final boolean extended, final boolean useMaxSlope, final BoundedFloatFunction<Float> transform) {
        final float f = 0.6f;
        final float f2 = 0.5f;
        final float f3 = 0.5f;
        final CubicSpline<C, I> cubicSpline = buildMountainRidgeSplineWithPoints(ridgesFolded, Mth.lerp(magnitude, 0.6f, 1.5f), useMaxSlope, transform);
        final CubicSpline<C, I> cubicSpline2 = buildMountainRidgeSplineWithPoints(ridgesFolded, Mth.lerp(magnitude, 0.6f, 1.0f), useMaxSlope, transform);
        final CubicSpline<C, I> cubicSpline3 = buildMountainRidgeSplineWithPoints(ridgesFolded, magnitude, useMaxSlope, transform);
        final CubicSpline<C, I> cubicSpline4 = ridgeSpline(ridgesFolded, ridgeBaseOffset - 0.15f, 0.5f * magnitude, Mth.lerp(0.5f, 0.5f, 0.5f) * magnitude, 0.5f * magnitude, 0.6f * magnitude, 0.5f, transform);
        final CubicSpline<C, I> cubicSpline5 = ridgeSpline(ridgesFolded, ridgeBaseOffset, ridgeInnerOffset * magnitude, ridgeMidOffset * magnitude, 0.5f * magnitude, 0.6f * magnitude, 0.5f, transform);
        final CubicSpline<C, I> cubicSpline6 = ridgeSpline(ridgesFolded, ridgeBaseOffset, ridgeInnerOffset, ridgeInnerOffset, ridgeMidOffset, ridgePeakOffset, 0.5f, transform);
        final CubicSpline<C, I> cubicSpline7 = ridgeSpline(ridgesFolded, ridgeBaseOffset, ridgeInnerOffset, ridgeInnerOffset, ridgeMidOffset, ridgePeakOffset, 0.5f, transform);
        final CubicSpline<C, I> cubicSpline8 = CubicSpline.builder(ridgesFolded, transform).addPoint(-1.0f, ridgeBaseOffset).addPoint(-0.4f, cubicSpline6).addPoint(0.0f, ridgePeakOffset + 0.07f).build();
        final CubicSpline<C, I> cubicSpline9 = ridgeSpline(ridgesFolded, -0.02f, ridgeOuterOffset, ridgeOuterOffset, ridgeMidOffset, ridgePeakOffset, 0.0f, transform);
        final CubicSpline.Builder<C, I> builder = CubicSpline.builder(erosion, transform).addPoint(-0.85f, cubicSpline).addPoint(-0.7f, cubicSpline2).addPoint(-0.4f, cubicSpline3).addPoint(-0.35f, cubicSpline4).addPoint(-0.1f, cubicSpline5).addPoint(0.2f, cubicSpline6);
        if (extended) {
            builder.addPoint(0.4f, cubicSpline7).addPoint(0.45f, cubicSpline8).addPoint(0.55f, cubicSpline8).addPoint(0.58f, cubicSpline7);
        }
        builder.addPoint(0.7f, cubicSpline9);
        return builder.build();
    }
    
    private static <C, I extends BoundedFloatFunction<C>> CubicSpline<C, I> ridgeSpline(final I ridgesFolded, final float y1, final float y2, final float y3, final float y4, final float y5, final float minSmoothing, final BoundedFloatFunction<Float> transform) {
        final float max = Math.max(0.5f * (y2 - y1), minSmoothing);
        final float f = 5.0f * (y3 - y2);
        return CubicSpline.builder(ridgesFolded, transform).addPoint(-1.0f, y1, max).addPoint(-0.4f, y2, Math.min(max, f)).addPoint(0.0f, y3, f).addPoint(0.4f, y4, 2.0f * (y4 - y3)).addPoint(1.0f, y5, 0.7f * (y5 - y4)).build();
    }
    
    static {
        NO_TRANSFORM = BoundedFloatFunction.IDENTITY;
        AMPLIFIED_OFFSET = BoundedFloatFunction.createUnlimited(f -> (f < 0.0f) ? f : (f * 2.0f));
        AMPLIFIED_FACTOR = BoundedFloatFunction.createUnlimited(f -> 1.25f - 6.25f / (f + 5.0f));
        AMPLIFIED_JAGGEDNESS = BoundedFloatFunction.createUnlimited(f -> f * 2.0f);
    }
}
