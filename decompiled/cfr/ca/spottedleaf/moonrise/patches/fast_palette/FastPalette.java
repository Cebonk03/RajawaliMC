/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.patches.fast_palette;

import ca.spottedleaf.moonrise.patches.fast_palette.FastPaletteData;

public interface FastPalette<T> {
    default public T[] moonrise$getRawPalette(FastPaletteData<T> src) {
        return null;
    }
}

