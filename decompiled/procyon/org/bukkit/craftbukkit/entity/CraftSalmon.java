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
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Salmon;
import io.papermc.paper.entity.PaperSchoolableFish;

public class CraftSalmon extends PaperSchoolableFish implements Salmon
{
    public CraftSalmon(final CraftServer server, final net.minecraft.world.entity.animal.fish.Salmon entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.animal.fish.Salmon getHandle() {
        return (net.minecraft.world.entity.animal.fish.Salmon)super.entity;
    }
    
    @Override
    public Variant getVariant() {
        return Variant.values()[this.getHandle().getVariant().ordinal()];
    }
    
    @Override
    public void setVariant(final Variant variant) {
        Preconditions.checkArgument(variant != null, (Object)"variant cannot be null");
        this.getHandle().setVariant(net.minecraft.world.entity.animal.fish.Salmon.Variant.values()[variant.ordinal()]);
    }
}
