/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.entity;

import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Bucketable
extends Entity {
    public boolean isFromBucket();

    public void setFromBucket(boolean var1);

    public ItemStack getBaseBucketItem();

    public Sound getPickupSound();
}

