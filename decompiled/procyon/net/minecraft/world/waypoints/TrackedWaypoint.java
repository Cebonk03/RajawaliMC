// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.waypoints;

import java.util.Optional;
import java.util.function.Function;
import java.util.Objects;
import org.apache.commons.lang3.function.TriFunction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.VarInt;
import net.minecraft.util.Mth;
import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import java.util.UUID;
import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.slf4j.Logger;

public abstract class TrackedWaypoint implements Waypoint
{
    static final Logger LOGGER;
    public static final StreamCodec<ByteBuf, TrackedWaypoint> STREAM_CODEC;
    protected final Either<UUID, String> identifier;
    private final Icon icon;
    private final Type type;
    
    TrackedWaypoint(final Either<UUID, String> identifier, final Icon icon, final Type type) {
        this.identifier = identifier;
        this.icon = icon;
        this.type = type;
    }
    
    public Either<UUID, String> id() {
        return this.identifier;
    }
    
    public abstract void update(final TrackedWaypoint p0);
    
    public void write(final ByteBuf buffer) {
        final FriendlyByteBuf friendlyByteBuf = new FriendlyByteBuf(buffer);
        friendlyByteBuf.writeEither(this.identifier, UUIDUtil.STREAM_CODEC, FriendlyByteBuf::writeUtf);
        Icon.STREAM_CODEC.encode(friendlyByteBuf, this.icon);
        friendlyByteBuf.writeEnum(this.type);
        this.writeContents(buffer);
    }
    
    public abstract void writeContents(final ByteBuf p0);
    
    private static TrackedWaypoint read(final ByteBuf buffer) {
        final FriendlyByteBuf friendlyByteBuf = new FriendlyByteBuf(buffer);
        final Either<UUID, String> either = friendlyByteBuf.readEither(UUIDUtil.STREAM_CODEC, FriendlyByteBuf::readUtf);
        final Icon icon = Icon.STREAM_CODEC.decode(friendlyByteBuf);
        final Type type = friendlyByteBuf.readEnum(Type.class);
        return type.constructor.apply(either, icon, friendlyByteBuf);
    }
    
    public static TrackedWaypoint setPosition(final UUID uuid, final Icon icon, final Vec3i position) {
        return new Vec3iWaypoint(uuid, icon, position);
    }
    
    public static TrackedWaypoint setChunk(final UUID uuid, final Icon icon, final ChunkPos chunkPos) {
        return new ChunkWaypoint(uuid, icon, chunkPos);
    }
    
    public static TrackedWaypoint setAzimuth(final UUID uuid, final Icon icon, final float angle) {
        return new AzimuthWaypoint(uuid, icon, angle);
    }
    
    public static TrackedWaypoint empty(final UUID uuid) {
        return new EmptyWaypoint(uuid);
    }
    
    public abstract double yawAngleToCamera(final Level p0, final Camera p1, final PartialTickSupplier p2);
    
    public abstract PitchDirection pitchDirectionToCamera(final Level p0, final Projector p1, final PartialTickSupplier p2);
    
    public abstract double distanceSquared(final Entity p0);
    
    public Icon icon() {
        return this.icon;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        STREAM_CODEC = StreamCodec.ofMember(TrackedWaypoint::write, TrackedWaypoint::read);
    }
    
    static class AzimuthWaypoint extends TrackedWaypoint
    {
        private float angle;
        
        public AzimuthWaypoint(final UUID uuid, final Icon icon, final float angle) {
            super(Either.left(uuid), icon, Type.AZIMUTH);
            this.angle = angle;
        }
        
        public AzimuthWaypoint(final Either<UUID, String> identifier, final Icon icon, final FriendlyByteBuf buffer) {
            super(identifier, icon, Type.AZIMUTH);
            this.angle = buffer.readFloat();
        }
        
        @Override
        public void update(final TrackedWaypoint waypoint) {
            if (waypoint instanceof final AzimuthWaypoint azimuthWaypoint) {
                this.angle = azimuthWaypoint.angle;
            }
            else {
                TrackedWaypoint.LOGGER.warn("Unsupported Waypoint update operation: {}", waypoint.getClass());
            }
        }
        
        @Override
        public void writeContents(final ByteBuf buffer) {
            buffer.writeFloat(this.angle);
        }
        
        @Override
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickGetter) {
            return Mth.degreesDifference(camera.yaw(), this.angle * 57.295776f);
        }
        
        @Override
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickGetter) {
            final double d = projector.projectHorizonToScreen();
            if (d < -1.0) {
                return PitchDirection.DOWN;
            }
            return (d > 1.0) ? PitchDirection.UP : PitchDirection.NONE;
        }
        
        @Override
        public double distanceSquared(final Entity entity) {
            return Double.POSITIVE_INFINITY;
        }
    }
    
    static class ChunkWaypoint extends TrackedWaypoint
    {
        private ChunkPos chunkPos;
        
        public ChunkWaypoint(final UUID uuid, final Icon icon, final ChunkPos chunkPos) {
            super(Either.left(uuid), icon, Type.CHUNK);
            this.chunkPos = chunkPos;
        }
        
        public ChunkWaypoint(final Either<UUID, String> identifier, final Icon icon, final FriendlyByteBuf buffer) {
            super(identifier, icon, Type.CHUNK);
            this.chunkPos = new ChunkPos(buffer.readVarInt(), buffer.readVarInt());
        }
        
        @Override
        public void update(final TrackedWaypoint waypoint) {
            if (waypoint instanceof final ChunkWaypoint chunkWaypoint) {
                this.chunkPos = chunkWaypoint.chunkPos;
            }
            else {
                TrackedWaypoint.LOGGER.warn("Unsupported Waypoint update operation: {}", waypoint.getClass());
            }
        }
        
        @Override
        public void writeContents(final ByteBuf buffer) {
            VarInt.write(buffer, this.chunkPos.x);
            VarInt.write(buffer, this.chunkPos.z);
        }
        
        private Vec3 position(final double y) {
            return Vec3.atCenterOf(this.chunkPos.getMiddleBlockPosition((int)y));
        }
        
        @Override
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickGetter) {
            final Vec3 vec3 = camera.position();
            final Vec3 vec4 = vec3.subtract(this.position(vec3.y())).rotateClockwise90();
            final float f = (float)Mth.atan2(vec4.z(), vec4.x()) * 57.295776f;
            return Mth.degreesDifference(camera.yaw(), f);
        }
        
        @Override
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickGetter) {
            final double d = projector.projectHorizonToScreen();
            if (d < -1.0) {
                return PitchDirection.DOWN;
            }
            return (d > 1.0) ? PitchDirection.UP : PitchDirection.NONE;
        }
        
        @Override
        public double distanceSquared(final Entity entity) {
            return entity.distanceToSqr(Vec3.atCenterOf(this.chunkPos.getMiddleBlockPosition(entity.getBlockY())));
        }
    }
    
    static class EmptyWaypoint extends TrackedWaypoint
    {
        private EmptyWaypoint(final Either<UUID, String> identifier, final Icon icon, final FriendlyByteBuf buffer) {
            super(identifier, icon, Type.EMPTY);
        }
        
        EmptyWaypoint(final UUID uuid) {
            super(Either.left(uuid), Icon.NULL, Type.EMPTY);
        }
        
        @Override
        public void update(final TrackedWaypoint waypoint) {
        }
        
        @Override
        public void writeContents(final ByteBuf buffer) {
        }
        
        @Override
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickGetter) {
            return Double.NaN;
        }
        
        @Override
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickGetter) {
            return PitchDirection.NONE;
        }
        
        @Override
        public double distanceSquared(final Entity entity) {
            return Double.POSITIVE_INFINITY;
        }
    }
    
    public enum PitchDirection
    {
        NONE, 
        UP, 
        DOWN;
    }
    
    enum Type
    {
        EMPTY((TriFunction<Either<UUID, String>, Icon, FriendlyByteBuf, TrackedWaypoint>)EmptyWaypoint::new), 
        VEC3I((TriFunction<Either<UUID, String>, Icon, FriendlyByteBuf, TrackedWaypoint>)Vec3iWaypoint::new), 
        CHUNK((TriFunction<Either<UUID, String>, Icon, FriendlyByteBuf, TrackedWaypoint>)ChunkWaypoint::new), 
        AZIMUTH((TriFunction<Either<UUID, String>, Icon, FriendlyByteBuf, TrackedWaypoint>)AzimuthWaypoint::new);
        
        final TriFunction<Either<UUID, String>, Icon, FriendlyByteBuf, TrackedWaypoint> constructor;
        
        private Type(final TriFunction<Either<UUID, String>, Icon, FriendlyByteBuf, TrackedWaypoint> constructor) {
            this.constructor = constructor;
        }
    }
    
    static class Vec3iWaypoint extends TrackedWaypoint
    {
        private Vec3i vector;
        
        public Vec3iWaypoint(final UUID uuid, final Icon icon, final Vec3i vector) {
            super(Either.left(uuid), icon, Type.VEC3I);
            this.vector = vector;
        }
        
        public Vec3iWaypoint(final Either<UUID, String> identifier, final Icon icon, final FriendlyByteBuf buffer) {
            super(identifier, icon, Type.VEC3I);
            this.vector = new Vec3i(buffer.readVarInt(), buffer.readVarInt(), buffer.readVarInt());
        }
        
        @Override
        public void update(final TrackedWaypoint waypoint) {
            if (waypoint instanceof final Vec3iWaypoint vec3iWaypoint) {
                this.vector = vec3iWaypoint.vector;
            }
            else {
                TrackedWaypoint.LOGGER.warn("Unsupported Waypoint update operation: {}", waypoint.getClass());
            }
        }
        
        @Override
        public void writeContents(final ByteBuf buffer) {
            VarInt.write(buffer, this.vector.getX());
            VarInt.write(buffer, this.vector.getY());
            VarInt.write(buffer, this.vector.getZ());
        }
        
        private Vec3 position(final Level level, final PartialTickSupplier partialTickGetter) {
            final Optional<UUID> left = super.identifier.left();
            Objects.requireNonNull(level);
            return left.map((Function<? super UUID, ?>)level::getEntity).map(entity -> (entity.blockPosition().distManhattan(this.vector) > 3) ? null : entity.getEyePosition(partialTickGetter.apply(entity))).orElseGet(() -> Vec3.atCenterOf(this.vector));
        }
        
        @Override
        public double yawAngleToCamera(final Level level, final Camera camera, final PartialTickSupplier partialTickGetter) {
            final Vec3 vec3 = camera.position().subtract(this.position(level, partialTickGetter)).rotateClockwise90();
            final float f = (float)Mth.atan2(vec3.z(), vec3.x()) * 57.295776f;
            return Mth.degreesDifference(camera.yaw(), f);
        }
        
        @Override
        public PitchDirection pitchDirectionToCamera(final Level level, final Projector projector, final PartialTickSupplier partialTickGetter) {
            final Vec3 vec3 = projector.projectPointToScreen(this.position(level, partialTickGetter));
            final boolean flag = vec3.z > 1.0;
            final double d = flag ? (-vec3.y) : vec3.y;
            if (d < -1.0) {
                return PitchDirection.DOWN;
            }
            if (d > 1.0) {
                return PitchDirection.UP;
            }
            if (flag) {
                if (vec3.y > 0.0) {
                    return PitchDirection.UP;
                }
                if (vec3.y < 0.0) {
                    return PitchDirection.DOWN;
                }
            }
            return PitchDirection.NONE;
        }
        
        @Override
        public double distanceSquared(final Entity entity) {
            return entity.distanceToSqr(Vec3.atCenterOf(this.vector));
        }
    }
    
    public interface Camera
    {
        float yaw();
        
        Vec3 position();
    }
    
    public interface Projector
    {
        Vec3 projectPointToScreen(final Vec3 p0);
        
        double projectHorizonToScreen();
    }
}
