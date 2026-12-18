// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import com.google.common.base.Preconditions;
import net.minecraft.Optionull;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.EnderSignal;

public class CraftEnderSignal extends CraftEntity implements EnderSignal
{
    public CraftEnderSignal(final CraftServer server, final EyeOfEnder entity) {
        super(server, entity);
    }
    
    @Override
    public EyeOfEnder getHandle() {
        return (EyeOfEnder)super.entity;
    }
    
    @Override
    public Location getTargetLocation() {
        return Optionull.map(this.getHandle().target, target -> CraftLocation.toBukkit(target, this.getWorld(), this.getHandle().getYRot(), this.getHandle().getXRot()));
    }
    
    @Override
    public void setTargetLocation(final Location location) {
        this.setTargetLocation(location, true);
    }
    
    @Override
    public void setTargetLocation(final Location location, final boolean update) {
        Preconditions.checkArgument(this.getWorld().equals(location.getWorld()), (Object)"Cannot target EnderSignal across worlds");
        this.getHandle().signalTo(CraftLocation.toVec3(location), update);
    }
    
    @Override
    public boolean getDropItem() {
        return this.getHandle().surviveAfterDeath;
    }
    
    @Override
    public void setDropItem(final boolean shouldDropItem) {
        this.getHandle().surviveAfterDeath = shouldDropItem;
    }
    
    @Override
    public ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getItem());
    }
    
    @Override
    public void setItem(final ItemStack item) {
        this.getHandle().setItem((item != null) ? CraftItemStack.asNMSCopy(item) : Items.ENDER_EYE.getDefaultInstance());
    }
    
    @Override
    public int getDespawnTimer() {
        return this.getHandle().life;
    }
    
    @Override
    public void setDespawnTimer(final int time) {
        this.getHandle().life = time;
    }
}
