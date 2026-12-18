// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import java.lang.invoke.MethodHandles;
import java.util.stream.Stream;
import java.util.Objects;
import java.util.function.Predicate;
import io.papermc.paper.datacomponent.PaperDataComponentType;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataContainer;
import org.bukkit.persistence.PersistentDataContainer;
import java.util.function.Consumer;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import net.minecraft.core.component.DataComponentPatch;
import org.bukkit.inventory.ItemType;
import net.minecraft.world.item.component.ResolvableProfile;
import java.util.Set;
import java.util.Collection;
import java.util.HashSet;
import io.papermc.paper.datacomponent.DataComponentTypes;
import java.util.Map;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.bukkit.craftbukkit.enchantments.CraftEnchantment;
import com.google.common.base.Preconditions;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import net.minecraft.world.item.Items;
import org.bukkit.entity.LivingEntity;
import net.minecraft.world.level.ItemLike;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;
import org.bukkit.Material;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.advancements.criterion.DataComponentMatchers;
import java.util.Collections;
import net.minecraft.advancements.criterion.MinMaxBounds;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.advancements.criterion.ItemPredicate;
import org.bukkit.inventory.meta.ItemMeta;
import net.minecraft.world.item.Item;
import java.util.Iterator;
import java.util.ArrayList;
import java.util.List;
import io.papermc.paper.persistence.PaperPersistentDataContainerView;
import org.bukkit.craftbukkit.persistence.CraftPersistentDataTypeRegistry;
import java.lang.invoke.VarHandle;
import org.bukkit.configuration.serialization.DelegateDeserialization;
import org.bukkit.inventory.ItemStack;

@DelegateDeserialization(ItemStack.class)
public final class CraftItemStack extends ItemStack
{
    private static final VarHandle API_ITEM_STACK_CRAFT_DELEGATE_FIELD;
    public net.minecraft.world.item.ItemStack handle;
    public static final String PDC_CUSTOM_DATA_KEY = "PublicBukkitValues";
    private static final CraftPersistentDataTypeRegistry REGISTRY;
    private final PaperPersistentDataContainerView pdcView;
    
    private static CraftItemStack getCraftStack(final ItemStack bukkit) {
        if (bukkit instanceof final CraftItemStack craftItemStack) {
            return craftItemStack;
        }
        return CraftItemStack.API_ITEM_STACK_CRAFT_DELEGATE_FIELD.get(bukkit);
    }
    
    @Override
    public int hashCode() {
        if (this.handle == null || this.handle.isEmpty()) {
            return net.minecraft.world.item.ItemStack.EMPTY.hashCode();
        }
        int hash = net.minecraft.world.item.ItemStack.hashItemAndComponents(this.handle);
        hash = hash * 31 + this.handle.getCount();
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj instanceof final ItemStack bukkit) {
            final CraftItemStack craftStack = getCraftStack(bukkit);
            return this.handle == craftStack.handle || (this.handle != null && craftStack.handle != null && ((this.handle.isEmpty() && craftStack.handle.isEmpty()) || net.minecraft.world.item.ItemStack.matches(this.handle, craftStack.handle)));
        }
        return false;
    }
    
    public static net.minecraft.world.item.ItemStack unwrap(final ItemStack bukkit) {
        final CraftItemStack craftItemStack = getCraftStack(bukkit);
        return (craftItemStack.handle == null) ? net.minecraft.world.item.ItemStack.EMPTY : craftItemStack.handle;
    }
    
    public static net.minecraft.world.item.ItemStack getOrCloneOnMutation(final ItemStack old, final ItemStack newInstance) {
        return (old == newInstance) ? unwrap(old) : asNMSCopy(newInstance);
    }
    
    @Override
    public boolean isEmpty() {
        return this.handle == null || this.handle.isEmpty();
    }
    
    public static net.minecraft.world.item.ItemStack asNMSCopy(final ItemStack original) {
        if (original == null || original.isEmpty()) {
            return net.minecraft.world.item.ItemStack.EMPTY;
        }
        final CraftItemStack stack = getCraftStack(original);
        return (stack.handle == null) ? net.minecraft.world.item.ItemStack.EMPTY : stack.handle.copy();
    }
    
    public static List<net.minecraft.world.item.ItemStack> asNMSCopy(final List<? extends ItemStack> originals) {
        final List<net.minecraft.world.item.ItemStack> items = new ArrayList<net.minecraft.world.item.ItemStack>(originals.size());
        for (final ItemStack original : originals) {
            items.add(asNMSCopy(original));
        }
        return items;
    }
    
    public static net.minecraft.world.item.ItemStack copyNMSStack(final net.minecraft.world.item.ItemStack original, final int amount) {
        final net.minecraft.world.item.ItemStack stack = original.copy();
        stack.setCount(amount);
        return stack;
    }
    
    public static ItemStack asBukkitCopy(final net.minecraft.world.item.ItemStack original) {
        return asCraftMirror(original.copy());
    }
    
    public static CraftItemStack asCraftMirror(final net.minecraft.world.item.ItemStack original) {
        return new CraftItemStack((original == null || original.isEmpty()) ? null : original);
    }
    
    public static CraftItemStack asCraftCopy(final ItemStack original) {
        if (original instanceof final CraftItemStack stack) {
            return new CraftItemStack((stack.handle == null) ? null : stack.handle.copy());
        }
        return new CraftItemStack(original);
    }
    
    public static CraftItemStack asNewCraftStack(final Item item) {
        return asNewCraftStack(item, 1);
    }
    
    public static CraftItemStack asNewCraftStack(final Item item, final int amount) {
        return new CraftItemStack(CraftItemType.minecraftToBukkit(item), amount, (short)0, (ItemMeta)null);
    }
    
    public static ItemPredicate asCriterionConditionItem(final ItemStack original) {
        final net.minecraft.world.item.ItemStack nms = asNMSCopy(original);
        final DataComponentExactPredicate predicate = DataComponentExactPredicate.allOf(PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, nms.getComponentsPatch()));
        return new ItemPredicate((Optional<HolderSet<Item>>)Optional.of(HolderSet.direct(nms.getItemHolder())), MinMaxBounds.Ints.ANY, new DataComponentMatchers(predicate, Collections.emptyMap()));
    }
    
    private CraftItemStack(final net.minecraft.world.item.ItemStack item) {
        this.pdcView = new PaperPersistentDataContainerView(CraftItemStack.REGISTRY) {
            @Override
            public int getSize() {
                return CraftItemStack.this.getPdcTag().size();
            }
            
            @Override
            public CompoundTag toTagCompound() {
                return CraftItemStack.this.getPdcTag();
            }
            
            @Override
            public Tag getTag(final String key) {
                return CraftItemStack.this.getPdcTag().get(key);
            }
        };
        this.handle = item;
    }
    
    private CraftItemStack(final ItemStack item) {
        this(item.getType(), item.getAmount(), item.getDurability(), item.hasItemMeta() ? item.getItemMeta() : null);
    }
    
    private CraftItemStack(final Material type, final int amount, final short durability, final ItemMeta itemMeta) {
        this.pdcView = new PaperPersistentDataContainerView(CraftItemStack.REGISTRY) {
            @Override
            public int getSize() {
                return CraftItemStack.this.getPdcTag().size();
            }
            
            @Override
            public CompoundTag toTagCompound() {
                return CraftItemStack.this.getPdcTag();
            }
            
            @Override
            public Tag getTag(final String key) {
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
        return (this.handle != null) ? CraftMagicNumbers.getMaterialData(this.handle.getItem()) : super.getData();
    }
    
    @Override
    public Material getType() {
        return (this.handle != null) ? CraftItemType.minecraftToBukkit(this.handle.getItem()) : Material.AIR;
    }
    
    @Override
    public void setType(final Material type) {
        if (this.getType() == type) {
            return;
        }
        if (type == Material.AIR) {
            this.handle = null;
        }
        else if (CraftItemType.bukkitToMinecraft(type) == null) {
            this.handle = null;
        }
        else if (this.handle == null) {
            this.handle = new net.minecraft.world.item.ItemStack(CraftItemType.bukkitToMinecraft(type), 1);
        }
        else {
            final Material oldType = CraftMagicNumbers.getMaterial(this.handle.getItem());
            this.handle.setItem(CraftItemType.bukkitToMinecraft(type));
            if (this.hasItemMeta()) {
                this.adjustTagForItemMeta(oldType);
            }
        }
        this.setData((MaterialData)null);
    }
    
    @Override
    public int getAmount() {
        return (this.handle != null) ? this.handle.getCount() : 0;
    }
    
    @Override
    public void setAmount(final int amount) {
        if (this.handle == null) {
            return;
        }
        this.handle.setCount(amount);
    }
    
    @Override
    public void setDurability(final short durability) {
        if (this.handle != null) {
            this.handle.setDamageValue(durability);
        }
    }
    
    @Override
    public short getDurability() {
        if (this.handle != null) {
            return (short)this.handle.getDamageValue();
        }
        return -1;
    }
    
    @Override
    public int getMaxStackSize() {
        return (this.handle == null) ? 64 : this.handle.getMaxStackSize();
    }
    
    @Override
    public int getMaxItemUseDuration(final LivingEntity entity) {
        if (this.handle == null) {
            return 0;
        }
        if (entity == null && (this.handle.is(Items.CROSSBOW) || this.handle.is(Items.GOAT_HORN))) {
            throw new UnsupportedOperationException("This item requires an entity to determine the max use duration");
        }
        return this.handle.getUseDuration((entity != null) ? ((CraftLivingEntity)entity).getHandle() : null);
    }
    
    @Override
    public void addUnsafeEnchantment(final Enchantment enchant, final int level) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        if (this.handle == null) {
            return;
        }
        EnchantmentHelper.updateEnchantments(this.handle, mutable -> mutable.set(CraftEnchantment.bukkitToMinecraftHolder(enchant), level), true);
    }
    
    @Override
    public boolean containsEnchantment(final Enchantment enchant) {
        return this.getEnchantmentLevel(enchant) > 0;
    }
    
    @Override
    public int getEnchantmentLevel(final Enchantment enchant) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        if (this.handle == null) {
            return 0;
        }
        return EnchantmentHelper.getItemEnchantmentLevel(CraftEnchantment.bukkitToMinecraftHolder(enchant), this.handle);
    }
    
    @Override
    public int removeEnchantment(final Enchantment enchant) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        if (this.handle == null) {
            return 0;
        }
        final ItemEnchantments itemEnchantments = this.handle.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (itemEnchantments.isEmpty()) {
            return 0;
        }
        final Holder<net.minecraft.world.item.enchantment.Enchantment> removedEnchantment = CraftEnchantment.bukkitToMinecraftHolder(enchant);
        if (itemEnchantments.keySet().contains(removedEnchantment)) {
            final int previousLevel = itemEnchantments.getLevel(removedEnchantment);
            final ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(itemEnchantments);
            mutable.removeIf(enchantment -> enchantment.equals(removedEnchantment));
            this.handle.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
            return previousLevel;
        }
        return 0;
    }
    
    @Override
    public void removeEnchantments() {
        if (this.handle != null) {
            this.handle.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
    }
    
    @Override
    public Map<Enchantment, Integer> getEnchantments() {
        final io.papermc.paper.datacomponent.item.ItemEnchantments itemEnchantments = this.getData(DataComponentTypes.ENCHANTMENTS);
        if (itemEnchantments == null) {
            return Collections.emptyMap();
        }
        return itemEnchantments.enchantments();
    }
    
    @Override
    public CraftItemStack clone() {
        return new CraftItemStack((this.handle != null) ? this.handle.copy() : null);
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
        final ItemMeta itemMeta = getItemMeta(this.handle);
        if (CraftItemFactory.instance().equals(itemMeta, null)) {
            return null;
        }
        return itemMeta;
    }
    
    public void adjustTagForItemMeta(final Material oldType) {
        final CraftMetaItem oldMeta = (CraftMetaItem)CraftItemFactory.instance().getItemMeta(oldType);
        ItemMeta newMeta;
        if (oldMeta == null) {
            newMeta = getItemMeta(this.handle);
        }
        else {
            final Set<DataComponentType<?>> extraHandledDcts = new HashSet<DataComponentType<?>>(CraftMetaItem.getTopLevelHandledDcts(oldMeta.getClass()));
            newMeta = getItemMeta(this.handle, CraftItemType.minecraftToBukkitNew(this.handle.getItem()), extraHandledDcts);
        }
        this.setItemMeta(newMeta);
    }
    
    public static void applyMetaToItem(final net.minecraft.world.item.ItemStack itemStack, final ItemMeta itemMeta) {
        final CraftMetaItem.Applicator tag = new CraftMetaItem.Applicator() {
            @Override
            void skullCallback(final ResolvableProfile profile) {
                itemStack.set(DataComponents.PROFILE, profile);
            }
        };
        ((CraftMetaItem)itemMeta).applyToItem(tag);
        itemStack.applyComponents(tag.build());
    }
    
    public static ItemMeta getItemMeta(final net.minecraft.world.item.ItemStack item) {
        return getItemMeta(item, null);
    }
    
    public static ItemMeta getItemMeta(final net.minecraft.world.item.ItemStack item, final ItemType metaForType) {
        return getItemMeta(item, metaForType, null);
    }
    
    public static ItemMeta getItemMeta(final net.minecraft.world.item.ItemStack item, final ItemType metaForType, final Set<DataComponentType<?>> extraHandledDcts) {
        if (!hasItemMeta(item)) {
            return CraftItemFactory.instance().getItemMeta(getType(item));
        }
        if (metaForType != null) {
            return ((CraftItemType)metaForType).getItemMeta(item, extraHandledDcts);
        }
        return ((CraftItemType)CraftItemType.minecraftToBukkitNew(item.getItem())).getItemMeta(item, extraHandledDcts);
    }
    
    static Material getType(final net.minecraft.world.item.ItemStack item) {
        return (item == null) ? Material.AIR : CraftItemType.minecraftToBukkit(item.getItem());
    }
    
    @Override
    public boolean setItemMeta(final ItemMeta itemMeta) {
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
            final CraftMetaItem.Applicator tag = new CraftMetaItem.Applicator() {
                @Override
                void skullCallback(final ResolvableProfile resolvableProfile) {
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
        return (this.handle == null) ? Component.empty() : PaperAdventure.asAdventure(this.handle.getStyledHoverName());
    }
    
    @Override
    public boolean isSimilar(final ItemStack stack) {
        if (stack == null) {
            return false;
        }
        if (stack == this) {
            return true;
        }
        final CraftItemStack that = getCraftStack(stack);
        return this.handle == that.handle || (this.handle != null && that.handle != null && net.minecraft.world.item.ItemStack.isSameItemSameComponents(this.handle, that.handle));
    }
    
    @Override
    public boolean hasItemMeta() {
        return hasItemMeta(this.handle) && !CraftItemFactory.instance().equals(this.getItemMeta(), null);
    }
    
    static boolean hasItemMeta(final net.minecraft.world.item.ItemStack item) {
        return item != null && !item.getComponentsPatch().isEmpty();
    }
    
    @Override
    public ItemStack withType(final Material type) {
        if (type == Material.AIR) {
            return asCraftMirror(null);
        }
        final net.minecraft.world.item.ItemStack copy = new net.minecraft.world.item.ItemStack(CraftItemType.bukkitToMinecraft(type), this.getAmount());
        if (this.handle != null) {
            copy.applyComponents(this.handle.getComponentsPatch());
        }
        final CraftItemStack mirrored = asCraftMirror(copy);
        mirrored.setItemMeta(mirrored.getItemMeta());
        return mirrored;
    }
    
    private CompoundTag getPdcTag() {
        if (this.handle == null) {
            return new CompoundTag();
        }
        final CustomData customData = this.handle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.getUnsafe().getCompoundOrEmpty("PublicBukkitValues");
    }
    
    @Override
    public PersistentDataContainerView getPersistentDataContainer() {
        return this.pdcView;
    }
    
    @Override
    public boolean editPersistentDataContainer(final Consumer<PersistentDataContainer> consumer) {
        if (this.handle == null || this.handle.isEmpty()) {
            return false;
        }
        final CraftPersistentDataContainer container = new CraftPersistentDataContainer(CraftItemStack.REGISTRY);
        CustomData customData = this.handle.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        final CompoundTag pdcTag = customData.getUnsafe().getCompoundOrEmpty("PublicBukkitValues").copy();
        container.putAll(pdcTag);
        consumer.accept(container);
        final CompoundTag newPdcTag = container.toTagCompound();
        if (!newPdcTag.isEmpty()) {
            customData = customData.update(tag -> tag.put("PublicBukkitValues", newPdcTag));
        }
        else if (customData.contains("PublicBukkitValues")) {
            customData = customData.update(tag -> tag.remove("PublicBukkitValues"));
        }
        this.handle.set(DataComponents.CUSTOM_DATA, customData.isEmpty() ? null : customData);
        return true;
    }
    
    @Override
    public <T> T getData(final io.papermc.paper.datacomponent.DataComponentType.Valued<T> type) {
        if (this.isEmpty()) {
            return null;
        }
        return PaperDataComponentType.convertDataComponentValue(this.handle.getComponents(), (PaperDataComponentType.ValuedImpl<T, Object>)(PaperDataComponentType.ValuedImpl)type);
    }
    
    @Override
    public boolean hasData(final io.papermc.paper.datacomponent.DataComponentType type) {
        return !this.isEmpty() && this.handle.has(PaperDataComponentType.bukkitToMinecraft(type));
    }
    
    @Override
    public Set<io.papermc.paper.datacomponent.DataComponentType> getDataTypes() {
        if (this.isEmpty()) {
            return Collections.emptySet();
        }
        return PaperDataComponentType.minecraftToBukkit(this.handle.getComponents().keySet());
    }
    
    @Override
    public <T> void setData(final io.papermc.paper.datacomponent.DataComponentType.Valued<T> type, final T value) {
        Preconditions.checkArgument(value != null, (Object)"value cannot be null");
        if (this.isEmpty()) {
            return;
        }
        this.setDataInternal((PaperDataComponentType<T, Object>)(PaperDataComponentType.ValuedImpl)type, value);
    }
    
    @Override
    public void setData(final io.papermc.paper.datacomponent.DataComponentType.NonValued type) {
        if (this.isEmpty()) {
            return;
        }
        this.setDataInternal((PaperDataComponentType<Object, Object>)type, null);
    }
    
    private <A, V> void setDataInternal(final PaperDataComponentType<A, V> type, final A value) {
        this.handle.set((DataComponentType<V>)type.getHandle(), type.getAdapter().toVanilla(value, (Holder<? extends DataComponentType<V>>)type.getHolder()));
    }
    
    @Override
    public void unsetData(final io.papermc.paper.datacomponent.DataComponentType type) {
        if (this.isEmpty()) {
            return;
        }
        this.handle.remove(PaperDataComponentType.bukkitToMinecraft(type));
    }
    
    @Override
    public void resetData(final io.papermc.paper.datacomponent.DataComponentType type) {
        if (this.isEmpty()) {
            return;
        }
        this.resetData((PaperDataComponentType<?, Object>)type);
    }
    
    private <M> void resetData(final PaperDataComponentType<?, M> type) {
        final DataComponentType<M> nms = PaperDataComponentType.bukkitToMinecraft(type);
        final M nmsValue = this.handle.getItem().components().get((DataComponentType<? extends M>)nms);
        this.handle.set(nms, nmsValue);
    }
    
    @Override
    public void copyDataFrom(final ItemStack source, final Predicate<io.papermc.paper.datacomponent.DataComponentType> filter) {
        Preconditions.checkArgument(source != null, (Object)"source cannot be null");
        Preconditions.checkArgument(filter != null, (Object)"filter cannot be null");
        if (this.isEmpty() || source.isEmpty()) {
            return;
        }
        final Predicate<DataComponentType<?>> nmsFilter = nms -> filter.test(PaperDataComponentType.minecraftToBukkit(nms));
        final net.minecraft.world.item.ItemStack sourceNmsStack = getCraftStack(source).handle;
        this.handle.applyComponents(sourceNmsStack.getPrototype().filter(nmsType -> !sourceNmsStack.hasNonDefault(nmsType) && nmsFilter.test(nmsType)));
        final DataComponentPatch.SplitResult split = sourceNmsStack.getComponentsPatch().split();
        this.handle.applyComponents(split.added().filter(nmsFilter));
        final Stream<Object> filter2 = split.removed().stream().filter((Predicate<? super Object>)nmsFilter);
        final net.minecraft.world.item.ItemStack handle = this.handle;
        Objects.requireNonNull(handle);
        filter2.forEach((Consumer<? super Object>)handle::remove);
    }
    
    @Override
    public boolean isDataOverridden(final io.papermc.paper.datacomponent.DataComponentType type) {
        if (this.isEmpty()) {
            return false;
        }
        final DataComponentType<?> nms = PaperDataComponentType.bukkitToMinecraft(type);
        return this.handle.hasNonDefault(nms);
    }
    
    @Override
    public boolean matchesWithoutData(final ItemStack item, final Set<io.papermc.paper.datacomponent.DataComponentType> exclude, final boolean ignoreCount) {
        final CraftItemStack craftStack = getCraftStack(item);
        if (this.handle == craftStack.handle) {
            return true;
        }
        if (this.handle == null || craftStack.handle == null) {
            return false;
        }
        if (this.handle.isEmpty() && craftStack.handle.isEmpty()) {
            return true;
        }
        final net.minecraft.world.item.ItemStack left = this.handle;
        final net.minecraft.world.item.ItemStack right = craftStack.handle;
        if (!ignoreCount && left.getCount() != right.getCount()) {
            return false;
        }
        if (!left.is(right.getItem())) {
            return false;
        }
        if (exclude.isEmpty()) {
            return left.getComponentsPatch().equals(right.getComponentsPatch());
        }
        final Set<DataComponentType<?>> skippingTypes = new HashSet<DataComponentType<?>>(exclude.size());
        for (final io.papermc.paper.datacomponent.DataComponentType api : exclude) {
            skippingTypes.add(PaperDataComponentType.bukkitToMinecraft(api));
        }
        final DataComponentPatch componentsPatch = left.getComponentsPatch();
        final Set<DataComponentType<?>> obj = skippingTypes;
        Objects.requireNonNull((HashSet)obj);
        final DataComponentPatch forget = componentsPatch.forget(obj::contains);
        final DataComponentPatch componentsPatch2 = right.getComponentsPatch();
        final Set<DataComponentType<?>> obj2 = skippingTypes;
        Objects.requireNonNull((HashSet)obj2);
        return forget.equals(componentsPatch2.forget((Predicate<DataComponentType<?>>)obj2::contains));
    }
    
    static {
        try {
            API_ITEM_STACK_CRAFT_DELEGATE_FIELD = MethodHandles.privateLookupIn(ItemStack.class, MethodHandles.lookup()).findVarHandle(ItemStack.class, "craftDelegate", ItemStack.class);
        }
        catch (final IllegalAccessException | NoSuchFieldException exception) {
            throw new RuntimeException(exception);
        }
        REGISTRY = new CraftPersistentDataTypeRegistry();
    }
}
