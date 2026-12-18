// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

public interface PaperBucketable extends Bucketable
{
    net.minecraft.world.entity.animal.Bucketable getHandle();
    
    default boolean isFromBucket() {
        return this.getHandle().fromBucket();
    }
    
    default void setFromBucket(final boolean fromBucket) {
        this.getHandle().setFromBucket(fromBucket);
    }
    
    default ItemStack getBaseBucketItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getBucketItemStack());
    }
    
    default Sound getPickupSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getPickupSound());
    }
}
