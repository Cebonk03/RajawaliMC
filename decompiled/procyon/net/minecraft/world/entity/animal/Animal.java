// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal;

import net.minecraft.world.phys.AABB;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.core.Direction;
import org.bukkit.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.stats.Stats;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import org.bukkit.event.entity.EntityEnterLoveModeEvent;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import io.papermc.paper.annotation.DoNotUse;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import org.bukkit.event.entity.EntityDamageEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.AgeableMob;

public abstract class Animal extends AgeableMob
{
    protected static final int PARENT_AGE_AFTER_BREEDING = 6000;
    private static final int DEFAULT_IN_LOVE_TIME = 0;
    public int inLove;
    public EntityReference<ServerPlayer> loveCause;
    public ItemStack breedItem;
    
    protected Animal(final EntityType<? extends Animal> type, final Level level) {
        super(type, level);
        this.inLove = 0;
        this.setPathfindingMalus(PathType.DANGER_FIRE, 16.0f);
        this.setPathfindingMalus(PathType.DAMAGE_FIRE, -1.0f);
        super.ticksToSkip = 2;
    }
    
    public static AttributeSupplier.Builder createAnimalAttributes() {
        return Mob.createMobAttributes().add(Attributes.TEMPT_RANGE, 10.0);
    }
    
    @Override
    protected void customServerAiStep(final ServerLevel level) {
        if (this.getAge() != 0) {
            this.inLove = 0;
        }
        super.customServerAiStep(level);
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.getAge() != 0) {
            this.inLove = 0;
        }
        if (this.inLove > 0) {
            --this.inLove;
            if (this.inLove % 10 == 0) {
                final double d = super.random.nextGaussian() * 0.02;
                final double d2 = super.random.nextGaussian() * 0.02;
                final double d3 = super.random.nextGaussian() * 0.02;
                this.level().addParticle(ParticleTypes.HEART, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), d, d2, d3);
            }
        }
    }
    
    public boolean actuallyHurt(final ServerLevel level, final DamageSource damageSource, final float amount, final EntityDamageEvent event) {
        final boolean damageResult = super.actuallyHurt(level, damageSource, amount, event);
        if (!damageResult) {
            return false;
        }
        this.resetLove();
        return true;
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK) ? 10.0f : level.getPathfindingCostFromLightLevels(pos);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("InLove", this.inLove);
        EntityReference.store(this.loveCause, output, "LoveCause");
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.inLove = input.getIntOr("InLove", 0);
        this.loveCause = EntityReference.read(input, "LoveCause");
    }
    
    public static boolean checkAnimalSpawnRules(final EntityType<? extends Animal> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        final boolean flag = EntitySpawnReason.ignoresLightRequirements(spawnReason) || isBrightEnoughToSpawn(level, pos);
        return level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && flag;
    }
    
    protected static boolean isBrightEnoughToSpawn(final BlockAndTintGetter level, final BlockPos pos) {
        return level.getRawBrightness(pos, 0) > 8;
    }
    
    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }
    
    @Override
    public boolean removeWhenFarAway(final double distanceToClosestPlayer) {
        return false;
    }
    
    @Override
    protected int getBaseExperienceReward(final ServerLevel level) {
        return 1 + super.random.nextInt(3);
    }
    
    public abstract boolean isFood(final ItemStack p0);
    
    public InteractionResult mobInteract(final Player player, final InteractionHand hand) {
        final ItemStack itemInHand = player.getItemInHand(hand);
        if (this.isFood(itemInHand)) {
            final int age = this.getAge();
            if (player instanceof final ServerPlayer serverPlayer) {
                if (age == 0 && this.canFallInLove()) {
                    final ItemStack breedCopy = itemInHand.copy();
                    this.usePlayerItem(player, hand, itemInHand);
                    this.setInLove(serverPlayer, breedCopy);
                    this.playEatingSound();
                    return InteractionResult.SUCCESS_SERVER;
                }
            }
            if (this.isBaby()) {
                this.usePlayerItem(player, hand, itemInHand);
                this.ageUp(AgeableMob.getSpeedUpSecondsWhenFeeding(-age), true);
                this.playEatingSound();
                return InteractionResult.SUCCESS;
            }
            if (this.level().isClientSide()) {
                return InteractionResult.CONSUME;
            }
        }
        return super.mobInteract(player, hand);
    }
    
    protected void playEatingSound() {
    }
    
    public boolean canFallInLove() {
        return this.inLove <= 0;
    }
    
    @Deprecated
    @DoNotUse
    public void setInLove(final Player player) {
        this.setInLove(player, null);
    }
    
    public void setInLove(final Player player, final ItemStack breedItemCopy) {
        if (breedItemCopy != null) {
            this.breedItem = breedItemCopy;
        }
        final EntityEnterLoveModeEvent entityEnterLoveModeEvent = CraftEventFactory.callEntityEnterLoveModeEvent(player, this, 600);
        if (entityEnterLoveModeEvent.isCancelled()) {
            this.breedItem = null;
            return;
        }
        this.inLove = entityEnterLoveModeEvent.getTicksInLove();
        if (player instanceof final ServerPlayer serverPlayer) {
            this.loveCause = EntityReference.of(serverPlayer);
        }
        this.level().broadcastEntityEvent(this, (byte)18);
    }
    
    public void setInLoveTime(final int inLove) {
        this.inLove = inLove;
    }
    
    public int getInLoveTime() {
        return this.inLove;
    }
    
    public ServerPlayer getLoveCause() {
        return EntityReference.get(this.loveCause, this.level(), ServerPlayer.class);
    }
    
    public boolean isInLove() {
        return this.inLove > 0;
    }
    
    public void resetLove() {
        this.inLove = 0;
    }
    
    public boolean canMate(final Animal otherAnimal) {
        return otherAnimal != this && otherAnimal.getClass() == this.getClass() && this.isInLove() && otherAnimal.isInLove();
    }
    
    public void spawnChildFromBreeding(final ServerLevel level, final Animal partner) {
        final AgeableMob breedOffspring = this.getBreedOffspring(level, partner);
        if (breedOffspring != null) {
            breedOffspring.setBaby(true);
            breedOffspring.snapTo(this.getX(), this.getY(), this.getZ(), 0.0f, 0.0f);
            final ServerPlayer breeder = Optional.ofNullable(this.getLoveCause()).or(() -> Optional.ofNullable(partner.getLoveCause())).orElse(null);
            int experience = this.getRandom().nextInt(7) + 1;
            final EntityBreedEvent entityBreedEvent = CraftEventFactory.callEntityBreedEvent(breedOffspring, this, partner, breeder, this.breedItem, experience);
            if (entityBreedEvent.isCancelled()) {
                this.resetLove();
                partner.resetLove();
                return;
            }
            experience = entityBreedEvent.getExperience();
            this.finalizeSpawnChildFromBreeding(level, partner, breedOffspring, experience);
            level.addFreshEntityWithPassengers(breedOffspring, CreatureSpawnEvent.SpawnReason.BREEDING);
        }
    }
    
    public void finalizeSpawnChildFromBreeding(final ServerLevel level, final Animal animal, final AgeableMob baby) {
        this.finalizeSpawnChildFromBreeding(level, animal, baby, this.getRandom().nextInt(7) + 1);
    }
    
    public void finalizeSpawnChildFromBreeding(final ServerLevel level, final Animal animal, final AgeableMob baby, final int experience) {
        ServerPlayer player = this.getLoveCause();
        if (player == null) {
            player = animal.getLoveCause();
        }
        if (player != null) {
            player.awardStat(Stats.ANIMALS_BRED);
            CriteriaTriggers.BRED_ANIMALS.trigger(player, this, animal, baby);
        }
        this.setAge(6000);
        animal.setAge(6000);
        this.resetLove();
        animal.resetLove();
        level.broadcastEntityEvent(this, (byte)18);
        if (experience > 0 && level.getGameRules().get(GameRules.MOB_DROPS)) {
            level.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(level, this.position(), Vec3.ZERO, experience, ExperienceOrb.SpawnReason.BREED, player, baby));
        }
    }
    
    @Override
    public void handleEntityEvent(final byte id) {
        if (id == 18) {
            for (int i = 0; i < 7; ++i) {
                final double d = super.random.nextGaussian() * 0.02;
                final double d2 = super.random.nextGaussian() * 0.02;
                final double d3 = super.random.nextGaussian() * 0.02;
                this.level().addParticle(ParticleTypes.HEART, this.getRandomX(1.0), this.getRandomY() + 0.5, this.getRandomZ(1.0), d, d2, d3);
            }
        }
        else {
            super.handleEntityEvent(id);
        }
    }
    
    @Override
    public Vec3 getDismountLocationForPassenger(final LivingEntity passenger) {
        final Direction motionDirection = this.getMotionDirection();
        if (motionDirection.getAxis() == Direction.Axis.Y) {
            return super.getDismountLocationForPassenger(passenger);
        }
        final int[][] ints = DismountHelper.offsetsForDirection(motionDirection);
        final BlockPos blockPos = this.blockPosition();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Pose pose : passenger.getDismountPoses()) {
            final AABB localBoundsForPose = passenger.getLocalBoundsForPose(pose);
            for (final int[] ints2 : ints) {
                mutableBlockPos.set(blockPos.getX() + ints2[0], blockPos.getY(), blockPos.getZ() + ints2[1]);
                final double blockFloorHeight = this.level().getBlockFloorHeight(mutableBlockPos);
                if (DismountHelper.isBlockFloorValid(blockFloorHeight)) {
                    final Vec3 vec3 = Vec3.upFromBottomCenterOf(mutableBlockPos, blockFloorHeight);
                    if (DismountHelper.canDismountTo(this.level(), passenger, localBoundsForPose.move(vec3))) {
                        passenger.setPose(pose);
                        return vec3;
                    }
                }
            }
        }
        return super.getDismountLocationForPassenger(passenger);
    }
}
