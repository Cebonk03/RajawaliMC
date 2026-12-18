// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;

public interface WorldGenLevel extends ServerLevelAccessor
{
    long getSeed();
    
    default boolean ensureCanWrite(final BlockPos pos) {
        return true;
    }
    
    default void setCurrentlyGenerating(final Supplier<String> currentlyGenerating) {
    }
}
