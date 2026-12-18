// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.illager;

import java.util.List;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.scores.PlayerTeam;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.projectile.EvokerFangs;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.monster.creaking.Creaking;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sheep.Sheep;

public class Evoker extends SpellcasterIllager
{
    private Sheep wololoTarget;
    
    public Evoker(final EntityType<? extends Evoker> type, final Level level) {
        super(type, level);
        super.xpReward = 10;
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(0, new FloatGoal(this));
        super.goalSelector.addGoal(1, new EvokerCastingSpellGoal());
        super.goalSelector.addGoal(2, new AvoidEntityGoal<Object>(this, Player.class, 8.0f, 0.6, 1.0));
        super.goalSelector.addGoal(3, new AvoidEntityGoal<Object>(this, Creaking.class, 8.0f, 0.6, 1.0));
        super.goalSelector.addGoal(4, new EvokerSummonSpellGoal());
        super.goalSelector.addGoal(5, new EvokerAttackSpellGoal());
        super.goalSelector.addGoal(6, new EvokerWololoSpellGoal());
        super.goalSelector.addGoal(8, new RandomStrollGoal(this, 0.6));
        super.goalSelector.addGoal(9, new LookAtPlayerGoal(this, Player.class, 3.0f, 1.0f));
        super.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0f));
        super.targetSelector.addGoal(1, new HurtByTargetGoal(this, (Class<?>[])new Class[] { Raider.class }).setAlertOthers((Class<?>[])new Class[0]));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Player.class, true).setUnseenMemoryTicks(300));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, AbstractVillager.class, false).setUnseenMemoryTicks(300));
        super.targetSelector.addGoal(3, new NearestAttackableTargetGoal<Object>(this, IronGolem.class, false));
    }
    
    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MOVEMENT_SPEED, 0.5).add(Attributes.FOLLOW_RANGE, 12.0).add(Attributes.MAX_HEALTH, 24.0);
    }
    
    @Override
    public SoundEvent getCelebrateSound() {
        return SoundEvents.EVOKER_CELEBRATE;
    }
    
    @Override
    protected boolean considersEntityAsAlly(final Entity entity) {
        if (entity != this && !super.considersEntityAsAlly(entity)) {
            if (entity instanceof final Vex vex) {
                if (vex.getOwner() != null && this.considersEntityAsAlly(vex.getOwner())) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }
    
    @Override
    public SoundEvent getAmbientSound() {
        return SoundEvents.EVOKER_AMBIENT;
    }
    
    @Override
    public SoundEvent getDeathSound() {
        return SoundEvents.EVOKER_DEATH;
    }
    
    @Override
    public SoundEvent getHurtSound(final DamageSource damageSource) {
        return SoundEvents.EVOKER_HURT;
    }
    
    public void setWololoTarget(final Sheep wololoTarget) {
        this.wololoTarget = wololoTarget;
    }
    
    public Sheep getWololoTarget() {
        return this.wololoTarget;
    }
    
    @Override
    protected SoundEvent getCastingSoundEvent() {
        return SoundEvents.EVOKER_CAST_SPELL;
    }
    
    @Override
    public void applyRaidBuffs(final ServerLevel level, final int wave, final boolean flag) {
    }
    
    class EvokerAttackSpellGoal extends SpellcasterUseSpellGoal
    {
        @Override
        protected int getCastingTime() {
            return 40;
        }
        
        @Override
        protected int getCastingInterval() {
            return 100;
        }
        
        @Override
        protected void performSpellCasting() {
            final LivingEntity target = Evoker.this.getTarget();
            final double min = Math.min(target.getY(), Evoker.this.getY());
            final double d = Math.max(target.getY(), Evoker.this.getY()) + 1.0;
            final float f = (float)Mth.atan2(target.getZ() - Evoker.this.getZ(), target.getX() - Evoker.this.getX());
            if (Evoker.this.distanceToSqr(target) < 9.0) {
                for (int i = 0; i < 5; ++i) {
                    final float f2 = f + i * 3.1415927f * 0.4f;
                    this.createSpellEntity(Evoker.this.getX() + Mth.cos(f2) * 1.5, Evoker.this.getZ() + Mth.sin(f2) * 1.5, min, d, f2, 0);
                }
                for (int i = 0; i < 8; ++i) {
                    final float f2 = f + i * 3.1415927f * 2.0f / 8.0f + 1.2566371f;
                    this.createSpellEntity(Evoker.this.getX() + Mth.cos(f2) * 2.5, Evoker.this.getZ() + Mth.sin(f2) * 2.5, min, d, f2, 3);
                }
            }
            else {
                for (int i = 0; i < 16; ++i) {
                    final double d2 = 1.25 * (i + 1);
                    final int i2 = 1 * i;
                    this.createSpellEntity(Evoker.this.getX() + Mth.cos(f) * d2, Evoker.this.getZ() + Mth.sin(f) * d2, min, d, f, i2);
                }
            }
        }
        
        private void createSpellEntity(final double x, final double z, final double minY, final double maxY, final float yRot, final int warmupDelay) {
            BlockPos blockPos = BlockPos.containing(x, maxY, z);
            boolean flag = false;
            double d = 0.0;
            do {
                final BlockPos blockPos2 = blockPos.below();
                final BlockState blockState = Evoker.this.level().getBlockState(blockPos2);
                if (blockState.isFaceSturdy(Evoker.this.level(), blockPos2, Direction.UP)) {
                    if (!Evoker.this.level().isEmptyBlock(blockPos)) {
                        final BlockState blockState2 = Evoker.this.level().getBlockState(blockPos);
                        final VoxelShape collisionShape = blockState2.getCollisionShape(Evoker.this.level(), blockPos);
                        if (!collisionShape.isEmpty()) {
                            d = collisionShape.max(Direction.Axis.Y);
                        }
                    }
                    flag = true;
                    break;
                }
                blockPos = blockPos.below();
            } while (blockPos.getY() >= Mth.floor(minY) - 1);
            if (flag) {
                Evoker.this.level().addFreshEntity(new EvokerFangs(Evoker.this.level(), x, blockPos.getY() + d, z, yRot, warmupDelay, Evoker.this));
                Evoker.this.level().gameEvent(GameEvent.ENTITY_PLACE, new Vec3(x, blockPos.getY() + d, z), GameEvent.Context.of(Evoker.this));
            }
        }
        
        @Override
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_ATTACK;
        }
        
        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.FANGS;
        }
    }
    
    class EvokerCastingSpellGoal extends SpellcasterCastingSpellGoal
    {
        @Override
        public void tick() {
            if (Evoker.this.getTarget() != null) {
                Evoker.this.getLookControl().setLookAt(Evoker.this.getTarget(), (float)Evoker.this.getMaxHeadYRot(), (float)Evoker.this.getMaxHeadXRot());
            }
            else if (Evoker.this.getWololoTarget() != null) {
                Evoker.this.getLookControl().setLookAt(Evoker.this.getWololoTarget(), (float)Evoker.this.getMaxHeadYRot(), (float)Evoker.this.getMaxHeadXRot());
            }
        }
    }
    
    class EvokerSummonSpellGoal extends SpellcasterUseSpellGoal
    {
        private final TargetingConditions vexCountTargeting;
        
        EvokerSummonSpellGoal() {
            this.vexCountTargeting = TargetingConditions.forNonCombat().range(16.0).ignoreLineOfSight().ignoreInvisibilityTesting();
        }
        
        @Override
        public boolean canUse() {
            if (!super.canUse()) {
                return false;
            }
            final int size = Goal.getServerLevel(Evoker.this.level()).getNearbyEntities(Vex.class, this.vexCountTargeting, Evoker.this, Evoker.this.getBoundingBox().inflate(16.0)).size();
            return Evoker.this.random.nextInt(8) + 1 > size;
        }
        
        @Override
        protected int getCastingTime() {
            return 100;
        }
        
        @Override
        protected int getCastingInterval() {
            return 340;
        }
        
        @Override
        protected void performSpellCasting() {
            final ServerLevel serverLevel = (ServerLevel)Evoker.this.level();
            final PlayerTeam team = Evoker.this.getTeam();
            for (int i = 0; i < 3; ++i) {
                final BlockPos blockPos = Evoker.this.blockPosition().offset(-2 + Evoker.this.random.nextInt(5), 1, -2 + Evoker.this.random.nextInt(5));
                final Vex vex = EntityType.VEX.create(Evoker.this.level(), EntitySpawnReason.MOB_SUMMONED);
                if (vex != null) {
                    vex.snapTo(blockPos, 0.0f, 0.0f);
                    vex.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(blockPos), EntitySpawnReason.MOB_SUMMONED, null);
                    vex.setOwner(Evoker.this);
                    vex.setBoundOrigin(blockPos);
                    vex.setLimitedLife(20 * (30 + Evoker.this.random.nextInt(90)));
                    if (team != null) {
                        serverLevel.getScoreboard().addPlayerToTeam(vex.getScoreboardName(), team);
                    }
                    serverLevel.addFreshEntityWithPassengers(vex, CreatureSpawnEvent.SpawnReason.SPELL);
                    serverLevel.gameEvent(GameEvent.ENTITY_PLACE, blockPos, GameEvent.Context.of(Evoker.this));
                }
            }
        }
        
        @Override
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_SUMMON;
        }
        
        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.SUMMON_VEX;
        }
    }
    
    public class EvokerWololoSpellGoal extends SpellcasterUseSpellGoal
    {
        private final TargetingConditions wololoTargeting;
        
        public EvokerWololoSpellGoal() {
            this.wololoTargeting = TargetingConditions.forNonCombat().range(16.0).selector((entity, level) -> ((Sheep)entity).getColor() == DyeColor.BLUE);
        }
        
        @Override
        public boolean canUse() {
            if (Evoker.this.getTarget() != null) {
                return false;
            }
            if (Evoker.this.isCastingSpell()) {
                return false;
            }
            if (Evoker.this.tickCount < super.nextAttackTickCount) {
                return false;
            }
            final ServerLevel serverLevel = Goal.getServerLevel(Evoker.this.level());
            if (!serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) {
                return false;
            }
            final List<Sheep> nearbyEntities = serverLevel.getNearbyEntities(Sheep.class, this.wololoTargeting, Evoker.this, Evoker.this.getBoundingBox().inflate(16.0, 4.0, 16.0));
            if (nearbyEntities.isEmpty()) {
                return false;
            }
            Evoker.this.setWololoTarget(nearbyEntities.get(Evoker.this.random.nextInt(nearbyEntities.size())));
            return true;
        }
        
        @Override
        public boolean canContinueToUse() {
            return Evoker.this.getWololoTarget() != null && super.attackWarmupDelay > 0;
        }
        
        @Override
        public void stop() {
            super.stop();
            Evoker.this.setWololoTarget(null);
        }
        
        @Override
        protected void performSpellCasting() {
            final Sheep wololoTarget = Evoker.this.getWololoTarget();
            if (wololoTarget != null && wololoTarget.isAlive()) {
                wololoTarget.setColor(DyeColor.RED);
            }
        }
        
        @Override
        protected int getCastWarmupTime() {
            return 40;
        }
        
        @Override
        protected int getCastingTime() {
            return 60;
        }
        
        @Override
        protected int getCastingInterval() {
            return 140;
        }
        
        @Override
        protected SoundEvent getSpellPrepareSound() {
            return SoundEvents.EVOKER_PREPARE_WOLOLO;
        }
        
        @Override
        protected IllagerSpell getSpell() {
            return IllagerSpell.WOLOLO;
        }
    }
}
