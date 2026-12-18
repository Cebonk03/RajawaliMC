// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datapack;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record DatapackSourceImpl(String name) implements DatapackSource {
    @Override
    public String toString() {
        return this.name;
    }
}
