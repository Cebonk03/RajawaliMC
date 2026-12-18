// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemDisplayContext;
import com.google.common.base.Preconditions;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.Display;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.ItemDisplay;

public class CraftItemDisplay extends CraftDisplay implements ItemDisplay
{
    public CraftItemDisplay(final CraftServer server, final net.minecraft.world.entity.Display.ItemDisplay entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.Display.ItemDisplay getHandle() {
        return (net.minecraft.world.entity.Display.ItemDisplay)super.entity;
    }
    
    @Override
    public ItemStack getItemStack() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getItemStack());
    }
    
    @Override
    public void setItemStack(final ItemStack item) {
        this.getHandle().setItemStack(CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public ItemDisplayTransform getItemDisplayTransform() {
        return ItemDisplayTransform.values()[this.getHandle().getItemTransform().ordinal()];
    }
    
    @Override
    public void setItemDisplayTransform(final ItemDisplayTransform display) {
        Preconditions.checkArgument(display != null, (Object)"Display cannot be null");
        this.getHandle().setItemTransform(ItemDisplayContext.BY_ID.apply(display.ordinal()));
    }
}
