// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types.nbt;

import java.util.AbstractList;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.CompoundTag;
import ca.spottedleaf.dataconverter.types.MapType;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ShortTag;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.NumericTag;
import ca.spottedleaf.dataconverter.types.ObjectType;
import ca.spottedleaf.dataconverter.types.Types;
import net.minecraft.nbt.Tag;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import net.minecraft.nbt.ListTag;
import ca.spottedleaf.dataconverter.types.ListType;

public final class NBTListType implements ListType
{
    final ListTag list;
    
    public NBTListType() {
        this.list = new ListTag();
    }
    
    public NBTListType(final ListTag tag) {
        this.list = tag;
    }
    
    @Override
    public TypeUtil<Tag> getTypeUtil() {
        return Types.NBT;
    }
    
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj != null && obj.getClass() == NBTListType.class && this.list.equals(((NBTListType)obj).list));
    }
    
    @Override
    public int hashCode() {
        return this.list.hashCode();
    }
    
    @Override
    public String toString() {
        return "NBTListType{list=" + String.valueOf(this.list);
    }
    
    public ListTag getTag() {
        return this.list;
    }
    
    @Override
    public ListType copy() {
        return new NBTListType(this.list.copy());
    }
    
    static ObjectType getType(final byte id) {
        switch (id) {
            case 0: {
                return ObjectType.NONE;
            }
            case 1: {
                return ObjectType.BYTE;
            }
            case 2: {
                return ObjectType.SHORT;
            }
            case 3: {
                return ObjectType.INT;
            }
            case 4: {
                return ObjectType.LONG;
            }
            case 5: {
                return ObjectType.FLOAT;
            }
            case 6: {
                return ObjectType.DOUBLE;
            }
            case 7: {
                return ObjectType.BYTE_ARRAY;
            }
            case 8: {
                return ObjectType.STRING;
            }
            case 9: {
                return ObjectType.LIST;
            }
            case 10: {
                return ObjectType.MAP;
            }
            case 11: {
                return ObjectType.INT_ARRAY;
            }
            case 12: {
                return ObjectType.LONG_ARRAY;
            }
            default: {
                throw new IllegalStateException("Unknown type: " + id);
            }
        }
    }
    
    @Override
    public ObjectType getUniformType() {
        ObjectType curr = null;
        for (int i = 0, len = this.list.size(); i < len; ++i) {
            final Tag tag = this.list.get(i);
            final ObjectType tagType = getType(tag.getId());
            if (curr == null) {
                curr = tagType;
            }
            else if (tagType != curr) {
                return ObjectType.MIXED;
            }
        }
        return (curr == null) ? ObjectType.NONE : curr;
    }
    
    @Override
    public int size() {
        return this.list.size();
    }
    
    @Override
    public void remove(final int index) {
        this.list.remove(index);
    }
    
    @Override
    public Object getGeneric(final int index) {
        return Types.NBT.baseToGeneric(this.list.get(index));
    }
    
    @Override
    public Number getNumber(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.box();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public Number getNumber(final int index, final Number dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.box();
        }
        return dfl;
    }
    
    @Override
    public byte getByte(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.byteValue();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public byte getByte(final int index, final byte dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.byteValue();
        }
        return dfl;
    }
    
    @Override
    public void setByte(final int index, final byte to) {
        this.list.set(index, ByteTag.valueOf(to));
    }
    
    @Override
    public short getShort(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.shortValue();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public short getShort(final int index, final short dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.shortValue();
        }
        return dfl;
    }
    
    @Override
    public void setShort(final int index, final short to) {
        this.list.set(index, ShortTag.valueOf(to));
    }
    
    @Override
    public int getInt(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.intValue();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public int getInt(final int index, final int dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.intValue();
        }
        return dfl;
    }
    
    @Override
    public void setInt(final int index, final int to) {
        this.list.set(index, IntTag.valueOf(to));
    }
    
    @Override
    public long getLong(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.longValue();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public long getLong(final int index, final long dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.longValue();
        }
        return dfl;
    }
    
    @Override
    public void setLong(final int index, final long to) {
        this.list.set(index, LongTag.valueOf(to));
    }
    
    @Override
    public float getFloat(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.floatValue();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public float getFloat(final int index, final float dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.floatValue();
        }
        return dfl;
    }
    
    @Override
    public void setFloat(final int index, final float to) {
        this.list.set(index, FloatTag.valueOf(to));
    }
    
    @Override
    public double getDouble(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.doubleValue();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public double getDouble(final int index, final double dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.doubleValue();
        }
        return dfl;
    }
    
    @Override
    public void setDouble(final int index, final double to) {
        this.list.set(index, DoubleTag.valueOf(to));
    }
    
    @Override
    public byte[] getBytes(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final ByteArrayTag bytes) {
            return bytes.getAsByteArray();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public byte[] getBytes(final int index, final byte[] dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final ByteArrayTag bytes) {
            return bytes.getAsByteArray();
        }
        return dfl;
    }
    
    @Override
    public void setBytes(final int index, final byte[] to) {
        this.list.set(index, new ByteArrayTag(to));
    }
    
    @Override
    public short[] getShorts(final int index) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public short[] getShorts(final int index, final short[] dfl) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void setShorts(final int index, final short[] to) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public int[] getInts(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final IntArrayTag ints) {
            return ints.getAsIntArray();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public int[] getInts(final int index, final int[] dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final IntArrayTag ints) {
            return ints.getAsIntArray();
        }
        return dfl;
    }
    
    @Override
    public void setInts(final int index, final int[] to) {
        this.list.set(index, new IntArrayTag(to));
    }
    
    @Override
    public long[] getLongs(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final LongArrayTag longs) {
            return longs.getAsLongArray();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public long[] getLongs(final int index, final long[] dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final LongArrayTag longs) {
            return longs.getAsLongArray();
        }
        return dfl;
    }
    
    @Override
    public void setLongs(final int index, final long[] to) {
        this.list.set(index, new LongArrayTag(to));
    }
    
    @Override
    public ListType getList(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final ListTag list) {
            return new NBTListType(list);
        }
        throw new IllegalStateException();
    }
    
    @Override
    public ListType getList(final int index, final ListType dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final ListTag list) {
            return new NBTListType(list);
        }
        return dfl;
    }
    
    @Override
    public void setList(final int index, final ListType list) {
        this.list.set(index, ((NBTListType)list).getTag());
    }
    
    @Override
    public MapType getMap(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final CompoundTag compoundTag) {
            return new NBTMapType(compoundTag);
        }
        throw new IllegalStateException();
    }
    
    @Override
    public MapType getMap(final int index, final MapType dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final CompoundTag compoundTag) {
            return new NBTMapType(compoundTag);
        }
        return dfl;
    }
    
    @Override
    public void setMap(final int index, final MapType to) {
        this.list.set(index, ((NBTMapType)to).getTag());
    }
    
    @Override
    public String getString(final int index) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final StringTag stringTag) {
            return stringTag.value();
        }
        throw new IllegalStateException();
    }
    
    @Override
    public String getString(final int index, final String dfl) {
        final Tag tag = this.list.get(index);
        if (tag instanceof final StringTag stringTag) {
            return stringTag.value();
        }
        return dfl;
    }
    
    @Override
    public void setString(final int index, final String to) {
        this.list.set(index, StringTag.valueOf(to));
    }
    
    @Override
    public void addByte(final byte b) {
        ((AbstractList<ByteTag>)this.list).add(ByteTag.valueOf(b));
    }
    
    @Override
    public void addByte(final int index, final byte b) {
        this.list.add(index, ByteTag.valueOf(b));
    }
    
    @Override
    public void addShort(final short s) {
        ((AbstractList<ShortTag>)this.list).add(ShortTag.valueOf(s));
    }
    
    @Override
    public void addShort(final int index, final short s) {
        this.list.add(index, ShortTag.valueOf(s));
    }
    
    @Override
    public void addInt(final int i) {
        ((AbstractList<IntTag>)this.list).add(IntTag.valueOf(i));
    }
    
    @Override
    public void addInt(final int index, final int i) {
        this.list.add(index, IntTag.valueOf(i));
    }
    
    @Override
    public void addLong(final long l) {
        ((AbstractList<LongTag>)this.list).add(LongTag.valueOf(l));
    }
    
    @Override
    public void addLong(final int index, final long l) {
        this.list.add(index, LongTag.valueOf(l));
    }
    
    @Override
    public void addFloat(final float f) {
        ((AbstractList<FloatTag>)this.list).add(FloatTag.valueOf(f));
    }
    
    @Override
    public void addFloat(final int index, final float f) {
        this.list.add(index, FloatTag.valueOf(f));
    }
    
    @Override
    public void addDouble(final double d) {
        ((AbstractList<DoubleTag>)this.list).add(DoubleTag.valueOf(d));
    }
    
    @Override
    public void addDouble(final int index, final double d) {
        this.list.add(index, DoubleTag.valueOf(d));
    }
    
    @Override
    public void addByteArray(final byte[] arr) {
        ((AbstractList<ByteArrayTag>)this.list).add(new ByteArrayTag(arr));
    }
    
    @Override
    public void addByteArray(final int index, final byte[] arr) {
        this.list.add(index, new ByteArrayTag(arr));
    }
    
    @Override
    public void addShortArray(final short[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addShortArray(final int index, final short[] arr) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void addIntArray(final int[] arr) {
        ((AbstractList<IntArrayTag>)this.list).add(new IntArrayTag(arr));
    }
    
    @Override
    public void addIntArray(final int index, final int[] arr) {
        this.list.add(index, new IntArrayTag(arr));
    }
    
    @Override
    public void addLongArray(final long[] arr) {
        ((AbstractList<LongArrayTag>)this.list).add(new LongArrayTag(arr));
    }
    
    @Override
    public void addLongArray(final int index, final long[] arr) {
        this.list.add(index, new LongArrayTag(arr));
    }
    
    @Override
    public void addList(final ListType list) {
        ((AbstractList<ListTag>)this.list).add(((NBTListType)list).getTag());
    }
    
    @Override
    public void addList(final int index, final ListType list) {
        this.list.add(index, ((NBTListType)list).getTag());
    }
    
    @Override
    public void addMap(final MapType map) {
        ((AbstractList<CompoundTag>)this.list).add(((NBTMapType)map).getTag());
    }
    
    @Override
    public void addMap(final int index, final MapType map) {
        this.list.add(index, ((NBTMapType)map).getTag());
    }
    
    @Override
    public void addString(final String string) {
        ((AbstractList<StringTag>)this.list).add(StringTag.valueOf(string));
    }
    
    @Override
    public void addString(final int index, final String string) {
        this.list.add(index, StringTag.valueOf(string));
    }
}
