// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.animal.equine;

import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.ServerLevelAccessor;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;

public class TraderLlama extends Llama
{
    private static final int DEFAULT_DESPAWN_DELAY = 47999;
    private int despawnDelay;
    
    public TraderLlama(final EntityType<? extends TraderLlama> type, final Level level) {
        super(type, level);
        this.despawnDelay = 47999;
    }
    
    @Override
    public boolean isTraderLlama() {
        return true;
    }
    
    @Override
    protected Llama makeNewLlama() {
        return EntityType.TRADER_LLAMA.create(this.level(), EntitySpawnReason.BREEDING);
    }
    
    @Override
    protected void addAdditionalSaveData(final ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("DespawnDelay", this.despawnDelay);
    }
    
    @Override
    protected void readAdditionalSaveData(final ValueInput input) {
        super.readAdditionalSaveData(input);
        this.despawnDelay = input.getIntOr("DespawnDelay", 47999);
    }
    
    @Override
    protected void registerGoals() {
        super.registerGoals();
        super.goalSelector.addGoal(1, new PanicGoal(this, 2.0));
        super.targetSelector.addGoal(1, new TraderLlamaDefendWanderingTraderGoal(this));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, Zombie.class, true, (entity, level) -> entity.getType() != EntityType.ZOMBIFIED_PIGLIN));
        super.targetSelector.addGoal(2, new NearestAttackableTargetGoal<Object>(this, AbstractIllager.class, true));
    }
    
    public void setDespawnDelay(final int despawnDelay) {
        this.despawnDelay = despawnDelay;
    }
    
    @Override
    protected void doPlayerRide(final Player player) {
        final Entity leashHolder = this.getLeashHolder();
        if (!(leashHolder instanceof WanderingTrader)) {
            super.doPlayerRide(player);
        }
    }
    
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            this.maybeDespawn();
        }
    }
    
    private void maybeDespawn() {
        if (this.canDespawn()) {
            this.despawnDelay = (this.isLeashedToWanderingTrader() ? (((WanderingTrader)this.getLeashHolder()).getDespawnDelay() - 1) : (this.despawnDelay - 1));
            if (this.despawnDelay <= 0) {
                this.removeLeash();
                this.discard(EntityRemoveEvent.Cause.DESPAWN);
            }
        }
    }
    
    private boolean canDespawn() {
        return !this.isTamed() && !this.isLeashedToSomethingOtherThanTheWanderingTrader() && !this.hasExactlyOnePlayerPassenger();
    }
    
    private boolean isLeashedToWanderingTrader() {
        return this.getLeashHolder() instanceof WanderingTrader;
    }
    
    private boolean isLeashedToSomethingOtherThanTheWanderingTrader() {
        return this.isLeashed() && !this.isLeashedToWanderingTrader();
    }
    
    @Override
    public SpawnGroupData finalizeSpawn(final ServerLevelAccessor level, final DifficultyInstance difficulty, final EntitySpawnReason spawnReason, SpawnGroupData spawnGroupData) {
        if (spawnReason == EntitySpawnReason.EVENT) {
            this.setAge(0);
        }
        if (spawnGroupData == null) {
            spawnGroupData = new AgeableMobGroupData(false);
        }
        return super.finalizeSpawn(level, difficulty, spawnReason, spawnGroupData);
    }
    
    protected static class TraderLlamaDefendWanderingTraderGoal extends TargetGoal
    {
        private final Llama llama;
        private LivingEntity ownerLastHurtBy;
        private int timestamp;
        
        public TraderLlamaDefendWanderingTraderGoal(final Llama llama) {
            super(llama, false);
            this.llama = llama;
            this.setFlags(EnumSet.of(Flag.TARGET));
        }
        
        @Override
        public boolean canUse() {
            if (!this.llama.isLeashed()) {
                return false;
            }
            final Entity leashHolder = this.llama.getLeashHolder();
            if (leashHolder instanceof final WanderingTrader wanderingTrader) {
                this.ownerLastHurtBy = wanderingTrader.getLastHurtByMob();
                final int lastHurtByMobTimestamp = wanderingTrader.getLastHurtByMobTimestamp();
                return lastHurtByMobTimestamp != this.timestamp && this.canAttack(this.ownerLastHurtBy, TargetingConditions.DEFAULT);
            }
            return false;
        }
        
        @Override
        public void start() {
            super.mob.setTarget(this.ownerLastHurtBy, EntityTargetEvent.TargetReason.TARGET_ATTACKED_OWNER);
            final Entity leashHolder = this.llama.getLeashHolder();
            if (leashHolder instanceof final WanderingTrader wanderingTrader) {
                this.timestamp = wanderingTrader.getLastHurtByMobTimestamp();
            }
            super.start();
        }
    }
}
