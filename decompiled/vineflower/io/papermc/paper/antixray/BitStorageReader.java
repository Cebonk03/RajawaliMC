package io.papermc.paper.antixray;

public final class BitStorageReader {
   private byte[] buffer;
   private int bits;
   private int mask;
   private int longInBufferIndex;
   private int bitInLongIndex;
   private long current;

   public void setBuffer(byte[] buffer) {
      this.buffer = buffer;
   }

   public void setBits(int bits) {
      this.bits = bits;
      this.mask = (1 << bits) - 1;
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
   }

   public int read() {
      if (this.bitInLongIndex + this.bits > 64) {
         this.bitInLongIndex = 0;
         this.longInBufferIndex += 8;
         this.init();
      }

      int value = (int)(this.current >>> this.bitInLongIndex) & this.mask;
      this.bitInLongIndex = this.bitInLongIndex + this.bits;
      return value;
   }
}
