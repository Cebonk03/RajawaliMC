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
import org.bukkit.entity.Sheep;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Evoker;

public class CraftEvoker extends CraftSpellcaster implements Evoker
{
    public CraftEvoker(final CraftServer server, final net.minecraft.world.entity.monster.illager.Evoker entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.monster.illager.Evoker getHandle() {
        return (net.minecraft.world.entity.monster.illager.Evoker)super.entity;
    }
    
    @Override
    public Evoker.Spell getCurrentSpell() {
        return Evoker.Spell.values()[this.getHandle().getCurrentSpell().ordinal()];
    }
    
    @Override
    public void setCurrentSpell(final Evoker.Spell spell) {
        this.getHandle().setIsCastingSpell((spell == null) ? SpellcasterIllager.IllagerSpell.NONE : SpellcasterIllager.IllagerSpell.byId(spell.ordinal()));
    }
    
    @Override
    public Sheep getWololoTarget() {
        final net.minecraft.world.entity.animal.sheep.Sheep sheep = this.getHandle().getWololoTarget();
        return (sheep == null) ? null : ((Sheep)sheep.getBukkitEntity());
    }
    
    @Override
    public void setWololoTarget(final Sheep sheep) {
        this.getHandle().setWololoTarget((sheep == null) ? null : ((CraftSheep)sheep).getHandle());
    }
}
