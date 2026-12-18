package org.bukkit.craftbukkit.attribute;

import com.google.common.base.Preconditions;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.util.OldEnumHolderable;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;

public class CraftAttribute extends OldEnumHolderable<org.bukkit.attribute.Attribute, Attribute> implements org.bukkit.attribute.Attribute {
   private static int count = 0;

   public static org.bukkit.attribute.Attribute minecraftHolderToBukkit(Holder<Attribute> minecraft) {
      return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.ATTRIBUTE);
   }

   public static org.bukkit.attribute.Attribute stringToBukkit(String string) {
      Preconditions.checkArgument(string != null);
      string = FieldRename.convertAttributeName(ApiVersion.CURRENT, string);
      string = string.toLowerCase(Locale.ROOT);
      NamespacedKey key = NamespacedKey.fromString(string);
      return key == null ? null : CraftRegistry.get(RegistryKey.ATTRIBUTE, key, ApiVersion.CURRENT);
   }

   public static Holder<Attribute> bukkitToMinecraftHolder(org.bukkit.attribute.Attribute bukkit) {
      return CraftRegistry.bukkitToMinecraftHolder(bukkit);
   }

   public static String bukkitToString(org.bukkit.attribute.Attribute bukkit) {
      Preconditions.checkArgument(bukkit != null);
      return bukkit.getKey().toString();
   }

   public CraftAttribute(Holder<Attribute> holder) {
      super(holder, count++);
   }

   @Override
   public org.bukkit.attribute.Attribute.Sentiment getSentiment() {
      return org.bukkit.attribute.Attribute.Sentiment.valueOf(this.getHandle().sentiment.name());
   }

   @Override
   public String getTranslationKey() {
      return this.getHandle().getDescriptionId();
   }

   @Override
   public String translationKey() {
      return this.getHandle().getDescriptionId();
   }
}
