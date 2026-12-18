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
import net.minecraft.world.entity.animal.golem.AbstractGolem;
import org.bukkit.craftbukkit.CraftServer;
import io.papermc.paper.entity.PaperShearable;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Snowman;

public class CraftSnowman extends CraftGolem implements Snowman, CraftRangedEntity<SnowGolem>, PaperShearable
{
    public CraftSnowman(final CraftServer server, final SnowGolem entity) {
        super(server, entity);
    }
    
    @Override
    public SnowGolem getHandle() {
        return (SnowGolem)super.entity;
    }
    
    @Override
    public boolean isDerp() {
        return !this.getHandle().hasPumpkin();
    }
    
    @Override
    public void setDerp(final boolean derpMode) {
        this.getHandle().setPumpkin(!derpMode);
    }
}
