// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import com.mojang.serialization.DataResult;
import com.google.gson.JsonParseException;
import net.minecraft.util.Mth;
import com.mojang.serialization.Codec;

public enum Quadrant
{
    R0(0, OctahedralGroup.IDENTITY, OctahedralGroup.IDENTITY, OctahedralGroup.IDENTITY), 
    R90(1, OctahedralGroup.BLOCK_ROT_X_90, OctahedralGroup.BLOCK_ROT_Y_90, OctahedralGroup.BLOCK_ROT_Z_90), 
    R180(2, OctahedralGroup.BLOCK_ROT_X_180, OctahedralGroup.BLOCK_ROT_Y_180, OctahedralGroup.BLOCK_ROT_Z_180), 
    R270(3, OctahedralGroup.BLOCK_ROT_X_270, OctahedralGroup.BLOCK_ROT_Y_270, OctahedralGroup.BLOCK_ROT_Z_270);
    
    public static final Codec<Quadrant> CODEC;
    public final int shift;
    public final OctahedralGroup rotationX;
    public final OctahedralGroup rotationY;
    public final OctahedralGroup rotationZ;
    
    private Quadrant(final int shift, final OctahedralGroup rotationX, final OctahedralGroup rotationY, final OctahedralGroup rotationZ) {
        this.shift = shift;
        this.rotationX = rotationX;
        this.rotationY = rotationY;
        this.rotationZ = rotationZ;
    }
    
    @Deprecated
    public static Quadrant parseJson(final int rotation) {
        return switch (Mth.positiveModulo(rotation, 360)) {
            case 0 -> Quadrant.R0;
            case 90 -> Quadrant.R90;
            case 180 -> Quadrant.R180;
            case 270 -> Quadrant.R270;
            default -> throw new JsonParseException("Invalid rotation " + rotation + " found, only 0/90/180/270 allowed");
        };
    }
    
    public static OctahedralGroup fromXYAngles(final Quadrant xRotation, final Quadrant yRotation) {
        return yRotation.rotationY.compose(xRotation.rotationX);
    }
    
    public static OctahedralGroup fromXYZAngles(final Quadrant xRotation, final Quadrant yRotation, final Quadrant zRotation) {
        return zRotation.rotationZ.compose(yRotation.rotationY.compose(xRotation.rotationX));
    }
    
    public int rotateVertexIndex(final int shift) {
        return (shift + this.shift) % 4;
    }
    
    static {
        CODEC = Codec.INT.comapFlatMap(integer -> {
            switch (Mth.positiveModulo(integer, 360)) {
                case 0: {
                    DataResult.success(Quadrant.R0);
                    break;
                }
                case 90: {
                    DataResult.success(Quadrant.R90);
                    break;
                }
                case 180: {
                    DataResult.success(Quadrant.R180);
                    break;
                }
                case 270: {
                    DataResult.success(Quadrant.R270);
                    break;
                }
                default: {
                    DataResult.error(() -> "Invalid rotation " + integer + " found, only 0/90/180/270 allowed");
                    break;
                }
            }
            return;
        }, quadrant -> {
            switch (quadrant.ordinal()) {
                default: {
                    throw new MatchException(null, null);
                }
                case 0: {
                    0;
                    break;
                }
                case 1: {
                    90;
                    break;
                }
                case 2: {
                    180;
                    break;
                }
                case 3: {
                    270;
                    break;
                }
            }
            return;
        });
    }
}
