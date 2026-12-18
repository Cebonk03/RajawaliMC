// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.damagesource.DamageType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.network.syncher.SyncedDataHolder;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import org.bukkit.Location;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.BlockPos;
import io.papermc.paper.event.entity.TameableDeathMessageEvent;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.entity.Tameable;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import java.util.function.Function;
import org.bukkit.entity.Entity;
import io.papermc.paper.event.entity.EntityToggleSitEvent;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.level.Level;
import java.util.Optional;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.animal.Animal;

public abstract class TamableAnimal extends Animal implements OwnableEntity
{
    public static final int TELEPORT_WHEN_DISTANCE_IS_SQ = 144;
    private static final int MIN_HORIZONTAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 2;
    private static final int MAX_HORIZONTAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 3;
    private static final int MAX_VERTICAL_DISTANCE_FROM_TARGET_AFTER_TELEPORTING = 1;
    private static final boolean DEFAULT_ORDERED_TO_SIT = false;
    public static final EntityDataAccessor<Byte> DATA_FLAGS_ID;
    public static final EntityDataAccessor<Optional<EntityReference<LivingEntity>>> DATA_OWNERUUID_ID;
    private boolean orderedToSit;
    
    protected TamableAnimal(final EntityType<? extends TamableAnimal> type, final Level level) {
        super(type, level);
        this.orderedToSit = false;
    }
    
    @Override
    protected void defineSynchedData(final SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TamableAnimal.DATA_FLAGS_ID, (Byte)0);
        builder.define(TamableAnimal.DATA_OWNERUUID_ID, Optional.empty());
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        final EntityReference<LivingEntity> ownerReference = this.getOwnerReference();
        EntityReference.store(ownerReference, output, "Owner");
        output.putBoolean("Sitting", this.orderedToSit);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        final EntityReference<LivingEntity> withOldOwnerConversion = EntityReference.readWithOldOwnerConversion(input, "Owner", this.level());
        if (withOldOwnerConversion != null) {
            try {
                super.entityData.set(TamableAnimal.DATA_OWNERUUID_ID, Optional.of(withOldOwnerConversion));
                this.setTame(true, false);
            }
            catch (final Throwable var4) {
                this.setTame(false, true);
            }
        }
        else {
            super.entityData.set(TamableAnimal.DATA_OWNERUUID_ID, Optional.empty());
            this.setTame(false, true);
        }
        this.setInSittingPose(this.orderedToSit = input.getBooleanOr("Sitting", false), false);
    }
    
    @Override
    public boolean canBeLeashed() {
        return true;
    }
    
    protected void spawnTamingParticles(final boolean tamed) {
        ParticleOptions particleOptions = ParticleTypes.HEART;
        if (!tamed) {
            particleOptions = ParticleTypes.SMOKE;
        }
        for (int i = 0; i < 7; ++i) {
            final double d = super.random.nextGaussian() * 0.02;
            final double d2 = super.random.nextGaussian() * 0.02;
            final double d3 = super.random.nextGaussian() * 0.02;
            this.level().addParticle(particleOptions, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), d, d2, d3);
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 7) {
            this.spawnTamingParticles(true);
        }
        else if (id == 6) {
            this.spawnTamingParticles(false);
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    public boolean isTame() {
        return (super.entityData.get(TamableAnimal.DATA_FLAGS_ID) & 0x4) != 0x0;
    }
    
    public void setTame(final boolean tame, final boolean applyTamingSideEffects) {
        final byte b = super.entityData.get(TamableAnimal.DATA_FLAGS_ID);
        if (tame) {
            super.entityData.set(TamableAnimal.DATA_FLAGS_ID, (byte)(b | 0x4));
        }
        else {
            super.entityData.set(TamableAnimal.DATA_FLAGS_ID, (byte)(b & 0xFFFFFFFB));
        }
        if (applyTamingSideEffects) {
            this.applyTamingSideEffects();
        }
    }
    
    protected void applyTamingSideEffects() {
    }
    
    public boolean isInSittingPose() {
        return (super.entityData.get(TamableAnimal.DATA_FLAGS_ID) & 0x1) != 0x0;
    }
    
    public void setInSittingPose(final boolean sitting) {
        this.setInSittingPose(sitting, true);
    }
    
    public void setInSittingPose(final boolean sitting, final boolean callEvent) {
        if (callEvent && !new EntityToggleSitEvent(this.getBukkitEntity(), sitting).callEvent()) {
            return;
        }
        final byte b = super.entityData.get(TamableAnimal.DATA_FLAGS_ID);
        if (sitting) {
            super.entityData.set(TamableAnimal.DATA_FLAGS_ID, (byte)(b | 0x1));
        }
        else {
            super.entityData.set(TamableAnimal.DATA_FLAGS_ID, (byte)(b & 0xFFFFFFFE));
        }
    }
    
    @Override
    public EntityReference<LivingEntity> getOwnerReference() {
        return super.entityData.get(TamableAnimal.DATA_OWNERUUID_ID).orElse(null);
    }
    
    public void setOwner(final LivingEntity owner) {
        super.entityData.set(TamableAnimal.DATA_OWNERUUID_ID, Optional.ofNullable(owner).map((Function<? super LivingEntity, ? extends EntityReference<LivingEntity>>)EntityReference::of));
    }
    
    public void setOwnerReference(final EntityReference<LivingEntity> owner) {
        super.entityData.set(TamableAnimal.DATA_OWNERUUID_ID, Optional.ofNullable(owner));
    }
    
    public void tame(final Player player) {
        this.setTame(true, true);
        this.setOwner(player);
        if (player instanceof final ServerPlayer serverPlayer) {
            CriteriaTriggers.TAME_ANIMAL.trigger(serverPlayer, this);
        }
    }
    
    @Override
    public boolean canAttack(final LivingEntity target) {
        return !this.isOwnedBy(target) && super.canAttack(target);
    }
    
    public boolean isOwnedBy(final LivingEntity entity) {
        return entity == this.getOwner();
    }
    
    public boolean wantsToAttack(final LivingEntity target, final LivingEntity owner) {
        return true;
    }
    
    @Override
    public PlayerTeam getTeam() {
        final PlayerTeam playerTeam = super.getTeam();
        if (playerTeam != null) {
            return playerTeam;
        }
        if (this.isTame()) {
            final LivingEntity rootOwner = this.getRootOwner();
            if (rootOwner != null) {
                return rootOwner.getTeam();
            }
        }
        return null;
    }
    
    @Override
    protected boolean considersEntityAsAlly(final Entity entity) {
        if (this.isTame()) {
            final LivingEntity rootOwner = this.getRootOwner();
            if (entity == rootOwner) {
                return true;
            }
            if (rootOwner != null) {
                return rootOwner.considersEntityAsAlly(entity);
            }
        }
        return super.considersEntityAsAlly(entity);
    }
    
    @Override
    public void die(final DamageSource damageSource) {
        final Level level = this.level();
        if (level instanceof final ServerLevel serverLevel) {
            if (serverLevel.getGameRules().get(GameRules.SHOW_DEATH_MESSAGES)) {
                final LivingEntity owner = this.getOwner();
                if (owner instanceof final ServerPlayer serverPlayer) {
                    final TameableDeathMessageEvent event = new TameableDeathMessageEvent((Tameable)this.getBukkitEntity(), PaperAdventure.asAdventure(this.getCombatTracker().getDeathMessage()));
                    if (event.callEvent()) {
                        serverPlayer.sendSystemMessage(PaperAdventure.asVanilla(event.deathMessage()));
                    }
                }
            }
        }
        super.die(damageSource);
    }
    
    public boolean isOrderedToSit() {
        return this.orderedToSit;
    }
    
    public void setOrderedToSit(final boolean orderedToSit) {
        this.orderedToSit = orderedToSit;
    }
    
    public void tryToTeleportToOwner() {
        final LivingEntity owner = this.getOwner();
        if (owner != null) {
            this.teleportToAroundBlockPos(owner.blockPosition());
        }
    }
    
    public boolean shouldTryTeleportToOwner() {
        final LivingEntity owner = this.getOwner();
        return owner != null && this.distanceToSqr(this.getOwner()) >= 144.0;
    }
    
    private void teleportToAroundBlockPos(final BlockPos pos) {
        for (int i = 0; i < 10; ++i) {
            final int randomInt = super.random.nextIntBetweenInclusive(-3, 3);
            final int randomInt2 = super.random.nextIntBetweenInclusive(-3, 3);
            if (Math.abs(randomInt) >= 2 || Math.abs(randomInt2) >= 2) {
                final int randomInt3 = super.random.nextIntBetweenInclusive(-1, 1);
                if (this.maybeTeleportTo(pos.getX() + randomInt, pos.getY() + randomInt3, pos.getZ() + randomInt2)) {
                    return;
                }
            }
        }
    }
    
    private boolean maybeTeleportTo(final int x, final int y, final int z) {
        if (!this.canTeleportTo(new BlockPos(x, y, z))) {
            return false;
        }
        final EntityTeleportEvent event = CraftEventFactory.callEntityTeleportEvent(this, x + 0.5, y, z + 0.5);
        if (event.isCancelled() || event.getTo() == null) {
            return false;
        }
        final Location to = event.getTo();
        this.snapTo(to.getX(), to.getY(), to.getZ(), to.getYaw(), to.getPitch());
        super.navigation.stop();
        return true;
    }
    
    private boolean canTeleportTo(final BlockPos pos) {
        final PathType pathTypeStatic = WalkNodeEvaluator.getPathTypeStatic(this, pos);
        if (pathTypeStatic != PathType.WALKABLE) {
            return false;
        }
        final BlockState blockState = this.level().getBlockState(pos.below());
        if (!this.canFlyToOwner() && blockState.getBlock() instanceof LeavesBlock) {
            return false;
        }
        final BlockPos blockPos = pos.subtract(this.blockPosition());
        return this.level().noCollision(this, this.getBoundingBox().move(blockPos));
    }
    
    public final boolean unableToMoveToOwner() {
        return this.isOrderedToSit() || this.isPassenger() || this.mayBeLeashed() || (this.getOwner() != null && this.getOwner().isSpectator());
    }
    
    protected boolean canFlyToOwner() {
        return false;
    }
    
    static {
        DATA_FLAGS_ID = SynchedEntityData.defineId(TamableAnimal.class, EntityDataSerializers.BYTE);
        DATA_OWNERUUID_ID = SynchedEntityData.defineId(TamableAnimal.class, EntityDataSerializers.OPTIONAL_LIVING_ENTITY_REFERENCE);
    }
    
    public class TamableAnimalPanicGoal extends PanicGoal
    {
        public TamableAnimalPanicGoal(final double speedModifier, final TagKey<DamageType> panicCausingDamageTypes) {
            super(TamableAnimal.this, speedModifier, panicCausingDamageTypes);
        }
        
        public TamableAnimalPanicGoal(final double speedModifier) {
            super(TamableAnimal.this, speedModifier);
        }
        
        @Override
        public void tick() {
            if (!TamableAnimal.this.unableToMoveToOwner() && TamableAnimal.this.shouldTryTeleportToOwner()) {
                TamableAnimal.this.tryToTeleportToOwner();
            }
            super.tick();
        }
    }
}
