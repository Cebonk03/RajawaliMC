package ca.spottedleaf.moonrise.patches.fast_palette;

public interface FastPalette<T> {
   default T[] moonrise$getRawPalette(FastPaletteData<T> src) {
      return null;
   }
}
