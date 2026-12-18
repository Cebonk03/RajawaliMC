package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.BundleMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaBundle extends CraftMetaItem implements BundleMeta {
   static final CraftMetaItem.ItemMetaKeyType<BundleContents> ITEMS = new CraftMetaItem.ItemMetaKeyType<>(DataComponents.BUNDLE_CONTENTS, "items");
   private List<org.bukkit.inventory.ItemStack> items;

   CraftMetaBundle(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaBundle bundleMeta) {
         if (bundleMeta.hasItems()) {
            this.items = new ArrayList<>(bundleMeta.items);
         }
      }
   }

   CraftMetaBundle(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, ITEMS).ifPresent(bundle -> bundle.items().forEach(item -> {
         org.bukkit.inventory.ItemStack itemStack = CraftItemStack.asCraftMirror(item);
         if (!itemStack.isEmpty()) {
            this.addItem(itemStack);
         }
      }));
   }

   CraftMetaBundle(Map<String, Object> map) {
      super(map);
      Iterable<?> items = SerializableMeta.getObject(Iterable.class, map, ITEMS.BUKKIT, true);
      if (items != null) {
         for (Object stack : items) {
            if (stack instanceof org.bukkit.inventory.ItemStack itemStack && !itemStack.isEmpty()) {
               this.addItem(itemStack);
            }
         }
      }
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (this.hasItems()) {
         List<ItemStack> list = new ArrayList<>();

         for (org.bukkit.inventory.ItemStack item : this.items) {
            list.add(CraftItemStack.asNMSCopy(item));
         }

         tag.put(ITEMS, new BundleContents(list));
      }
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isBundleEmpty();
   }

   boolean isBundleEmpty() {
      return !this.hasItems();
   }

   @Override
   public boolean hasItems() {
      return this.items != null && !this.items.isEmpty();
   }

   @Override
   public List<org.bukkit.inventory.ItemStack> getItems() {
      return this.items == null ? ImmutableList.of() : ImmutableList.copyOf(this.items);
   }

   @Override
   public void setItems(List<org.bukkit.inventory.ItemStack> items) {
      this.items = null;
      if (items != null) {
         for (org.bukkit.inventory.ItemStack i : items) {
            this.addItem(i);
         }
      }
   }

   @Override
   public void addItem(org.bukkit.inventory.ItemStack item) {
      Preconditions.checkArgument(item != null && !item.isEmpty(), "item is null or empty");
      if (this.items == null) {
         this.items = new ArrayList<>();
      }

      this.items.add(item);
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else if (!(meta instanceof CraftMetaBundle other)) {
         return true;
      } else {
         return this.hasItems() ? other.hasItems() && this.items.equals(other.items) : !other.hasItems();
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaBundle || this.isBundleEmpty());
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
      if (this.hasItems()) {
         hash = 61 * hash + this.items.hashCode();
      }

      return original != hash ? CraftMetaBundle.class.hashCode() ^ hash : hash;
   }

   public CraftMetaBundle clone() {
      return (CraftMetaBundle)super.clone();
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.hasItems()) {
         builder.put(ITEMS.BUKKIT, this.items);
      }

      return builder;
   }
}
