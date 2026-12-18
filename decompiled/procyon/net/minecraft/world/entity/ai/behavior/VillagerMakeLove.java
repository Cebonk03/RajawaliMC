// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.core.GlobalPos;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.EntityType;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.AgeableMob;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class VillagerMakeLove extends Behavior<Villager>
{
    private long birthTimestamp;
    
    public VillagerMakeLove() {
        super(ImmutableMap.of(MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<AgeableMob>)MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT), 350, 350);
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Villager owner) {
        return this.isBreedingPossible(owner);
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Villager entity, final long gameTime) {
        return gameTime <= this.birthTimestamp && this.isBreedingPossible(entity);
    }
    
    @Override
    protected void start(final ServerLevel level, final Villager entity, final long gameTime) {
        final AgeableMob ageableMob = entity.getBrain().getMemory(MemoryModuleType.BREED_TARGET).get();
        BehaviorUtils.lockGazeAndWalkToEachOther(entity, ageableMob, 0.5f, 2);
        level.broadcastEntityEvent(ageableMob, (byte)18);
        level.broadcastEntityEvent(entity, (byte)18);
        final int i = 275 + entity.getRandom().nextInt(50);
        this.birthTimestamp = gameTime + i;
    }
    
    @Override
    protected void tick(final ServerLevel level, final Villager owner, final long gameTime) {
        final Villager villager = owner.getBrain().getMemory((MemoryModuleType<Villager>)MemoryModuleType.BREED_TARGET).get();
        if (owner.distanceToSqr(villager) <= 5.0) {
            BehaviorUtils.lockGazeAndWalkToEachOther(owner, villager, 0.5f, 2);
            if (gameTime >= this.birthTimestamp) {
                owner.eatAndDigestFood();
                villager.eatAndDigestFood();
                this.tryToGiveBirth(level, owner, villager);
            }
            else if (owner.getRandom().nextInt(35) == 0) {
                level.broadcastEntityEvent(villager, (byte)12);
                level.broadcastEntityEvent(owner, (byte)12);
            }
        }
    }
    
    private void tryToGiveBirth(final ServerLevel level, final Villager parent, final Villager partner) {
        final Optional<BlockPos> optional = this.takeVacantBed(level, parent);
        if (optional.isEmpty()) {
            level.broadcastEntityEvent(partner, (byte)13);
            level.broadcastEntityEvent(parent, (byte)13);
        }
        else {
            final Optional<Villager> optional2 = this.breed(level, parent, partner);
            if (optional2.isPresent()) {
                this.giveBedToChild(level, optional2.get(), optional.get());
            }
            else {
                level.getPoiManager().release(optional.get());
                level.debugSynchronizers().updatePoi(optional.get());
            }
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Villager entity, final long gameTime) {
        entity.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
    }
    
    private boolean isBreedingPossible(final Villager villager) {
        final Brain<Villager> brain = villager.getBrain();
        final Optional<AgeableMob> optional = brain.getMemory(MemoryModuleType.BREED_TARGET).filter(entity -> entity.getType() == EntityType.VILLAGER);
        return !optional.isEmpty() && BehaviorUtils.targetIsValid(brain, MemoryModuleType.BREED_TARGET, EntityType.VILLAGER) && villager.canBreed() && optional.get().canBreed();
    }
    
    private Optional<BlockPos> takeVacantBed(final ServerLevel level, final Villager villager) {
        return level.getPoiManager().take(holder -> holder.is(PoiTypes.HOME), (holder, blockPos) -> this.canReach(villager, blockPos, holder), villager.blockPosition(), 48);
    }
    
    private boolean canReach(final Villager villager, final BlockPos pos, final Holder<PoiType> poiType) {
        final Path path = villager.getNavigation().createPath(pos, poiType.value().validRange());
        return path != null && path.canReach();
    }
    
    private Optional<Villager> breed(final ServerLevel level, final Villager parent, final Villager partner) {
        final Villager breedOffspring = parent.getBreedOffspring(level, partner);
        if (breedOffspring == null) {
            return Optional.empty();
        }
        breedOffspring.setAge(-24000);
        breedOffspring.snapTo(parent.getX(), parent.getY(), parent.getZ(), 0.0f, 0.0f);
        if (CraftEventFactory.callEntityBreedEvent(breedOffspring, parent, partner, null, null, 0).isCancelled()) {
            return Optional.empty();
        }
        parent.setAge(6000);
        partner.setAge(6000);
        level.addFreshEntityWithPassengers(breedOffspring, CreatureSpawnEvent.SpawnReason.BREEDING);
        level.broadcastEntityEvent(breedOffspring, (byte)12);
        return Optional.of(breedOffspring);
    }
    
    private void giveBedToChild(final ServerLevel level, final Villager villager, final BlockPos pos) {
        final GlobalPos globalPos = GlobalPos.of(level.dimension(), pos);
        villager.getBrain().setMemory(MemoryModuleType.HOME, globalPos);
    }
}
