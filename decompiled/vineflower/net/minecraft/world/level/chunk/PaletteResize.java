package net.minecraft.world.level.chunk;

public interface PaletteResize<T> {
   int onResize(int var1, T var2);

   static <T> PaletteResize<T> noResizeExpected() {
      return (bits, addedValue) -> {
         throw new IllegalArgumentException("Unexpected palette resize, bits = " + bits + ", added value = " + addedValue);
      };
   }
}
