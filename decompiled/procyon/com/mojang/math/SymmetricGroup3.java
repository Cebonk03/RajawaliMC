// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import net.minecraft.util.Util;
import java.util.Arrays;
import org.joml.Vector3i;
import org.joml.Vector3f;
import net.minecraft.core.Direction;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;

public enum SymmetricGroup3
{
    P123(0, 1, 2), 
    P213(1, 0, 2), 
    P132(0, 2, 1), 
    P312(2, 0, 1), 
    P231(1, 2, 0), 
    P321(2, 1, 0);
    
    private final int p0;
    private final int p1;
    private final int p2;
    private final Matrix3fc transformation;
    private static final SymmetricGroup3[][] CAYLEY_TABLE;
    private static final SymmetricGroup3[] INVERSE_TABLE;
    
    private SymmetricGroup3(final int p0, final int p1, final int p2) {
        this.p0 = p0;
        this.p1 = p1;
        this.p2 = p2;
        this.transformation = new Matrix3f().zero().set(this.permute(0), 0, 1.0f).set(this.permute(1), 1, 1.0f).set(this.permute(2), 2, 1.0f);
    }
    
    public SymmetricGroup3 compose(final SymmetricGroup3 other) {
        return SymmetricGroup3.CAYLEY_TABLE[this.ordinal()][other.ordinal()];
    }
    
    public SymmetricGroup3 inverse() {
        return SymmetricGroup3.INVERSE_TABLE[this.ordinal()];
    }
    
    public int permute(final int pn) {
        return switch (pn) {
            case 0 -> this.p0;
            case 1 -> this.p1;
            case 2 -> this.p2;
            default -> throw new IllegalArgumentException("Must be 0, 1 or 2, but got " + pn);
        };
    }
    
    public Direction.Axis permuteAxis(final Direction.Axis axis) {
        return Direction.Axis.VALUES[this.permute(axis.ordinal())];
    }
    
    public Vector3f permuteVector(final Vector3f vector) {
        final float f = vector.get(this.p0);
        final float f2 = vector.get(this.p1);
        final float f3 = vector.get(this.p2);
        return vector.set(f, f2, f3);
    }
    
    public Vector3i permuteVector(final Vector3i vector) {
        final int i = vector.get(this.p0);
        final int i2 = vector.get(this.p1);
        final int i3 = vector.get(this.p2);
        return vector.set(i, i2, i3);
    }
    
    public Matrix3fc transformation() {
        return this.transformation;
    }
    
    static {
        CAYLEY_TABLE = Util.make(() -> {
            final SymmetricGroup3[] symmetricGroup3s = values();
            final SymmetricGroup3[][] symmetricGroup3s2 = new SymmetricGroup3[symmetricGroup3s.length][symmetricGroup3s.length];
            final SymmetricGroup3[] array;
            int j = 0;
            for (int length = array.length; j < length; ++j) {
                final SymmetricGroup3 symmetricGroup3 = array[j];
                final SymmetricGroup3[] array2;
                int k = 0;
                for (int length2 = array2.length; k < length2; ++k) {
                    final SymmetricGroup3 symmetricGroup4 = array2[k];
                    final int i = symmetricGroup3.permute(symmetricGroup4.p0);
                    final int i2 = symmetricGroup3.permute(symmetricGroup4.p1);
                    final int i3 = symmetricGroup3.permute(symmetricGroup4.p2);
                    final SymmetricGroup3 symmetricGroup5 = Arrays.stream(symmetricGroup3s).filter(group -> group.p0 == i && group.p1 == i1 && group.p2 == i2).findFirst().get();
                    symmetricGroup3s2[symmetricGroup3.ordinal()][symmetricGroup4.ordinal()] = symmetricGroup5;
                }
            }
            return symmetricGroup3s2;
        });
        INVERSE_TABLE = Util.make(() -> {
            final SymmetricGroup3[] symmetricGroup3s3 = values();
            return (SymmetricGroup3[])Arrays.stream(symmetricGroup3s3).map(group1 -> Arrays.stream(values()).filter(group2 -> group1.compose(group2) == SymmetricGroup3.P123).findAny().get()).toArray(SymmetricGroup3[]::new);
        });
    }
}
