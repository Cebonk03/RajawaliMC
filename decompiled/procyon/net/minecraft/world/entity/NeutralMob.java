// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.player.Player;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.entity.UniquelyIdentifyable;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.Level;

public interface NeutralMob
{
    public static final String TAG_ANGER_END_TIME = "anger_end_time";
    public static final String TAG_ANGRY_AT = "angry_at";
    public static final long NO_ANGER_END_TIME = -1L;
    
    long getPersistentAngerEndTime();
    
    default void setTimeToRemainAngry(final long time) {
        this.setPersistentAngerEndTime(this.level().getGameTime() + time);
    }
    
    void setPersistentAngerEndTime(final long p0);
    
    EntityReference<LivingEntity> getPersistentAngerTarget();
    
    void setPersistentAngerTarget(final EntityReference<LivingEntity> p0);
    
    void startPersistentAngerTimer();
    
    Level level();
    
    default void addPersistentAngerSaveData(final ValueOutput output) {
        output.putLong("anger_end_time", this.getPersistentAngerEndTime());
        output.storeNullable("angry_at", EntityReference.codec(), (EntityReference<UniquelyIdentifyable>)this.getPersistentAngerTarget());
    }
    
    default void readPersistentAngerSaveData(final Level level, final ValueInput input) {
        final Optional<Long> _long = input.getLong("anger_end_time");
        if (_long.isPresent()) {
            this.setPersistentAngerEndTime(_long.get());
        }
        else {
            final Optional<Integer> _int = input.getInt("AngerTime");
            if (_int.isPresent()) {
                this.setTimeToRemainAngry(_int.get());
            }
            else {
                this.setPersistentAngerEndTime(-1L);
            }
        }
        if (level instanceof ServerLevel) {
            this.setPersistentAngerTarget(EntityReference.read(input, "angry_at"));
            if (this instanceof final Entity entity) {
                if (!entity.firstTick) {
                    this.tickInitialPersistentAnger(level);
                }
            }
        }
    }
    
    default void updatePersistentAnger(final ServerLevel level, final boolean updateAnger) {
        final LivingEntity target = this.getTarget();
        final EntityReference<LivingEntity> persistentAngerTarget = this.getPersistentAngerTarget();
        if (persistentAngerTarget != null && target != null && target.getHealth() <= 0.0f && persistentAngerTarget.matches(target) && target instanceof Mob) {
            this.stopBeingAngry();
        }
        else {
            if (target != null) {
                final boolean newTarget = persistentAngerTarget == null || !persistentAngerTarget.matches(target);
                if (newTarget) {
                    this.setPersistentAngerTarget(EntityReference.of(target));
                }
                if (newTarget || updateAnger) {
                    this.startPersistentAngerTimer();
                }
            }
            if (persistentAngerTarget != null && !this.isAngry() && (target == null || !isValidPlayerTarget(target) || !updateAnger)) {
                this.stopBeingAngry();
            }
        }
    }
    
    default boolean isValidPlayerTarget(final LivingEntity target) {
        if (target instanceof final Player player) {
            if (!player.isCreative() && !player.isSpectator()) {
                return true;
            }
        }
        return false;
    }
    
    default boolean isAngryAt(final LivingEntity entity, final ServerLevel level) {
        if (!this.canAttack(entity)) {
            return false;
        }
        if (isValidPlayerTarget(entity) && this.isAngryAtAllPlayers(level)) {
            return true;
        }
        final EntityReference<LivingEntity> persistentAngerTarget = this.getPersistentAngerTarget();
        return persistentAngerTarget != null && persistentAngerTarget.matches(entity);
    }
    
    default boolean isAngryAtAllPlayers(final ServerLevel level) {
        return level.getGameRules().get(GameRules.UNIVERSAL_ANGER) && this.isAngry() && this.getPersistentAngerTarget() == null;
    }
    
    default boolean isAngry() {
        final long persistentAngerEndTime = this.getPersistentAngerEndTime();
        if (persistentAngerEndTime > 0L) {
            final long l = persistentAngerEndTime - this.level().getGameTime();
            return l > 0L;
        }
        return false;
    }
    
    default void playerDied(final ServerLevel level, final Player player) {
        if (level.getGameRules().get(GameRules.FORGIVE_DEAD_PLAYERS)) {
            final EntityReference<LivingEntity> persistentAngerTarget = this.getPersistentAngerTarget();
            if (persistentAngerTarget != null && persistentAngerTarget.matches(player)) {
                this.stopBeingAngry();
            }
        }
    }
    
    default void forgetCurrentTargetAndRefreshUniversalAnger() {
        this.stopBeingAngry();
        this.startPersistentAngerTimer();
    }
    
    default void stopBeingAngry() {
        this.setLastHurtByMob(null);
        this.setPersistentAngerTarget(null);
        this.setTarget(null, EntityTargetEvent.TargetReason.FORGOT_TARGET);
        this.setPersistentAngerEndTime(-1L);
    }
    
    LivingEntity getLastHurtByMob();
    
    void setLastHurtByMob(final LivingEntity p0);
    
    void setTarget(final LivingEntity p0);
    
    boolean setTarget(final LivingEntity p0, final EntityTargetEvent.TargetReason p1);
    
    boolean canAttack(final LivingEntity p0);
    
    LivingEntity getTarget();
    
    default void tickInitialPersistentAnger(final Level level) {
        final LivingEntity target = EntityReference.getLivingEntity(this.getPersistentAngerTarget(), level);
        if (target != null) {
            this.setTarget(target, null);
        }
    }
}
