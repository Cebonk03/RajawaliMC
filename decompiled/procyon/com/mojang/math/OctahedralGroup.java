// 
// Decompiled by Procyon v0.6.0
// 

package com.mojang.math;

import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.Arrays;
import net.minecraft.core.FrontAndTop;
import org.joml.Vector3i;
import net.minecraft.util.Util;
import org.joml.Matrix3f;
import net.minecraft.core.Direction;
import java.util.Map;
import org.joml.Matrix3fc;
import net.minecraft.util.StringRepresentable;

public enum OctahedralGroup implements StringRepresentable
{
    IDENTITY("identity", SymmetricGroup3.P123, false, false, false), 
    ROT_180_FACE_XY("rot_180_face_xy", SymmetricGroup3.P123, true, true, false), 
    ROT_180_FACE_XZ("rot_180_face_xz", SymmetricGroup3.P123, true, false, true), 
    ROT_180_FACE_YZ("rot_180_face_yz", SymmetricGroup3.P123, false, true, true), 
    ROT_120_NNN("rot_120_nnn", SymmetricGroup3.P231, false, false, false), 
    ROT_120_NNP("rot_120_nnp", SymmetricGroup3.P312, true, false, true), 
    ROT_120_NPN("rot_120_npn", SymmetricGroup3.P312, false, true, true), 
    ROT_120_NPP("rot_120_npp", SymmetricGroup3.P231, true, false, true), 
    ROT_120_PNN("rot_120_pnn", SymmetricGroup3.P312, true, true, false), 
    ROT_120_PNP("rot_120_pnp", SymmetricGroup3.P231, true, true, false), 
    ROT_120_PPN("rot_120_ppn", SymmetricGroup3.P231, false, true, true), 
    ROT_120_PPP("rot_120_ppp", SymmetricGroup3.P312, false, false, false), 
    ROT_180_EDGE_XY_NEG("rot_180_edge_xy_neg", SymmetricGroup3.P213, true, true, true), 
    ROT_180_EDGE_XY_POS("rot_180_edge_xy_pos", SymmetricGroup3.P213, false, false, true), 
    ROT_180_EDGE_XZ_NEG("rot_180_edge_xz_neg", SymmetricGroup3.P321, true, true, true), 
    ROT_180_EDGE_XZ_POS("rot_180_edge_xz_pos", SymmetricGroup3.P321, false, true, false), 
    ROT_180_EDGE_YZ_NEG("rot_180_edge_yz_neg", SymmetricGroup3.P132, true, true, true), 
    ROT_180_EDGE_YZ_POS("rot_180_edge_yz_pos", SymmetricGroup3.P132, true, false, false), 
    ROT_90_X_NEG("rot_90_x_neg", SymmetricGroup3.P132, false, false, true), 
    ROT_90_X_POS("rot_90_x_pos", SymmetricGroup3.P132, false, true, false), 
    ROT_90_Y_NEG("rot_90_y_neg", SymmetricGroup3.P321, true, false, false), 
    ROT_90_Y_POS("rot_90_y_pos", SymmetricGroup3.P321, false, false, true), 
    ROT_90_Z_NEG("rot_90_z_neg", SymmetricGroup3.P213, false, true, false), 
    ROT_90_Z_POS("rot_90_z_pos", SymmetricGroup3.P213, true, false, false), 
    INVERSION("inversion", SymmetricGroup3.P123, true, true, true), 
    INVERT_X("invert_x", SymmetricGroup3.P123, true, false, false), 
    INVERT_Y("invert_y", SymmetricGroup3.P123, false, true, false), 
    INVERT_Z("invert_z", SymmetricGroup3.P123, false, false, true), 
    ROT_60_REF_NNN("rot_60_ref_nnn", SymmetricGroup3.P312, true, true, true), 
    ROT_60_REF_NNP("rot_60_ref_nnp", SymmetricGroup3.P231, true, false, false), 
    ROT_60_REF_NPN("rot_60_ref_npn", SymmetricGroup3.P231, false, false, true), 
    ROT_60_REF_NPP("rot_60_ref_npp", SymmetricGroup3.P312, false, false, true), 
    ROT_60_REF_PNN("rot_60_ref_pnn", SymmetricGroup3.P231, false, true, false), 
    ROT_60_REF_PNP("rot_60_ref_pnp", SymmetricGroup3.P312, true, false, false), 
    ROT_60_REF_PPN("rot_60_ref_ppn", SymmetricGroup3.P312, false, true, false), 
    ROT_60_REF_PPP("rot_60_ref_ppp", SymmetricGroup3.P231, true, true, true), 
    SWAP_XY("swap_xy", SymmetricGroup3.P213, false, false, false), 
    SWAP_YZ("swap_yz", SymmetricGroup3.P132, false, false, false), 
    SWAP_XZ("swap_xz", SymmetricGroup3.P321, false, false, false), 
    SWAP_NEG_XY("swap_neg_xy", SymmetricGroup3.P213, true, true, false), 
    SWAP_NEG_YZ("swap_neg_yz", SymmetricGroup3.P132, false, true, true), 
    SWAP_NEG_XZ("swap_neg_xz", SymmetricGroup3.P321, true, false, true), 
    ROT_90_REF_X_NEG("rot_90_ref_x_neg", SymmetricGroup3.P132, true, false, true), 
    ROT_90_REF_X_POS("rot_90_ref_x_pos", SymmetricGroup3.P132, true, true, false), 
    ROT_90_REF_Y_NEG("rot_90_ref_y_neg", SymmetricGroup3.P321, true, true, false), 
    ROT_90_REF_Y_POS("rot_90_ref_y_pos", SymmetricGroup3.P321, false, true, true), 
    ROT_90_REF_Z_NEG("rot_90_ref_z_neg", SymmetricGroup3.P213, false, true, true), 
    ROT_90_REF_Z_POS("rot_90_ref_z_pos", SymmetricGroup3.P213, true, false, true);
    
    public static final OctahedralGroup BLOCK_ROT_X_270;
    public static final OctahedralGroup BLOCK_ROT_X_180;
    public static final OctahedralGroup BLOCK_ROT_X_90;
    public static final OctahedralGroup BLOCK_ROT_Y_270;
    public static final OctahedralGroup BLOCK_ROT_Y_180;
    public static final OctahedralGroup BLOCK_ROT_Y_90;
    public static final OctahedralGroup BLOCK_ROT_Z_270;
    public static final OctahedralGroup BLOCK_ROT_Z_180;
    public static final OctahedralGroup BLOCK_ROT_Z_90;
    private final Matrix3fc transformation;
    private final String name;
    private Map<Direction, Direction> rotatedDirections;
    private final boolean invertX;
    private final boolean invertY;
    private final boolean invertZ;
    private final SymmetricGroup3 permutation;
    private static final OctahedralGroup[][] CAYLEY_TABLE;
    private static final OctahedralGroup[] INVERSE_TABLE;
    
    private OctahedralGroup(final String name, final SymmetricGroup3 permutation, final boolean invertX, final boolean invertY, final boolean invertZ) {
        this.name = name;
        this.invertX = invertX;
        this.invertY = invertY;
        this.invertZ = invertZ;
        this.permutation = permutation;
        this.transformation = new Matrix3f().scaling(invertX ? -1.0f : 1.0f, invertY ? -1.0f : 1.0f, invertZ ? -1.0f : 1.0f).mul(permutation.transformation());
    }
    
    private static int trace(final boolean invertX, final boolean invertY, final boolean invertZ, final SymmetricGroup3 permutation) {
        final int i = (invertZ ? 4 : 0) + (invertY ? 2 : 0) + (invertX ? 1 : 0);
        return permutation.ordinal() << 3 | i;
    }
    
    private int trace() {
        return trace(this.invertX, this.invertY, this.invertZ, this.permutation);
    }
    
    public OctahedralGroup compose(final OctahedralGroup other) {
        return OctahedralGroup.CAYLEY_TABLE[this.ordinal()][other.ordinal()];
    }
    
    public OctahedralGroup inverse() {
        return OctahedralGroup.INVERSE_TABLE[this.ordinal()];
    }
    
    public Matrix3fc transformation() {
        return this.transformation;
    }
    
    @Override
    public String toString() {
        return this.name;
    }
    
    @Override
    public String getSerializedName() {
        return this.name;
    }
    
    public void initializeRotationDirections() {
        if (this.rotatedDirections == null) {
            this.rotatedDirections = Util.makeEnumMap(Direction.class, direction1 -> {
                final Direction.Axis axis = direction1.getAxis();
                final Direction.AxisDirection axisDirection = direction1.getAxisDirection();
                final Direction.Axis axis2 = this.permutation.inverse().permuteAxis(axis);
                final Direction.AxisDirection axisDirection2 = this.inverts(axis2) ? axisDirection.opposite() : axisDirection;
                return Direction.fromAxisAndDirection(axis2, axisDirection2);
            });
        }
    }
    
    public Direction rotate(final Direction direction) {
        return this.rotatedDirections.get(direction);
    }
    
    public Vector3i rotate(final Vector3i vector) {
        this.permutation.permuteVector(vector);
        vector.x *= (this.invertX ? -1 : 1);
        vector.y *= (this.invertY ? -1 : 1);
        vector.z *= (this.invertZ ? -1 : 1);
        return vector;
    }
    
    public boolean inverts(final Direction.Axis axis) {
        return switch (axis) {
            default -> throw new MatchException(null, null);
            case X -> this.invertX;
            case Y -> this.invertY;
            case Z -> this.invertZ;
        };
    }
    
    public SymmetricGroup3 permutation() {
        return this.permutation;
    }
    
    public FrontAndTop rotate(final FrontAndTop frontAndTop) {
        return FrontAndTop.fromFrontAndTop(this.rotate(frontAndTop.front()), this.rotate(frontAndTop.top()));
    }
    
    static {
        BLOCK_ROT_X_270 = OctahedralGroup.ROT_90_X_POS;
        BLOCK_ROT_X_180 = OctahedralGroup.ROT_180_FACE_YZ;
        BLOCK_ROT_X_90 = OctahedralGroup.ROT_90_X_NEG;
        BLOCK_ROT_Y_270 = OctahedralGroup.ROT_90_Y_POS;
        BLOCK_ROT_Y_180 = OctahedralGroup.ROT_180_FACE_XZ;
        BLOCK_ROT_Y_90 = OctahedralGroup.ROT_90_Y_NEG;
        BLOCK_ROT_Z_270 = OctahedralGroup.ROT_90_Z_POS;
        BLOCK_ROT_Z_180 = OctahedralGroup.ROT_180_FACE_XY;
        BLOCK_ROT_Z_90 = OctahedralGroup.ROT_90_Z_NEG;
        CAYLEY_TABLE = Util.make(() -> {
            final OctahedralGroup[] octahedralGroups = values();
            final OctahedralGroup[][] octahedralGroups2 = new OctahedralGroup[octahedralGroups.length][octahedralGroups.length];
            OctahedralGroup octahedralGroup2 = null;
            final Map<Integer, OctahedralGroup> map = Arrays.stream(octahedralGroups).collect(Collectors.toMap((Function<? super OctahedralGroup, ? extends Integer>)OctahedralGroup::trace, octahedralGroup2 -> octahedralGroup2));
            final OctahedralGroup[] array;
            int j = 0;
            for (int length2 = array.length; j < length2; ++j) {
                octahedralGroup2 = array[j];
                final OctahedralGroup[] array2;
                int k = 0;
                for (int length3 = array2.length; k < length3; ++k) {
                    final OctahedralGroup octahedralGroup3 = array2[k];
                    final SymmetricGroup3 symmetricGroup3 = octahedralGroup3.permutation.compose(octahedralGroup2.permutation);
                    final boolean flag = octahedralGroup2.inverts(Direction.Axis.X) ^ octahedralGroup3.inverts(octahedralGroup2.permutation.permuteAxis(Direction.Axis.X));
                    final boolean flag2 = octahedralGroup2.inverts(Direction.Axis.Y) ^ octahedralGroup3.inverts(octahedralGroup2.permutation.permuteAxis(Direction.Axis.Y));
                    final boolean flag3 = octahedralGroup2.inverts(Direction.Axis.Z) ^ octahedralGroup3.inverts(octahedralGroup2.permutation.permuteAxis(Direction.Axis.Z));
                    octahedralGroups2[octahedralGroup2.ordinal()][octahedralGroup3.ordinal()] = map.get(trace(flag, flag2, flag3, symmetricGroup3));
                }
            }
            return octahedralGroups2;
        });
        OctahedralGroup octahedralGroup = null;
        INVERSE_TABLE = Arrays.stream(values()).map(group -> Arrays.stream(values()).filter(octahedralGroup -> group.compose(octahedralGroup) == OctahedralGroup.IDENTITY).findAny().get()).toArray(OctahedralGroup[]::new);
        final OctahedralGroup[] values = values();
        for (int length = values.length, i = 0; i < length; ++i) {
            octahedralGroup = values[i];
            octahedralGroup.initializeRotationDirections();
        }
    }
}
