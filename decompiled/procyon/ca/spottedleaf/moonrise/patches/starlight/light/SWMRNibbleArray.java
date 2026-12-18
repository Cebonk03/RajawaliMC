// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.light;

import java.lang.invoke.MethodHandles;
import java.nio.ByteOrder;
import java.util.function.Supplier;
import java.util.Arrays;
import net.minecraft.world.level.chunk.DataLayer;
import java.lang.invoke.VarHandle;
import java.util.ArrayDeque;

public final class SWMRNibbleArray
{
    private static final int INIT_STATE_NULL = 0;
    private static final int INIT_STATE_UNINIT = 1;
    private static final int INIT_STATE_INIT = 2;
    private static final int INIT_STATE_HIDDEN = 3;
    public static final int ARRAY_SIZE = 2048;
    private static final ThreadLocal<ArrayDeque<byte[]>> WORKING_BYTES_POOL;
    private int stateUpdating;
    private volatile int stateVisible;
    private byte[] storageUpdating;
    private boolean updatingDirty;
    private volatile byte[] storageVisible;
    private static final VarHandle LONG_VIEW;
    
    private static byte[] allocateBytes() {
        final byte[] inPool = SWMRNibbleArray.WORKING_BYTES_POOL.get().pollFirst();
        if (inPool != null) {
            return inPool;
        }
        return new byte[2048];
    }
    
    private static void freeBytes(final byte[] bytes) {
        SWMRNibbleArray.WORKING_BYTES_POOL.get().addFirst(bytes);
    }
    
    public static SWMRNibbleArray fromVanilla(final DataLayer nibble) {
        if (nibble == null) {
            return new SWMRNibbleArray(null, true);
        }
        if (nibble.isEmpty()) {
            return new SWMRNibbleArray();
        }
        return new SWMRNibbleArray(nibble.getData().clone());
    }
    
    public SWMRNibbleArray() {
        this(null, false);
    }
    
    public SWMRNibbleArray(final byte[] bytes) {
        this(bytes, false);
    }
    
    public SWMRNibbleArray(final byte[] bytes, final boolean isNullNibble) {
        if (bytes != null && bytes.length != 2048) {
            throw new IllegalArgumentException("Data of wrong length: " + bytes.length);
        }
        int stateUpdating;
        final int stateVisible = (bytes == null) ? (isNullNibble ? (stateUpdating = 0) : (stateUpdating = 1)) : (stateUpdating = 2);
        this.stateUpdating = stateUpdating;
        this.stateVisible = stateVisible;
        this.storageVisible = bytes;
        this.storageUpdating = bytes;
    }
    
    public SWMRNibbleArray(final byte[] bytes, final int state) {
        if (bytes != null && bytes.length != 2048) {
            throw new IllegalArgumentException("Data of wrong length: " + bytes.length);
        }
        if (bytes == null && (state == 2 || state == 3)) {
            throw new IllegalArgumentException("Data cannot be null and have state be initialised");
        }
        this.stateVisible = state;
        this.stateUpdating = state;
        this.storageVisible = bytes;
        this.storageUpdating = bytes;
    }
    
    @Override
    public String toString() {
        final StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("State: ");
        switch (this.stateVisible) {
            case 0: {
                stringBuilder.append("null");
                break;
            }
            case 1: {
                stringBuilder.append("uninitialised");
                break;
            }
            case 2: {
                stringBuilder.append("initialised");
                break;
            }
            case 3: {
                stringBuilder.append("hidden");
                break;
            }
            default: {
                stringBuilder.append("unknown");
                break;
            }
        }
        stringBuilder.append("\nData:\n");
        final byte[] data = this.storageVisible;
        if (data != null) {
            for (int i = 0; i < 4096; ++i) {
                final int level = data[i >>> 1] >>> ((i & 0x1) << 2) & 0xF;
                stringBuilder.append(Integer.toHexString(level));
                if ((i & 0xF) == 0xF) {
                    stringBuilder.append("\n");
                }
                if ((i & 0xFF) == 0xFF) {
                    stringBuilder.append("\n");
                }
            }
        }
        else {
            stringBuilder.append("null");
        }
        return stringBuilder.toString();
    }
    
    public SaveState getSaveState() {
        synchronized (this) {
            final int state = this.stateVisible;
            final byte[] data = this.storageVisible;
            if (state == 0) {
                return null;
            }
            if (state == 1) {
                return new SaveState(null, state);
            }
            final boolean zero = isAllZero(data);
            if (zero) {
                return (state == 2) ? new SaveState(null, 1) : null;
            }
            return new SaveState(data.clone(), state);
        }
    }
    
    private static boolean isAllZero(final byte[] data) {
        for (int len = data.length / 8, i = 0; i < len; ++i) {
            if (0L != SWMRNibbleArray.LONG_VIEW.get(data, i << 3)) {
                return false;
            }
        }
        return true;
    }
    
    public void extrudeLower(final SWMRNibbleArray other) {
        if (other.stateUpdating == 0) {
            throw new IllegalArgumentException();
        }
        if (other.storageUpdating == null) {
            this.setUninitialised();
            return;
        }
        final byte[] src = other.storageUpdating;
        byte[] into;
        if (!this.updatingDirty) {
            if (this.storageUpdating != null) {
                final byte[] allocateBytes = allocateBytes();
                this.storageUpdating = allocateBytes;
                into = allocateBytes;
            }
            else {
                into = (this.storageUpdating = allocateBytes());
                this.stateUpdating = 2;
            }
            this.updatingDirty = true;
        }
        else {
            into = this.storageUpdating;
        }
        final int start = 0;
        final int end = 127;
        for (int y = 0; y <= 15; ++y) {
            System.arraycopy(src, 0, into, y << 7, 128);
        }
    }
    
    public void setFull() {
        if (this.stateUpdating != 3) {
            this.stateUpdating = 2;
        }
        Arrays.fill((this.storageUpdating == null || !this.updatingDirty) ? (this.storageUpdating = allocateBytes()) : this.storageUpdating, (byte)(-1));
        this.updatingDirty = true;
    }
    
    public void setZero() {
        if (this.stateUpdating != 3) {
            this.stateUpdating = 2;
        }
        Arrays.fill((this.storageUpdating == null || !this.updatingDirty) ? (this.storageUpdating = allocateBytes()) : this.storageUpdating, (byte)0);
        this.updatingDirty = true;
    }
    
    public void setNonNull() {
        if (this.stateUpdating == 3) {
            this.stateUpdating = 2;
            return;
        }
        if (this.stateUpdating != 0) {
            return;
        }
        this.stateUpdating = 1;
    }
    
    public void setNull() {
        this.stateUpdating = 0;
        if (this.updatingDirty && this.storageUpdating != null) {
            freeBytes(this.storageUpdating);
        }
        this.storageUpdating = null;
        this.updatingDirty = false;
    }
    
    public void setUninitialised() {
        this.stateUpdating = 1;
        if (this.storageUpdating != null && this.updatingDirty) {
            freeBytes(this.storageUpdating);
        }
        this.storageUpdating = null;
        this.updatingDirty = false;
    }
    
    public void setHidden() {
        if (this.stateUpdating == 3) {
            return;
        }
        if (this.stateUpdating != 2) {
            this.setNull();
        }
        else {
            this.stateUpdating = 3;
        }
    }
    
    public boolean isDirty() {
        return this.stateUpdating != this.stateVisible || this.updatingDirty;
    }
    
    public boolean isNullNibbleUpdating() {
        return this.stateUpdating == 0;
    }
    
    public boolean isNullNibbleVisible() {
        return this.stateVisible == 0;
    }
    
    public boolean isUninitialisedUpdating() {
        return this.stateUpdating == 1;
    }
    
    public boolean isUninitialisedVisible() {
        return this.stateVisible == 1;
    }
    
    public boolean isInitialisedUpdating() {
        return this.stateUpdating == 2;
    }
    
    public boolean isInitialisedVisible() {
        return this.stateVisible == 2;
    }
    
    public boolean isHiddenUpdating() {
        return this.stateUpdating == 3;
    }
    
    public boolean isHiddenVisible() {
        return this.stateVisible == 3;
    }
    
    private void swapUpdatingAndMarkDirty() {
        if (this.updatingDirty) {
            return;
        }
        if (this.storageUpdating == null) {
            Arrays.fill(this.storageUpdating = allocateBytes(), (byte)0);
        }
        else {
            System.arraycopy(this.storageUpdating, 0, this.storageUpdating = allocateBytes(), 0, 2048);
        }
        if (this.stateUpdating != 3) {
            this.stateUpdating = 2;
        }
        this.updatingDirty = true;
    }
    
    public boolean updateVisible() {
        if (!this.isDirty()) {
            return false;
        }
        synchronized (this) {
            if (this.stateUpdating == 0 || this.stateUpdating == 1) {
                this.storageVisible = null;
            }
            else {
                if (this.storageVisible == null) {
                    this.storageVisible = this.storageUpdating.clone();
                }
                else if (this.storageUpdating != this.storageVisible) {
                    System.arraycopy(this.storageUpdating, 0, this.storageVisible, 0, 2048);
                }
                if (this.storageUpdating != this.storageVisible) {
                    freeBytes(this.storageUpdating);
                }
                this.storageUpdating = this.storageVisible;
            }
            this.updatingDirty = false;
            this.stateVisible = this.stateUpdating;
        }
        return true;
    }
    
    public DataLayer toVanillaNibble() {
        synchronized (this) {
            switch (this.stateVisible) {
                case 0:
                case 3: {
                    return null;
                }
                case 1: {
                    return new DataLayer();
                }
                case 2: {
                    return new DataLayer(this.storageVisible.clone());
                }
                default: {
                    throw new IllegalStateException();
                }
            }
        }
    }
    
    public int getUpdating(final int x, final int y, final int z) {
        return this.getUpdating((x & 0xF) | (z & 0xF) << 4 | (y & 0xF) << 8);
    }
    
    public int getUpdating(final int index) {
        final byte[] bytes = this.storageUpdating;
        if (bytes == null) {
            return 0;
        }
        final byte value = bytes[index >>> 1];
        return value >>> ((index & 0x1) << 2) & 0xF;
    }
    
    public int getVisible(final int x, final int y, final int z) {
        return this.getVisible((x & 0xF) | (z & 0xF) << 4 | (y & 0xF) << 8);
    }
    
    public int getVisible(final int index) {
        final byte[] visibleBytes = this.storageVisible;
        if (visibleBytes == null) {
            return 0;
        }
        final byte value = visibleBytes[index >>> 1];
        return value >>> ((index & 0x1) << 2) & 0xF;
    }
    
    public void set(final int x, final int y, final int z, final int value) {
        this.set((x & 0xF) | (z & 0xF) << 4 | (y & 0xF) << 8, value);
    }
    
    public void set(final int index, final int value) {
        if (!this.updatingDirty) {
            this.swapUpdatingAndMarkDirty();
        }
        final int shift = (index & 0x1) << 2;
        final int i = index >>> 1;
        this.storageUpdating[i] = (byte)((this.storageUpdating[i] & 240 >>> shift) | value << shift);
    }
    
    static {
        WORKING_BYTES_POOL = ThreadLocal.withInitial((Supplier<? extends ArrayDeque<byte[]>>)ArrayDeque::new);
        LONG_VIEW = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.nativeOrder());
    }
    
    public static final class SaveState
    {
        public final byte[] data;
        public final int state;
        
        public SaveState(final byte[] data, final int state) {
            this.data = data;
            this.state = state;
        }
    }
}
