package io.papermc.paper.attribute;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.craftbukkit.attribute.CraftAttribute;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class UnmodifiableAttributeMap implements Attributable {
   private final AttributeSupplier handle;

   public UnmodifiableAttributeMap(@NotNull AttributeSupplier handle) {
      this.handle = handle;
   }

   @Nullable
   @Override
   public AttributeInstance getAttribute(@NotNull Attribute attribute) {
      Holder<Attribute> nmsAttribute = CraftAttribute.bukkitToMinecraftHolder(attribute);
      return !this.handle.hasAttribute(nmsAttribute) ? null : new UnmodifiableAttributeInstance(this.handle.getAttributeInstance(nmsAttribute), attribute);
   }

   @Override
   public void registerAttribute(@NotNull Attribute attribute) {
      throw new UnsupportedOperationException("Cannot register new attributes here");
   }
}
