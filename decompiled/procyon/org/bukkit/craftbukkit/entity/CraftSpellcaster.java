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
import com.google.common.base.Preconditions;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Spellcaster;

public class CraftSpellcaster extends CraftIllager implements Spellcaster
{
    public CraftSpellcaster(final CraftServer server, final SpellcasterIllager entity) {
        super(server, entity);
    }
    
    @Override
    public SpellcasterIllager getHandle() {
        return (SpellcasterIllager)super.entity;
    }
    
    @Override
    public Spell getSpell() {
        return toBukkitSpell(this.getHandle().getCurrentSpell());
    }
    
    @Override
    public void setSpell(final Spell spell) {
        Preconditions.checkArgument(spell != null, (Object)"Use Spell.NONE");
        this.getHandle().setIsCastingSpell(toNMSSpell(spell));
    }
    
    public static Spell toBukkitSpell(final SpellcasterIllager.IllagerSpell spell) {
        return Spell.valueOf(spell.name());
    }
    
    public static SpellcasterIllager.IllagerSpell toNMSSpell(final Spell spell) {
        return SpellcasterIllager.IllagerSpell.byId(spell.ordinal());
    }
}
