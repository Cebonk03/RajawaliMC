package ca.spottedleaf.dataconverter.minecraft.converters.chunk;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.minecraft.converters.helpers.RenameHelper;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.util.NamespaceUtil;
import java.util.function.Function;

public final class ConverterRenameStatus extends DataConverter<MapType, MapType> {
   private final Function<String, String> renamer;

   public ConverterRenameStatus(int toVersion, Function<String, String> renamer) {
      this(toVersion, 0, renamer);
   }

   public ConverterRenameStatus(int toVersion, int versionStep, Function<String, String> renamer) {
      super(toVersion, versionStep);
      this.renamer = renamer;
   }

   public MapType convert(MapType data, long sourceVersion, long toVersion) {
      NamespaceUtil.enforceForPath(data, "Status");
      RenameHelper.renameString(data, "Status", this.renamer);
      NamespaceUtil.enforceForPath(data.getMap("below_zero_retrogen"), "target_status");
      RenameHelper.renameString(data.getMap("below_zero_retrogen"), "target_status", this.renamer);
      return null;
   }
}
