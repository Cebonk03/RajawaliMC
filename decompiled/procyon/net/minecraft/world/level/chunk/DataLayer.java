// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

import net.minecraft.util.VisibleForDebug;
import java.util.Arrays;
import net.minecraft.util.Util;

public class DataLayer
{
    public static final int LAYER_COUNT = 16;
    public static final int LAYER_SIZE = 128;
    public static final int SIZE = 2048;
    private static final int NIBBLE_SIZE = 4;
    protected byte[] data;
    private int defaultValue;
    
    public DataLayer() {
        this(0);
    }
    
    public DataLayer(final int defaultValue) {
        this.defaultValue = defaultValue;
    }
    
    public DataLayer(final byte[] data) {
        this.data = data;
        this.defaultValue = 0;
        if (data.length != 2048) {
            throw Util.pauseInIde(new IllegalArgumentException("DataLayer should be 2048 bytes not: " + data.length));
        }
    }
    
    public int get(final int x, final int y, final int z) {
        return this.get(getIndex(x, y, z));
    }
    
    public void set(final int x, final int y, final int z, final int value) {
        this.set(getIndex(x, y, z), value);
    }
    
    private static int getIndex(final int x, final int y, final int z) {
        return y << 8 | z << 4 | x;
    }
    
    private int get(final int index) {
        if (this.data == null) {
            return this.defaultValue;
        }
        final int byteIndex = getByteIndex(index);
        final int nibbleIndex = getNibbleIndex(index);
        return this.data[byteIndex] >> 4 * nibbleIndex & 0xF;
    }
    
    private void set(final int index, final int value) {
        final byte[] data = this.getData();
        final int byteIndex = getByteIndex(index);
        final int nibbleIndex = getNibbleIndex(index);
        final int i = ~(15 << 4 * nibbleIndex);
        final int i2 = (value & 0xF) << 4 * nibbleIndex;
        data[byteIndex] = (byte)((data[byteIndex] & i) | i2);
    }
    
    private static int getNibbleIndex(final int index) {
        return index & 0x1;
    }
    
    private static int getByteIndex(final int index) {
        return index >> 1;
    }
    
    public void fill(final int defaultValue) {
        this.defaultValue = defaultValue;
        this.data = null;
    }
    
    private static byte packFilled(final int value) {
        byte b = (byte)value;
        for (int i = 4; i < 8; i += 4) {
            b |= (byte)(value << i);
        }
        return b;
    }
    
    public byte[] getData() {
        if (this.data == null) {
            this.data = new byte[2048];
            if (this.defaultValue != 0) {
                Arrays.fill(this.data, packFilled(this.defaultValue));
            }
        }
        return this.data;
    }
    
    public DataLayer copy() {
        return (this.data == null) ? new DataLayer(this.defaultValue) : new DataLayer(this.data.clone());
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < 4096; ++i) {
            stringBuilder.append(Integer.toHexString(this.get(i)));
            if ((i & 0xF) == 0xF) {
                stringBuilder.append("\n");
            }
            if ((i & 0xFF) == 0xFF) {
                stringBuilder.append("\n");
            }
        }
        return stringBuilder.toString();
    }
    
    @VisibleForDebug
    public String layerToString(final int layer) {
        final StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < 256; ++i) {
            stringBuilder.append(Integer.toHexString(this.get(i)));
            if ((i & 0xF) == 0xF) {
                stringBuilder.append("\n");
            }
        }
        return stringBuilder.toString();
    }
    
    public boolean isDefinitelyHomogenous() {
        return this.data == null;
    }
    
    public boolean isDefinitelyFilledWith(final int value) {
        return this.data == null && this.defaultValue == value;
    }
    
    public boolean isEmpty() {
        return this.data == null && this.defaultValue == 0;
    }
}
