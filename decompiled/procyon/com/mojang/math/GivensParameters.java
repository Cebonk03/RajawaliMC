// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Math;

record GivensParameters(float sinHalf, float cosHalf) {
    public static GivensParameters fromUnnormalized(final float sinHalf, final float cosHalf) {
        final float f = Math.invsqrt(sinHalf * sinHalf + cosHalf * cosHalf);
        return new GivensParameters(f * sinHalf, f * cosHalf);
    }
    
    public static GivensParameters fromPositiveAngle(final float angle) {
        final float f = Math.sin(angle / 2.0f);
        final float f2 = Math.cosFromSin(f, angle / 2.0f);
        return new GivensParameters(f, f2);
    }
    
    public GivensParameters inverse() {
        return new GivensParameters(-this.sinHalf, this.cosHalf);
    }
    
    public Quaternionf aroundX(final Quaternionf quaternion) {
        return quaternion.set(this.sinHalf, 0.0f, 0.0f, this.cosHalf);
    }
    
    public Quaternionf aroundY(final Quaternionf quaternion) {
        return quaternion.set(0.0f, this.sinHalf, 0.0f, this.cosHalf);
    }
    
    public Quaternionf aroundZ(final Quaternionf quaternion) {
        return quaternion.set(0.0f, 0.0f, this.sinHalf, this.cosHalf);
    }
    
    public float cos() {
        return this.cosHalf * this.cosHalf - this.sinHalf * this.sinHalf;
    }
    
    public float sin() {
        return 2.0f * this.sinHalf * this.cosHalf;
    }
    
    public Matrix3f aroundX(final Matrix3f matrix) {
        matrix.m01 = 0.0f;
        matrix.m02 = 0.0f;
        matrix.m10 = 0.0f;
        matrix.m20 = 0.0f;
        final float f = this.cos();
        final float f2 = this.sin();
        matrix.m11 = f;
        matrix.m22 = f;
        matrix.m12 = f2;
        matrix.m21 = -f2;
        matrix.m00 = 1.0f;
        return matrix;
    }
    
    public Matrix3f aroundY(final Matrix3f matrix) {
        matrix.m01 = 0.0f;
        matrix.m10 = 0.0f;
        matrix.m12 = 0.0f;
        matrix.m21 = 0.0f;
        final float f = this.cos();
        final float f2 = this.sin();
        matrix.m00 = f;
        matrix.m22 = f;
        matrix.m02 = -f2;
        matrix.m20 = f2;
        matrix.m11 = 1.0f;
        return matrix;
    }
    
    public Matrix3f aroundZ(final Matrix3f matrix) {
        matrix.m02 = 0.0f;
        matrix.m12 = 0.0f;
        matrix.m20 = 0.0f;
        matrix.m21 = 0.0f;
        final float f = this.cos();
        final float f2 = this.sin();
        matrix.m00 = f;
        matrix.m11 = f;
        matrix.m01 = f2;
        matrix.m10 = -f2;
        matrix.m22 = 1.0f;
        return matrix;
    }
}
