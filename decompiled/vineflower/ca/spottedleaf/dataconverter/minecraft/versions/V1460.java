package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCTypeRegistry;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class V1460 {
   private static final Map<String, String> MOTIVE_REMAP = new HashMap<>();
   private static final int VERSION = 1460;

   public static void register() {
      MCTypeRegistry.ENTITY.addConverterForId("minecraft:painting", new DataConverter<MapType, MapType>(1460) {
         public MapType convert(MapType data, long sourceVersion, long toVersion) {
            String motive = data.getString("Motive");
            if (motive != null) {
               motive = motive.toLowerCase(Locale.ROOT);
               data.setString("Motive", NamespaceUtil.correctNamespace(V1460.MOTIVE_REMAP.getOrDefault(motive, motive)));
            }

            return null;
         }
      });
   }

   private V1460() {
   }

   static {
      MOTIVE_REMAP.put("donkeykong", "donkey_kong");
      MOTIVE_REMAP.put("burningskull", "burning_skull");
      MOTIVE_REMAP.put("skullandroses", "skull_and_roses");
   }
}
