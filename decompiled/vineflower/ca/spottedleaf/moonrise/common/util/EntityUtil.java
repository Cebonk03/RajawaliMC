package ca.spottedleaf.moonrise.common.util;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class EntityUtil {
   private static final ThreadLocal<DecimalFormat> THREE_DECIMAL_PLACES = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.000"));

   private static String formatVec(Vec3 vec) {
      DecimalFormat format = THREE_DECIMAL_PLACES.get();
      return "(" + format.format(vec.x) + "," + format.format(vec.y) + "," + format.format(vec.z) + ")";
   }

   private static String dumpEntityWithoutReferences(Entity entity) {
      return entity == null
         ? "{null}"
         : "{type="
            + entity.getClass().getSimpleName()
            + ",id="
            + entity.getId()
            + ",uuid="
            + entity.getUUID()
            + ",pos="
            + formatVec(entity.position())
            + ",mot="
            + formatVec(entity.getDeltaMovement())
            + ",aabb="
            + entity.getBoundingBox()
            + ",removed="
            + entity.getRemovalReason()
            + ",has_vehicle="
            + (entity.getVehicle() != null)
            + ",passenger_count="
            + entity.getPassengers().size();
   }

   public static String dumpEntity(Entity entity) {
      List<Entity> passengers = entity.getPassengers();
      List<String> passengerStrings = new ArrayList<>(passengers.size());

      for (Entity passenger : passengers) {
         passengerStrings.add("(" + dumpEntityWithoutReferences(passenger) + ")");
      }

      return "{root=["
         + dumpEntityWithoutReferences(entity)
         + "], vehicle=["
         + dumpEntityWithoutReferences(entity.getVehicle())
         + "], passengers=["
         + String.join(",", passengerStrings)
         + "]";
   }

   private EntityUtil() {
   }
}
