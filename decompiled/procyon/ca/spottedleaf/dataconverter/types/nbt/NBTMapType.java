// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types.nbt;

import ca.spottedleaf.dataconverter.types.ListType;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import ca.spottedleaf.dataconverter.types.ObjectType;
import java.util.Set;
import ca.spottedleaf.dataconverter.types.Types;
import net.minecraft.nbt.Tag;
import ca.spottedleaf.dataconverter.types.TypeUtil;
import net.minecraft.nbt.CompoundTag;
import ca.spottedleaf.dataconverter.types.MapType;

public final class NBTMapType implements MapType
{
    final CompoundTag map;
    
    public NBTMapType() {
        this.map = new CompoundTag();
    }
    
    public NBTMapType(final CompoundTag tag) {
        this.map = tag;
    }
    
    @Override
    public boolean equals(final Object obj) {
        return this == obj || (obj != null && obj.getClass() == NBTMapType.class && this.map.equals(((NBTMapType)obj).map));
    }
    
    @Override
    public TypeUtil<Tag> getTypeUtil() {
        return Types.NBT;
    }
    
    @Override
    public int hashCode() {
        return this.map.hashCode();
    }
    
    @Override
    public String toString() {
        return "NBTMapType{map=" + String.valueOf(this.map);
    }
    
    @Override
    public int size() {
        return this.map.size();
    }
    
    @Override
    public boolean isEmpty() {
        return this.map.isEmpty();
    }
    
    @Override
    public void clear() {
        this.map.keySet().clear();
    }
    
    @Override
    public Set<String> keys() {
        return this.map.keySet();
    }
    
    public CompoundTag getTag() {
        return this.map;
    }
    
    @Override
    public MapType copy() {
        return new NBTMapType(this.map.copy());
    }
    
    @Override
    public boolean hasKey(final String key) {
        return this.map.get(key) != null;
    }
    
    @Override
    public boolean hasKey(final String key, final ObjectType type) {
        final Tag tag = this.map.get(key);
        if (tag == null) {
            return false;
        }
        final ObjectType valueType = NBTListType.getType(tag.getId());
        return valueType == type || (type == ObjectType.NUMBER && valueType.isNumber());
    }
    
    @Override
    public void remove(final String key) {
        this.map.remove(key);
    }
    
    @Override
    public Object getGeneric(final String key) {
        final Tag tag = this.map.get(key);
        if (tag == null) {
            return null;
        }
        switch (NBTListType.getType(tag.getId())) {
            case BYTE:
            case SHORT:
            case INT:
            case LONG:
            case FLOAT:
            case DOUBLE: {
                return ((NumericTag)tag).box();
            }
            case MAP: {
                return new NBTMapType((CompoundTag)tag);
            }
            case LIST: {
                return new NBTListType((ListTag)tag);
            }
            case STRING: {
                return ((StringTag)tag).value();
            }
            case BYTE_ARRAY: {
                return ((ByteArrayTag)tag).getAsByteArray();
            }
            case INT_ARRAY: {
                return ((IntArrayTag)tag).getAsIntArray();
            }
            case LONG_ARRAY: {
                return ((LongArrayTag)tag).getAsLongArray();
            }
            default: {
                throw new IllegalStateException("Unrecognized type " + String.valueOf(tag));
            }
        }
    }
    
    @Override
    public Number getNumber(final String key) {
        return this.getNumber(key, null);
    }
    
    @Override
    public Number getNumber(final String key, final Number dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numTag) {
            return numTag.box();
        }
        return dfl;
    }
    
    @Override
    public boolean getBoolean(final String key) {
        return this.getByte(key) != 0;
    }
    
    @Override
    public boolean getBoolean(final String key, final boolean dfl) {
        return this.getByte(key, (byte)(dfl ? 1 : 0)) != 0;
    }
    
    @Override
    public void setBoolean(final String key, final boolean val) {
        this.setByte(key, (byte)(val ? 1 : 0));
    }
    
    @Override
    public byte getByte(final String key) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.byteValue();
        }
        return 0;
    }
    
    @Override
    public byte getByte(final String key, final byte dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.byteValue();
        }
        return dfl;
    }
    
    @Override
    public void setByte(final String key, final byte val) {
        this.map.putByte(key, val);
    }
    
    @Override
    public short getShort(final String key) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.shortValue();
        }
        return 0;
    }
    
    @Override
    public short getShort(final String key, final short dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.shortValue();
        }
        return dfl;
    }
    
    @Override
    public void setShort(final String key, final short val) {
        this.map.putShort(key, val);
    }
    
    @Override
    public int getInt(final String key) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.intValue();
        }
        return 0;
    }
    
    @Override
    public int getInt(final String key, final int dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.intValue();
        }
        return dfl;
    }
    
    @Override
    public void setInt(final String key, final int val) {
        this.map.putInt(key, val);
    }
    
    @Override
    public long getLong(final String key) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.longValue();
        }
        return 0L;
    }
    
    @Override
    public long getLong(final String key, final long dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.longValue();
        }
        return dfl;
    }
    
    @Override
    public void setLong(final String key, final long val) {
        this.map.putLong(key, val);
    }
    
    @Override
    public float getFloat(final String key) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.floatValue();
        }
        return 0.0f;
    }
    
    @Override
    public float getFloat(final String key, final float dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.floatValue();
        }
        return dfl;
    }
    
    @Override
    public void setFloat(final String key, final float val) {
        this.map.putFloat(key, val);
    }
    
    @Override
    public double getDouble(final String key) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.doubleValue();
        }
        return 0.0;
    }
    
    @Override
    public double getDouble(final String key, final double dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final NumericTag numericTag) {
            return numericTag.doubleValue();
        }
        return dfl;
    }
    
    @Override
    public void setDouble(final String key, final double val) {
        this.map.putDouble(key, val);
    }
    
    @Override
    public byte[] getBytes(final String key) {
        return this.getBytes(key, null);
    }
    
    @Override
    public byte[] getBytes(final String key, final byte[] dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final ByteArrayTag byteArrayTag) {
            return byteArrayTag.getAsByteArray();
        }
        return dfl;
    }
    
    @Override
    public void setBytes(final String key, final byte[] val) {
        this.map.putByteArray(key, val);
    }
    
    @Override
    public short[] getShorts(final String key) {
        return this.getShorts(key, null);
    }
    
    @Override
    public short[] getShorts(final String key, final short[] dfl) {
        return dfl;
    }
    
    @Override
    public void setShorts(final String key, final short[] val) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public int[] getInts(final String key) {
        return this.getInts(key, null);
    }
    
    @Override
    public int[] getInts(final String key, final int[] dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final IntArrayTag intArrayTag) {
            return intArrayTag.getAsIntArray();
        }
        return dfl;
    }
    
    @Override
    public void setInts(final String key, final int[] val) {
        this.map.putIntArray(key, val);
    }
    
    @Override
    public long[] getLongs(final String key) {
        return this.getLongs(key, null);
    }
    
    @Override
    public long[] getLongs(final String key, final long[] dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final LongArrayTag longArrayTag) {
            return longArrayTag.getAsLongArray();
        }
        return dfl;
    }
    
    @Override
    public void setLongs(final String key, final long[] val) {
        this.map.putLongArray(key, val);
    }
    
    @Override
    public ListType getListUnchecked(final String key) {
        return this.getListUnchecked(key, null);
    }
    
    @Override
    public ListType getListUnchecked(final String key, final ListType dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final ListTag listTag) {
            return new NBTListType(listTag);
        }
        return dfl;
    }
    
    @Override
    public void setList(final String key, final ListType val) {
        this.map.put(key, ((NBTListType)val).getTag());
    }
    
    @Override
    public MapType getMap(final String key) {
        return this.getMap(key, null);
    }
    
    @Override
    public MapType getMap(final String key, final MapType dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final CompoundTag compoundTag) {
            return new NBTMapType(compoundTag);
        }
        return dfl;
    }
    
    @Override
    public void setMap(final String key, final MapType val) {
        this.map.put(key, ((NBTMapType)val).getTag());
    }
    
    @Override
    public String getString(final String key) {
        return this.getString(key, null);
    }
    
    @Override
    public String getString(final String key, final String dfl) {
        final Tag tag = this.map.get(key);
        if (tag instanceof final StringTag strTag) {
            return strTag.value();
        }
        return dfl;
    }
    
    @Override
    public void setString(final String key, final String val) {
        this.map.putString(key, val);
    }
}
