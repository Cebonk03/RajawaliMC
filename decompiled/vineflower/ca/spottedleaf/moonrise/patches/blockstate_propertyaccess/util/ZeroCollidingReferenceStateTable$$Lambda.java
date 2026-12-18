package ca.spottedleaf.moonrise.patches.blockstate_propertyaccess.util;

import java.util.Comparator;
import net.minecraft.world.level.block.state.properties.Property;

// $VF: synthetic class
final class ZeroCollidingReferenceStateTable$$Lambda implements Comparator {
   private ZeroCollidingReferenceStateTable$$Lambda() {
   }

   @Override
   public int compare(Object var1, Object var2) {
      return ZeroCollidingReferenceStateTable.lambda$new$0((Property)var1, (Property)var2);
   }
}
