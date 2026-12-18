// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import net.minecraft.util.Util;
import java.util.function.Function;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Matrix4f;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import com.mojang.serialization.Codec;
import org.joml.Matrix4fc;

public final class Transformation
{
    private final Matrix4fc matrix;
    public static final Codec<Transformation> CODEC;
    public static final Codec<Transformation> EXTENDED_CODEC;
    private boolean decomposed;
    private Vector3fc translation;
    private Quaternionfc leftRotation;
    private Vector3fc scale;
    private Quaternionfc rightRotation;
    private static final Transformation IDENTITY;
    
    public Transformation(final Matrix4fc matrix) {
        if (matrix == null) {
            this.matrix = new Matrix4f();
        }
        else {
            this.matrix = matrix;
        }
    }
    
    public Transformation(final Vector3fc translation, final Quaternionfc leftRotation, final Vector3fc scale, final Quaternionfc rightRotation) {
        this.matrix = compose(translation, leftRotation, scale, rightRotation);
        this.translation = ((translation != null) ? translation : new Vector3f());
        this.leftRotation = ((leftRotation != null) ? leftRotation : new Quaternionf());
        this.scale = ((scale != null) ? scale : new Vector3f(1.0f, 1.0f, 1.0f));
        this.rightRotation = ((rightRotation != null) ? rightRotation : new Quaternionf());
        this.decomposed = true;
    }
    
    public static Transformation identity() {
        return Transformation.IDENTITY;
    }
    
    public Transformation compose(final Transformation other) {
        final Matrix4f matrixCopy = this.getMatrixCopy();
        matrixCopy.mul(other.getMatrix());
        return new Transformation(matrixCopy);
    }
    
    public Transformation inverse() {
        if (this == Transformation.IDENTITY) {
            return this;
        }
        final Matrix4f matrix4f = this.getMatrixCopy().invertAffine();
        return matrix4f.isFinite() ? new Transformation(matrix4f) : null;
    }
    
    private void ensureDecomposed() {
        if (!this.decomposed) {
            final float f = 1.0f / this.matrix.m33();
            final Triple<Quaternionf, Vector3f, Quaternionf> triple = MatrixUtil.svdDecompose(new Matrix3f(this.matrix).scale(f));
            this.translation = this.matrix.getTranslation(new Vector3f()).mul(f);
            this.leftRotation = new Quaternionf((Quaternionfc)triple.getLeft());
            this.scale = new Vector3f((Vector3fc)triple.getMiddle());
            this.rightRotation = new Quaternionf((Quaternionfc)triple.getRight());
            this.decomposed = true;
        }
    }
    
    private static Matrix4f compose(final Vector3fc translation, final Quaternionfc leftRotation, final Vector3fc scale, final Quaternionfc rightRotation) {
        final Matrix4f matrix4f = new Matrix4f();
        if (translation != null) {
            matrix4f.translation(translation);
        }
        if (leftRotation != null) {
            matrix4f.rotate(leftRotation);
        }
        if (scale != null) {
            matrix4f.scale(scale);
        }
        if (rightRotation != null) {
            matrix4f.rotate(rightRotation);
        }
        return matrix4f;
    }
    
    public Matrix4fc getMatrix() {
        return this.matrix;
    }
    
    public Matrix4f getMatrixCopy() {
        return new Matrix4f(this.matrix);
    }
    
    public Vector3fc getTranslation() {
        this.ensureDecomposed();
        return this.translation;
    }
    
    public Quaternionfc getLeftRotation() {
        this.ensureDecomposed();
        return this.leftRotation;
    }
    
    public Vector3fc getScale() {
        this.ensureDecomposed();
        return this.scale;
    }
    
    public Quaternionfc getRightRotation() {
        this.ensureDecomposed();
        return this.rightRotation;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (other != null && this.getClass() == other.getClass()) {
            final Transformation transformation = (Transformation)other;
            return Objects.equals(this.matrix, transformation.matrix);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.matrix);
    }
    
    public Transformation slerp(final Transformation transformation, final float delta) {
        return new Transformation(this.getTranslation().lerp(transformation.getTranslation(), delta, new Vector3f()), this.getLeftRotation().slerp(transformation.getLeftRotation(), delta, new Quaternionf()), this.getScale().lerp(transformation.getScale(), delta, new Vector3f()), this.getRightRotation().slerp(transformation.getRightRotation(), delta, new Quaternionf()));
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.VECTOR3F.fieldOf("translation").forGetter(transformation -> transformation.translation), ExtraCodecs.QUATERNIONF.fieldOf("left_rotation").forGetter(transformation -> transformation.leftRotation), ExtraCodecs.VECTOR3F.fieldOf("scale").forGetter(transformation -> transformation.scale), ExtraCodecs.QUATERNIONF.fieldOf("right_rotation").forGetter(transformation -> transformation.rightRotation)).apply(instance, Transformation::new));
        EXTENDED_CODEC = Codec.withAlternative(Transformation.CODEC, ExtraCodecs.MATRIX4F.xmap((Function<? super Matrix4fc, ? extends Transformation>)Transformation::new, (Function<? super Transformation, ? extends Matrix4fc>)Transformation::getMatrix));
        IDENTITY = Util.make(() -> {
            new Transformation(new Matrix4f());
            final Transformation transformation3;
            final Transformation transformation2 = transformation3;
            transformation2.translation = new Vector3f();
            transformation2.leftRotation = new Quaternionf();
            transformation2.scale = new Vector3f(1.0f, 1.0f, 1.0f);
            transformation2.rightRotation = new Quaternionf();
            transformation2.decomposed = true;
            return transformation2;
        });
    }
}
