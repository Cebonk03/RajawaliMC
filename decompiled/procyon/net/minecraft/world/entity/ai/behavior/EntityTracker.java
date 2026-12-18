// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import java.util.Optional;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;

public class EntityTracker implements PositionTracker
{
    private final Entity entity;
    private final boolean trackEyeHeight;
    private final boolean targetEyeHeight;
    
    public EntityTracker(final Entity entity, final boolean trackEyeHeight) {
        this(entity, trackEyeHeight, false);
    }
    
    public EntityTracker(final Entity entity, final boolean trackEyeHeight, final boolean targetEyeHeight) {
        this.entity = entity;
        this.trackEyeHeight = trackEyeHeight;
        this.targetEyeHeight = targetEyeHeight;
    }
    
    @Override
    public Vec3 currentPosition() {
        return this.trackEyeHeight ? this.entity.position().add(0.0, this.entity.getEyeHeight(), 0.0) : this.entity.position();
    }
    
    @Override
    public BlockPos currentBlockPosition() {
        return this.targetEyeHeight ? BlockPos.containing(this.entity.getEyePosition()) : this.entity.blockPosition();
    }
    
    @Override
    public boolean isVisibleBy(final LivingEntity entity) {
        final Entity entity2 = this.entity;
        if (!(entity2 instanceof LivingEntity)) {
            return true;
        }
        final LivingEntity livingEntity = (LivingEntity)entity2;
        if (!livingEntity.isAlive()) {
            return false;
        }
        final Optional<NearestVisibleLivingEntities> memory = entity.getBrain().getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        return memory.isPresent() && memory.get().contains(livingEntity);
    }
    
    public Entity getEntity() {
        return this.entity;
    }
    
    @Override
    public String toString() {
        return "EntityTracker for " + String.valueOf(this.entity);
    }
}
