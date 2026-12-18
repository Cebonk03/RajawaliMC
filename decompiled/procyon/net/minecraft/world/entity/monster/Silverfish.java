// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster;

import net.minecraft.world.level.block.Block;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.gamerules.GameRules;
import java.util.EnumSet;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.InfestedBlock;
import net.minecraft.world.level.LevelReader;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.ClimbOnTopOfPowderSnowGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class Silverfish extends Monster
{
    private SilverfishWakeUpFriendsGoal friendsGoal;
    
    public Silverfish(final EntityType<? extends Silverfish> type, final Level level) {
        super(type, level);
    }
    
    @Override
    protected void registerGoals() {
        this.friendsGoal = new SilverfishWakeUpFriendsGoal(this);
        super.goalSelector.addGoal(1, new FloatGoal(this));
        super.goalSelector.addGoal(1, new ClimbOnTopOfPowderSnowGoal(this, this.level()));
        super.goalSelector.addGoal(3, this.friendsGoal);
        super.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        super.goalSelector.addGoal(5, new SilverfishMergeWithStoneGoal(this));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[0]).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, true));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 1.0);
    }
    
    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.EVENTS;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.SILVERFISH_AMBIENT;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.SILVERFISH_HURT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }
    
    @Override
    protected void playStepSound(final BlockPos pos, final BlockState block) {
        this.playSound(SoundEvents.SILVERFISH_STEP, 0.15f, 1.0f);
    }
    
    @Override
    public boolean hurtServer(final ServerLevel level, final DamageSource damageSource, final float amount) {
        if (this.isInvulnerableTo(level, damageSource)) {
            return false;
        }
        if ((damageSource.getEntity() != null || damageSource.is(DamageTypeTags.ALWAYS_TRIGGERS_SILVERFISH)) && this.friendsGoal != null) {
            this.friendsGoal.notifyHurt();
        }
        return super.hurtServer(level, damageSource, amount);
    }
    
    @Override
    public void tick() {
        super.yBodyRot = this.getYRot();
        super.tick();
    }
    
    @Override
    public void setYBodyRot(final float offset) {
        this.setYRot(offset);
        super.setYBodyRot(offset);
    }
    
    @Override
    public float getWalkTargetValue(final BlockPos pos, final LevelReader level) {
        return InfestedBlock.isCompatibleHostBlock(level.getBlockState(pos.below())) ? 10.0f : super.getWalkTargetValue(pos, level);
    }
    
    public static boolean checkSilverfishSpawnRules(final EntityType<Silverfish> entityType, final LevelAccessor level, final EntitySpawnReason spawnReason, final BlockPos pos, final RandomSource random) {
        if (!Monster.checkAnyLightMonsterSpawnRules(entityType, level, spawnReason, pos, random)) {
            return false;
        }
        if (EntitySpawnReason.isSpawner(spawnReason)) {
            return true;
        }
        final Player nearestPlayer = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5.0, true);
        return (nearestPlayer == null || nearestPlayer.affectsSpawning) && nearestPlayer == null;
    }
    
    static class SilverfishMergeWithStoneGoal extends RandomStrollGoal
    {
        private Direction selectedDirection;
        private boolean doMerge;
        
        public SilverfishMergeWithStoneGoal(final Silverfish silverfish) {
            super(silverfish, 1.0, 10);
            this.setFlags(EnumSet.of(Flag.MOVE));
        }
        
        @Override
        public boolean canUse() {
            if (super.mob.getTarget() != null) {
                return false;
            }
            if (!super.mob.getNavigation().isDone()) {
                return false;
            }
            final RandomSource random = super.mob.getRandom();
            if (Goal.getServerLevel(super.mob).getGameRules().get(GameRules.MOB_GRIEFING) && random.nextInt(Goal.reducedTickDelay(10)) == 0) {
                this.selectedDirection = Direction.getRandom(random);
                final BlockPos blockPos = BlockPos.containing(super.mob.getX(), super.mob.getY() + 0.5, super.mob.getZ()).relative(this.selectedDirection);
                final BlockState blockState = super.mob.level().getBlockState(blockPos);
                if (InfestedBlock.isCompatibleHostBlock(blockState)) {
                    return this.doMerge = true;
                }
            }
            this.doMerge = false;
            return super.canUse();
        }
        
        @Override
        public boolean canContinueToUse() {
            return !this.doMerge && super.canContinueToUse();
        }
        
        @Override
        public void start() {
            if (!this.doMerge) {
                super.start();
            }
            else {
                final LevelAccessor levelAccessor = super.mob.level();
                final BlockPos blockPos = BlockPos.containing(super.mob.getX(), super.mob.getY() + 0.5, super.mob.getZ()).relative(this.selectedDirection);
                final BlockState blockState = levelAccessor.getBlockState(blockPos);
                if (InfestedBlock.isCompatibleHostBlock(blockState)) {
                    if (!CraftEventFactory.callEntityChangeBlockEvent(super.mob, blockPos, InfestedBlock.infestedStateByHost(blockState))) {
                        return;
                    }
                    levelAccessor.setBlock(blockPos, InfestedBlock.infestedStateByHost(blockState), 3);
                    super.mob.spawnAnim();
                    super.mob.discard(EntityRemoveEvent.Cause.ENTER_BLOCK);
                }
            }
        }
    }
    
    static class SilverfishWakeUpFriendsGoal extends Goal
    {
        private final Silverfish silverfish;
        private int lookForFriends;
        
        public SilverfishWakeUpFriendsGoal(final Silverfish silverfish) {
            this.silverfish = silverfish;
        }
        
        public void notifyHurt() {
            if (this.lookForFriends == 0) {
                this.lookForFriends = this.adjustedTickDelay(20);
            }
        }
        
        @Override
        public boolean canUse() {
            return this.lookForFriends > 0;
        }
        
        @Override
        public void tick() {
            --this.lookForFriends;
            if (this.lookForFriends <= 0) {
                final Level level = this.silverfish.level();
                final RandomSource random = this.silverfish.getRandom();
                final BlockPos blockPos = this.silverfish.blockPosition();
                for (int i = 0; i <= 5 && i >= -5; i = ((i <= 0) ? 1 : 0) - i) {
                    for (int i2 = 0; i2 <= 10 && i2 >= -10; i2 = ((i2 <= 0) ? 1 : 0) - i2) {
                        for (int i3 = 0; i3 <= 10 && i3 >= -10; i3 = ((i3 <= 0) ? 1 : 0) - i3) {
                            final BlockPos blockPos2 = blockPos.offset(i2, i, i3);
                            final BlockState blockState = level.getBlockState(blockPos2);
                            final Block block = blockState.getBlock();
                            if (block instanceof final InfestedBlock infestedBlock) {
                                final BlockState afterState = Goal.getServerLevel(level).getGameRules().get(GameRules.MOB_GRIEFING) ? blockState.getFluidState().createLegacyBlock() : infestedBlock.hostStateByInfested(level.getBlockState(blockPos2));
                                if (CraftEventFactory.callEntityChangeBlockEvent(this.silverfish, blockPos2, afterState)) {
                                    if (Goal.getServerLevel(level).getGameRules().get(GameRules.MOB_GRIEFING)) {
                                        level.destroyBlock(blockPos2, true, this.silverfish);
                                    }
                                    else {
                                        level.setBlock(blockPos2, ((InfestedBlock)block).hostStateByInfested(level.getBlockState(blockPos2)), 3);
                                    }
                                    if (random.nextBoolean()) {
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
