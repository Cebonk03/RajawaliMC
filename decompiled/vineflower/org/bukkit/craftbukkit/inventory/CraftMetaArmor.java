package org.bukkit.craftbukkit.inventory;

import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimMaterial;
import org.bukkit.craftbukkit.inventory.trim.CraftTrimPattern;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaArmor extends CraftMetaItem implements ArmorMeta {
   static final CraftMetaItem.ItemMetaKeyType<ArmorTrim> TRIM = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.TRIM, "trim");
   static final CraftMetaItem.ItemMetaKey TRIM_MATERIAL = new CraftMetaItem.ItemMetaKey("material");
   static final CraftMetaItem.ItemMetaKey TRIM_PATTERN = new CraftMetaItem.ItemMetaKey("pattern");
   private org.bukkit.inventory.meta.trim.ArmorTrim trim;

   CraftMetaArmor(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaArmor armorMeta) {
         this.trim = armorMeta.trim;
      }
   }

   CraftMetaArmor(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, TRIM).ifPresent(trimCompound -> {
         TrimMaterial trimMaterial = CraftTrimMaterial.minecraftHolderToBukkit(trimCompound.material());
         TrimPattern trimPattern = CraftTrimPattern.minecraftHolderToBukkit(trimCompound.pattern());
         this.trim = new org.bukkit.inventory.meta.trim.ArmorTrim(trimMaterial, trimPattern);
      });
   }

   CraftMetaArmor(Map<String, Object> map) {
      super(map);
      Map<?, ?> trimData = SerializableMeta.getObject(Map.class, map, TRIM.BUKKIT, true);
      if (trimData != null) {
         Object materialKeyString = SerializableMeta.getObject(Object.class, trimData, TRIM_MATERIAL.BUKKIT, true);
         Object patternKeyString = SerializableMeta.getObject(Object.class, trimData, TRIM_PATTERN.BUKKIT, true);
         if (materialKeyString != null && patternKeyString != null) {
            TrimMaterial trimMaterial = CraftTrimMaterial.objectToBukkit(materialKeyString);
            TrimPattern trimPattern = CraftTrimPattern.objectToBukkit(patternKeyString);
            if (trimMaterial != null && trimPattern != null) {
               this.trim = new org.bukkit.inventory.meta.trim.ArmorTrim(trimMaterial, trimPattern);
            }
         }
      }
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (this.hasTrim()) {
         tag.put(
            TRIM,
            new ArmorTrim(CraftTrimMaterial.bukkitToMinecraftHolder(this.trim.getMaterial()), CraftTrimPattern.bukkitToMinecraftHolder(this.trim.getPattern()))
         );
      }
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return meta instanceof CraftMetaArmor other ? Objects.equals(this.trim, other.trim) : true;
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaArmor || this.isArmorEmpty());
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isArmorEmpty();
   }

   private boolean isArmorEmpty() {
      return !this.hasTrim();
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
      if (this.hasTrim()) {
         hash = 61 * hash + this.trim.hashCode();
      }

      return original != hash ? CraftMetaArmor.class.hashCode() ^ hash : hash;
   }

   public CraftMetaArmor clone() {
      CraftMetaArmor meta = (CraftMetaArmor)super.clone();
      meta.trim = this.trim;
      return meta;
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.hasTrim()) {
         Map<String, Object> trimData = new HashMap<>();
         trimData.put(TRIM_MATERIAL.BUKKIT, CraftTrimMaterial.bukkitToObject(this.trim.getMaterial()));
         trimData.put(TRIM_PATTERN.BUKKIT, CraftTrimPattern.bukkitToObject(this.trim.getPattern()));
         builder.put(TRIM.BUKKIT, trimData);
      }

      return builder;
   }

   @Override
   public boolean hasTrim() {
      return this.trim != null;
   }

   @Override
   public void setTrim(org.bukkit.inventory.meta.trim.ArmorTrim trim) {
      this.trim = trim;
   }

   @Override
   public org.bukkit.inventory.meta.trim.ArmorTrim getTrim() {
      return this.trim;
   }
}
