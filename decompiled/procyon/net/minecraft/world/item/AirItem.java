// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

public class AirItem extends Item
{
    public AirItem(final Block block, final Properties properties) {
        super(properties);
    }
    
    @Override
    public Component getName(final ItemStack stack) {
        return this.getName();
    }
}
