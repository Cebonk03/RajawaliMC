// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.Direction;
import com.mojang.math.OctahedralGroup;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;

public enum Mirror implements StringRepresentable
{
    NONE("none", OctahedralGroup.IDENTITY), 
    LEFT_RIGHT("left_right", OctahedralGroup.INVERT_Z), 
    FRONT_BACK("front_back", OctahedralGroup.INVERT_X);
    
    public static final Codec<Mirror> CODEC;
    @Deprecated
    public static final Codec<Mirror> LEGACY_CODEC;
    private final String id;
    private final Component symbol;
    private final OctahedralGroup rotation;
    
    private Mirror(final String id, final OctahedralGroup rotation) {
        this.id = id;
        this.symbol = Component.translatable("mirror." + id);
        this.rotation = rotation;
    }
    
    public int mirror(final int rotation, final int rotationCount) {
        final int i = rotationCount / 2;
        final int i2 = (rotation > i) ? (rotation - rotationCount) : rotation;
        switch (this.ordinal()) {
            case 1: {
                return (i - i2 + rotationCount) % rotationCount;
            }
            case 2: {
                return (rotationCount - i2) % rotationCount;
            }
            default: {
                return rotation;
            }
        }
    }
    
    public Rotation getRotation(final Direction facing) {
        final Direction.Axis axis = facing.getAxis();
        return ((this != Mirror.LEFT_RIGHT || axis != Direction.Axis.Z) && (this != Mirror.FRONT_BACK || axis != Direction.Axis.X)) ? Rotation.NONE : Rotation.CLOCKWISE_180;
    }
    
    public Direction mirror(final Direction facing) {
        if (this == Mirror.FRONT_BACK && facing.getAxis() == Direction.Axis.X) {
            return facing.getOpposite();
        }
        return (this == Mirror.LEFT_RIGHT && facing.getAxis() == Direction.Axis.Z) ? facing.getOpposite() : facing;
    }
    
    public OctahedralGroup rotation() {
        return this.rotation;
    }
    
    public Component symbol() {
        return this.symbol;
    }
    
    @Override
    public String getSerializedName() {
        return this.id;
    }
    
    static {
        CODEC = StringRepresentable.fromEnum(Mirror::values);
        LEGACY_CODEC = ExtraCodecs.legacyEnum(Mirror::valueOf);
    }
}
