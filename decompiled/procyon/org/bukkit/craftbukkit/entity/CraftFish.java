// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import org.bukkit.craftbukkit.CraftServer;
import io.papermc.paper.entity.PaperBucketable;
import org.bukkit.entity.Fish;

public class CraftFish extends CraftWaterMob implements Fish, PaperBucketable
{
    public CraftFish(final CraftServer server, final AbstractFish entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractFish getHandle() {
        return (AbstractFish)super.entity;
    }
}
