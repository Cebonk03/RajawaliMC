package net.minecraft.world.entity.projectile.throwableitemprojectile;

import com.universeprojects.config.UniverseConfig;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jspecify.annotations.Nullable;

public class ThrownEnderpearl extends ThrowableItemProjectile {
   private long ticketTimer = 0L;

   public ThrownEnderpearl(EntityType<? extends ThrownEnderpearl> type, Level level) {
      super(type, level);
   }

   public ThrownEnderpearl(Level level, LivingEntity owner, ItemStack item) {
      super(EntityType.ENDER_PEARL, owner, level, item);
   }

   @Override
   public Item getDefaultItem() {
      return Items.ENDER_PEARL;
   }

   @Override
   protected void setOwner(@Nullable EntityReference<Entity> owner) {
      this.deregisterFromCurrentOwner();
      super.setOwner(owner);
      this.registerToCurrentOwner();
   }

   private void deregisterFromCurrentOwner() {
      if (this.getOwner() instanceof ServerPlayer serverPlayer) {
         serverPlayer.deregisterEnderPearl(this);
      }
   }

   private void registerToCurrentOwner() {
      if (this.getOwner() instanceof ServerPlayer serverPlayer) {
         serverPlayer.registerEnderPearl(this);
      }
   }

   @Override
   public @Nullable Entity getOwner() {
      return super.owner != null && this.level() instanceof ServerLevel serverLevel ? super.owner.getEntity(serverLevel, Entity.class) : super.getOwner();
   }

   private static @Nullable Entity findOwnerIncludingDeadPlayer(ServerLevel level, UUID id) {
      Entity entityInAnyDimension = level.getEntityInAnyDimension(id);
      return entityInAnyDimension != null ? entityInAnyDimension : level.getServer().getPlayerList().getPlayer(id);
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      super.onHitEntity(result);
      result.getEntity().hurt(this.damageSources().thrown(this, this.getOwner()), 0.0F);
   }

   @Override
   protected void onHit(HitResult result) {
      super.onHit(result);
      if (!UniverseConfig.cancelProjectileHitsWhenEventIsCancelled || !super.hitCancelled) {
         for (int i = 0; i < 32; i++) {
            this.level()
               .addParticle(
                  ParticleTypes.PORTAL,
                  this.getX(),
                  this.getY() + super.random.nextDouble() * 2.0,
                  this.getZ(),
                  super.random.nextGaussian(),
                  0.0,
                  super.random.nextGaussian()
               );
         }

         if (this.level() instanceof ServerLevel serverLevel && !this.isRemoved()) {
            Entity owner = this.getOwner();
            if (owner != null && isAllowedToTeleportOwner(owner, serverLevel)) {
               Vec3 vec3 = this.oldPosition();
               if (owner instanceof ServerPlayer serverPlayer) {
                  if (serverPlayer.connection.isAcceptingMessages()) {
                     Consumer<ServerPlayer> teleportPlayerCrossDimensionTask = taskServerPlayer -> {
                        double preTeleportX = serverPlayer.getX();
                        double preTeleportY = serverPlayer.getY();
                        double preTeleportZ = serverPlayer.getZ();
                        float preTeleportYRot = serverPlayer.getYRot();
                        float preTeleportXRot = serverPlayer.getXRot();
                        ServerPlayer serverPlayer1 = taskServerPlayer.teleport(
                           new TeleportTransition(
                              serverLevel,
                              vec3,
                              Vec3.ZERO,
                              0.0F,
                              0.0F,
                              Relative.union(Relative.ROTATION, Relative.DELTA),
                              TeleportTransition.DO_NOTHING,
                              PlayerTeleportEvent.TeleportCause.ENDER_PEARL
                           )
                        );
                        if (serverPlayer1 == null) {
                           this.discard(EntityRemoveEvent.Cause.HIT);
                        } else {
                           if (super.random.nextFloat() < serverLevel.purpurConfig.enderPearlEndermiteChance && serverLevel.isSpawningMonsters()) {
                              Endermite endermite = EntityType.ENDERMITE.create(serverLevel, EntitySpawnReason.TRIGGERED);
                              if (endermite != null) {
                                 endermite.snapTo(preTeleportX, preTeleportY, preTeleportZ, preTeleportYRot, preTeleportXRot);
                                 serverLevel.addFreshEntity(endermite, CreatureSpawnEvent.SpawnReason.ENDER_PEARL);
                              }
                           }

                           if (this.isOnPortalCooldown()) {
                              owner.setPortalCooldown();
                           }

                           if (serverPlayer1 != null) {
                              serverPlayer1.resetFallDistance();
                              serverPlayer1.resetCurrentImpulseContext();
                              serverPlayer1.hurtServer(
                                 taskServerPlayer.level(),
                                 this.damageSources().enderPearl().eventEntityDamager(this),
                                 serverLevel.purpurConfig.enderPearlDamage
                              );
                           }

                           this.playSound(serverLevel, vec3);
                        }
                     };
                     if (UniverseConfig.enableParallelWorldTicking) {
                        serverPlayer.getBukkitEntity().taskScheduler.schedule(teleportPlayerCrossDimensionTask, entityx -> {}, 0L);
                     } else {
                        teleportPlayerCrossDimensionTask.accept(serverPlayer);
                     }
                  }
               } else {
                  Entity entity = owner.teleport(
                     new TeleportTransition(serverLevel, vec3, owner.getDeltaMovement(), owner.getYRot(), owner.getXRot(), TeleportTransition.DO_NOTHING)
                  );
                  if (entity != null) {
                     entity.resetFallDistance();
                  }

                  this.playSound(serverLevel, vec3);
               }

               this.discard(EntityRemoveEvent.Cause.HIT);
            } else {
               this.discard(EntityRemoveEvent.Cause.HIT);
            }
         }
      }
   }

   private static boolean isAllowedToTeleportOwner(Entity entity, Level level) {
      if (entity.level().dimension() != level.dimension()) {
         return entity.canUsePortal(true);
      } else {
         return entity instanceof LivingEntity livingEntity ? livingEntity.isAlive() && !livingEntity.isSleeping() : entity.isAlive();
      }
   }

   @Override
   public void tick() {
      if (this.level() instanceof ServerLevel serverLevel) {
         int var7 = SectionPos.blockToSectionCoord(this.position().x());
         int sectionPosZ = SectionPos.blockToSectionCoord(this.position().z());
         Entity entity = super.owner != null ? findOwnerIncludingDeadPlayer(serverLevel, super.owner.getUUID()) : null;
         if (entity instanceof ServerPlayer serverPlayer
            && !entity.isAlive()
            && !serverPlayer.wonGame
            && serverPlayer.level().getGameRules().get(GameRules.ENDER_PEARLS_VANISH_ON_DEATH)) {
            this.discard(EntityRemoveEvent.Cause.DESPAWN);
         } else {
            super.tick();
         }

         if (this.isAlive()) {
            BlockPos blockPos = BlockPos.containing(this.position());
            if ((
                  --this.ticketTimer <= 0L
                     || var7 != SectionPos.blockToSectionCoord(blockPos.getX())
                     || sectionPosZ != SectionPos.blockToSectionCoord(blockPos.getZ())
               )
               && entity instanceof ServerPlayer serverPlayer1) {
               this.ticketTimer = serverPlayer1.registerAndUpdateEnderPearlTicket(this);
            }
         }
      } else {
         super.tick();
      }
   }

   private void playSound(Level level, Vec3 pos) {
      level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS);
   }

   @Override
   public @Nullable Entity teleport(TeleportTransition teleportTransition) {
      Entity entity = super.teleport(teleportTransition);
      if (entity != null && !this.level().paperConfig().misc.legacyEnderPearlBehavior) {
         entity.placePortalTicket(BlockPos.containing(entity.position()));
      }

      return entity;
   }

   @Override
   public boolean canTeleport(Level fromLevel, Level toLevel) {
      return fromLevel.getTypeKey() == LevelStem.END && toLevel.getTypeKey() == LevelStem.OVERWORLD && this.getOwner() instanceof ServerPlayer serverPlayer
         ? super.canTeleport(fromLevel, toLevel) && serverPlayer.seenCredits
         : super.canTeleport(fromLevel, toLevel);
   }

   @Override
   protected void onInsideBlock(BlockState state) {
      super.onInsideBlock(state);
      if (state.is(Blocks.END_GATEWAY) && this.getOwner() instanceof ServerPlayer serverPlayer) {
         serverPlayer.onInsideBlock(state);
      }
   }

   @Override
   public void onRemoval(Entity.RemovalReason reason) {
      if (reason != Entity.RemovalReason.UNLOADED_WITH_PLAYER) {
         this.deregisterFromCurrentOwner();
      }

      super.onRemoval(reason);
   }

   @Override
   public void onAboveBubbleColumn(boolean downwards, BlockPos pos) {
      Entity.handleOnAboveBubbleColumn(this, downwards, pos);
   }

   @Override
   public void onInsideBubbleColumn(boolean downwards) {
      Entity.handleOnInsideBubbleColumn(this, downwards);
   }
}
