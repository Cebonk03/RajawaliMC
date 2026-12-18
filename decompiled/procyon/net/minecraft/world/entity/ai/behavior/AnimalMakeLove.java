// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import java.util.function.Function;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.server.level.ServerLevel;
import java.util.Map;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;

public class AnimalMakeLove extends Behavior<Animal>
{
    private static final int BREED_RANGE = 3;
    private static final int MIN_DURATION = 60;
    private static final int MAX_DURATION = 110;
    private final EntityType<? extends Animal> partnerType;
    private final float speedModifier;
    private final int closeEnoughDistance;
    private static final int DEFAULT_CLOSE_ENOUGH_DISTANCE = 2;
    private long spawnChildAtTime;
    
    public AnimalMakeLove(final EntityType<? extends Animal> partnerType) {
        this(partnerType, 1.0f, 2);
    }
    
    public AnimalMakeLove(final EntityType<? extends Animal> partnerType, final float speedModifier, final int closeEnoughDistance) {
        super(ImmutableMap.of(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES, MemoryStatus.VALUE_PRESENT, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.BREED_TARGET, MemoryStatus.VALUE_ABSENT, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED, (MemoryModuleType<NearestVisibleLivingEntities>)MemoryModuleType.IS_PANICKING, MemoryStatus.VALUE_ABSENT), 110);
        this.partnerType = partnerType;
        this.speedModifier = speedModifier;
        this.closeEnoughDistance = closeEnoughDistance;
    }
    
    @Override
    protected boolean checkExtraStartConditions(final ServerLevel level, final Animal owner) {
        return owner.isInLove() && this.findValidBreedPartner(owner).isPresent();
    }
    
    @Override
    protected void start(final ServerLevel level, final Animal entity, final long gameTime) {
        final Animal animal = (Animal)this.findValidBreedPartner(entity).get();
        entity.getBrain().setMemory(MemoryModuleType.BREED_TARGET, animal);
        animal.getBrain().setMemory(MemoryModuleType.BREED_TARGET, entity);
        BehaviorUtils.lockGazeAndWalkToEachOther(entity, animal, this.speedModifier, this.closeEnoughDistance);
        final int i = 60 + entity.getRandom().nextInt(50);
        this.spawnChildAtTime = gameTime + i;
    }
    
    @Override
    protected boolean canStillUse(final ServerLevel level, final Animal entity, final long gameTime) {
        if (!this.hasBreedTargetOfRightType(entity)) {
            return false;
        }
        final Animal breedTarget = this.getBreedTarget(entity);
        return breedTarget.isAlive() && entity.canMate(breedTarget) && BehaviorUtils.entityIsVisible(entity.getBrain(), breedTarget) && gameTime <= this.spawnChildAtTime && !entity.isPanicking() && !breedTarget.isPanicking();
    }
    
    @Override
    protected void tick(final ServerLevel level, final Animal owner, final long gameTime) {
        final Animal breedTarget = this.getBreedTarget(owner);
        BehaviorUtils.lockGazeAndWalkToEachOther(owner, breedTarget, this.speedModifier, this.closeEnoughDistance);
        if (owner.closerThan(breedTarget, 3.0) && gameTime >= this.spawnChildAtTime) {
            owner.spawnChildFromBreeding(level, breedTarget);
            owner.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
            breedTarget.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
        }
    }
    
    @Override
    protected void stop(final ServerLevel level, final Animal entity, final long gameTime) {
        entity.getBrain().eraseMemory(MemoryModuleType.BREED_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        entity.getBrain().eraseMemory(MemoryModuleType.LOOK_TARGET);
        this.spawnChildAtTime = 0L;
    }
    
    private Animal getBreedTarget(final Animal animal) {
        return animal.getBrain().getMemory((MemoryModuleType<Animal>)MemoryModuleType.BREED_TARGET).get();
    }
    
    private boolean hasBreedTargetOfRightType(final Animal animal) {
        final Brain<?> brain = animal.getBrain();
        return brain.hasMemoryValue(MemoryModuleType.BREED_TARGET) && brain.getMemory(MemoryModuleType.BREED_TARGET).get().getType() == this.partnerType;
    }
    
    private Optional<? extends Animal> findValidBreedPartner(final Animal animal) {
        final Optional<LivingEntity> closest = animal.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get().findClosest(entity -> {
            final boolean b;
            if (entity.getType() == this.partnerType && entity instanceof Animal) {
                final Animal animal2 = (Animal)entity;
                if (animal.canMate(animal2) && !animal2.isPanicking()) {
                    return b;
                }
            }
            return b;
        });
        final Class<Animal> obj = Animal.class;
        Objects.requireNonNull(obj);
        return (Optional<? extends Animal>)closest.map((Function<? super LivingEntity, ?>)obj::cast);
    }
}
