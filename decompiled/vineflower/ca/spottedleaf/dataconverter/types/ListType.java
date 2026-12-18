package ca.spottedleaf.dataconverter.types;

public interface ListType {
   TypeUtil<?> getTypeUtil();

   @Override
   int hashCode();

   @Override
   boolean equals(Object var1);

   ListType copy();

   ObjectType getUniformType();

   int size();

   void remove(int var1);

   Object getGeneric(int var1);

   default void setGeneric(int index, Object to) {
      if (to instanceof Number) {
         if (to instanceof Byte b) {
            this.setByte(index, b);
            return;
         }

         if (to instanceof Short s) {
            this.setShort(index, s);
            return;
         }

         if (to instanceof Integer i) {
            this.setInt(index, i);
            return;
         }

         if (to instanceof Long l) {
            this.setLong(index, l);
            return;
         }

         if (to instanceof Float f) {
            this.setFloat(index, f);
            return;
         }

         if (to instanceof Double d) {
            this.setDouble(index, d);
            return;
         }
      } else {
         if (to instanceof MapType m) {
            this.setMap(index, m);
            return;
         }

         if (to instanceof ListType l) {
            this.setList(index, l);
            return;
         }

         if (to instanceof String s) {
            this.setString(index, s);
            return;
         }

         if (to.getClass().isArray()) {
            if (to instanceof byte[] bytes) {
               this.setBytes(index, bytes);
               return;
            }

            if (to instanceof short[] shorts) {
               this.setShorts(index, shorts);
               return;
            }

            if (to instanceof int[] ints) {
               this.setInts(index, ints);
               return;
            }

            if (to instanceof long[] longs) {
               this.setLongs(index, longs);
               return;
            }
         }
      }

      throw new IllegalArgumentException("Object " + to + " is not a valid type!");
   }

   Number getNumber(int var1);

   Number getNumber(int var1, Number var2);

   byte getByte(int var1);

   byte getByte(int var1, byte var2);

   void setByte(int var1, byte var2);

   short getShort(int var1);

   short getShort(int var1, short var2);

   void setShort(int var1, short var2);

   int getInt(int var1);

   int getInt(int var1, int var2);

   void setInt(int var1, int var2);

   long getLong(int var1);

   long getLong(int var1, long var2);

   void setLong(int var1, long var2);

   float getFloat(int var1);

   float getFloat(int var1, float var2);

   void setFloat(int var1, float var2);

   double getDouble(int var1);

   double getDouble(int var1, double var2);

   void setDouble(int var1, double var2);

   byte[] getBytes(int var1);

   byte[] getBytes(int var1, byte[] var2);

   void setBytes(int var1, byte[] var2);

   short[] getShorts(int var1);

   short[] getShorts(int var1, short[] var2);

   void setShorts(int var1, short[] var2);

   int[] getInts(int var1);

   int[] getInts(int var1, int[] var2);

   void setInts(int var1, int[] var2);

   long[] getLongs(int var1);

   long[] getLongs(int var1, long[] var2);

   void setLongs(int var1, long[] var2);

   ListType getList(int var1);

   ListType getList(int var1, ListType var2);

   void setList(int var1, ListType var2);

   MapType getMap(int var1);

   MapType getMap(int var1, MapType var2);

   void setMap(int var1, MapType var2);

   String getString(int var1);

   String getString(int var1, String var2);

   void setString(int var1, String var2);

   default void addGeneric(Object to) {
      if (to instanceof Number) {
         if (to instanceof Byte b) {
            this.addByte(b);
            return;
         }

         if (to instanceof Short s) {
            this.addShort(s);
            return;
         }

         if (to instanceof Integer i) {
            this.addInt(i);
            return;
         }

         if (to instanceof Long l) {
            this.addLong(l);
            return;
         }

         if (to instanceof Float f) {
            this.addFloat(f);
            return;
         }

         if (to instanceof Double d) {
            this.addDouble(d);
            return;
         }
      } else {
         if (to instanceof MapType m) {
            this.addMap(m);
            return;
         }

         if (to instanceof ListType l) {
            this.addList(l);
            return;
         }

         if (to instanceof String s) {
            this.addString(s);
            return;
         }

         if (to.getClass().isArray()) {
            if (to instanceof byte[] bytes) {
               this.addByteArray(bytes);
               return;
            }

            if (to instanceof short[] shorts) {
               this.addShortArray(shorts);
               return;
            }

            if (to instanceof int[] ints) {
               this.addIntArray(ints);
               return;
            }

            if (to instanceof long[] longs) {
               this.addLongArray(longs);
               return;
            }
         }
      }

      throw new IllegalArgumentException("Object " + to + " is not a valid type!");
   }

   void addByte(byte var1);

   void addByte(int var1, byte var2);

   void addShort(short var1);

   void addShort(int var1, short var2);

   void addInt(int var1);

   void addInt(int var1, int var2);

   void addLong(long var1);

   void addLong(int var1, long var2);

   void addFloat(float var1);

   void addFloat(int var1, float var2);

   void addDouble(double var1);

   void addDouble(int var1, double var2);

   void addByteArray(byte[] var1);

   void addByteArray(int var1, byte[] var2);

   void addShortArray(short[] var1);

   void addShortArray(int var1, short[] var2);

   void addIntArray(int[] var1);

   void addIntArray(int var1, int[] var2);

   void addLongArray(long[] var1);

   void addLongArray(int var1, long[] var2);

   void addList(ListType var1);

   void addList(int var1, ListType var2);

   void addMap(MapType var1);

   void addMap(int var1, MapType var2);

   void addString(String var1);

   void addString(int var1, String var2);
}
