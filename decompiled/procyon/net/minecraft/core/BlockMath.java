// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

import java.util.function.Function;
import net.minecraft.util.Util;
import com.google.common.collect.Maps;
import org.joml.Quaternionfc;
import org.joml.Vector3fc;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.mojang.math.MatrixUtil;
import org.joml.Matrix4fc;
import org.joml.Matrix4f;
import com.mojang.math.Transformation;
import java.util.Map;

public class BlockMath
{
    private static final Map<Direction, Transformation> VANILLA_UV_TRANSFORM_LOCAL_TO_GLOBAL;
    private static final Map<Direction, Transformation> VANILLA_UV_TRANSFORM_GLOBAL_TO_LOCAL;
    
    public static Transformation blockCenterToCorner(final Transformation transformation) {
        final Matrix4f matrix4f = new Matrix4f().translation(0.5f, 0.5f, 0.5f);
        matrix4f.mul(transformation.getMatrix());
        matrix4f.translate(-0.5f, -0.5f, -0.5f);
        return new Transformation(matrix4f);
    }
    
    public static Transformation blockCornerToCenter(final Transformation transformation) {
        final Matrix4f matrix4f = new Matrix4f().translation(-0.5f, -0.5f, -0.5f);
        matrix4f.mul(transformation.getMatrix());
        matrix4f.translate(0.5f, 0.5f, 0.5f);
        return new Transformation(matrix4f);
    }
    
    public static Transformation getFaceTransformation(final Transformation transformation, final Direction direction) {
        if (MatrixUtil.isIdentity(transformation.getMatrix())) {
            return transformation;
        }
        Transformation transformation2 = BlockMath.VANILLA_UV_TRANSFORM_LOCAL_TO_GLOBAL.get(direction);
        transformation2 = transformation.compose(transformation2);
        final Vector3f vector3f = transformation2.getMatrix().transformDirection(new Vector3f(0.0f, 0.0f, 1.0f));
        final Direction approximateNearest = Direction.getApproximateNearest(vector3f.x, vector3f.y, vector3f.z);
        return BlockMath.VANILLA_UV_TRANSFORM_GLOBAL_TO_LOCAL.get(approximateNearest).compose(transformation2);
    }
    
    static {
        VANILLA_UV_TRANSFORM_LOCAL_TO_GLOBAL = Maps.newEnumMap((Map<Enum, ?>)Map.of(Direction.SOUTH, Transformation.identity(), Direction.EAST, new Transformation(null, new Quaternionf().rotateY(1.5707964f), null, null), Direction.WEST, new Transformation(null, new Quaternionf().rotateY(-1.5707964f), null, null), Direction.NORTH, new Transformation(null, new Quaternionf().rotateY(3.1415927f), null, null), Direction.UP, new Transformation(null, new Quaternionf().rotateX(-1.5707964f), null, null), (K)Direction.DOWN, new Transformation(null, new Quaternionf().rotateX(1.5707964f), null, null)));
        VANILLA_UV_TRANSFORM_GLOBAL_TO_LOCAL = Maps.newEnumMap((Map<Enum, ?>)Util.mapValues((Map<K, Transformation>)BlockMath.VANILLA_UV_TRANSFORM_LOCAL_TO_GLOBAL, (Function<? super Transformation, ? extends V>)Transformation::inverse));
    }
}
