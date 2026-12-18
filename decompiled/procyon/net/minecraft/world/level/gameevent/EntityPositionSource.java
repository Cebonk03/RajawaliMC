// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent;

import net.minecraft.network.codec.ByteBufCodecs;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.level.Level;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public class EntityPositionSource implements PositionSource
{
    public static final MapCodec<EntityPositionSource> CODEC;
    public static final StreamCodec<ByteBuf, EntityPositionSource> STREAM_CODEC;
    private Either<Entity, Either<UUID, Integer>> entityOrUuidOrId;
    private final float yOffset;
    
    public EntityPositionSource(final Entity entity, final float yOffset) {
        this(Either.left(entity), yOffset);
    }
    
    private EntityPositionSource(final Either<Entity, Either<UUID, Integer>> entityOrUuidOrId, final float yOffset) {
        this.entityOrUuidOrId = entityOrUuidOrId;
        this.yOffset = yOffset;
    }
    
    @Override
    public Optional<Vec3> getPosition(final Level level) {
        if (this.entityOrUuidOrId.left().isEmpty()) {
            this.resolveEntity(level);
        }
        return this.entityOrUuidOrId.left().map(entity -> entity.position().add(0.0, this.yOffset, 0.0));
    }
    
    private void resolveEntity(final Level level) {
        this.entityOrUuidOrId.map((Function<? super Entity, ? extends Optional>)Optional::of, either -> {
            final Function<Object, Optional<Object>> function = uuid -> {
                Optional<Object> entity;
                if (level instanceof final ServerLevel serverLevel) {
                    entity = (Optional<Object>)serverLevel.getEntity(uuid);
                }
                else {
                    entity = null;
                }
                return entity;
            };
            Objects.requireNonNull(level);
            return Optional.ofNullable(either.map(function, level::getEntity));
        }).ifPresent(entity -> this.entityOrUuidOrId = Either.left(entity));
    }
    
    public UUID getUuid() {
        return this.entityOrUuidOrId.map((Function<? super Entity, ? extends UUID>)Entity::getUUID, either -> either.map(Function.identity(), integer -> {
            throw new RuntimeException("Unable to get entityId from uuid");
        }));
    }
    
    private int getId() {
        return this.entityOrUuidOrId.map((Function<? super Entity, ? extends Integer>)Entity::getId, either -> either.map(uuid -> {
            throw new IllegalStateException("Unable to get entityId from uuid");
        }, Function.identity()));
    }
    
    @Override
    public PositionSourceType<EntityPositionSource> getType() {
        return PositionSourceType.ENTITY;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(UUIDUtil.CODEC.fieldOf("source_entity").forGetter(EntityPositionSource::getUuid), Codec.FLOAT.fieldOf("y_offset").orElse(0.0f).forGetter(positionSource -> positionSource.yOffset)).apply(instance, (sourceUuid, yOffset) -> new EntityPositionSource((Either<Entity, Either<UUID, Integer>>)Either.right(Either.left(sourceUuid)), yOffset)));
        STREAM_CODEC = StreamCodec.composite((StreamCodec<? super ByteBuf, Integer>)ByteBufCodecs.VAR_INT, EntityPositionSource::getId, (StreamCodec<? super ByteBuf, Float>)ByteBufCodecs.FLOAT, entityPositionSource -> entityPositionSource.yOffset, (integer, _float) -> new EntityPositionSource((Either<Entity, Either<UUID, Integer>>)Either.right(Either.right(integer)), _float));
    }
    
    public static class Type implements PositionSourceType<EntityPositionSource>
    {
        @Override
        public MapCodec<EntityPositionSource> codec() {
            return EntityPositionSource.CODEC;
        }
        
        @Override
        public StreamCodec<ByteBuf, EntityPositionSource> streamCodec() {
            return EntityPositionSource.STREAM_CODEC;
        }
    }
}
