package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.minecraft.util.ComponentUtils;
import ca.spottedleaf.dataconverter.types.MapType;

public final class V1514 {
   private static final int VERSION = 1514;

   public static void register() {
      MCTypeRegistry.OBJECTIVE.addStructureConverter(new DataConverter<MapType, MapType>(1514) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String displayName = data.getString("DisplayName");
            if (displayName == null) {
               return null;
            }

            String update = ComponentUtils.createPlainTextComponent(displayName);
            data.setString("DisplayName", update);
            return null;
         }
      });
      MCTypeRegistry.TEAM.addStructureConverter(new DataConverter<MapType, MapType>(1514) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String displayName = data.getString("DisplayName");
            if (displayName == null) {
               return null;
            }

            String update = ComponentUtils.createPlainTextComponent(displayName);
            data.setString("DisplayName", update);
            return null;
         }
      });
      MCTypeRegistry.OBJECTIVE.addStructureConverter(new DataConverter<MapType, MapType>(1514) {
         private static String getRenderType(String string) {
            return string.equals("health") ? "hearts" : "integer";
         }

         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String renderType = data.getString("RenderType");
            if (renderType != null) {
               return null;
            }

            String criteriaName = data.getString("CriteriaName", "");
            data.setString("RenderType", getRenderType(criteriaName));
            return null;
         }
      });
   }

   private V1514() {
   }
}
