/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import io.papermc.paper.entity.Bucketable;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.CraftSound;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

public interface PaperBucketable
extends Bucketable {
    public net.minecraft.world.entity.animal.Bucketable getHandle();

    @Override
    default public boolean isFromBucket() {
        return this.getHandle().fromBucket();
    }

    @Override
    default public void setFromBucket(boolean fromBucket) {
        this.getHandle().setFromBucket(fromBucket);
    }

    @Override
    default public ItemStack getBaseBucketItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getBucketItemStack());
    }

    @Override
    default public Sound getPickupSound() {
        return CraftSound.minecraftToBukkit(this.getHandle().getPickupSound());
    }
}

