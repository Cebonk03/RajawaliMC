// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.entity.CraftRangedEntity;
import org.bukkit.entity.Illusioner;

public class CraftIllusioner extends CraftSpellcaster implements Illusioner, CraftRangedEntity<net.minecraft.world.entity.monster.illager.Illusioner>
{
    public CraftIllusioner(final CraftServer server, final net.minecraft.world.entity.monster.illager.Illusioner entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.illager.Illusioner getHandle() {
        return (net.minecraft.world.entity.monster.illager.Illusioner)super.entity;
    }
}
