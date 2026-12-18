// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import net.minecraft.world.entity.Display;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.BlockDisplay;

public class CraftBlockDisplay extends CraftDisplay implements BlockDisplay
{
    public CraftBlockDisplay(final CraftServer server, final net.minecraft.world.entity.Display.BlockDisplay entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.Display.BlockDisplay getHandle() {
        return (net.minecraft.world.entity.Display.BlockDisplay)super.entity;
    }
    
    @Override
    public BlockData getBlock() {
        return CraftBlockData.fromData(this.getHandle().getBlockState());
    }
    
    @Override
    public void setBlock(final BlockData block) {
        Preconditions.checkArgument(block != null, (Object)"Block cannot be null");
        this.getHandle().setBlockState(((CraftBlockData)block).getState());
    }
}
