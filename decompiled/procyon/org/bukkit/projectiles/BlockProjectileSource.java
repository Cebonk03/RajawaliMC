// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.projectiles;

import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;

public interface BlockProjectileSource extends ProjectileSource
{
    @NotNull
    Block getBlock();
}
