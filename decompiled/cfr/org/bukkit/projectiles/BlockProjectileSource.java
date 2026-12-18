/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.projectiles;

import org.bukkit.block.Block;
import org.bukkit.projectiles.ProjectileSource;
import org.jetbrains.annotations.NotNull;

public interface BlockProjectileSource
extends ProjectileSource {
    @NotNull
    public Block getBlock();
}

