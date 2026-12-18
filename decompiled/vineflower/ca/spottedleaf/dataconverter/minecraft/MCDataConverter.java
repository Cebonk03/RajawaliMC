package ca.spottedleaf.dataconverter.minecraft;

import ca.spottedleaf.dataconverter.converters.DataConverter;
import ca.spottedleaf.dataconverter.converters.datatypes.DataType;
import ca.spottedleaf.dataconverter.minecraft.datatypes.MCDataType;
import ca.spottedleaf.dataconverter.types.json.JsonMapType;
import ca.spottedleaf.dataconverter.types.nbt.NBTMapType;
import com.google.gson.JsonObject;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.nbt.CompoundTag;

public final class MCDataConverter {
   private static final LongArrayList BREAKPOINTS = MCVersionRegistry.getBreakpoints();

   public static <T> T copy(T type) {
      if (type instanceof CompoundTag) {
         return (T)((CompoundTag)type).copy();
      } else {
         return (T)(type instanceof JsonObject ? ((JsonObject)type).deepCopy() : type);
      }
   }

   public static CompoundTag convertTag(MCDataType type, CompoundTag data, int fromVersion, int toVersion) {
      NBTMapType wrapped = new NBTMapType(data);
      NBTMapType replaced = (NBTMapType)convert(type, wrapped, fromVersion, toVersion);
      return replaced == null ? wrapped.getTag() : replaced.getTag();
   }

   public static JsonObject convertJson(MCDataType type, JsonObject data, boolean compressed, int fromVersion, int toVersion) {
      JsonMapType wrapped = new JsonMapType(data, compressed);
      JsonMapType replaced = (JsonMapType)convert(type, wrapped, fromVersion, toVersion);
      return replaced == null ? wrapped.getJson() : replaced.getJson();
   }

   public static <T, R> R convert(DataType<T, R> type, T data, int fromVersion, int toVersion) {
      return convertWithSubVersion(
         type, data, DataConverter.encodeVersions(Math.max(fromVersion, 99), Integer.MAX_VALUE), DataConverter.encodeVersions(toVersion, Integer.MAX_VALUE)
      );
   }

   public static <T, R> R convertWithSubVersion(DataType<T, R> type, T data, long fromVersion, long toVersion) {
      Object ret = data;
      long currentVersion = fromVersion;
      int i = 0;

      for (int len = BREAKPOINTS.size(); i < len; i++) {
         long breakpoint = BREAKPOINTS.getLong(i);
         if (currentVersion < breakpoint) {
            Object converted = type.convert((T)ret, currentVersion, Math.min(toVersion, breakpoint - 1L));
            if (converted != null) {
               ret = converted;
            }

            currentVersion = Math.min(toVersion, breakpoint - 1L);
            if (currentVersion == toVersion) {
               break;
            }
         }
      }

      if (currentVersion != toVersion) {
         Object converted = type.convert((T)ret, currentVersion, toVersion);
         if (converted != null) {
            ret = converted;
         }
      }

      return (R)ret;
   }

   private MCDataConverter() {
   }
}
