// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.chunk;

public interface PaletteResize<T>
{
    int onResize(final int p0, final T p1);
    
    default <T> PaletteResize<T> noResizeExpected() {
        return (bits, addedValue) -> {
            throw new IllegalArgumentException("Unexpected palette resize, bits = " + bits + ", added value = " + String.valueOf(addedValue));
        };
    }
}
