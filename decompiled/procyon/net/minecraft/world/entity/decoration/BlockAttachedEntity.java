// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.decoration;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Explosion;
import org.bukkit.event.hanging.HangingBreakByEntityEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.Event;
import org.bukkit.entity.Hanging;
import org.bukkit.event.hanging.HangingBreakEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import net.minecraft.world.entity.Entity;

public abstract class BlockAttachedEntity extends Entity
{
    private static final Logger LOGGER;
    private int checkInterval;
    protected BlockPos pos;
    
    protected BlockAttachedEntity(final EntityType<? extends BlockAttachedEntity> type, final Level level) {
        super(type, level);
        this.checkInterval = this.getId() % this.level().spigotConfig.hangingTickFrequency;
    }
    
    protected BlockAttachedEntity(final EntityType<? extends BlockAttachedEntity> type, final Level level, final BlockPos pos) {
        this(type, level);
        this.pos = pos;
    }
    
    protected abstract void recalculateBoundingBox();
    
    @Override
    public void tick() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            this.checkBelowWorld();
            if (this.checkInterval++ == this.level().spigotConfig.hangingTickFrequency) {
                this.checkInterval = 0;
                if (!this.isRemoved() && !this.survives()) {
                    HangingBreakEvent.RemoveCause cause;
                    if (!this.level().getBlockState(this.blockPosition()).isAir()) {
                        cause = HangingBreakEvent.RemoveCause.OBSTRUCTION;
                    }
                    else {
                        cause = HangingBreakEvent.RemoveCause.PHYSICS;
                    }
                    final HangingBreakEvent event = new HangingBreakEvent((Hanging)this.getBukkitEntity(), cause);
                    this.level().getCraftServer().getPluginManager().callEvent(event);
                    if (this.isRemoved() || event.isCancelled()) {
                        return;
                    }
                    this.discard(EntityRemoveEvent.Cause.DROP);
                    this.dropItem(serverLevel, null);
                }
            }
        }
    }
    
    public abstract boolean survives();
    
    @Override
    public boolean isPickable() {
        return true;
    }
    
    @Override
    public boolean skipAttackInteraction(final Entity entity) {
        if (entity instanceof final Player player) {
            if (!this.level().mayInteract(player, this.pos) || this.hurtOrSimulate(this.damageSources().playerAttack(player), 0.0f)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean hurtClient(final DamageSource damageSource) {
        return !this.isInvulnerableToBase(damageSource);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableToBase(damageSource)) {
            return false;
        }
        if (!level.getGameRules().get(GameRules.MOB_GRIEFING) && damageSource.getEntity() instanceof Mob) {
            return false;
        }
        if (!this.isRemoved()) {
            final Entity damager = (!damageSource.isDirect() && damageSource.getEntity() != null) ? damageSource.getEntity() : damageSource.getDirectEntity();
            HangingBreakEvent event;
            if (damager != null) {
                event = new HangingBreakByEntityEvent((Hanging)this.getBukkitEntity(), damager.getBukkitEntity(), damageSource.is(DamageTypeTags.IS_EXPLOSION) ? HangingBreakEvent.RemoveCause.EXPLOSION : HangingBreakEvent.RemoveCause.ENTITY);
            }
            else {
                event = new HangingBreakEvent((Hanging)this.getBukkitEntity(), damageSource.is(DamageTypeTags.IS_EXPLOSION) ? HangingBreakEvent.RemoveCause.EXPLOSION : HangingBreakEvent.RemoveCause.DEFAULT);
            }
            this.level().getCraftServer().getPluginManager().callEvent(event);
            if (this.isRemoved() || event.isCancelled()) {
                return true;
            }
            this.kill(level);
            this.markHurt();
            this.dropItem(level, damageSource.getEntity());
        }
        return true;
    }
    
    @Override
    public boolean ignoreExplosion(final Explosion explosion) {
        final Entity directSourceEntity = explosion.getDirectSourceEntity();
        return (directSourceEntity != null && directSourceEntity.isInWater()) || !explosion.shouldAffectBlocklikeEntities() || super.ignoreExplosion(explosion);
    }
    
    @Override
    public void move(final MoverType type, final Vec3 movement) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (!this.isRemoved() && movement.lengthSqr() > 0.0) {
                final HangingBreakEvent event = new HangingBreakEvent((Hanging)this.getBukkitEntity(), HangingBreakEvent.RemoveCause.PHYSICS);
                this.level().getCraftServer().getPluginManager().callEvent(event);
                if (this.isRemoved() || event.isCancelled()) {
                    return;
                }
                this.kill(serverLevel);
                this.dropItem(serverLevel, null);
            }
        }
    }
    
    @Override
    public void push(final double x, final double y, final double z, final Entity pushingEntity) {
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output, final boolean includeAll) {
        if (includeAll) {
            this.addAdditionalSaveData(output);
        }
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        output.store("block_pos", BlockPos.CODEC, this.getPos());
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        final BlockPos blockPos = input.read("block_pos", BlockPos.CODEC).orElse(null);
        if (blockPos != null && blockPos.closerThan(this.blockPosition(), 16.0)) {
            this.pos = blockPos;
        }
        else {
            BlockAttachedEntity.LOGGER.error("Block-attached entity at invalid position: {}", blockPos);
        }
    }
    
    public abstract void dropItem(final ServerLevel p0, final Entity p1);
    
    @Override
    protected boolean repositionEntityAfterLoad() {
        return false;
    }
    
    @Override
    public void setPos(final double x, final double y, final double z) {
        this.pos = BlockPos.containing(x, y, z);
        this.recalculateBoundingBox();
        super.needsSync = true;
    }
    
    public BlockPos getPos() {
        return this.pos;
    }
    
    @Override
    public void thunderHit(final ServerLevel level, final LightningBolt lightning) {
    }
    
    @Override
    public void refreshDimensions() {
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}
