// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.gameevent.vibrations;

import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.Entity;
import java.util.UUID;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;

record VibrationInfo(Holder<GameEvent> gameEvent, float distance, Vec3 pos, UUID uuid, UUID projectileOwnerUuid, Entity entity) {
    public static final Codec<VibrationInfo> CODEC;
    
    public VibrationInfo(final Holder<GameEvent> gameEvent, final float distance, final Vec3 pos, final UUID uuid, final UUID projectileOwnerUuid) {
        this(gameEvent, distance, pos, uuid, projectileOwnerUuid, null);
    }
    
    public VibrationInfo(final Holder<GameEvent> gameEvent, final float distance, final Vec3 pos, final Entity entity) {
        this(gameEvent, distance, pos, (entity == null) ? null : entity.getUUID(), getProjectileOwner(entity), entity);
    }
    
    private static UUID getProjectileOwner(final Entity entity) {
        if (entity instanceof final Projectile projectile) {
            if (projectile.getOwner() != null) {
                return projectile.getOwner().getUUID();
            }
        }
        return null;
    }
    
    public Optional<Entity> getEntity(final ServerLevel level) {
        return Optional.ofNullable(this.entity).or(() -> {
            Optional.ofNullable(this.uuid);
            Objects.requireNonNull(level);
            final Optional<UUID> optional;
            return optional.map((Function<? super UUID, ?>)level::getEntity);
        });
    }
    
    public Optional<Entity> getProjectileOwner(final ServerLevel level) {
        return this.getEntity(level).filter(entity -> entity instanceof Projectile).map(entity -> entity).map((Function<? super Object, ? extends Entity>)Projectile::getOwner).or(() -> {
            Optional.ofNullable(this.projectileOwnerUuid);
            Objects.requireNonNull(level);
            final Optional<UUID> optional;
            return optional.map((Function<? super UUID, ?>)level::getEntity);
        });
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(GameEvent.CODEC.fieldOf("game_event").forGetter(VibrationInfo::gameEvent), Codec.floatRange(0.0f, Float.MAX_VALUE).fieldOf("distance").forGetter(VibrationInfo::distance), Vec3.CODEC.fieldOf("pos").forGetter(VibrationInfo::pos), UUIDUtil.CODEC.lenientOptionalFieldOf("source").forGetter(info -> Optional.ofNullable(info.uuid())), UUIDUtil.CODEC.lenientOptionalFieldOf("projectile_owner").forGetter(info -> Optional.ofNullable(info.projectileOwnerUuid()))).apply(instance, (gameEvent, distance, pos, uuid, entity) -> new VibrationInfo(gameEvent, distance, pos, uuid.orElse(null), entity.orElse(null))));
    }
}
