// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.Locale;
import java.util.function.Consumer;

public class StaticCache2D<T>
{
    private final int minX;
    private final int minZ;
    private final int sizeX;
    private final int sizeZ;
    private final Object[] cache;
    
    public static <T> StaticCache2D<T> create(final int centerX, final int centerZ, final int size, final Initializer<T> initializer) {
        final int i = centerX - size;
        final int i2 = centerZ - size;
        final int i3 = 2 * size + 1;
        return new StaticCache2D<T>(i, i2, i3, i3, initializer);
    }
    
    private StaticCache2D(final int minX, final int minZ, final int sizeX, final int sizeZ, final Initializer<T> initializer) {
        this.minX = minX;
        this.minZ = minZ;
        this.sizeX = sizeX;
        this.sizeZ = sizeZ;
        this.cache = new Object[this.sizeX * this.sizeZ];
        for (int i = minX; i < minX + sizeX; ++i) {
            for (int i2 = minZ; i2 < minZ + sizeZ; ++i2) {
                this.cache[this.getIndex(i, i2)] = initializer.get(i, i2);
            }
        }
    }
    
    public void forEach(final Consumer<T> action) {
        for (final Object object : this.cache) {
            action.accept((T)object);
        }
    }
    
    public T get(final int x, final int z) {
        if (!this.contains(x, z)) {
            throw new IllegalArgumentException("Requested out of range value (" + x + "," + z + ") from " + String.valueOf(this));
        }
        return (T)this.cache[this.getIndex(x, z)];
    }
    
    public boolean contains(final int x, final int z) {
        final int i = x - this.minX;
        final int i2 = z - this.minZ;
        return i >= 0 && i < this.sizeX && i2 >= 0 && i2 < this.sizeZ;
    }
    
    @Override
    public String toString() {
        return String.format(Locale.ROOT, "StaticCache2D[%d, %d, %d, %d]", this.minX, this.minZ, this.minX + this.sizeX, this.minZ + this.sizeZ);
    }
    
    private int getIndex(final int x, final int z) {
        final int i = x - this.minX;
        final int i2 = z - this.minZ;
        return i * this.sizeZ + i2;
    }
    
    @FunctionalInterface
    public interface Initializer<T>
    {
        T get(final int p0, final int p1);
    }
}
