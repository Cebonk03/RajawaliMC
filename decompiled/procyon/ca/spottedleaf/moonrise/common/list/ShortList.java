// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.list;

import java.util.Arrays;
import it.unimi.dsi.fastutil.shorts.Short2ShortOpenHashMap;

public final class ShortList
{
    private final Short2ShortOpenHashMap map;
    private static final short[] EMPTY_LIST;
    private short[] byIndex;
    private short count;
    
    public ShortList() {
        (this.map = new Short2ShortOpenHashMap()).defaultReturnValue((short)(-32768));
        this.byIndex = ShortList.EMPTY_LIST;
    }
    
    public int size() {
        return this.count;
    }
    
    public short getRaw(final int index) {
        return this.byIndex[index];
    }
    
    public void setMinCapacity(final int len) {
        if (len <= 0) {
            return;
        }
        final short[] byIndex = this.byIndex;
        if (byIndex.length < len) {
            this.byIndex = Arrays.copyOf(byIndex, len);
        }
        this.map.ensureCapacity(len);
    }
    
    public boolean add(final short value) {
        final int count = this.count;
        final short currIndex = this.map.putIfAbsent(value, (short)count);
        if (currIndex != -32768) {
            return false;
        }
        short[] list = this.byIndex;
        if (list.length == count) {
            final short[] copy = Arrays.copyOf(list, (int)Math.max(4L, count * 2L));
            this.byIndex = copy;
            list = copy;
        }
        list[count] = value;
        this.count = (short)(count + 1);
        return true;
    }
    
    public boolean remove(final short value) {
        final short index = this.map.remove(value);
        if (index == -32768) {
            return false;
        }
        final short count = (short)(this.count - 1);
        this.count = count;
        final short endIndex = count;
        final short end = this.byIndex[endIndex];
        if (index != endIndex) {
            this.map.put(end, index);
        }
        this.byIndex[index] = end;
        this.byIndex[endIndex] = 0;
        return true;
    }
    
    public void clear() {
        this.count = 0;
        this.map.clear();
    }
    
    static {
        EMPTY_LIST = new short[0];
    }
}
