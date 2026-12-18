// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.entity.animal.Bucketable;
import org.jetbrains.annotations.NotNull;
import net.minecraft.world.entity.animal.fish.AbstractFish;
import net.minecraft.world.entity.animal.fish.AbstractSchoolingFish;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.entity.CraftFish;

public class PaperSchoolableFish extends CraftFish implements SchoolableFish
{
    public PaperSchoolableFish(final CraftServer server, final AbstractSchoolingFish entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractSchoolingFish getHandle() {
        return (AbstractSchoolingFish)super.entity;
    }
    
    @Override
    public void startFollowing(@NotNull final SchoolableFish fish) {
        if (this.getHandle().isFollower()) {
            this.stopFollowing();
        }
        this.getHandle().startFollowing(((PaperSchoolableFish)fish).getHandle());
    }
    
    @Override
    public void stopFollowing() {
        this.getHandle().stopFollowing();
    }
    
    @Override
    public int getSchoolSize() {
        return this.getHandle().schoolSize;
    }
    
    @Override
    public int getMaxSchoolSize() {
        return this.getHandle().getMaxSchoolSize();
    }
    
    @Override
    public SchoolableFish getSchoolLeader() {
        final AbstractSchoolingFish leader = this.getHandle().leader;
        if (leader == null) {
            return null;
        }
        return (SchoolableFish)leader.getBukkitEntity();
    }
}
