// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.Objects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import java.util.Optional;
import net.minecraft.world.level.entity.UUIDLookup;
import java.util.function.Function;
import java.util.UUID;
import com.mojang.datafixers.util.Either;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.entity.UniquelyIdentifyable;

public final class EntityReference<StoredEntityType extends UniquelyIdentifyable>
{
    private static final Codec<? extends EntityReference<?>> CODEC;
    private static final StreamCodec<ByteBuf, ? extends EntityReference<?>> STREAM_CODEC;
    private Either<UUID, StoredEntityType> entity;
    
    public static <Type extends UniquelyIdentifyable> Codec<EntityReference<Type>> codec() {
        return (Codec<EntityReference<Type>>)EntityReference.CODEC;
    }
    
    public static <Type extends UniquelyIdentifyable> StreamCodec<ByteBuf, EntityReference<Type>> streamCodec() {
        return (StreamCodec<ByteBuf, EntityReference<Type>>)EntityReference.STREAM_CODEC;
    }
    
    private EntityReference(final StoredEntityType entity) {
        this.entity = Either.right(entity);
    }
    
    private EntityReference(final UUID uuid) {
        this.entity = Either.left(uuid);
    }
    
    public static <T extends UniquelyIdentifyable> EntityReference<T> of(final T entity) {
        return (entity != null) ? new EntityReference<T>(entity) : null;
    }
    
    public static <T extends UniquelyIdentifyable> EntityReference<T> of(final UUID uuid) {
        return new EntityReference<T>(uuid);
    }
    
    public UUID getUUID() {
        return this.entity.map(uuid -> uuid, (Function<? super StoredEntityType, ? extends UUID>)UniquelyIdentifyable::getUUID);
    }
    
    public StoredEntityType getEntity(final UUIDLookup<? extends UniquelyIdentifyable> uuidLookup, final Class<StoredEntityType> entityClass) {
        final Optional<StoredEntityType> optional = this.entity.right();
        if (optional.isPresent()) {
            final StoredEntityType uniquelyIdentifyable = optional.get();
            if (!uniquelyIdentifyable.isRemoved()) {
                return uniquelyIdentifyable;
            }
            this.entity = Either.left(uniquelyIdentifyable.getUUID());
        }
        final Optional<UUID> optional2 = this.entity.left();
        if (optional2.isPresent()) {
            final StoredEntityType uniquelyIdentifyable2 = this.resolve((UniquelyIdentifyable)uuidLookup.lookup(optional2.get()), entityClass);
            if (uniquelyIdentifyable2 != null && !uniquelyIdentifyable2.isRemoved()) {
                this.entity = Either.right(uniquelyIdentifyable2);
                return uniquelyIdentifyable2;
            }
        }
        return null;
    }
    
    public StoredEntityType getEntity(final Level level, final Class<StoredEntityType> entityClass) {
        UniquelyIdentifyable uniquelyIdentifyable;
        if (Player.class.isAssignableFrom(entityClass)) {
            Objects.requireNonNull(level);
            uniquelyIdentifyable = this.getEntity(level::getPlayerInAnyDimension, (Class<UniquelyIdentifyable>)entityClass);
        }
        else {
            Objects.requireNonNull(level);
            uniquelyIdentifyable = this.getEntity(level::getEntityInAnyDimension, (Class<UniquelyIdentifyable>)entityClass);
        }
        return (StoredEntityType)uniquelyIdentifyable;
    }
    
    private StoredEntityType resolve(final UniquelyIdentifyable entity, final Class<StoredEntityType> entityClass) {
        return (StoredEntityType)((entity != null && entityClass.isAssignableFrom(entity.getClass())) ? ((StoredEntityType)entityClass.cast(entity)) : null);
    }
    
    public boolean matches(final StoredEntityType entity) {
        return this.getUUID().equals(entity.getUUID());
    }
    
    public void store(final ValueOutput output, final String key) {
        output.store(key, UUIDUtil.CODEC, this.getUUID());
    }
    
    public static void store(final EntityReference<?> key, final ValueOutput output, final String uuid) {
        if (key != null) {
            key.store(output, uuid);
        }
    }
    
    public static <StoredEntityType extends UniquelyIdentifyable> StoredEntityType get(final EntityReference<StoredEntityType> reference, final Level level, final Class<StoredEntityType> entityClass) {
        return (StoredEntityType)((reference != null) ? reference.getEntity(level, entityClass) : null);
    }
    
    public static Entity getEntity(final EntityReference<Entity> reference, final Level level) {
        return get(reference, level, Entity.class);
    }
    
    public static LivingEntity getLivingEntity(final EntityReference<LivingEntity> reference, final Level level) {
        return get(reference, level, LivingEntity.class);
    }
    
    public static Player getPlayer(final EntityReference<Player> reference, final Level level) {
        return get(reference, level, Player.class);
    }
    
    public static <StoredEntityType extends UniquelyIdentifyable> EntityReference<StoredEntityType> read(final ValueInput input, final String key) {
        return (EntityReference)input.read(key, codec()).orElse(null);
    }
    
    public static <StoredEntityType extends UniquelyIdentifyable> EntityReference<StoredEntityType> readWithOldOwnerConversion(final ValueInput input, final String key, final Level level) {
        final Optional<UUID> optional = input.read(key, UUIDUtil.CODEC);
        return optional.isPresent() ? of((UUID)optional.get()) : input.getString(key).map(string -> OldUsersConverter.convertMobOwnerIfNecessary(level.getServer(), string)).map((Function<? super Object, ? extends EntityReference>)EntityReference::new).orElse(null);
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other != this) {
            if (other instanceof EntityReference) {
                final EntityReference<?> entityReference = (EntityReference<?>)other;
                if (this.getUUID().equals(entityReference.getUUID())) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public int hashCode() {
        return this.getUUID().hashCode();
    }
    
    public static <StoredEntityType extends UniquelyIdentifyable> StoredEntityType getEntity(final EntityReference<StoredEntityType> ref, final UUIDLookup<? extends UniquelyIdentifyable> uuidLookup, final Class<StoredEntityType> entityClass) {
        return (StoredEntityType)((ref == null) ? null : ref.getEntity(uuidLookup, entityClass));
    }
    
    static {
        CODEC = UUIDUtil.CODEC.xmap((Function<? super UUID, ? extends EntityReference<?>>)EntityReference::new, (Function<? super EntityReference<?>, ? extends UUID>)EntityReference::getUUID);
        STREAM_CODEC = UUIDUtil.STREAM_CODEC.map((Function<? super UUID, ? extends EntityReference<?>>)EntityReference::new, (Function<? super EntityReference<?>, ? extends UUID>)EntityReference::getUUID);
    }
}
