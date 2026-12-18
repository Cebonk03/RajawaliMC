// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.util;

import org.jetbrains.annotations.NotNull;
import java.util.Collection;

public interface VoxelShape
{
    @NotNull
    Collection<BoundingBox> getBoundingBoxes();
    
    boolean overlaps(@NotNull final BoundingBox p0);
}
