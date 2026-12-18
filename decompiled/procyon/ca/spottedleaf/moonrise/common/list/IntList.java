// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.list;

import java.util.Arrays;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;

public final class IntList
{
    private final Int2IntOpenHashMap map;
    private static final int[] EMPTY_LIST;
    private int[] byIndex;
    private int count;
    
    public IntList() {
        (this.map = new Int2IntOpenHashMap()).defaultReturnValue(Integer.MIN_VALUE);
        this.byIndex = IntList.EMPTY_LIST;
    }
    
    public int size() {
        return this.count;
    }
    
    public void setMinCapacity(final int len) {
        if (len <= 0) {
            return;
        }
        final int[] byIndex = this.byIndex;
        if (byIndex.length < len) {
            this.byIndex = Arrays.copyOf(byIndex, len);
        }
        this.map.ensureCapacity(len);
    }
    
    public int getRaw(final int index) {
        return this.byIndex[index];
    }
    
    public boolean add(final int value) {
        final int count = this.count;
        final int currIndex = this.map.putIfAbsent(value, count);
        if (currIndex != Integer.MIN_VALUE) {
            return false;
        }
        int[] list = this.byIndex;
        if (list.length == count) {
            final int[] copy = Arrays.copyOf(list, (int)Math.max(4L, count * 2L));
            this.byIndex = copy;
            list = copy;
        }
        list[count] = value;
        this.count = count + 1;
        return true;
    }
    
    public boolean remove(final int value) {
        final int index = this.map.remove(value);
        if (index == Integer.MIN_VALUE) {
            return false;
        }
        final int count = this.count - 1;
        this.count = count;
        final int endIndex = count;
        final int end = this.byIndex[endIndex];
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
        EMPTY_LIST = new int[0];
    }
}
