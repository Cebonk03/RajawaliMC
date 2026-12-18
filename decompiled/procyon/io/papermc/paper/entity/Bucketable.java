// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import org.bukkit.Sound;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Entity;

@NullMarked
public interface Bucketable extends Entity
{
    boolean isFromBucket();
    
    void setFromBucket(final boolean p0);
    
    ItemStack getBaseBucketItem();
    
    Sound getPickupSound();
}
