// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.material.Attachable;

public interface Hanging extends Entity, Attachable
{
    boolean setFacingDirection(@NotNull final BlockFace p0, final boolean p1);
}
