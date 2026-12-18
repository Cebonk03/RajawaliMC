// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.util.ExtraCodecs;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.ByIdMap;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import com.mojang.math.OctahedralGroup;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import java.util.function.IntFunction;
import net.minecraft.util.StringRepresentable;

public enum Rotation implements StringRepresentable
{
    NONE(0, "none", OctahedralGroup.IDENTITY), 
    CLOCKWISE_90(1, "clockwise_90", OctahedralGroup.ROT_90_Y_NEG), 
    CLOCKWISE_180(2, "180", OctahedralGroup.ROT_180_FACE_XZ), 
    COUNTERCLOCKWISE_90(3, "counterclockwise_90", OctahedralGroup.ROT_90_Y_POS);
    
    public static final IntFunction<Rotation> BY_ID;
    public static final Codec<Rotation> CODEC;
    public static final StreamCodec<ByteBuf, Rotation> STREAM_CODEC;
    @Deprecated
    public static final Codec<Rotation> LEGACY_CODEC;
    private final int index;
    private final String id;
    private final OctahedralGroup rotation;
    
    private Rotation(final int index, final String id, final OctahedralGroup rotation) {
        this.index = index;
        this.id = id;
        this.rotation = rotation;
    }
    
    public Rotation getRotated(final Rotation rotation) {
        Rotation rotation2 = null;
        Label_0239: {
            switch (rotation.ordinal()) {
                case 1: {
                    switch (this.ordinal()) {
                        case 0: {
                            rotation2 = Rotation.CLOCKWISE_90;
                            break Label_0239;
                        }
                        case 1: {
                            rotation2 = Rotation.CLOCKWISE_180;
                            break Label_0239;
                        }
                        case 2: {
                            rotation2 = Rotation.COUNTERCLOCKWISE_90;
                            break Label_0239;
                        }
                        case 3: {
                            rotation2 = Rotation.NONE;
                            break Label_0239;
                        }
                        default: {
                            throw new MatchException(null, null);
                        }
                    }
                    break;
                }
                case 2: {
                    switch (this.ordinal()) {
                        case 0: {
                            rotation2 = Rotation.CLOCKWISE_180;
                            break Label_0239;
                        }
                        case 1: {
                            rotation2 = Rotation.COUNTERCLOCKWISE_90;
                            break Label_0239;
                        }
                        case 2: {
                            rotation2 = Rotation.NONE;
                            break Label_0239;
                        }
                        case 3: {
                            rotation2 = Rotation.CLOCKWISE_90;
                            break Label_0239;
                        }
                        default: {
                            throw new MatchException(null, null);
                        }
                    }
                    break;
                }
                case 3: {
                    switch (this.ordinal()) {
                        case 0: {
                            rotation2 = Rotation.COUNTERCLOCKWISE_90;
                            break Label_0239;
                        }
                        case 1: {
                            rotation2 = Rotation.NONE;
                            break Label_0239;
                        }
                        case 2: {
                            rotation2 = Rotation.CLOCKWISE_90;
                            break Label_0239;
                        }
                        case 3: {
                            rotation2 = Rotation.CLOCKWISE_180;
                            break Label_0239;
                        }
                        default: {
                            throw new MatchException(null, null);
                        }
                    }
                    break;
                }
                default: {
                    rotation2 = this;
                    break;
                }
            }
        }
        return rotation2;
    }
    
    public OctahedralGroup rotation() {
        return this.rotation;
    }
    
    public Direction rotate(final Direction facing) {
        if (facing.getAxis() == Direction.Axis.Y) {
            return facing;
        }
        return switch (this.ordinal()) {
            case 1 -> facing.getClockWise();
            case 2 -> facing.getOpposite();
            case 3 -> facing.getCounterClockWise();
            default -> facing;
        };
    }
    
    public int rotate(final int rotation, final int positionCount) {
        return switch (this.ordinal()) {
            case 1 -> (rotation + positionCount / 4) % positionCount;
            case 2 -> (rotation + positionCount / 2) % positionCount;
            case 3 -> (rotation + positionCount * 3 / 4) % positionCount;
            default -> rotation;
        };
    }
    
    public static Rotation getRandom(final RandomSource random) {
        return Util.getRandom(values(), random);
    }
    
    public static List<Rotation> getShuffled(final RandomSource random) {
        return Util.shuffledCopy(values(), random);
    }
    
    @Override
    public String getSerializedName() {
        return this.id;
    }
    
    private int getIndex() {
        return this.index;
    }
    
    static {
        BY_ID = ByIdMap.continuous(Rotation::getIndex, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        CODEC = StringRepresentable.fromEnum(Rotation::values);
        STREAM_CODEC = ByteBufCodecs.idMapper(Rotation.BY_ID, Rotation::getIndex);
        LEGACY_CODEC = ExtraCodecs.legacyEnum(Rotation::valueOf);
    }
}
