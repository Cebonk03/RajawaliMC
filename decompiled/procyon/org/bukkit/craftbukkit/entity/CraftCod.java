// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Cod;
import io.papermc.paper.entity.PaperSchoolableFish;

public class CraftCod extends PaperSchoolableFish implements Cod
{
    public CraftCod(final CraftServer server, final net.minecraft.world.entity.animal.fish.Cod entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.fish.Cod getHandle() {
        return (net.minecraft.world.entity.animal.fish.Cod)super.entity;
    }
}
