// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Fish;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.Warning;

@Deprecated(since = "1.16.5")
@Warning
public class PlayerBucketFishEvent extends PlayerBucketEntityEvent
{
    @ApiStatus.Internal
    public PlayerBucketFishEvent(@NotNull final Player player, @NotNull final Fish fish, @NotNull final ItemStack waterBucket, @NotNull final ItemStack fishBucket, @NotNull final EquipmentSlot hand) {
        super(player, fish, waterBucket, fishBucket, hand);
    }
    
    @NotNull
    @Override
    public Fish getEntity() {
        return (Fish)this.entity;
    }
    
    @Deprecated(since = "1.16.5")
    @NotNull
    public ItemStack getWaterBucket() {
        return this.getOriginalBucket();
    }
    
    @Deprecated(since = "1.16.5")
    @NotNull
    public ItemStack getFishBucket() {
        return this.getEntityBucket();
    }
}
