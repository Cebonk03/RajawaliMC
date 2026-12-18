// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.projectile.throwableitemprojectile;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.core.SectionPos;
import java.util.function.Consumer;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Endermite;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import net.minecraft.world.entity.Relative;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.EntityHitResult;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class ThrownEnderpearl extends ThrowableItemProjectile
{
    private long ticketTimer;
    
    public ThrownEnderpearl(final EntityType<? extends ThrownEnderpearl> type, final Level level) {
        super(type, level);
        this.ticketTimer = 0L;
    }
    
    public ThrownEnderpearl(final Level level, final LivingEntity owner, final ItemStack item) {
        super(EntityType.ENDER_PEARL, owner, level, item);
        this.ticketTimer = 0L;
    }
    
    @Override
    public Item getDefaultItem() {
        return Items.ENDER_PEARL;
    }
    
    @Override
    protected void setOwner(final EntityReference<Entity> owner) {
        this.deregisterFromCurrentOwner();
        super.setOwner(owner);
        this.registerToCurrentOwner();
    }
    
    private void deregisterFromCurrentOwner() {
        final Entity owner = this.getOwner();
        if (owner instanceof final ServerPlayer serverPlayer) {
            serverPlayer.deregisterEnderPearl(this);
        }
    }
    
    private void registerToCurrentOwner() {
        final Entity owner = this.getOwner();
        if (owner instanceof final ServerPlayer serverPlayer) {
            serverPlayer.registerEnderPearl(this);
        }
    }
    
    @Override
    public Entity getOwner() {
        if (super.owner != null) {
            final Level level = this.level();
            if (level instanceof final ServerLevel serverLevel) {
                return super.owner.getEntity(serverLevel, Entity.class);
            }
        }
        return super.getOwner();
    }
    
    private static Entity findOwnerIncludingDeadPlayer(final ServerLevel level, final UUID id) {
        final Entity entityInAnyDimension = level.getEntityInAnyDimension(id);
        return (entityInAnyDimension != null) ? entityInAnyDimension : level.getServer().getPlayerList().getPlayer(id);
    }
    
    @Override
    protected void onHitEntity(final EntityHitResult result) {
        super.onHitEntity(result);
        result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0.0f);
    }
    
    @Override
    protected void onHit(final HitResult result) {
        super.onHit(result);
        if (UniverseConfig.cancelProjectileHitsWhenEventIsCancelled && super.hitCancelled) {
            return;
        }
        for (int i = 0; i < 32; ++i) {
            this.level().addParticle(ParticleTypes.PORTAL, this.getX(), this.getY() + super.random.nextDouble() * 2.0, this.getZ(), super.random.nextGaussian(), 0.0, super.random.nextGaussian());
        }
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (!this.isRemoved()) {
                final Entity owner = this.getOwner();
                if (owner != null && isAllowedToTeleportOwner(owner, serverLevel)) {
                    final Vec3 vec3 = this.oldPosition();
                    if (owner instanceof final ServerPlayer serverPlayer) {
                        if (serverPlayer.connection.isAcceptingMessages()) {
                            final Consumer<ServerPlayer> teleportPlayerCrossDimensionTask = taskServerPlayer -> {
                                final double preTeleportX = serverPlayer.getX();
                                final double preTeleportY = serverPlayer.getY();
                                final double preTeleportZ = serverPlayer.getZ();
                                final float preTeleportYRot = serverPlayer.getYRot();
                                final float preTeleportXRot = serverPlayer.getXRot();
                                new TeleportTransition(serverLevel, vec3, Vec3.ZERO, 0.0f, 0.0f, Relative.union(Relative.ROTATION, Relative.DELTA), TeleportTransition.DO_NOTHING, PlayerTeleportEvent.TeleportCause.ENDER_PEARL);
                                final TeleportTransition teleportTransition;
                                final ServerPlayer serverPlayer2 = taskServerPlayer.teleport(teleportTransition);
                                if (serverPlayer2 == null) {
                                    this.discard(EntityRemoveEvent.Cause.HIT);
                                    return;
                                }
                                else {
                                    if (super.random.nextFloat() < serverLevel.purpurConfig.enderPearlEndermiteChance && serverLevel.isSpawningMonsters()) {
                                        final Endermite endermite = EntityType.ENDERMITE.create(serverLevel, EntitySpawnReason.TRIGGERED);
                                        if (endermite != null) {
                                            endermite.snapTo(preTeleportX, preTeleportY, preTeleportZ, preTeleportYRot, preTeleportXRot);
                                            serverLevel.addFreshEntity(endermite, CreatureSpawnEvent.SpawnReason.ENDER_PEARL);
                                        }
                                    }
                                    if (this.isOnPortalCooldown()) {
                                        owner.setPortalCooldown();
                                    }
                                    if (serverPlayer2 != null) {
                                        serverPlayer2.resetFallDistance();
                                        serverPlayer2.resetCurrentImpulseContext();
                                        serverPlayer2.hurtServer(taskServerPlayer.level(), this.damageSources().enderPearl().eventEntityDamager(this), serverLevel.purpurConfig.enderPearlDamage);
                                    }
                                    this.playSound(serverLevel, vec3);
                                    return;
                                }
                            };
                            if (UniverseConfig.enableParallelWorldTicking) {
                                serverPlayer.getBukkitEntity().taskScheduler.schedule(teleportPlayerCrossDimensionTask, entity -> {}, 0L);
                            }
                            else {
                                teleportPlayerCrossDimensionTask.accept(serverPlayer);
                            }
                        }
                    }
                    else {
                        final Entity entity = owner.teleport(new TeleportTransition(serverLevel, vec3, owner.getDeltaMovement(), owner.getYRot(), owner.getXRot(), TeleportTransition.DO_NOTHING));
                        if (entity != null) {
                            entity.resetFallDistance();
                        }
                        this.playSound(serverLevel, vec3);
                    }
                    this.discard(EntityRemoveEvent.Cause.HIT);
                }
                else {
                    this.discard(EntityRemoveEvent.Cause.HIT);
                }
            }
        }
    }
    
    private static boolean isAllowedToTeleportOwner(final Entity entity, final Level level) {
        if (entity.level().dimension() == level.dimension()) {
            boolean alive;
            if (entity instanceof final LivingEntity livingEntity) {
                alive = (livingEntity.isAlive() && !livingEntity.isSleeping());
            }
            else {
                alive = entity.isAlive();
            }
            return alive;
        }
        return entity.canUsePortal(true);
    }
    
    @Override
    public void tick() {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            final int var7 = SectionPos.blockToSectionCoord(this.position().x());
            final int sectionPosZ = SectionPos.blockToSectionCoord(this.position().z());
            final Entity entity = (super.owner != null) ? findOwnerIncludingDeadPlayer(serverLevel, super.owner.getUUID()) : null;
            Label_0131: {
                if (entity instanceof final ServerPlayer serverPlayer) {
                    if (!entity.isAlive() && !serverPlayer.wonGame && serverPlayer.level().getGameRules().get(GameRules.ENDER_PEARLS_VANISH_ON_DEATH)) {
                        this.discard(EntityRemoveEvent.Cause.DESPAWN);
                        break Label_0131;
                    }
                }
                super.tick();
            }
            if (this.isAlive()) {
                final BlockPos blockPos = BlockPos.containing(this.position());
                final long ticketTimer = this.ticketTimer - 1L;
                this.ticketTimer = ticketTimer;
                if ((ticketTimer <= 0L || var7 != SectionPos.blockToSectionCoord(blockPos.getX()) || sectionPosZ != SectionPos.blockToSectionCoord(blockPos.getZ())) && entity instanceof ServerPlayer) {
                    final ServerPlayer serverPlayer2 = (ServerPlayer)entity;
                    this.ticketTimer = serverPlayer2.registerAndUpdateEnderPearlTicket(this);
                }
            }
        }
        else {
            super.tick();
        }
    }
    
    private void playSound(final Level level, final Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS);
    }
    
    @Override
    public Entity teleport(final TeleportTransition teleportTransition) {
        final Entity entity = super.teleport(teleportTransition);
        if (entity != null && !this.level().paperConfig().misc.legacyEnderPearlBehavior) {
            entity.placePortalTicket(BlockPos.containing(entity.position()));
        }
        return entity;
    }
    
    @Override
    public boolean canTeleport(final Level fromLevel, final Level toLevel) {
        if (fromLevel.getTypeKey() == LevelStem.END && toLevel.getTypeKey() == LevelStem.OVERWORLD) {
            final Entity owner = this.getOwner();
            if (owner instanceof final ServerPlayer serverPlayer) {
                return super.canTeleport(fromLevel, toLevel) && serverPlayer.seenCredits;
            }
        }
        return super.canTeleport(fromLevel, toLevel);
    }
    
    @Override
    protected void onInsideBlock(final BlockState state) {
        super.onInsideBlock(state);
        if (state.is(Blocks.END_GATEWAY)) {
            final Entity owner = this.getOwner();
            if (owner instanceof final ServerPlayer serverPlayer) {
                serverPlayer.onInsideBlock(state);
            }
        }
    }
    
    @Override
    public void onRemoval(final RemovalReason reason) {
        if (reason != RemovalReason.UNLOADED_WITH_PLAYER) {
            this.deregisterFromCurrentOwner();
        }
        super.onRemoval(reason);
    }
    
    @Override
    public void onAboveBubbleColumn(final boolean downwards, final BlockPos pos) {
        Entity.handleOnAboveBubbleColumn(this, downwards, pos);
    }
    
    @Override
    public void onInsideBubbleColumn(final boolean downwards) {
        Entity.handleOnInsideBubbleColumn(this, downwards);
    }
}
