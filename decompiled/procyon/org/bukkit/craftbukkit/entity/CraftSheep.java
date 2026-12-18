// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.AgeableMob;
import org.bukkit.DyeColor;
import net.minecraft.world.entity.animal.Animal;
import org.bukkit.craftbukkit.CraftServer;
import io.papermc.paper.entity.PaperShearable;
import org.bukkit.entity.Sheep;

public class CraftSheep extends CraftAnimals implements Sheep, PaperShearable
{
    public CraftSheep(final CraftServer server, final net.minecraft.world.entity.animal.sheep.Sheep entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.sheep.Sheep getHandle() {
        return (net.minecraft.world.entity.animal.sheep.Sheep)super.entity;
    }
    
    @Override
    public DyeColor getColor() {
        return DyeColor.getByWoolData((byte)this.getHandle().getColor().getId());
    }
    
    @Override
    public void setColor(final DyeColor color) {
        this.getHandle().setColor(net.minecraft.world.item.DyeColor.byId(color.getWoolData()));
    }
    
    @Override
    public boolean isSheared() {
        return this.getHandle().isSheared();
    }
    
    @Override
    public void setSheared(final boolean flag) {
        this.getHandle().setSheared(flag);
    }
}
