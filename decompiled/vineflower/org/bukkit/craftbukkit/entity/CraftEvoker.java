package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Evoker;
import org.bukkit.entity.Sheep;

public class CraftEvoker extends CraftSpellcaster implements Evoker {
   public CraftEvoker(CraftServer server, net.minecraft.world.entity.monster.illager.Evoker entity) {
      super(server, entity);
   }

   public net.minecraft.world.entity.monster.illager.Evoker getHandle() {
      return (net.minecraft.world.entity.monster.illager.Evoker)super.entity;
   }

   @Override
   public Evoker.Spell getCurrentSpell() {
      return Evoker.Spell.values()[this.getHandle().getCurrentSpell().ordinal()];
   }

   @Override
   public void setCurrentSpell(Evoker.Spell spell) {
      this.getHandle().setIsCastingSpell(spell == null ? SpellcasterIllager.IllagerSpell.NONE : SpellcasterIllager.IllagerSpell.byId(spell.ordinal()));
   }

   @Override
   public Sheep getWololoTarget() {
      net.minecraft.world.entity.animal.sheep.Sheep sheep = this.getHandle().getWololoTarget();
      return sheep == null ? null : (Sheep)sheep.getBukkitEntity();
   }

   @Override
   public void setWololoTarget(Sheep sheep) {
      this.getHandle().setWololoTarget(sheep == null ? null : ((CraftSheep)sheep).getHandle());
   }
}
