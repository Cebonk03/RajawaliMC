package io.papermc.paper.antixray;

public final class BitStorageWriter {
   private byte[] buffer;
   private int bits;
   private long mask;
   private int longInBufferIndex;
   private int bitInLongIndex;
   private long current;
   private boolean dirty;

   public void setBuffer(byte[] buffer) {
      this.buffer = buffer;
   }

   public void setBits(int bits) {
      this.bits = bits;
      this.mask = (1L << bits) - 1L;
   }

   public void setIndex(int index) {
      this.longInBufferIndex = index;
      this.bitInLongIndex = 0;
      this.init();
   }

   private void init() {
      if (this.buffer.length > this.longInBufferIndex + 7) {
         this.current = (long)this.buffer[this.longInBufferIndex] << 56
            | (this.buffer[this.longInBufferIndex + 1] & 255L) << 48
            | (this.buffer[this.longInBufferIndex + 2] & 255L) << 40
            | (this.buffer[this.longInBufferIndex + 3] & 255L) << 32
            | (this.buffer[this.longInBufferIndex + 4] & 255L) << 24
            | (this.buffer[this.longInBufferIndex + 5] & 255L) << 16
            | (this.buffer[this.longInBufferIndex + 6] & 255L) << 8
            | this.buffer[this.longInBufferIndex + 7] & 255L;
      }

      this.dirty = false;
   }

   public void flush() {
      if (this.dirty && this.buffer.length > this.longInBufferIndex + 7) {
         this.buffer[this.longInBufferIndex] = (byte)(this.current >> 56 & 255L);
         this.buffer[this.longInBufferIndex + 1] = (byte)(this.current >> 48 & 255L);
         this.buffer[this.longInBufferIndex + 2] = (byte)(this.current >> 40 & 255L);
         this.buffer[this.longInBufferIndex + 3] = (byte)(this.current >> 32 & 255L);
         this.buffer[this.longInBufferIndex + 4] = (byte)(this.current >> 24 & 255L);
         this.buffer[this.longInBufferIndex + 5] = (byte)(this.current >> 16 & 255L);
         this.buffer[this.longInBufferIndex + 6] = (byte)(this.current >> 8 & 255L);
         this.buffer[this.longInBufferIndex + 7] = (byte)(this.current & 255L);
      }
   }

   public void write(int value) {
      if (this.bitInLongIndex + this.bits > 64) {
         this.flush();
         this.bitInLongIndex = 0;
         this.longInBufferIndex += 8;
         this.init();
      }

      this.current = this.current & ~(this.mask << this.bitInLongIndex) | (value & this.mask) << this.bitInLongIndex;
      this.dirty = true;
      this.bitInLongIndex = this.bitInLongIndex + this.bits;
   }

   public void skip() {
      this.bitInLongIndex = this.bitInLongIndex + this.bits;
      if (this.bitInLongIndex > 64) {
         this.flush();
         this.bitInLongIndex = this.bits;
         this.longInBufferIndex += 8;
         this.init();
      }
   }
}
