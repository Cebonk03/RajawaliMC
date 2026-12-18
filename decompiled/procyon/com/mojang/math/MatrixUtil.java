// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Quaternionfc;
import org.joml.Quaternionf;
import org.joml.Matrix3fc;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class MatrixUtil
{
    private static final float G;
    private static final GivensParameters PI_4;
    
    private MatrixUtil() {
    }
    
    public static Matrix4f mulComponentWise(final Matrix4f matrix, final float scalar) {
        return matrix.set(matrix.m00() * scalar, matrix.m01() * scalar, matrix.m02() * scalar, matrix.m03() * scalar, matrix.m10() * scalar, matrix.m11() * scalar, matrix.m12() * scalar, matrix.m13() * scalar, matrix.m20() * scalar, matrix.m21() * scalar, matrix.m22() * scalar, matrix.m23() * scalar, matrix.m30() * scalar, matrix.m31() * scalar, matrix.m32() * scalar, matrix.m33() * scalar);
    }
    
    private static GivensParameters approxGivensQuat(final float topCorner, final float oppositeDiagonalAverage, final float bottomCorner) {
        final float f = 2.0f * (topCorner - bottomCorner);
        return (MatrixUtil.G * oppositeDiagonalAverage * oppositeDiagonalAverage < f * f) ? GivensParameters.fromUnnormalized(oppositeDiagonalAverage, f) : MatrixUtil.PI_4;
    }
    
    private static GivensParameters qrGivensQuat(final float input1, final float input2) {
        final float f = (float)Math.hypot(input1, input2);
        float f2 = (f > 1.0E-6f) ? input2 : 0.0f;
        float f3 = org.joml.Math.abs(input1) + org.joml.Math.max(f, 1.0E-6f);
        if (input1 < 0.0f) {
            final float f4 = f2;
            f2 = f3;
            f3 = f4;
        }
        return GivensParameters.fromUnnormalized(f2, f3);
    }
    
    private static void similarityTransform(final Matrix3f input, final Matrix3f tempStorage) {
        input.mul(tempStorage);
        tempStorage.transpose();
        tempStorage.mul(input);
        input.set(tempStorage);
    }
    
    private static void stepJacobi(final Matrix3f input, final Matrix3f tempStorage, final Quaternionf resultEigenvector, final Quaternionf resultEigenvalue) {
        if (input.m01 * input.m01 + input.m10 * input.m10 > 1.0E-6f) {
            final GivensParameters givensParameters = approxGivensQuat(input.m00, 0.5f * (input.m01 + input.m10), input.m11);
            final Quaternionf quaternionf = givensParameters.aroundZ(resultEigenvector);
            resultEigenvalue.mul(quaternionf);
            givensParameters.aroundZ(tempStorage);
            similarityTransform(input, tempStorage);
        }
        if (input.m02 * input.m02 + input.m20 * input.m20 > 1.0E-6f) {
            final GivensParameters givensParameters = approxGivensQuat(input.m00, 0.5f * (input.m02 + input.m20), input.m22).inverse();
            final Quaternionf quaternionf = givensParameters.aroundY(resultEigenvector);
            resultEigenvalue.mul(quaternionf);
            givensParameters.aroundY(tempStorage);
            similarityTransform(input, tempStorage);
        }
        if (input.m12 * input.m12 + input.m21 * input.m21 > 1.0E-6f) {
            final GivensParameters givensParameters = approxGivensQuat(input.m11, 0.5f * (input.m12 + input.m21), input.m22);
            final Quaternionf quaternionf = givensParameters.aroundX(resultEigenvector);
            resultEigenvalue.mul(quaternionf);
            givensParameters.aroundX(tempStorage);
            similarityTransform(input, tempStorage);
        }
    }
    
    public static Quaternionf eigenvalueJacobi(final Matrix3f input, final int iterations) {
        final Quaternionf quaternionf = new Quaternionf();
        final Matrix3f matrix3f = new Matrix3f();
        final Quaternionf quaternionf2 = new Quaternionf();
        for (int i = 0; i < iterations; ++i) {
            stepJacobi(input, matrix3f, quaternionf2, quaternionf);
        }
        quaternionf.normalize();
        return quaternionf;
    }
    
    public static Triple<Quaternionf, Vector3f, Quaternionf> svdDecompose(final Matrix3f matrix) {
        final Matrix3f matrix3f = new Matrix3f(matrix);
        matrix3f.transpose();
        matrix3f.mul(matrix);
        final Quaternionf quaternionf = eigenvalueJacobi(matrix3f, 5);
        final float f = matrix3f.m00;
        final float f2 = matrix3f.m11;
        final boolean flag = f < 1.0E-6;
        final boolean flag2 = f2 < 1.0E-6;
        final Matrix3f matrix3f2 = matrix.rotate(quaternionf);
        final Quaternionf quaternionf2 = new Quaternionf();
        final Quaternionf quaternionf3 = new Quaternionf();
        GivensParameters givensParameters;
        if (flag) {
            givensParameters = qrGivensQuat(matrix3f2.m11, -matrix3f2.m10);
        }
        else {
            givensParameters = qrGivensQuat(matrix3f2.m00, matrix3f2.m01);
        }
        final Quaternionf quaternionf4 = givensParameters.aroundZ(quaternionf3);
        final Matrix3f matrix3f3 = givensParameters.aroundZ(matrix3f);
        quaternionf2.mul(quaternionf4);
        matrix3f3.transpose().mul(matrix3f2);
        if (flag) {
            givensParameters = qrGivensQuat(matrix3f3.m22, -matrix3f3.m20);
        }
        else {
            givensParameters = qrGivensQuat(matrix3f3.m00, matrix3f3.m02);
        }
        givensParameters = givensParameters.inverse();
        final Quaternionf quaternionf5 = givensParameters.aroundY(quaternionf3);
        final Matrix3f matrix3f4 = givensParameters.aroundY(matrix3f2);
        quaternionf2.mul(quaternionf5);
        matrix3f4.transpose().mul(matrix3f3);
        if (flag2) {
            givensParameters = qrGivensQuat(matrix3f4.m22, -matrix3f4.m21);
        }
        else {
            givensParameters = qrGivensQuat(matrix3f4.m11, matrix3f4.m12);
        }
        final Quaternionf quaternionf6 = givensParameters.aroundX(quaternionf3);
        final Matrix3f matrix3f5 = givensParameters.aroundX(matrix3f3);
        quaternionf2.mul(quaternionf6);
        matrix3f5.transpose().mul(matrix3f4);
        final Vector3f vector3f = new Vector3f(matrix3f5.m00, matrix3f5.m11, matrix3f5.m22);
        return (Triple<Quaternionf, Vector3f, Quaternionf>)Triple.of((Object)quaternionf2, (Object)vector3f, (Object)quaternionf.conjugate());
    }
    
    private static boolean checkPropertyRaw(final Matrix4fc matrix, final int property) {
        return (matrix.properties() & property) != 0x0;
    }
    
    public static boolean checkProperty(final Matrix4fc matrix, final int property) {
        if (checkPropertyRaw(matrix, property)) {
            return true;
        }
        if (matrix instanceof final Matrix4f matrix4f) {
            matrix4f.determineProperties();
            return checkPropertyRaw(matrix, property);
        }
        return false;
    }
    
    public static boolean isIdentity(final Matrix4fc matrix) {
        return checkProperty(matrix, 4);
    }
    
    public static boolean isPureTranslation(final Matrix4fc matrix) {
        return checkProperty(matrix, 8);
    }
    
    public static boolean isOrthonormal(final Matrix4fc matrix) {
        return checkProperty(matrix, 16);
    }
    
    static {
        G = 3.0f + 2.0f * org.joml.Math.sqrt(2.0f);
        PI_4 = GivensParameters.fromPositiveAngle(0.7853982f);
    }
}
