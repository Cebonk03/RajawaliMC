package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;

public final class V3812 {
   private static final int VERSION = 3812;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:wolf", new DataConverter<MapType, MapType>(3812) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            boolean doubleHealth = false;
            ListType attributes = data.getList("Attributes", ObjectType.MAP);
            if (attributes != null) {
               int i = 0;

               for (int len = attributes.size(); i < len; i++) {
                  MapType attribute = attributes.getMap(i);
                  if ("minecraft:generic.max_health".equals(NamespaceUtil.correctNamespace(attribute.getString("Name")))) {
                     double base = attribute.getDouble("Base", 0.0);
                     if (base == 20.0) {
                        attribute.setDouble("Base", 40.0);
                        doubleHealth = true;
                     }
                  }
               }
            }

            if (doubleHealth) {
               data.setFloat("Health", data.getFloat("Health", 0.0F) * 2.0F);
            }

            return null;
         }
      });
   }

   private V3812() {
   }
}
