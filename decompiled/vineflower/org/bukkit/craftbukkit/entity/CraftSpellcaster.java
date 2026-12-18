package org.bukkit.craftbukkit.entity;

import com.google.common.base.Preconditions;
import net.minecraft.world.entity.monster.illager.SpellcasterIllager;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Spellcaster;

public class CraftSpellcaster extends CraftIllager implements Spellcaster {
   public CraftSpellcaster(CraftServer server, SpellcasterIllager entity) {
      super(server, entity);
   }

   public SpellcasterIllager getHandle() {
      return (SpellcasterIllager)super.entity;
   }

   @Override
   public Spellcaster.Spell getSpell() {
      return toBukkitSpell(this.getHandle().getCurrentSpell());
   }

   @Override
   public void setSpell(Spellcaster.Spell spell) {
      Preconditions.checkArgument(spell != null, "Use Spell.NONE");
      this.getHandle().setIsCastingSpell(toNMSSpell(spell));
   }

   public static Spellcaster.Spell toBukkitSpell(SpellcasterIllager.IllagerSpell spell) {
      return Spellcaster.Spell.valueOf(spell.name());
   }

   public static SpellcasterIllager.IllagerSpell toNMSSpell(Spellcaster.Spell spell) {
      return SpellcasterIllager.IllagerSpell.byId(spell.ordinal());
   }
}
