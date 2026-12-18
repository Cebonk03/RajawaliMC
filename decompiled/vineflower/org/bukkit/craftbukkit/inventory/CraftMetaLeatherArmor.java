package org.bukkit.craftbukkit.inventory;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.DyedItemColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.ColorableArmorMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

@DelegateDeserialization(SerializableMeta.class)
class CraftMetaLeatherArmor extends CraftMetaItem implements LeatherArmorMeta {
   static final CraftMetaItem.ItemMetaKeyType<DyedItemColor> COLOR = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.DYED_COLOR, "color");
   private Integer color;

   CraftMetaLeatherArmor(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaLeatherArmor leatherMeta) {
         this.color = leatherMeta.color;
      }
   }

   CraftMetaLeatherArmor(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, COLOR).ifPresent(dyedItemColor -> this.color = dyedItemColor.rgb());
   }

   CraftMetaLeatherArmor(Map<String, Object> map) {
      super(map);
      readColor(this, map);
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (this.hasColor()) {
         tag.put(COLOR, new DyedItemColor(this.color));
      }
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isLeatherArmorEmpty();
   }

   boolean isLeatherArmorEmpty() {
      return !this.hasColor();
   }

   @Override
   boolean applicableTo(Material type) {
      return !type.isItem()
         ? false
         : type.asItemType().getItemMetaClass() == LeatherArmorMeta.class || type.asItemType().getItemMetaClass() == ColorableArmorMeta.class;
   }

   public CraftMetaLeatherArmor clone() {
      return (CraftMetaLeatherArmor)super.clone();
   }

   @Override
   public Color getColor() {
      return this.color == null ? CraftItemFactory.DEFAULT_LEATHER_COLOR : Color.fromRGB(this.color & 16777215);
   }

   @Override
   public void setColor(Color color) {
      this.color = color == null ? null : color.asRGB();
   }

   boolean hasColor() {
      return this.color != null;
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      serialize(this, builder);
      return builder;
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return meta instanceof CraftMetaLeatherArmor other ? Objects.equals(this.color, other.color) : true;
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaLeatherArmor || this.isLeatherArmorEmpty());
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
      if (this.hasColor()) {
         hash ^= this.color.hashCode();
      }

      return original != hash ? CraftMetaLeatherArmor.class.hashCode() ^ hash : hash;
   }

   static void readColor(LeatherArmorMeta meta, Map<String, Object> map) {
      meta.setColor(SerializableMeta.getObject(Color.class, map, COLOR.BUKKIT, true));
   }

   static boolean hasColor(LeatherArmorMeta meta) {
      return !CraftItemFactory.DEFAULT_LEATHER_COLOR.equals(meta.getColor());
   }

   static void serialize(LeatherArmorMeta meta, ImmutableMap.Builder<String, Object> builder) {
      if (hasColor(meta)) {
         builder.put(COLOR.BUKKIT, meta.getColor());
      }
   }

   @Override
   public boolean isDyed() {
      return this.hasColor();
   }
}
