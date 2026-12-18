package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.meta.CrossbowMeta;

@DelegateDeserialization(SerializableMeta.class)
public class CraftMetaCrossbow extends CraftMetaItem implements CrossbowMeta {
   static final CraftMetaItem.ItemMetaKeyType<ChargedProjectiles> CHARGED_PROJECTILES = new CraftMetaItem.ItemMetaKeyType<>(
      DataComponents.CHARGED_PROJECTILES, "charged-projectiles"
   );
   private List<org.bukkit.inventory.ItemStack> chargedProjectiles;

   CraftMetaCrossbow(CraftMetaItem meta) {
      super(meta);
      if (meta instanceof CraftMetaCrossbow crossbow) {
         if (crossbow.hasChargedProjectiles()) {
            this.chargedProjectiles = new ArrayList<>(crossbow.chargedProjectiles);
         }
      }
   }

   CraftMetaCrossbow(DataComponentPatch tag, Set<DataComponentType<?>> extraHandledDcts) {
      super(tag, extraHandledDcts);
      getOrEmpty(tag, CHARGED_PROJECTILES).ifPresent(p -> {
         List<ItemStack> items = p.getItems();
         if (!items.isEmpty()) {
            this.chargedProjectiles = new ArrayList<>(items.size());

            for (ItemStack item : items) {
               this.chargedProjectiles.add(CraftItemStack.asCraftMirror(item));
            }
         }
      });
   }

   CraftMetaCrossbow(Map<String, Object> map) {
      super(map);
      Iterable<?> projectiles = SerializableMeta.getObject(Iterable.class, map, CHARGED_PROJECTILES.BUKKIT, true);
      if (projectiles != null) {
         for (Object stack : projectiles) {
            if (stack instanceof org.bukkit.inventory.ItemStack) {
               this.addChargedProjectile((org.bukkit.inventory.ItemStack)stack);
            }
         }
      }
   }

   @Override
   void applyToItem(CraftMetaItem.Applicator tag) {
      super.applyToItem(tag);
      if (this.hasChargedProjectiles()) {
         List<ItemStack> items = new ArrayList<>(this.chargedProjectiles.size());

         for (org.bukkit.inventory.ItemStack item : this.chargedProjectiles) {
            items.add(CraftItemStack.asNMSCopy(item));
         }

         tag.put(CHARGED_PROJECTILES, ChargedProjectiles.of(items));
      }
   }

   @Override
   boolean isEmpty() {
      return super.isEmpty() && this.isCrossbowEmpty();
   }

   boolean isCrossbowEmpty() {
      return !this.hasChargedProjectiles();
   }

   @Override
   public boolean hasChargedProjectiles() {
      return this.chargedProjectiles != null;
   }

   @Override
   public List<org.bukkit.inventory.ItemStack> getChargedProjectiles() {
      return this.chargedProjectiles == null ? ImmutableList.of() : ImmutableList.copyOf(this.chargedProjectiles);
   }

   @Override
   public void setChargedProjectiles(List<org.bukkit.inventory.ItemStack> projectiles) {
      this.chargedProjectiles = null;
      if (projectiles != null) {
         for (org.bukkit.inventory.ItemStack projectile : projectiles) {
            this.addChargedProjectile(projectile);
         }
      }
   }

   @Override
   public void addChargedProjectile(org.bukkit.inventory.ItemStack item) {
      Preconditions.checkArgument(item != null, "item");
      Preconditions.checkArgument(!item.isEmpty(), "Item cannot be empty");
      if (this.chargedProjectiles == null) {
         this.chargedProjectiles = new ArrayList<>();
      }

      this.chargedProjectiles.add(item);
   }

   @Override
   boolean equalsCommon(CraftMetaItem meta) {
      if (!super.equalsCommon(meta)) {
         return false;
      } else {
         return meta instanceof CraftMetaCrossbow other ? Objects.equals(this.chargedProjectiles, other.chargedProjectiles) : true;
      }
   }

   @Override
   boolean notUncommon(CraftMetaItem meta) {
      return super.notUncommon(meta) && (meta instanceof CraftMetaCrossbow || this.isCrossbowEmpty());
   }

   @Override
   int applyHash() {
      int original;
      int hash = original = super.applyHash();
      if (this.hasChargedProjectiles()) {
         hash = 61 * hash + this.chargedProjectiles.hashCode();
      }

      return original != hash ? CraftMetaCrossbow.class.hashCode() ^ hash : hash;
   }

   public CraftMetaCrossbow clone() {
      return (CraftMetaCrossbow)super.clone();
   }

   @Override
   ImmutableMap.Builder<String, Object> serialize(ImmutableMap.Builder<String, Object> builder) {
      super.serialize(builder);
      if (this.hasChargedProjectiles()) {
         builder.put(CHARGED_PROJECTILES.BUKKIT, this.chargedProjectiles);
      }

      return builder;
   }
}
