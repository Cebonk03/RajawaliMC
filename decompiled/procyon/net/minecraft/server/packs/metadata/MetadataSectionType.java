// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.packs.metadata;

import java.util.Optional;
import com.mojang.serialization.Codec;

record MetadataSectionType<T>(String name, Codec<T> codec) {
    public WithValue<T> withValue(final T value) {
        return new WithValue<T>(this, value);
    }
    
    record WithValue<T>(MetadataSectionType<T> type, T value) {
        public <U> Optional<U> unwrapToType(final MetadataSectionType<U> type) {
            return (Optional<U>)((type == this.type) ? Optional.of(this.value) : Optional.empty());
        }
    }
}
