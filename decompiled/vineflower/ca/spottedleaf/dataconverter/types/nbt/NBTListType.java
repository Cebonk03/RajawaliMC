package ca.spottedleaf.dataconverter.types.nbt;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import ca.spottedleaf.dataconverter.types.Types;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

public final class NBTListType implements ListType {
   final ListTag list;

   public NBTListType() {
      this.list = new ListTag();
   }

   public NBTListType(ListTag tag) {
      this.list = tag;
   }

   @Override
   public TypeUtil<Tag> getTypeUtil() {
      return Types.NBT;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else {
         return obj != null && obj.getClass() == NBTListType.class ? this.list.equals(((NBTListType)obj).list) : false;
      }
   }

   @Override
   public int hashCode() {
      return this.list.hashCode();
   }

   @Override
   public String toString() {
      return "NBTListType{list=" + this.list + "}";
   }

   public ListTag getTag() {
      return this.list;
   }

   @Override
   public ListType copy() {
      return new NBTListType(this.list.copy());
   }

   static ObjectType getType(byte id) {
      switch (id) {
         case 0:
            return ObjectType.NONE;
         case 1:
            return ObjectType.BYTE;
         case 2:
            return ObjectType.SHORT;
         case 3:
            return ObjectType.INT;
         case 4:
            return ObjectType.LONG;
         case 5:
            return ObjectType.FLOAT;
         case 6:
            return ObjectType.DOUBLE;
         case 7:
            return ObjectType.BYTE_ARRAY;
         case 8:
            return ObjectType.STRING;
         case 9:
            return ObjectType.LIST;
         case 10:
            return ObjectType.MAP;
         case 11:
            return ObjectType.INT_ARRAY;
         case 12:
            return ObjectType.LONG_ARRAY;
         default:
            throw new IllegalStateException("Unknown type: " + id);
      }
   }

   @Override
   public ObjectType getUniformType() {
      ObjectType curr = null;
      int i = 0;

      for (int len = this.list.size(); i < len; i++) {
         Tag tag = this.list.get(i);
         ObjectType tagType = getType(tag.getId());
         if (curr == null) {
            curr = tagType;
         } else if (tagType != curr) {
            return ObjectType.MIXED;
         }
      }

      return curr == null ? ObjectType.NONE : curr;
   }

   @Override
   public int size() {
      return this.list.size();
   }

   @Override
   public void remove(int index) {
      this.list.remove(index);
   }

   @Override
   public Object getGeneric(int index) {
      return Types.NBT.baseToGeneric(this.list.get(index));
   }

   @Override
   public Number getNumber(int index) {
      if (this.list.get(index) instanceof NumericTag numericTag) {
         return numericTag.box();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public Number getNumber(int index, Number dfl) {
      return this.list.get(index) instanceof NumericTag numericTag ? numericTag.box() : dfl;
   }

   @Override
   public byte getByte(int index) {
      if (this.list.get(index) instanceof NumericTag numericTag) {
         return numericTag.byteValue();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public byte getByte(int index, byte dfl) {
      return this.list.get(index) instanceof NumericTag numericTag ? numericTag.byteValue() : dfl;
   }

   @Override
   public void setByte(int index, byte to) {
      this.list.set(index, ByteTag.valueOf(to));
   }

   @Override
   public short getShort(int index) {
      if (this.list.get(index) instanceof NumericTag numericTag) {
         return numericTag.shortValue();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public short getShort(int index, short dfl) {
      return this.list.get(index) instanceof NumericTag numericTag ? numericTag.shortValue() : dfl;
   }

   @Override
   public void setShort(int index, short to) {
      this.list.set(index, ShortTag.valueOf(to));
   }

   @Override
   public int getInt(int index) {
      if (this.list.get(index) instanceof NumericTag numericTag) {
         return numericTag.intValue();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public int getInt(int index, int dfl) {
      return this.list.get(index) instanceof NumericTag numericTag ? numericTag.intValue() : dfl;
   }

   @Override
   public void setInt(int index, int to) {
      this.list.set(index, IntTag.valueOf(to));
   }

   @Override
   public long getLong(int index) {
      if (this.list.get(index) instanceof NumericTag numericTag) {
         return numericTag.longValue();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public long getLong(int index, long dfl) {
      return this.list.get(index) instanceof NumericTag numericTag ? numericTag.longValue() : dfl;
   }

   @Override
   public void setLong(int index, long to) {
      this.list.set(index, LongTag.valueOf(to));
   }

   @Override
   public float getFloat(int index) {
      if (this.list.get(index) instanceof NumericTag numericTag) {
         return numericTag.floatValue();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public float getFloat(int index, float dfl) {
      return this.list.get(index) instanceof NumericTag numericTag ? numericTag.floatValue() : dfl;
   }

   @Override
   public void setFloat(int index, float to) {
      this.list.set(index, FloatTag.valueOf(to));
   }

   @Override
   public double getDouble(int index) {
      if (this.list.get(index) instanceof NumericTag numericTag) {
         return numericTag.doubleValue();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public double getDouble(int index, double dfl) {
      return this.list.get(index) instanceof NumericTag numericTag ? numericTag.doubleValue() : dfl;
   }

   @Override
   public void setDouble(int index, double to) {
      this.list.set(index, DoubleTag.valueOf(to));
   }

   @Override
   public byte[] getBytes(int index) {
      if (this.list.get(index) instanceof ByteArrayTag bytes) {
         return bytes.getAsByteArray();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public byte[] getBytes(int index, byte[] dfl) {
      return this.list.get(index) instanceof ByteArrayTag bytes ? bytes.getAsByteArray() : dfl;
   }

   @Override
   public void setBytes(int index, byte[] to) {
      this.list.set(index, new ByteArrayTag(to));
   }

   @Override
   public short[] getShorts(int index) {
      throw new UnsupportedOperationException();
   }

   @Override
   public short[] getShorts(int index, short[] dfl) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void setShorts(int index, short[] to) {
      throw new UnsupportedOperationException();
   }

   @Override
   public int[] getInts(int index) {
      if (this.list.get(index) instanceof IntArrayTag ints) {
         return ints.getAsIntArray();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public int[] getInts(int index, int[] dfl) {
      return this.list.get(index) instanceof IntArrayTag ints ? ints.getAsIntArray() : dfl;
   }

   @Override
   public void setInts(int index, int[] to) {
      this.list.set(index, new IntArrayTag(to));
   }

   @Override
   public long[] getLongs(int index) {
      if (this.list.get(index) instanceof LongArrayTag longs) {
         return longs.getAsLongArray();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public long[] getLongs(int index, long[] dfl) {
      return this.list.get(index) instanceof LongArrayTag longs ? longs.getAsLongArray() : dfl;
   }

   @Override
   public void setLongs(int index, long[] to) {
      this.list.set(index, new LongArrayTag(to));
   }

   @Override
   public ListType getList(int index) {
      if (this.list.get(index) instanceof ListTag list) {
         return new NBTListType(list);
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public ListType getList(int index, ListType dfl) {
      return this.list.get(index) instanceof ListTag list ? new NBTListType(list) : dfl;
   }

   @Override
   public void setList(int index, ListType list) {
      this.list.set(index, ((NBTListType)list).getTag());
   }

   @Override
   public MapType getMap(int index) {
      if (this.list.get(index) instanceof CompoundTag compoundTag) {
         return new NBTMapType(compoundTag);
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public MapType getMap(int index, MapType dfl) {
      return this.list.get(index) instanceof CompoundTag compoundTag ? new NBTMapType(compoundTag) : dfl;
   }

   @Override
   public void setMap(int index, MapType to) {
      this.list.set(index, ((NBTMapType)to).getTag());
   }

   @Override
   public String getString(int index) {
      if (this.list.get(index) instanceof StringTag stringTag) {
         return stringTag.value();
      } else {
         throw new IllegalStateException();
      }
   }

   @Override
   public String getString(int index, String dfl) {
      return this.list.get(index) instanceof StringTag stringTag ? stringTag.value() : dfl;
   }

   @Override
   public void setString(int index, String to) {
      this.list.set(index, StringTag.valueOf(to));
   }

   @Override
   public void addByte(byte b) {
      this.list.add(ByteTag.valueOf(b));
   }

   @Override
   public void addByte(int index, byte b) {
      this.list.add(index, ByteTag.valueOf(b));
   }

   @Override
   public void addShort(short s) {
      this.list.add(ShortTag.valueOf(s));
   }

   @Override
   public void addShort(int index, short s) {
      this.list.add(index, ShortTag.valueOf(s));
   }

   @Override
   public void addInt(int i) {
      this.list.add(IntTag.valueOf(i));
   }

   @Override
   public void addInt(int index, int i) {
      this.list.add(index, IntTag.valueOf(i));
   }

   @Override
   public void addLong(long l) {
      this.list.add(LongTag.valueOf(l));
   }

   @Override
   public void addLong(int index, long l) {
      this.list.add(index, LongTag.valueOf(l));
   }

   @Override
   public void addFloat(float f) {
      this.list.add(FloatTag.valueOf(f));
   }

   @Override
   public void addFloat(int index, float f) {
      this.list.add(index, FloatTag.valueOf(f));
   }

   @Override
   public void addDouble(double d) {
      this.list.add(DoubleTag.valueOf(d));
   }

   @Override
   public void addDouble(int index, double d) {
      this.list.add(index, DoubleTag.valueOf(d));
   }

   @Override
   public void addByteArray(byte[] arr) {
      this.list.add(new ByteArrayTag(arr));
   }

   @Override
   public void addByteArray(int index, byte[] arr) {
      this.list.add(index, new ByteArrayTag(arr));
   }

   @Override
   public void addShortArray(short[] arr) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void addShortArray(int index, short[] arr) {
      throw new UnsupportedOperationException();
   }

   @Override
   public void addIntArray(int[] arr) {
      this.list.add(new IntArrayTag(arr));
   }

   @Override
   public void addIntArray(int index, int[] arr) {
      this.list.add(index, new IntArrayTag(arr));
   }

   @Override
   public void addLongArray(long[] arr) {
      this.list.add(new LongArrayTag(arr));
   }

   @Override
   public void addLongArray(int index, long[] arr) {
      this.list.add(index, new LongArrayTag(arr));
   }

   @Override
   public void addList(ListType list) {
      this.list.add(((NBTListType)list).getTag());
   }

   @Override
   public void addList(int index, ListType list) {
      this.list.add(index, ((NBTListType)list).getTag());
   }

   @Override
   public void addMap(MapType map) {
      this.list.add(((NBTMapType)map).getTag());
   }

   @Override
   public void addMap(int index, MapType map) {
      this.list.add(index, ((NBTMapType)map).getTag());
   }

   @Override
   public void addString(String string) {
      this.list.add(StringTag.valueOf(string));
   }

   @Override
   public void addString(int index, String string) {
      this.list.add(index, StringTag.valueOf(string));
   }
}
