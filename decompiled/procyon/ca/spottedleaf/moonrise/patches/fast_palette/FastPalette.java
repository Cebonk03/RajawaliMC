// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.fast_palette;

public interface FastPalette<T>
{
    default T[] moonrise$getRawPalette(final FastPaletteData<T> src) {
        return null;
    }
}
