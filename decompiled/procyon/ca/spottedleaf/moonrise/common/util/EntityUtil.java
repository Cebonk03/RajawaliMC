// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.text.DecimalFormat;

public final class EntityUtil
{
    private static final ThreadLocal<DecimalFormat> THREE_DECIMAL_PLACES;
    
    private static String formatVec(final Vec3 vec) {
        final DecimalFormat format = EntityUtil.THREE_DECIMAL_PLACES.get();
        return "(" + format.format(vec.x) + "," + format.format(vec.y) + "," + format.format(vec.z);
    }
    
    private static String dumpEntityWithoutReferences(final Entity entity) {
        if (entity == null) {
            return "{null}";
        }
        return "{type=" + entity.getClass().getSimpleName() + ",id=" + entity.getId() + ",uuid=" + String.valueOf(entity.getUUID()) + ",pos=" + formatVec(entity.position()) + ",mot=" + formatVec(entity.getDeltaMovement()) + ",aabb=" + String.valueOf(entity.getBoundingBox()) + ",removed=" + String.valueOf(entity.getRemovalReason()) + ",has_vehicle=" + (entity.getVehicle() != null) + ",passenger_count=" + entity.getPassengers().size();
    }
    
    public static String dumpEntity(final Entity entity) {
        final List<Entity> passengers = entity.getPassengers();
        final List<String> passengerStrings = new ArrayList<String>(passengers.size());
        for (Entity passenger : passengers) {
            passengerStrings.add("(" + dumpEntityWithoutReferences(passenger));
        }
        return "{root=[" + dumpEntityWithoutReferences(entity) + "], vehicle=[" + dumpEntityWithoutReferences(entity.getVehicle()) + "], passengers=[" + String.join(",", passengerStrings);
    }
    
    private EntityUtil() {
    }
    
    static {
        THREE_DECIMAL_PLACES = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.000"));
    }
}
