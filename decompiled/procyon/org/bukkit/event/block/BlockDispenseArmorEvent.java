// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.util.Vector;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;

public class BlockDispenseArmorEvent extends BlockDispenseEvent
{
    private final LivingEntity target;
    
    @ApiStatus.Internal
    public BlockDispenseArmorEvent(@NotNull final Block block, @NotNull final ItemStack dispensed, @NotNull final LivingEntity target) {
        super(block, dispensed, new Vector(0, 0, 0));
        this.target = target;
    }
    
    @NotNull
    public LivingEntity getTargetEntity() {
        return this.target;
    }
}
