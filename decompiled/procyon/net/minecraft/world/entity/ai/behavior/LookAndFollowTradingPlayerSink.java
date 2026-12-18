// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class LookAndFollowTradingPlayerSink extends Behavior<Villager>
{
    private final float speedModifier;
    
    public LookAndFollowTradingPlayerSink(final float speedModifier) {
        super(ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<WalkTarget>)MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED), Integer.MAX_VALUE);
        this.speedModifier = speedModifier;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        final Player tradingPlayer = owner.getTradingPlayer();
        return tradingPlayer != null && !owner.isInWater() && !owner.hurtMarked && owner.isAlive() && owner.distanceToSqr(tradingPlayer) <= 16.0;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return this.checkExtraStartConditions(level, entity);
    }
    
    @Override
    protected void start(final ServerLevel level, final Villager entity, final long gameTime) {
        this.followPlayer(entity);
    }
    
    @Override
    protected void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        final Brain<?> brain = entity.getBrain();
        brain.eraseMemory(MemoryModuleType.WALK_TARGET);
        brain.eraseMemory(MemoryModuleType.LOOK_TARGET);
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        this.followPlayer(owner);
    }
    
    @Override
    protected boolean timedOut(final long gameTime) {
        return false;
    }
    
    private void followPlayer(final Villager owner) {
        final Brain<?> brain = owner.getBrain();
        brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new EntityTracker(owner.getTradingPlayer(), false), this.speedModifier, 2));
        brain.setMemory((MemoryModuleType<EntityTracker>)MemoryModuleType.LOOK_TARGET, new EntityTracker(owner.getTradingPlayer(), true));
    }
}
