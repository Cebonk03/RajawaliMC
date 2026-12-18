// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import java.util.function.Predicate;
import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.DataComponentType;
import org.bukkit.entity.Player;
import io.papermc.paper.inventory.tooltip.TooltipContext;
import io.papermc.paper.inventory.ItemRarity;
import java.util.Collections;
import java.util.Set;
import java.util.List;
import org.bukkit.entity.LivingEntity;
import java.io.InputStream;
import java.io.DataInputStream;
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.io.DataOutput;
import java.io.IOException;
import java.io.OutputStream;
import java.io.DataOutputStream;
import java.io.ByteArrayOutputStream;
import java.util.Collection;
import net.kyori.adventure.text.Component;
import java.util.function.UnaryOperator;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.Random;
import org.bukkit.UndefinedNullability;
import org.bukkit.inventory.meta.ItemMeta;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import java.util.Locale;
import java.util.Iterator;
import java.util.Map;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.persistence.PersistentDataContainer;
import java.util.function.Consumer;
import io.papermc.paper.persistence.PersistentDataContainerView;
import java.util.Objects;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;
import org.bukkit.material.MaterialData;
import io.papermc.paper.datacomponent.DataComponentHolder;
import io.papermc.paper.persistence.PersistentDataViewHolder;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.event.HoverEventSource;
import org.bukkit.Translatable;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

public class ItemStack implements Cloneable, ConfigurationSerializable, Translatable, HoverEventSource<HoverEvent.ShowItem>, net.kyori.adventure.translation.Translatable, PersistentDataViewHolder, DataComponentHolder
{
    private ItemStack craftDelegate;
    private MaterialData data;
    private static final byte ARRAY_SERIALIZATION_VERSION = 1;
    
    @Contract(value = "_ -> new", pure = true)
    @NotNull
    public static ItemStack of(@NotNull final Material type) {
        return of(type, 1);
    }
    
    @Contract(value = "_, _ -> new", pure = true)
    @NotNull
    public static ItemStack of(@NotNull final Material type, final int amount) {
        Preconditions.checkArgument(type.asItemType() != null, "%s isn't an item", type);
        Preconditions.checkArgument(amount > 0, (Object)"amount must be greater than 0");
        return Objects.requireNonNull(type.asItemType(), String.valueOf(type) + " is not an item").createItemStack(amount);
    }
    
    @Override
    public PersistentDataContainerView getPersistentDataContainer() {
        return this.craftDelegate.getPersistentDataContainer();
    }
    
    public boolean editPersistentDataContainer(@NotNull final Consumer<PersistentDataContainer> consumer) {
        return this.craftDelegate.editPersistentDataContainer(consumer);
    }
    
    protected ItemStack() {
        this.data = null;
    }
    
    @ApiStatus.Obsolete(since = "1.21")
    public ItemStack(@NotNull final Material type) {
        this(type, 1);
    }
    
    @ApiStatus.Obsolete(since = "1.21")
    public ItemStack(@NotNull final Material type, final int amount) {
        this(type, amount, (short)0);
    }
    
    @Deprecated(since = "1.20.5")
    public ItemStack(@NotNull final Material type, final int amount, final short damage) {
        this(type, amount, damage, null);
    }
    
    @Deprecated(since = "1.4.5", forRemoval = true)
    public ItemStack(@NotNull Material type, final int amount, final short damage, @Nullable final Byte data) {
        this.data = null;
        Preconditions.checkArgument(type != null, (Object)"Material cannot be null");
        if (type.isLegacy()) {
            if (type.getMaxDurability() > 0) {
                type = Bukkit.getUnsafe().fromLegacy(new MaterialData(type, (byte)((data == null) ? 0 : ((byte)data))), true);
            }
            else {
                type = Bukkit.getUnsafe().fromLegacy(new MaterialData(type, (data == null) ? ((byte)damage) : ((byte)data)), true);
            }
        }
        this.craftDelegate = ((type == Material.AIR) ? empty() : of(type, amount));
        if (damage != 0) {
            this.setDurability(damage);
        }
        if (data != null) {
            this.createData(data);
        }
    }
    
    @ApiStatus.Obsolete(since = "1.21")
    public ItemStack(@NotNull final ItemStack stack) throws IllegalArgumentException {
        this.data = null;
        Preconditions.checkArgument(stack != null, (Object)"Cannot copy null stack");
        this.craftDelegate = stack.clone();
        if (stack.getType().isLegacy()) {
            this.data = stack.getData();
        }
    }
    
    @NotNull
    public Material getType() {
        return this.craftDelegate.getType();
    }
    
    @Deprecated
    public void setType(@NotNull final Material type) {
        Preconditions.checkArgument(type != null, (Object)"Material cannot be null");
        this.craftDelegate.setType(type);
    }
    
    @NotNull
    @Contract(value = "_ -> new", pure = true)
    public ItemStack withType(@NotNull final Material type) {
        return this.craftDelegate.withType(type);
    }
    
    public int getAmount() {
        return this.craftDelegate.getAmount();
    }
    
    public void setAmount(final int amount) {
        this.craftDelegate.setAmount(amount);
    }
    
    @Deprecated(forRemoval = true, since = "1.13")
    @Nullable
    public MaterialData getData() {
        final Material mat = Bukkit.getUnsafe().toLegacy(this.getType());
        if (this.data == null && mat != null && mat.getData() != null) {
            this.data = mat.getNewData((byte)this.getDurability());
        }
        return this.data;
    }
    
    @Deprecated(forRemoval = true, since = "1.13")
    public void setData(@Nullable final MaterialData data) {
        if (data == null) {
            this.data = data;
        }
        else {
            final Material mat = Bukkit.getUnsafe().toLegacy(this.getType());
            if (data.getClass() != mat.getData() && data.getClass() != MaterialData.class) {
                throw new IllegalArgumentException("Provided data is not of type " + mat.getData().getName() + ", found " + data.getClass().getName());
            }
            this.data = data;
        }
    }
    
    @Deprecated(since = "1.13")
    public void setDurability(final short durability) {
        this.craftDelegate.setDurability(durability);
    }
    
    @Deprecated(since = "1.13")
    public short getDurability() {
        return this.craftDelegate.getDurability();
    }
    
    public int getMaxStackSize() {
        return this.craftDelegate.getMaxStackSize();
    }
    
    private void createData(final byte data) {
        this.data = this.craftDelegate.getType().getNewData(data);
    }
    
    @Override
    public String toString() {
        final StringBuilder toString = new StringBuilder("ItemStack{").append(this.getType().name()).append(" x ").append(this.getAmount());
        if (this.hasItemMeta()) {
            toString.append(", ").append(this.getItemMeta());
        }
        return toString.append('}').toString();
    }
    
    @Override
    public boolean equals(final Object obj) {
        return this.craftDelegate.equals(obj);
    }
    
    public boolean isSimilar(@Nullable final ItemStack stack) {
        return this.craftDelegate.isSimilar(stack);
    }
    
    @NotNull
    public ItemStack clone() {
        return this.craftDelegate.clone();
    }
    
    @Override
    public int hashCode() {
        return this.craftDelegate.hashCode();
    }
    
    public boolean containsEnchantment(@NotNull final Enchantment enchant) {
        return this.craftDelegate.containsEnchantment(enchant);
    }
    
    public int getEnchantmentLevel(@NotNull final Enchantment enchant) {
        return this.craftDelegate.getEnchantmentLevel(enchant);
    }
    
    @NotNull
    public Map<Enchantment, Integer> getEnchantments() {
        return this.craftDelegate.getEnchantments();
    }
    
    public void addEnchantments(@NotNull final Map<Enchantment, Integer> enchantments) {
        Preconditions.checkArgument(enchantments != null, (Object)"Enchantments cannot be null");
        for (final Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
            this.addEnchantment(entry.getKey(), entry.getValue());
        }
    }
    
    public void addEnchantment(@NotNull final Enchantment enchant, final int level) {
        Preconditions.checkArgument(enchant != null, (Object)"Enchantment cannot be null");
        if (level < enchant.getStartLevel() || level > enchant.getMaxLevel()) {
            throw new IllegalArgumentException("Enchantment level is either too low or too high (given " + level + ", bounds are " + enchant.getStartLevel() + " to " + enchant.getMaxLevel());
        }
        if (!enchant.canEnchantItem(this)) {
            throw new IllegalArgumentException("Specified enchantment cannot be applied to this itemstack");
        }
        this.addUnsafeEnchantment(enchant, level);
    }
    
    public void addUnsafeEnchantments(@NotNull final Map<Enchantment, Integer> enchantments) {
        for (final Map.Entry<Enchantment, Integer> entry : enchantments.entrySet()) {
            this.addUnsafeEnchantment(entry.getKey(), entry.getValue());
        }
    }
    
    public void addUnsafeEnchantment(@NotNull final Enchantment enchant, final int level) {
        this.craftDelegate.addUnsafeEnchantment(enchant, level);
    }
    
    public int removeEnchantment(@NotNull final Enchantment enchant) {
        return this.craftDelegate.removeEnchantment(enchant);
    }
    
    public void removeEnchantments() {
        this.craftDelegate.removeEnchantments();
    }
    
    @NotNull
    @Override
    public Map<String, Object> serialize() {
        return Bukkit.getUnsafe().serializeStack(this);
    }
    
    @NotNull
    public static ItemStack deserialize(@NotNull final Map<String, Object> args) {
        if (args.containsKey("schema_version")) {
            return Bukkit.getUnsafe().deserializeStack(args);
        }
        final int version = args.containsKey("v") ? args.get("v").intValue() : -1;
        short damage = 0;
        int amount = 1;
        if (args.containsKey("damage")) {
            damage = args.get("damage").shortValue();
        }
        Material type;
        if (version < 0) {
            type = Material.getMaterial("LEGACY_" + (String)args.get("type"));
            final byte dataVal = (byte)((type != null && type.getMaxDurability() == 0) ? ((byte)damage) : 0);
            type = Bukkit.getUnsafe().fromLegacy(new MaterialData(type, dataVal), true);
            if (dataVal != 0) {
                damage = 0;
            }
        }
        else {
            type = Bukkit.getUnsafe().getMaterial(args.get("type"), version);
        }
        if (args.containsKey("amount")) {
            amount = args.get("amount").intValue();
        }
        final ItemStack result = new ItemStack(type, amount, damage);
        if (args.containsKey("enchantments")) {
            final Object raw = args.get("enchantments");
            if (raw instanceof Map) {
                final Map<?, ?> map = (Map<?, ?>)raw;
                for (final Map.Entry<?, ?> entry : map.entrySet()) {
                    String stringKey = entry.getKey().toString();
                    stringKey = Bukkit.getUnsafe().get(Enchantment.class, stringKey);
                    final NamespacedKey key = NamespacedKey.fromString(stringKey.toLowerCase(Locale.ROOT));
                    final Enchantment enchantment = Bukkit.getUnsafe().get(RegistryKey.ENCHANTMENT, key);
                    if (enchantment != null && entry.getValue() instanceof Integer) {
                        result.addUnsafeEnchantment(enchantment, (int)entry.getValue());
                    }
                }
            }
        }
        else if (args.containsKey("meta")) {
            final Object raw = args.get("meta");
            if (raw instanceof final ItemMeta itemMeta) {
                itemMeta.setVersion(version);
                if (version < 3837 && ((ItemMeta)raw).hasItemFlag(ItemFlag.HIDE_ADDITIONAL_TOOLTIP)) {
                    ((ItemMeta)raw).addItemFlags(ItemFlag.HIDE_STORED_ENCHANTS);
                }
                result.setItemMeta((ItemMeta)raw);
            }
        }
        if (version < 0 && args.containsKey("damage")) {
            result.setDurability(damage);
        }
        return result.ensureServerConversions();
    }
    
    public boolean editMeta(@NotNull final Consumer<? super ItemMeta> consumer) {
        return this.editMeta(ItemMeta.class, consumer);
    }
    
    public <M extends ItemMeta> boolean editMeta(@NotNull final Class<M> metaClass, @NotNull final Consumer<? super M> consumer) {
        final ItemMeta meta = this.getItemMeta();
        if (metaClass.isInstance(meta)) {
            consumer.accept((Object)meta);
            this.setItemMeta(meta);
            return true;
        }
        return false;
    }
    
    @UndefinedNullability
    public ItemMeta getItemMeta() {
        return this.craftDelegate.getItemMeta();
    }
    
    @Nullable
    public ItemMeta getItemMetaIfPresent() {
        return this.craftDelegate.getItemMetaIfPresent();
    }
    
    public boolean hasItemMeta() {
        return this.craftDelegate.hasItemMeta();
    }
    
    public boolean setItemMeta(@Nullable final ItemMeta itemMeta) {
        return this.craftDelegate.setItemMeta(itemMeta);
    }
    
    @Deprecated(forRemoval = true)
    @NotNull
    @Override
    public String getTranslationKey() {
        return Bukkit.getUnsafe().getTranslationKey(this);
    }
    
    @NotNull
    public ItemStack enchantWithLevels(final int levels, final boolean allowTreasure, @NotNull final Random random) {
        return Bukkit.getServer().getItemFactory().enchantWithLevels(this, levels, allowTreasure, random);
    }
    
    @NotNull
    public ItemStack enchantWithLevels(final int levels, @NotNull final RegistryKeySet<Enchantment> keySet, @NotNull final Random random) {
        return Bukkit.getItemFactory().enchantWithLevels(this, levels, keySet, random);
    }
    
    @NotNull
    @Override
    public HoverEvent<HoverEvent.ShowItem> asHoverEvent(@NotNull final UnaryOperator<HoverEvent.ShowItem> op) {
        return Bukkit.getServer().getItemFactory().asHoverEvent(this, op);
    }
    
    public Component displayName() {
        return Bukkit.getServer().getItemFactory().displayName(this);
    }
    
    @NotNull
    public Component effectiveName() {
        return this.craftDelegate.effectiveName();
    }
    
    @NotNull
    public ItemStack ensureServerConversions() {
        return Bukkit.getServer().getItemFactory().ensureServerConversions(this);
    }
    
    @NotNull
    public static ItemStack deserializeBytes(final byte[] bytes) {
        return Bukkit.getUnsafe().deserializeItem(bytes);
    }
    
    public byte[] serializeAsBytes() {
        return Bukkit.getUnsafe().serializeItem(this);
    }
    
    public static byte[] serializeItemsAsBytes(final Collection<ItemStack> items) {
        try (final ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            final DataOutput output = new DataOutputStream(outputStream);
            output.writeByte(1);
            output.writeInt(items.size());
            for (final ItemStack item : items) {
                if (item == null || item.isEmpty()) {
                    output.writeInt(0);
                }
                else {
                    final byte[] itemBytes = item.serializeAsBytes();
                    output.writeInt(itemBytes.length);
                    output.write(itemBytes);
                }
            }
            return outputStream.toByteArray();
        }
        catch (final IOException e) {
            throw new RuntimeException("Error while writing itemstack", e);
        }
    }
    
    public static byte[] serializeItemsAsBytes(@Nullable final ItemStack[] items) {
        return serializeItemsAsBytes(Arrays.asList(items));
    }
    
    @NotNull
    public static ItemStack[] deserializeItemsFromBytes(final byte[] bytes) {
        try (final ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes)) {
            final DataInputStream input = new DataInputStream(inputStream);
            final byte version = input.readByte();
            if (version != 1) {
                throw new IllegalArgumentException("Unsupported version or bad data: " + version);
            }
            final int count = input.readInt();
            final ItemStack[] items = new ItemStack[count];
            for (int i = 0; i < count; ++i) {
                final int length = input.readInt();
                if (length == 0) {
                    items[i] = empty();
                }
                else {
                    final byte[] itemBytes = new byte[length];
                    input.read(itemBytes);
                    items[i] = deserializeBytes(itemBytes);
                }
            }
            return items;
        }
        catch (final IOException e) {
            throw new RuntimeException("Error while reading itemstack", e);
        }
    }
    
    @Deprecated
    @Nullable
    public String getI18NDisplayName() {
        return Bukkit.getServer().getItemFactory().getI18NDisplayName(this);
    }
    
    @Deprecated(forRemoval = true)
    public int getMaxItemUseDuration() {
        return this.getMaxItemUseDuration(null);
    }
    
    public int getMaxItemUseDuration(@NotNull final LivingEntity entity) {
        return this.craftDelegate.getMaxItemUseDuration(entity);
    }
    
    @NotNull
    public ItemStack asOne() {
        return this.asQuantity(1);
    }
    
    @NotNull
    public ItemStack asQuantity(final int qty) {
        final ItemStack clone = this.clone();
        clone.setAmount(qty);
        return clone;
    }
    
    @NotNull
    public ItemStack add() {
        return this.add(1);
    }
    
    @NotNull
    public ItemStack add(final int qty) {
        this.setAmount(Math.min(this.getMaxStackSize(), this.getAmount() + qty));
        return this;
    }
    
    @NotNull
    public ItemStack subtract() {
        return this.subtract(1);
    }
    
    @NotNull
    public ItemStack subtract(final int qty) {
        this.setAmount(Math.max(0, this.getAmount() - qty));
        return this;
    }
    
    @Deprecated
    @Nullable
    public List<String> getLore() {
        if (!this.hasItemMeta()) {
            return null;
        }
        final ItemMeta itemMeta = this.getItemMeta();
        if (!itemMeta.hasLore()) {
            return null;
        }
        return itemMeta.getLore();
    }
    
    @Nullable
    public List<Component> lore() {
        if (!this.hasItemMeta()) {
            return null;
        }
        final ItemMeta itemMeta = this.getItemMeta();
        if (!itemMeta.hasLore()) {
            return null;
        }
        return itemMeta.lore();
    }
    
    @Deprecated
    public void setLore(@Nullable final List<String> lore) {
        final ItemMeta itemMeta = this.getItemMeta();
        if (itemMeta == null) {
            throw new IllegalStateException("Cannot set lore on " + String.valueOf(this.getType()));
        }
        itemMeta.setLore(lore);
        this.setItemMeta(itemMeta);
    }
    
    public void lore(@Nullable final List<? extends Component> lore) {
        final ItemMeta itemMeta = this.getItemMeta();
        if (itemMeta == null) {
            throw new IllegalStateException("Cannot set lore on " + String.valueOf(this.getType()));
        }
        itemMeta.lore(lore);
        this.setItemMeta(itemMeta);
    }
    
    public void addItemFlags(@NotNull final ItemFlag... itemFlags) {
        final ItemMeta itemMeta = this.getItemMeta();
        if (itemMeta == null) {
            throw new IllegalStateException("Cannot add flags on " + String.valueOf(this.getType()));
        }
        itemMeta.addItemFlags(itemFlags);
        this.setItemMeta(itemMeta);
    }
    
    public void removeItemFlags(@NotNull final ItemFlag... itemFlags) {
        final ItemMeta itemMeta = this.getItemMeta();
        if (itemMeta == null) {
            throw new IllegalStateException("Cannot remove flags on " + String.valueOf(this.getType()));
        }
        itemMeta.removeItemFlags(itemFlags);
        this.setItemMeta(itemMeta);
    }
    
    @NotNull
    public Set<ItemFlag> getItemFlags() {
        final ItemMeta itemMeta = this.getItemMeta();
        if (itemMeta == null) {
            return Collections.emptySet();
        }
        return itemMeta.getItemFlags();
    }
    
    public boolean hasItemFlag(@NotNull final ItemFlag flag) {
        final ItemMeta itemMeta = this.getItemMeta();
        return itemMeta != null && itemMeta.hasItemFlag(flag);
    }
    
    @NotNull
    @Override
    public String translationKey() {
        return Bukkit.getUnsafe().getTranslationKey(this);
    }
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @NotNull
    public ItemRarity getRarity() {
        return ItemRarity.valueOf(this.getItemMeta().getRarity().name());
    }
    
    public boolean isRepairableBy(@NotNull final ItemStack repairMaterial) {
        return Bukkit.getUnsafe().isValidRepairItemStack(this, repairMaterial);
    }
    
    public boolean canRepair(@NotNull final ItemStack toBeRepaired) {
        return Bukkit.getUnsafe().isValidRepairItemStack(toBeRepaired, this);
    }
    
    @NotNull
    public ItemStack damage(final int amount, @NotNull final LivingEntity livingEntity) {
        return livingEntity.damageItemStack(this, amount);
    }
    
    @NotNull
    public static ItemStack empty() {
        return Bukkit.getUnsafe().createEmptyStack();
    }
    
    public boolean isEmpty() {
        return this.craftDelegate.isEmpty();
    }
    
    public List<Component> computeTooltipLines(@NotNull final TooltipContext tooltipContext, @Nullable final Player player) {
        return Bukkit.getUnsafe().computeTooltipLines(this, tooltipContext, player);
    }
    
    @Contract(pure = true)
    @ApiStatus.Experimental
    @Nullable
    @Override
    public <T> T getData(final DataComponentType.Valued<T> type) {
        return (T)this.craftDelegate.getData((DataComponentType.Valued<Object>)type);
    }
    
    @Contract(value = "_, !null -> !null", pure = true)
    @ApiStatus.Experimental
    @Nullable
    @Override
    public <T> T getDataOrDefault(final DataComponentType.Valued<? extends T> type, @Nullable final T fallback) {
        final T object = this.getData((DataComponentType.Valued<T>)type);
        return (object != null) ? object : fallback;
    }
    
    @Contract(pure = true)
    @ApiStatus.Experimental
    @Override
    public boolean hasData(final DataComponentType type) {
        return this.craftDelegate.hasData(type);
    }
    
    @Contract("-> new")
    @ApiStatus.Experimental
    public Set<DataComponentType> getDataTypes() {
        return this.craftDelegate.getDataTypes();
    }
    
    @ApiStatus.Experimental
    @Override
    public <T> void setData(final DataComponentType.Valued<T> type, @NotNull final DataComponentBuilder<T> valueBuilder) {
        this.setData(type, valueBuilder.build());
    }
    
    @ApiStatus.Experimental
    @Override
    public <T> void setData(final DataComponentType.Valued<T> type, @NotNull final T value) {
        this.craftDelegate.setData((DataComponentType.Valued<Object>)type, value);
    }
    
    @ApiStatus.Experimental
    @Override
    public void setData(final DataComponentType.NonValued type) {
        this.craftDelegate.setData(type);
    }
    
    @ApiStatus.Experimental
    public void unsetData(final DataComponentType type) {
        this.craftDelegate.unsetData(type);
    }
    
    @ApiStatus.Experimental
    public void resetData(final DataComponentType type) {
        this.craftDelegate.resetData(type);
    }
    
    @ApiStatus.Experimental
    public void copyDataFrom(@NotNull final ItemStack source, @NotNull final Predicate<DataComponentType> filter) {
        this.craftDelegate.copyDataFrom(source, filter);
    }
    
    @ApiStatus.Experimental
    public boolean isDataOverridden(final DataComponentType type) {
        return this.craftDelegate.isDataOverridden(type);
    }
    
    @ApiStatus.Experimental
    public boolean matchesWithoutData(@NotNull final ItemStack item, @NotNull final Set<DataComponentType> excludeTypes) {
        return this.matchesWithoutData(item, excludeTypes, false);
    }
    
    @ApiStatus.Experimental
    public boolean matchesWithoutData(@NotNull final ItemStack item, @NotNull final Set<DataComponentType> excludeTypes, final boolean ignoreCount) {
        return this.craftDelegate.matchesWithoutData(item, excludeTypes, ignoreCount);
    }
}
