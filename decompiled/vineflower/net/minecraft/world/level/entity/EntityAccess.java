package net.minecraft.world.level.entity;

import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.bukkit.event.entity.EntityRemoveEvent;

public interface EntityAccess extends UniquelyIdentifyable {
   int getId();

   BlockPos blockPosition();

   AABB getBoundingBox();

   void setLevelCallback(EntityInLevelCallback var1);

   Stream<? extends EntityAccess> getSelfAndPassengers();

   Stream<? extends EntityAccess> getPassengersAndSelf();

   default void setRemoved(Entity.RemovalReason removalReason) {
      this.setRemoved(removalReason, null);
   }

   void setRemoved(Entity.RemovalReason var1, @Nullable EntityRemoveEvent.Cause var2);

   boolean shouldBeSaved();

   boolean isAlwaysTicking();
}
