package org.bukkit.craftbukkit.inventory;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.PaperDataComponentType;
import io.papermc.paper.persistence.PaperPersistentDataContainerView;
import io.papermc.paper.persistence.PersistentDataContainerView;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.MinMaxBounds;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.bukkit.Material;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.material.MaterialData;
import org.bukkit.persistence.PersistentDataContainer;
import org.jetbrains.annotations.NotNull;

@DelegateDeserialization(ItemStack.class)
public final class CraftItemStack extends ItemStack {
   private static final VarHandle API_ITEM_STACK_CRAFT_DELEGATE_FIELD;
   public net.minecraft.world.item.ItemStack handle;
   public static final String PDC_CUSTOM_DATA_KEY = "PublicBukkitValues";
   private static final CraftPersistentDataTypeRegistry REGISTRY;
   private final PaperPersistentDataContainerView pdcView;

   private static CraftItemStack getCraftStack(ItemStack bukkit) {
      return bukkit instanceof CraftItemStack craftItemStack ? craftItemStack : (CraftItemStack)API_ITEM_STACK_CRAFT_DELEGATE_FIELD.get((ItemStack)bukkit);
   }

   @Override
   public int hashCode() {
      if (this.handle != null && !this.handle.isEmpty()) {
         int hash = net.minecraft.world.item.ItemStack.hashItemAndComponents(this.handle);
         return hash * 31 + this.handle.getCount();
      } else {
         return net.minecraft.world.item.ItemStack.EMPTY.hashCode();
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (obj instanceof ItemStack bukkit) {
         CraftItemStack craftStack = getCraftStack(bukkit);
         if (this.handle == craftStack.handle) {
            return true;
         } else if (this.handle == null || craftStack.handle == null) {
            return false;
         } else {
            return this.handle.isEmpty() && craftStack.handle.isEmpty() ? true : net.minecraft.world.item.ItemStack.matches(this.handle, craftStack.handle);
         }
      } else {
         return false;
      }
   }

   public static net.minecraft.world.item.ItemStack unwrap(ItemStack bukkit) {
      CraftItemStack craftItemStack = getCraftStack(bukkit);
      return craftItemStack.handle == null ? net.minecraft.world.item.ItemStack.EMPTY : craftItemStack.handle;
   }

   public static net.minecraft.world.item.ItemStack getOrCloneOnMutation(ItemStack old, ItemStack newInstance) {
      return old == newInstance ? unwrap(old) : asNMSCopy(newInstance);
   }

   @Override
   public boolean isEmpty() {
      return this.handle == null || this.handle.isEmpty();
   }

   public static net.minecraft.world.item.ItemStack asNMSCopy(ItemStack original) {
      if (original != null && !original.isEmpty()) {
         CraftItemStack stack = getCraftStack(original);
         return stack.handle == null ? net.minecraft.world.item.ItemStack.EMPTY : stack.handle.copy();
      } else {
         return net.minecraft.world.item.ItemStack.EMPTY;
      }
   }

   public static List<net.minecraft.world.item.ItemStack> asNMSCopy(List<? extends ItemStack> originals) {
      List<net.minecraft.world.item.ItemStack> items = new ArrayList<>(originals.size());

      for (ItemStack original : originals) {
         items.add(asNMSCopy(original));
      }

      return items;
   }

   public static net.minecraft.world.item.ItemStack copyNMSStack(net.minecraft.world.item.ItemStack original, int amount) {
      net.minecraft.world.item.ItemStack stack = original.copy();
      stack.setCount(amount);
      return stack;
   }

   public static ItemStack asBukkitCopy(net.minecraft.world.item.ItemStack original) {
      return asCraftMirror(original.copy());
   }

   public static CraftItemStack asCraftMirror(net.minecraft.world.item.ItemStack original) {
      return new CraftItemStack(original != null && !original.isEmpty() ? original : null);
   }

   public static CraftItemStack asCraftCopy(ItemStack original) {
      return original instanceof CraftItemStack stack ? new CraftItemStack(stack.handle == null ? null : stack.handle.copy()) : new CraftItemStack(original);
   }

   public static CraftItemStack asNewCraftStack(Item item) {
      return asNewCraftStack(item, 1);
   }

   public static CraftItemStack asNewCraftStack(Item item, int amount) {
      return new CraftItemStack(CraftItemType.minecraftToBukkit(item), amount, (short)0, null);
   }

   public static ItemPredicate asCriterionConditionItem(ItemStack original) {
      net.minecraft.world.item.ItemStack nms = asNMSCopy(original);
      DataComponentExactPredicate predicate = DataComponentExactPredicate.allOf(
         PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, nms.getComponentsPatch())
      );
      return new ItemPredicate(
         Optional.of(HolderSet.direct(nms.getItemHolder())), MinMaxBounds.Ints.ANY, new DataComponentMatchers(predicate, Collections.emptyMap())
      );
   }

   private CraftItemStack(net.minecraft.world.item.ItemStack item) {
      this.pdcView = new PaperPersistentDataContainerView(REGISTRY) {
         @Override
         public int getSize() {
            return CraftItemStack.this.getPdcTag().size();
         }

         @Override
         public CompoundTag toTagCompound() {
            return CraftItemStack.this.getPdcTag();
         }

         @Override
         public Tag getTag(String key) {
            return CraftItemStack.this.getPdcTag().get(key);
         }
      };
      this.handle = item;
   }

   private CraftItemStack(ItemStack item) {
      this(item.getType(), item.getAmount(), item.getDurability(), item.hasItemMeta() ? item.getItemMeta() : null);
   }

   private CraftItemStack(Material type, int amount, short durability, ItemMeta itemMeta) {
      this.pdcView = new PaperPersistentDataContainerView(REGISTRY) {
         @Override
         public int getSize() {
            return CraftItemStack.this.getPdcTag().size();
         }

         @Override
         public CompoundTag toTagCompound() {
            return CraftItemStack.this.getPdcTag();
         }

         @Override
         public Tag getTag(String key) {
            return CraftItemStack.this.getPdcTag().get(key);
         }
      };
      this.setType(type);
      this.setAmount(amount);
      this.setDurability(durability);
      this.setItemMeta(itemMeta);
   }

   @Override
   public MaterialData getData() {
      return this.handle != null ? CraftMagicNumbers.getMaterialData(this.handle.getItem()) : super.getData();
   }

   @Override
   public Material getType() {
      return this.handle != null ? CraftItemType.minecraftToBukkit(this.handle.getItem()) : Material.AIR;
   }

   @Override
   public void setType(Material type) {
      if (this.getType() != type) {
         if (type == Material.AIR) {
            this.handle = null;
         } else if (CraftItemType.bukkitToMinecraft(type) == null) {
            this.handle = null;
         } else if (this.handle == null) {
            this.handle = new net.minecraft.world.item.ItemStack(CraftItemType.bukkitToMinecraft(type), 1);
         } else {
            Material oldType = CraftMagicNumbers.getMaterial(this.handle.getItem());
            this.handle.setItem(CraftItemType.bukkitToMinecraft(type));
            if (this.hasItemMeta()) {
               this.adjustTagForItemMeta(oldType);
            }
         }

         this.setData((MaterialData)null);
      }
   }

   @Override
   public int getAmount() {
      return this.handle != null ? this.handle.getCount() : 0;
   }

   @Override
   public void setAmount(int amount) {
      if (this.handle != null) {
         this.handle.setCount(amount);
      }
   }

   @Override
   public void setDurability(short durability) {
      if (this.handle != null) {
         this.handle.setDamageValue(durability);
      }
   }

   @Override
   public short getDurability() {
      return this.handle != null ? (short)this.handle.getDamageValue() : -1;
   }

   @Override
   public int getMaxStackSize() {
      return this.handle == null ? 64 : this.handle.getMaxStackSize();
   }

   @Override
   public int getMaxItemUseDuration(LivingEntity entity) {
      if (this.handle == null) {
         return 0;
      } else if (entity != null || !this.handle.is(Items.CROSSBOW) && !this.handle.is(Items.GOAT_HORN)) {
         return this.handle.getUseDuration(entity != null ? ((CraftLivingEntity)entity).getHandle() : null);
      } else {
         throw new UnsupportedOperationException("This item requires an entity to determine the max use duration");
      }
   }

   @Override
   public void addUnsafeEnchantment(org.bukkit.enchantments.Enchantment enchant, int level) {
      Preconditions.checkArgument(enchant != null, "Enchantment cannot be null");
      if (this.handle != null) {
         EnchantmentHelper.updateEnchantments(this.handle, mutable -> mutable.set(CraftEnchantment.bukkitToMinecraftHolder(enchant), level), true);
      }
   }

   @Override
   public boolean containsEnchantment(org.bukkit.enchantments.Enchantment enchant) {
      return this.getEnchantmentLevel(enchant) > 0;
   }

   @Override
   public int getEnchantmentLevel(org.bukkit.enchantments.Enchantment enchant) {
      Preconditions.checkArgument(enchant != null, "Enchantment cannot be null");
      return this.handle == null ? 0 : EnchantmentHelper.getItemEnchantmentLevel(CraftEnchantment.bukkitToMinecraftHolder(enchant), this.handle);
   }

   @Override
   public int removeEnchantment(org.bukkit.enchantments.Enchantment enchant) {
      Preconditions.checkArgument(enchant != null, "Enchantment cannot be null");
      if (this.handle == null) {
         return 0;
      } else {
         ItemEnchantments itemEnchantments = this.handle.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
         if (itemEnchantments.isEmpty()) {
            return 0;
         } else {
            Holder<Enchantment> removedEnchantment = CraftEnchantment.bukkitToMinecraftHolder(enchant);
            if (itemEnchantments.keySet().contains(removedEnchantment)) {
               int previousLevel = itemEnchantments.getLevel(removedEnchantment);
               ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(itemEnchantments);
               mutable.removeIf(enchantment -> enchantment.equals(removedEnchantment));
               this.handle.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
               return previousLevel;
            } else {
               return 0;
            }
         }
      }
   }

   @Override
   public void removeEnchantments() {
      if (this.handle != null) {
         this.handle.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
      }
   }

   @Override
   public Map<org.bukkit.enchantments.Enchantment, Integer> getEnchantments() {
      io.papermc.paper.datacomponent.item.ItemEnchantments itemEnchantments = this.getData(DataComponentTypes.ENCHANTMENTS);
      return itemEnchantments == null ? Collections.emptyMap() : itemEnchantments.enchantments();
   }

   public CraftItemStack clone() {
      return new CraftItemStack(this.handle != null ? this.handle.copy() : null);
   }

   @Override
   public ItemMeta getItemMeta() {
      return getItemMeta(this.handle);
   }

   @Override
   public ItemMeta getItemMetaIfPresent() {
      if (!hasItemMeta(this.handle)) {
         return null;
      }

      ItemMeta itemMeta = getItemMeta(this.handle);
      return CraftItemFactory.instance().equals(itemMeta, null) ? null : itemMeta;
   }

   public void adjustTagForItemMeta(Material oldType) {
      CraftMetaItem oldMeta = (CraftMetaItem)CraftItemFactory.instance().getItemMeta(oldType);
      ItemMeta newMeta;
      if (oldMeta == null) {
         newMeta = getItemMeta(this.handle);
      } else {
         Set<DataComponentType<?>> extraHandledDcts = new HashSet<>(CraftMetaItem.getTopLevelHandledDcts((Class<? extends CraftMetaItem>)oldMeta.getClass()));
         newMeta = getItemMeta(this.handle, CraftItemType.minecraftToBukkitNew(this.handle.getItem()), extraHandledDcts);
      }

      this.setItemMeta(newMeta);
   }

   public static void applyMetaToItem(final net.minecraft.world.item.ItemStack itemStack, ItemMeta itemMeta) {
      CraftMetaItem.Applicator tag = new CraftMetaItem.Applicator() {
         @Override
         void skullCallback(ResolvableProfile profile) {
            itemStack.set(DataComponents.PROFILE, profile);
         }
      };
      ((CraftMetaItem)itemMeta).applyToItem(tag);
      itemStack.applyComponents(tag.build());
   }

   public static ItemMeta getItemMeta(net.minecraft.world.item.ItemStack item) {
      return getItemMeta(item, null);
   }

   public static ItemMeta getItemMeta(net.minecraft.world.item.ItemStack item, ItemType metaForType) {
      return getItemMeta(item, metaForType, null);
   }

   public static ItemMeta getItemMeta(net.minecraft.world.item.ItemStack item, ItemType metaForType, Set<DataComponentType<?>> extraHandledDcts) {
      if (!hasItemMeta(item)) {
         return CraftItemFactory.instance().getItemMeta(getType(item));
      } else {
         return metaForType != null
            ? ((CraftItemType)metaForType).getItemMeta(item, extraHandledDcts)
            : ((CraftItemType)CraftItemType.minecraftToBukkitNew(item.getItem())).getItemMeta(item, extraHandledDcts);
      }
   }

   static Material getType(net.minecraft.world.item.ItemStack item) {
      return item == null ? Material.AIR : CraftItemType.minecraftToBukkit(item.getItem());
   }

   @Override
   public boolean setItemMeta(ItemMeta itemMeta) {
      return setItemMeta(this.handle, itemMeta);
   }

   public static boolean setItemMeta(final net.minecraft.world.item.ItemStack item, ItemMeta itemMeta) {
      if (item == null) {
         return false;
      }

      if (CraftItemFactory.instance().equals(itemMeta, null)) {
         item.restorePatch(DataComponentPatch.EMPTY);
         return true;
      }

      if (!CraftItemFactory.instance().isApplicable(itemMeta, getType(item))) {
         return false;
      }

      itemMeta = CraftItemFactory.instance().asMetaFor(itemMeta, getType(item));
      if (itemMeta == null) {
         return true;
      }

      if (!((CraftMetaItem)itemMeta).isEmpty()) {
         CraftMetaItem.Applicator tag = new CraftMetaItem.Applicator() {
            @Override
            void skullCallback(ResolvableProfile resolvableProfile) {
               item.set(DataComponents.PROFILE, resolvableProfile);
            }
         };
         ((CraftMetaItem)itemMeta).applyToItem(tag);
         item.restorePatch(DataComponentPatch.EMPTY);
         item.applyComponents(tag.build());
      }

      return true;
   }

   @NotNull
   @Override
   public Component effectiveName() {
      return this.handle == null ? Component.empty() : PaperAdventure.asAdventure(this.handle.getStyledHoverName());
   }

   @Override
   public boolean isSimilar(ItemStack stack) {
      if (stack == null) {
         return false;
      } else if (stack == this) {
         return true;
      } else {
         CraftItemStack that = getCraftStack(stack);
         if (this.handle == that.handle) {
            return true;
         } else {
            return this.handle != null && that.handle != null ? net.minecraft.world.item.ItemStack.isSameItemSameComponents(this.handle, that.handle) : false;
         }
      }
   }

   @Override
   public boolean hasItemMeta() {
      return hasItemMeta(this.handle) && !CraftItemFactory.instance().equals(this.getItemMeta(), null);
   }

   static boolean hasItemMeta(net.minecraft.world.item.ItemStack item) {
      return item != null && !item.getComponentsPatch().isEmpty();
   }

   @Override
   public ItemStack withType(Material type) {
      if (type == Material.AIR) {
         return asCraftMirror(null);
      }

      net.minecraft.world.item.ItemStack copy = new net.minecraft.world.item.ItemStack(CraftItemType.bukkitToMinecraft(type), this.getAmount());
      if (this.handle != null) {
         copy.applyComponents(this.handle.getComponentsPatch());
      }

      CraftItemStack mirrored = asCraftMirror(copy);
      mirrored.setItemMeta(mirrored.getItemMeta());
      return mirrored;
   }

   private CompoundTag getPdcTag() {
      if (this.handle == null) {
         return new CompoundTag();
      }

      CustomData customData = this.handle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
      return customData.getUnsafe().getCompoundOrEmpty("PublicBukkitValues");
   }

   @Override
   public PersistentDataContainerView getPersistentDataContainer() {
      return this.pdcView;
   }

   @Override
   public boolean editPersistentDataContainer(Consumer<PersistentDataContainer> consumer) {
      if (this.handle != null && !this.handle.isEmpty()) {
         CraftPersistentDataContainer container = new CraftPersistentDataContainer(REGISTRY);
         CustomData customData = this.handle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
         CompoundTag pdcTag = customData.getUnsafe().getCompoundOrEmpty("PublicBukkitValues").copy();
         container.putAll(pdcTag);
         consumer.accept(container);
         CompoundTag newPdcTag = container.toTagCompound();
         if (!newPdcTag.isEmpty()) {
            customData = customData.update(tag -> tag.put("PublicBukkitValues", newPdcTag));
         } else if (customData.contains("PublicBukkitValues")) {
            customData = customData.update(tag -> tag.remove("PublicBukkitValues"));
         }

         this.handle.set(DataComponents.CUSTOM_DATA, customData.isEmpty() ? null : customData);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public <T> T getData(io.papermc.paper.datacomponent.DataComponentType.Valued<T> type) {
      return this.isEmpty() ? null : PaperDataComponentType.convertDataComponentValue(this.handle.getComponents(), (PaperDataComponentType.ValuedImpl)type);
   }

   @Override
   public boolean hasData(io.papermc.paper.datacomponent.DataComponentType type) {
      return this.isEmpty() ? false : this.handle.has(PaperDataComponentType.bukkitToMinecraft(type));
   }

   @Override
   public Set<io.papermc.paper.datacomponent.DataComponentType> getDataTypes() {
      return this.isEmpty() ? Collections.emptySet() : PaperDataComponentType.minecraftToBukkit(this.handle.getComponents().keySet());
   }

   @Override
   public <T> void setData(io.papermc.paper.datacomponent.DataComponentType.Valued<T> type, T value) {
      Preconditions.checkArgument(value != null, "value cannot be null");
      if (!this.isEmpty()) {
         this.setDataInternal((PaperDataComponentType.ValuedImpl)type, value);
      }
   }

   @Override
   public void setData(io.papermc.paper.datacomponent.DataComponentType.NonValued type) {
      if (!this.isEmpty()) {
         this.setDataInternal((PaperDataComponentType.NonValuedImpl)type, null);
      }
   }

   private <A, V> void setDataInternal(PaperDataComponentType<A, V> type, A value) {
      this.handle.set(type.getHandle(), type.getAdapter().toVanilla(value, type.getHolder()));
   }

   @Override
   public void unsetData(io.papermc.paper.datacomponent.DataComponentType type) {
      if (!this.isEmpty()) {
         this.handle.remove(PaperDataComponentType.bukkitToMinecraft(type));
      }
   }

   @Override
   public void resetData(io.papermc.paper.datacomponent.DataComponentType type) {
      if (!this.isEmpty()) {
         this.resetData((PaperDataComponentType)type);
      }
   }

   private <M> void resetData(PaperDataComponentType<?, M> type) {
      DataComponentType<M> nms = PaperDataComponentType.bukkitToMinecraft(type);
      M nmsValue = this.handle.getItem().components().get(nms);
      this.handle.set(nms, nmsValue);
   }

   @Override
   public void copyDataFrom(ItemStack source, Predicate<io.papermc.paper.datacomponent.DataComponentType> filter) {
      Preconditions.checkArgument(source != null, "source cannot be null");
      Preconditions.checkArgument(filter != null, "filter cannot be null");
      if (!this.isEmpty() && !source.isEmpty()) {
         Predicate<DataComponentType<?>> nmsFilter = nms -> filter.test(PaperDataComponentType.minecraftToBukkit(nms));
         net.minecraft.world.item.ItemStack sourceNmsStack = getCraftStack(source).handle;
         this.handle.applyComponents(sourceNmsStack.getPrototype().filter(nmsType -> !sourceNmsStack.hasNonDefault(nmsType) && nmsFilter.test(nmsType)));
         DataComponentPatch.SplitResult split = sourceNmsStack.getComponentsPatch().split();
         this.handle.applyComponents(split.added().filter(nmsFilter));
         split.removed().stream().filter(nmsFilter).forEach(this.handle::remove);
      }
   }

   @Override
   public boolean isDataOverridden(io.papermc.paper.datacomponent.DataComponentType type) {
      if (this.isEmpty()) {
         return false;
      }

      DataComponentType<?> nms = PaperDataComponentType.bukkitToMinecraft(type);
      return this.handle.hasNonDefault(nms);
   }

   @Override
   public boolean matchesWithoutData(ItemStack item, Set<io.papermc.paper.datacomponent.DataComponentType> exclude, boolean ignoreCount) {
      CraftItemStack craftStack = getCraftStack(item);
      if (this.handle == craftStack.handle) {
         return true;
      }

      if (this.handle == null || craftStack.handle == null) {
         return false;
      }

      if (this.handle.isEmpty() && craftStack.handle.isEmpty()) {
         return true;
      }

      net.minecraft.world.item.ItemStack left = this.handle;
      net.minecraft.world.item.ItemStack right = craftStack.handle;
      if (!ignoreCount && left.getCount() != right.getCount()) {
         return false;
      }

      if (!left.is(right.getItem())) {
         return false;
      }

      if (exclude.isEmpty()) {
         return left.getComponentsPatch().equals(right.getComponentsPatch());
      }

      Set<DataComponentType<?>> skippingTypes = new HashSet<>(exclude.size());

      for (io.papermc.paper.datacomponent.DataComponentType api : exclude) {
         skippingTypes.add(PaperDataComponentType.bukkitToMinecraft(api));
      }

      return left.getComponentsPatch().forget(skippingTypes::contains).equals(right.getComponentsPatch().forget(skippingTypes::contains));
   }

   static {
      try {
         API_ITEM_STACK_CRAFT_DELEGATE_FIELD = MethodHandles.privateLookupIn(ItemStack.class, MethodHandles.lookup())
            .findVarHandle(ItemStack.class, "craftDelegate", ItemStack.class);
      } catch (IllegalAccessException | NoSuchFieldException exception) {
         throw new RuntimeException(exception);
      }

      REGISTRY = new CraftPersistentDataTypeRegistry();
   }
}
