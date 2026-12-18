// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;

public interface FallingBlock extends Entity
{
    @Deprecated(since = "1.6.2")
    @NotNull
    Material getMaterial();
    
    @NotNull
    BlockData getBlockData();
    
    void setBlockData(@NotNull final BlockData p0);
    
    @NotNull
    BlockState getBlockState();
    
    void setBlockState(@NotNull final BlockState p0);
    
    boolean getDropItem();
    
    void setDropItem(final boolean p0);
    
    boolean getCancelDrop();
    
    void setCancelDrop(final boolean p0);
    
    boolean canHurtEntities();
    
    void setHurtEntities(final boolean p0);
    
    float getDamagePerBlock();
    
    void setDamagePerBlock(final float p0);
    
    int getMaxDamage();
    
    void setMaxDamage(final int p0);
    
    @Deprecated
    default Location getSourceLoc() {
        return this.getOrigin();
    }
    
    boolean doesAutoExpire();
    
    void shouldAutoExpire(final boolean p0);
}
