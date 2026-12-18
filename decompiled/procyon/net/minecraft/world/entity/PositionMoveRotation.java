// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.Mth;
import java.util.Set;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

record PositionMoveRotation(Vec3 position, Vec3 deltaMovement, float yRot, float xRot) {
    public static final StreamCodec<FriendlyByteBuf, PositionMoveRotation> STREAM_CODEC;
    
    public static PositionMoveRotation of(final Entity entity) {
        return entity.isInterpolating() ? new PositionMoveRotation(entity.getInterpolation().position(), entity.getKnownMovement(), entity.getInterpolation().yRot(), entity.getInterpolation().xRot()) : new PositionMoveRotation(entity.position(), entity.getKnownMovement(), entity.getYRot(), entity.getXRot());
    }
    
    public PositionMoveRotation withRotation(final float yRot, final float xRot) {
        return new PositionMoveRotation(this.position(), this.deltaMovement(), yRot, xRot);
    }
    
    public static PositionMoveRotation of(final TeleportTransition teleportTransition) {
        return new PositionMoveRotation(teleportTransition.position(), teleportTransition.deltaMovement(), teleportTransition.yRot(), teleportTransition.xRot());
    }
    
    public static PositionMoveRotation calculateAbsolute(final PositionMoveRotation current, final PositionMoveRotation after, final Set<Relative> relatives) {
        final double d = relatives.contains(Relative.X) ? current.position.x : 0.0;
        final double d2 = relatives.contains(Relative.Y) ? current.position.y : 0.0;
        final double d3 = relatives.contains(Relative.Z) ? current.position.z : 0.0;
        final float f = relatives.contains(Relative.Y_ROT) ? current.yRot : 0.0f;
        final float f2 = relatives.contains(Relative.X_ROT) ? current.xRot : 0.0f;
        final Vec3 vec3 = new Vec3(d + after.position.x, d2 + after.position.y, d3 + after.position.z);
        final float f3 = f + after.yRot;
        final float f4 = Mth.clamp(f2 + after.xRot, -90.0f, 90.0f);
        Vec3 vec4 = current.deltaMovement;
        if (relatives.contains(Relative.ROTATE_DELTA)) {
            final float f5 = current.yRot - f3;
            final float f6 = current.xRot - f4;
            vec4 = vec4.xRot((float)Math.toRadians(f6));
            vec4 = vec4.yRot((float)Math.toRadians(f5));
        }
        final Vec3 vec5 = new Vec3(calculateDelta(vec4.x, after.deltaMovement.x, relatives, Relative.DELTA_X), calculateDelta(vec4.y, after.deltaMovement.y, relatives, Relative.DELTA_Y), calculateDelta(vec4.z, after.deltaMovement.z, relatives, Relative.DELTA_Z));
        return new PositionMoveRotation(vec3, vec5, f3, f4);
    }
    
    private static double calculateDelta(final double position, final double deltaMovement, final Set<Relative> relatives, final Relative deltaRelative) {
        return relatives.contains(deltaRelative) ? (position + deltaMovement) : deltaMovement;
    }
    
    static {
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super FriendlyByteBuf, Vec3>)Vec3.STREAM_CODEC, PositionMoveRotation::position, (StreamCodec<? super FriendlyByteBuf, Vec3>)Vec3.STREAM_CODEC, PositionMoveRotation::deltaMovement, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, PositionMoveRotation::yRot, (StreamCodec<? super FriendlyByteBuf, Float>)ByteBufCodecs.FLOAT, PositionMoveRotation::xRot, PositionMoveRotation::new);
    }
}
