// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import javax.annotation.Nullable;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import java.util.stream.Stream;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;

public interface EntityAccess extends UniquelyIdentifyable
{
    int getId();
    
    BlockPos blockPosition();
    
    AABB getBoundingBox();
    
    void setLevelCallback(final EntityInLevelCallback p0);
    
    Stream<? extends EntityAccess> getSelfAndPassengers();
    
    Stream<? extends EntityAccess> getPassengersAndSelf();
    
    default void setRemoved(final Entity.RemovalReason removalReason) {
        this.setRemoved(removalReason, null);
    }
    
    void setRemoved(final Entity.RemovalReason p0, @Nullable final EntityRemoveEvent.Cause p1);
    
    boolean shouldBeSaved();
    
    boolean isAlwaysTicking();
}
