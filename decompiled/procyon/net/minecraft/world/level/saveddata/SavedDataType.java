// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.saveddata;

import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.serialization.Codec;
import java.util.function.Supplier;

record SavedDataType<T extends SavedData>(String id, Supplier<T> constructor, Codec<T> codec, DataFixTypes dataFixType) {
    @Override
    public boolean equals(final Object other) {
        if (other instanceof SavedDataType) {
            final SavedDataType<?> savedDataType = (SavedDataType<?>)other;
            if (this.id.equals(savedDataType.id)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.id.hashCode();
    }
    
    @Override
    public String toString() {
        return "SavedDataType[" + this.id;
    }
}
