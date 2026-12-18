package ca.spottedleaf.dataconverter.minecraft.versions;

import ca.spottedleaf.dataconverter.minecraft.converters.blockname.ConverterAbstractBlockRename;
import ca.spottedleaf.dataconverter.minecraft.converters.itemname.ConverterAbstractItemRename;
import ca.spottedleaf.dataconverter.minecraft.converters.poi.ConverterAbstractPOIRename;
import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;

public final class V2209 {
   private static final int VERSION = 2209;

   public static void register() {
      Map<String, String> renamedIds = new HashMap<>(ImmutableMap.of("minecraft:bee_hive", "minecraft:beehive"));
      ConverterAbstractBlockRename.register(2209, renamedIds::get);
      ConverterAbstractItemRename.register(2209, renamedIds::get);
      ConverterAbstractPOIRename.register(2209, renamedIds::get);
   }

   private V2209() {
   }
}
