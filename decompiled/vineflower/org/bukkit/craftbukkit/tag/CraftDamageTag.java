package org.bukkit.craftbukkit.tag;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import org.bukkit.craftbukkit.damage.CraftDamageType;

public class CraftDamageTag extends CraftTag<DamageType, org.bukkit.damage.DamageType> {
   public CraftDamageTag(Registry<DamageType> registry, TagKey<DamageType> tag) {
      super(registry, tag);
   }

   public boolean isTagged(org.bukkit.damage.DamageType type) {
      return CraftDamageType.bukkitToMinecraftHolder(type).is(super.tag);
   }

   @Override
   public Set<org.bukkit.damage.DamageType> getValues() {
      return this.getHandle().stream().map(CraftDamageType::minecraftHolderToBukkit).collect(Collectors.toUnmodifiableSet());
   }
}
