package ca.spottedleaf.dataconverter.types;

import java.util.Set;

public interface MapType {
   TypeUtil<?> getTypeUtil();

   @Override
   int hashCode();

   @Override
   boolean equals(Object var1);

   int size();

   boolean isEmpty();

   void clear();

   Set<String> keys();

   MapType copy();

   boolean hasKey(String var1);

   boolean hasKey(String var1, ObjectType var2);

   void remove(String var1);

   Object getGeneric(String var1);

   Number getNumber(String var1);

   Number getNumber(String var1, Number var2);

   boolean getBoolean(String var1);

   boolean getBoolean(String var1, boolean var2);

   void setBoolean(String var1, boolean var2);

   byte getByte(String var1);

   byte getByte(String var1, byte var2);

   void setByte(String var1, byte var2);

   short getShort(String var1);

   short getShort(String var1, short var2);

   void setShort(String var1, short var2);

   int getInt(String var1);

   int getInt(String var1, int var2);

   void setInt(String var1, int var2);

   long getLong(String var1);

   long getLong(String var1, long var2);

   void setLong(String var1, long var2);

   float getFloat(String var1);

   float getFloat(String var1, float var2);

   void setFloat(String var1, float var2);

   double getDouble(String var1);

   double getDouble(String var1, double var2);

   void setDouble(String var1, double var2);

   byte[] getBytes(String var1);

   byte[] getBytes(String var1, byte[] var2);

   void setBytes(String var1, byte[] var2);

   short[] getShorts(String var1);

   short[] getShorts(String var1, short[] var2);

   void setShorts(String var1, short[] var2);

   int[] getInts(String var1);

   int[] getInts(String var1, int[] var2);

   void setInts(String var1, int[] var2);

   long[] getLongs(String var1);

   long[] getLongs(String var1, long[] var2);

   void setLongs(String var1, long[] var2);

   ListType getListUnchecked(String var1);

   ListType getListUnchecked(String var1, ListType var2);

   default ListType getList(String key, ObjectType type) {
      return this.getList(key, type, null);
   }

   default ListType getOrCreateList(String key, ObjectType type) {
      ListType ret = this.getList(key, type);
      if (ret == null) {
         this.setList(key, ret = this.getTypeUtil().createEmptyList());
      }

      return ret;
   }

   default ListType getList(String key, ObjectType type, ListType dfl) {
      ListType ret = this.getListUnchecked(key, null);
      ObjectType retType;
      return ret == null || (retType = ret.getUniformType()) != type && retType != ObjectType.UNDEFINED && retType != ObjectType.NONE ? dfl : ret;
   }

   void setList(String var1, ListType var2);

   MapType getMap(String var1);

   default MapType getOrCreateMap(String key) {
      MapType ret = this.getMap(key);
      if (ret == null) {
         this.setMap(key, ret = this.getTypeUtil().createEmptyMap());
      }

      return ret;
   }

   MapType getMap(String var1, MapType var2);

   void setMap(String var1, MapType var2);

   String getString(String var1);

   String getString(String var1, String var2);

   void setString(String var1, String var2);

   default void setGeneric(String key, Object value) {
      if (value instanceof Boolean bool) {
         this.setBoolean(key, bool);
      } else {
         if (value instanceof Number) {
            if (value instanceof Byte b) {
               this.setByte(key, b);
               return;
            }

            if (value instanceof Short s) {
               this.setShort(key, s);
               return;
            }

            if (value instanceof Integer i) {
               this.setInt(key, i);
               return;
            }

            if (value instanceof Long l) {
               this.setLong(key, l);
               return;
            }

            if (value instanceof Float f) {
               this.setFloat(key, f);
               return;
            }

            if (value instanceof Double d) {
               this.setDouble(key, d);
               return;
            }
         } else {
            if (value instanceof MapType map) {
               this.setMap(key, map);
               return;
            }

            if (value instanceof ListType list) {
               this.setList(key, list);
               return;
            }

            if (value instanceof String string) {
               this.setString(key, string);
               return;
            }

            if (value.getClass().isArray()) {
               if (value instanceof byte[] bytes) {
                  this.setBytes(key, bytes);
                  return;
               }

               if (value instanceof short[] shorts) {
                  this.setShorts(key, shorts);
                  return;
               }

               if (value instanceof int[] ints) {
                  this.setInts(key, ints);
                  return;
               }

               if (value instanceof long[] longs) {
                  this.setLongs(key, longs);
                  return;
               }
            }
         }

         throw new IllegalArgumentException("Object " + value + " is not a valid type!");
      }
   }
}
