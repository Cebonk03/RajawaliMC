// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.material;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;

public interface Attachable extends Directional
{
    @NotNull
    BlockFace getAttachedFace();
}
