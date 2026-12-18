package ca.spottedleaf.moonrise.patches.starlight.light;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.Arrays;
import net.minecraft.world.level.chunk.DataLayer;

public final class SWMRNibbleArray {
   private static final int INIT_STATE_NULL = 0;
   private static final int INIT_STATE_UNINIT = 1;
   private static final int INIT_STATE_INIT = 2;
   private static final int INIT_STATE_HIDDEN = 3;
   public static final int ARRAY_SIZE = 2048;
   private static final ThreadLocal<ArrayDeque<byte[]>> WORKING_BYTES_POOL = ThreadLocal.withInitial(ArrayDeque::new);
   private int stateUpdating;
   private volatile int stateVisible;
   private byte[] storageUpdating;
   private boolean updatingDirty;
   private volatile byte[] storageVisible;
   private static final VarHandle LONG_VIEW = MethodHandles.byteArrayViewVarHandle(long[].class, ByteOrder.nativeOrder());

   private static byte[] allocateBytes() {
      byte[] inPool = WORKING_BYTES_POOL.get().pollFirst();
      return inPool != null ? inPool : new byte[2048];
   }

   private static void freeBytes(byte[] bytes) {
      WORKING_BYTES_POOL.get().addFirst(bytes);
   }

   public static SWMRNibbleArray fromVanilla(DataLayer nibble) {
      if (nibble == null) {
         return new SWMRNibbleArray(null, true);
      } else {
         return nibble.isEmpty() ? new SWMRNibbleArray() : new SWMRNibbleArray((byte[])nibble.getData().clone());
      }
   }

   public SWMRNibbleArray() {
      this(null, false);
   }

   public SWMRNibbleArray(byte[] bytes) {
      this(bytes, false);
   }

   public SWMRNibbleArray(byte[] bytes, boolean isNullNibble) {
      if (bytes != null && bytes.length != 2048) {
         throw new IllegalArgumentException("Data of wrong length: " + bytes.length);
      }

      this.stateVisible = this.stateUpdating = bytes == null ? (isNullNibble ? 0 : 1) : 2;
      this.storageUpdating = this.storageVisible = bytes;
   }

   public SWMRNibbleArray(byte[] bytes, int state) {
      if (bytes != null && bytes.length != 2048) {
         throw new IllegalArgumentException("Data of wrong length: " + bytes.length);
      }

      if (bytes != null || state != 2 && state != 3) {
         this.stateUpdating = this.stateVisible = state;
         this.storageUpdating = this.storageVisible = bytes;
      } else {
         throw new IllegalArgumentException("Data cannot be null and have state be initialised");
      }
   }

   @Override
   public String toString() {
      StringBuilder stringBuilder = new StringBuilder();
      stringBuilder.append("State: ");
      switch (this.stateVisible) {
         case 0:
            stringBuilder.append("null");
            break;
         case 1:
            stringBuilder.append("uninitialised");
            break;
         case 2:
            stringBuilder.append("initialised");
            break;
         case 3:
            stringBuilder.append("hidden");
            break;
         default:
            stringBuilder.append("unknown");
      }

      stringBuilder.append("\nData:\n");
      byte[] data = this.storageVisible;
      if (data != null) {
         for (int i = 0; i < 4096; i++) {
            int level = data[i >>> 1] >>> ((i & 1) << 2) & 15;
            stringBuilder.append(Integer.toHexString(level));
            if ((i & 15) == 15) {
               stringBuilder.append("\n");
            }

            if ((i & 0xFF) == 255) {
               stringBuilder.append("\n");
            }
         }
      } else {
         stringBuilder.append("null");
      }

      return stringBuilder.toString();
   }

   public SWMRNibbleArray.SaveState getSaveState() {
      synchronized (this) {
         int state = this.stateVisible;
         byte[] data = this.storageVisible;
         if (state == 0) {
            return null;
         } else if (state == 1) {
            return new SWMRNibbleArray.SaveState(null, state);
         } else {
            boolean zero = isAllZero(data);
            if (zero) {
               return state == 2 ? new SWMRNibbleArray.SaveState(null, 1) : null;
            } else {
               return new SWMRNibbleArray.SaveState((byte[])data.clone(), state);
            }
         }
      }
   }

   private static boolean isAllZero(byte[] data) {
      int len = data.length / 8;

      for (int i = 0; i < len; i++) {
         if (0L != (long)LONG_VIEW.get((byte[])data, (int)(i << 3))) {
            return false;
         }
      }

      return true;
   }

   public void extrudeLower(SWMRNibbleArray other) {
      if (other.stateUpdating == 0) {
         throw new IllegalArgumentException();
      }

      if (other.storageUpdating == null) {
         this.setUninitialised();
      } else {
         byte[] src = other.storageUpdating;
         byte[] into;
         if (!this.updatingDirty) {
            if (this.storageUpdating != null) {
               into = this.storageUpdating = allocateBytes();
            } else {
               this.storageUpdating = into = allocateBytes();
               this.stateUpdating = 2;
            }

            this.updatingDirty = true;
         } else {
            into = this.storageUpdating;
         }

         int start = 0;
         int end = 127;

         for (int y = 0; y <= 15; y++) {
            System.arraycopy(src, 0, into, y << 7, 128);
         }
      }
   }

   public void setFull() {
      if (this.stateUpdating != 3) {
         this.stateUpdating = 2;
      }

      Arrays.fill(this.storageUpdating != null && this.updatingDirty ? this.storageUpdating : (this.storageUpdating = allocateBytes()), (byte)-1);
      this.updatingDirty = true;
   }

   public void setZero() {
      if (this.stateUpdating != 3) {
         this.stateUpdating = 2;
      }

      Arrays.fill(this.storageUpdating != null && this.updatingDirty ? this.storageUpdating : (this.storageUpdating = allocateBytes()), (byte)0);
      this.updatingDirty = true;
   }

   public void setNonNull() {
      if (this.stateUpdating == 3) {
         this.stateUpdating = 2;
      } else if (this.stateUpdating == 0) {
         this.stateUpdating = 1;
      }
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
      if (this.stateUpdating != 3) {
         if (this.stateUpdating != 2) {
            this.setNull();
         } else {
            this.stateUpdating = 3;
         }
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
      if (!this.updatingDirty) {
         if (this.storageUpdating == null) {
            this.storageUpdating = allocateBytes();
            Arrays.fill(this.storageUpdating, (byte)0);
         } else {
            System.arraycopy(this.storageUpdating, 0, this.storageUpdating = allocateBytes(), 0, 2048);
         }

         if (this.stateUpdating != 3) {
            this.stateUpdating = 2;
         }

         this.updatingDirty = true;
      }
   }

   public boolean updateVisible() {
      if (!this.isDirty()) {
         return false;
      }

      synchronized (this) {
         if (this.stateUpdating != 0 && this.stateUpdating != 1) {
            if (this.storageVisible == null) {
               this.storageVisible = (byte[])this.storageUpdating.clone();
            } else if (this.storageUpdating != this.storageVisible) {
               System.arraycopy(this.storageUpdating, 0, this.storageVisible, 0, 2048);
            }

            if (this.storageUpdating != this.storageVisible) {
               freeBytes(this.storageUpdating);
            }

            this.storageUpdating = this.storageVisible;
         } else {
            this.storageVisible = null;
         }

         this.updatingDirty = false;
         this.stateVisible = this.stateUpdating;
         return true;
      }
   }

   public DataLayer toVanillaNibble() {
      synchronized (this) {
         switch (this.stateVisible) {
            case 0:
            case 3:
               return null;
            case 1:
               return new DataLayer();
            case 2:
               return new DataLayer((byte[])this.storageVisible.clone());
            default:
               throw new IllegalStateException();
         }
      }
   }

   public int getUpdating(int x, int y, int z) {
      return this.getUpdating(x & 15 | (z & 15) << 4 | (y & 15) << 8);
   }

   public int getUpdating(int index) {
      byte[] bytes = this.storageUpdating;
      if (bytes == null) {
         return 0;
      }

      byte value = bytes[index >>> 1];
      return value >>> ((index & 1) << 2) & 15;
   }

   public int getVisible(int x, int y, int z) {
      return this.getVisible(x & 15 | (z & 15) << 4 | (y & 15) << 8);
   }

   public int getVisible(int index) {
      byte[] visibleBytes = this.storageVisible;
      if (visibleBytes == null) {
         return 0;
      }

      byte value = visibleBytes[index >>> 1];
      return value >>> ((index & 1) << 2) & 15;
   }

   public void set(int x, int y, int z, int value) {
      this.set(x & 15 | (z & 15) << 4 | (y & 15) << 8, value);
   }

   public void set(int index, int value) {
      if (!this.updatingDirty) {
         this.swapUpdatingAndMarkDirty();
      }

      int shift = (index & 1) << 2;
      int i = index >>> 1;
      this.storageUpdating[i] = (byte)(this.storageUpdating[i] & 240 >>> shift | value << shift);
   }

   public static final class SaveState {
      public final byte[] data;
      public final int state;

      public SaveState(byte[] data, int state) {
         this.data = data;
         this.state = state;
      }
   }
}
