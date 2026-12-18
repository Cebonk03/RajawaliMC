// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta;

import com.destroystokyo.paper.Namespaced;
import org.bukkit.Material;
import org.bukkit.inventory.meta.tags.CustomItemTagContainer;
import java.util.Collection;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.Attribute;
import com.google.common.collect.Multimap;
import org.bukkit.inventory.meta.components.JukeboxPlayableComponent;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.inventory.meta.components.UseCooldownComponent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.damage.DamageType;
import org.bukkit.Tag;
import org.bukkit.NamespacedKey;
import java.util.Set;
import org.bukkit.inventory.ItemFlag;
import java.util.Map;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import net.md_5.bungee.api.chat.BaseComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus;
import net.kyori.adventure.text.Component;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

public interface ItemMeta extends Cloneable, ConfigurationSerializable, PersistentDataHolder
{
    boolean hasCustomName();
    
    Component customName();
    
    void customName(final Component p0);
    
    @ApiStatus.Obsolete(since = "1.21.4")
    default boolean hasDisplayName() {
        return this.hasCustomName();
    }
    
    @ApiStatus.Obsolete(since = "1.21.4")
    default Component displayName() {
        return this.customName();
    }
    
    @ApiStatus.Obsolete(since = "1.21.4")
    default void displayName(final Component displayName) {
        this.customName(displayName);
    }
    
    @Deprecated
    @NotNull
    String getDisplayName();
    
    @Deprecated
    @NotNull
    BaseComponent[] getDisplayNameComponent();
    
    @Deprecated
    void setDisplayName(@Nullable final String p0);
    
    @Deprecated
    void setDisplayNameComponent(@Nullable final BaseComponent[] p0);
    
    boolean hasItemName();
    
    @NotNull
    Component itemName();
    
    void itemName(@Nullable final Component p0);
    
    @Deprecated
    @NotNull
    String getItemName();
    
    @Deprecated
    void setItemName(@Nullable final String p0);
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    boolean hasLocalizedName();
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    @NotNull
    String getLocalizedName();
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    void setLocalizedName(@Nullable final String p0);
    
    boolean hasLore();
    
    @Nullable
    List<Component> lore();
    
    void lore(@Nullable final List<? extends Component> p0);
    
    @Deprecated
    @Nullable
    List<String> getLore();
    
    @Deprecated
    @Nullable
    List<BaseComponent[]> getLoreComponents();
    
    @Deprecated
    void setLore(@Nullable final List<String> p0);
    
    @Deprecated
    void setLoreComponents(@Nullable final List<BaseComponent[]> p0);
    
    @Deprecated(since = "1.21.5")
    boolean hasCustomModelData();
    
    @Deprecated(since = "1.21.5")
    int getCustomModelData();
    
    @NotNull
    CustomModelDataComponent getCustomModelDataComponent();
    
    @Deprecated(since = "1.21.5")
    void setCustomModelData(@Nullable final Integer p0);
    
    boolean hasCustomModelDataComponent();
    
    void setCustomModelDataComponent(@Nullable final CustomModelDataComponent p0);
    
    boolean hasEnchantable();
    
    int getEnchantable();
    
    void setEnchantable(@Nullable final Integer p0);
    
    boolean hasEnchants();
    
    boolean hasEnchant(@NotNull final Enchantment p0);
    
    int getEnchantLevel(@NotNull final Enchantment p0);
    
    @NotNull
    Map<Enchantment, Integer> getEnchants();
    
    boolean addEnchant(@NotNull final Enchantment p0, final int p1, final boolean p2);
    
    boolean removeEnchant(@NotNull final Enchantment p0);
    
    void removeEnchantments();
    
    boolean hasConflictingEnchant(@NotNull final Enchantment p0);
    
    void addItemFlags(@NotNull final ItemFlag... p0);
    
    void removeItemFlags(@NotNull final ItemFlag... p0);
    
    @NotNull
    Set<ItemFlag> getItemFlags();
    
    boolean hasItemFlag(@NotNull final ItemFlag p0);
    
    boolean isHideTooltip();
    
    void setHideTooltip(final boolean p0);
    
    boolean hasTooltipStyle();
    
    @Nullable
    NamespacedKey getTooltipStyle();
    
    void setTooltipStyle(@Nullable final NamespacedKey p0);
    
    boolean hasItemModel();
    
    @Nullable
    NamespacedKey getItemModel();
    
    void setItemModel(@Nullable final NamespacedKey p0);
    
    boolean isUnbreakable();
    
    void setUnbreakable(final boolean p0);
    
    boolean hasEnchantmentGlintOverride();
    
    @NotNull
    Boolean getEnchantmentGlintOverride();
    
    void setEnchantmentGlintOverride(@Nullable final Boolean p0);
    
    boolean isGlider();
    
    void setGlider(final boolean p0);
    
    @Deprecated(since = "1.21.2")
    boolean isFireResistant();
    
    @Deprecated(since = "1.21.2")
    void setFireResistant(final boolean p0);
    
    boolean hasDamageResistant();
    
    @Nullable
    Tag<DamageType> getDamageResistant();
    
    void setDamageResistant(@Nullable final Tag<DamageType> p0);
    
    boolean hasMaxStackSize();
    
    int getMaxStackSize();
    
    void setMaxStackSize(@Nullable final Integer p0);
    
    boolean hasRarity();
    
    @NotNull
    ItemRarity getRarity();
    
    void setRarity(@Nullable final ItemRarity p0);
    
    boolean hasUseRemainder();
    
    @Nullable
    ItemStack getUseRemainder();
    
    void setUseRemainder(@Nullable final ItemStack p0);
    
    boolean hasUseCooldown();
    
    @NotNull
    UseCooldownComponent getUseCooldown();
    
    void setUseCooldown(@Nullable final UseCooldownComponent p0);
    
    boolean hasFood();
    
    @NotNull
    FoodComponent getFood();
    
    void setFood(@Nullable final FoodComponent p0);
    
    boolean hasTool();
    
    @NotNull
    ToolComponent getTool();
    
    void setTool(@Nullable final ToolComponent p0);
    
    boolean hasEquippable();
    
    @NotNull
    EquippableComponent getEquippable();
    
    void setEquippable(@Nullable final EquippableComponent p0);
    
    boolean hasJukeboxPlayable();
    
    @NotNull
    JukeboxPlayableComponent getJukeboxPlayable();
    
    void setJukeboxPlayable(@Nullable final JukeboxPlayableComponent p0);
    
    boolean hasAttributeModifiers();
    
    @Nullable
    Multimap<Attribute, AttributeModifier> getAttributeModifiers();
    
    @NotNull
    Multimap<Attribute, AttributeModifier> getAttributeModifiers(@NotNull final EquipmentSlot p0);
    
    @Nullable
    Collection<AttributeModifier> getAttributeModifiers(@NotNull final Attribute p0);
    
    boolean addAttributeModifier(@NotNull final Attribute p0, @NotNull final AttributeModifier p1);
    
    void setAttributeModifiers(@Nullable final Multimap<Attribute, AttributeModifier> p0);
    
    boolean removeAttributeModifier(@NotNull final Attribute p0);
    
    boolean removeAttributeModifier(@NotNull final EquipmentSlot p0);
    
    boolean removeAttributeModifier(@NotNull final Attribute p0, @NotNull final AttributeModifier p1);
    
    @NotNull
    String getAsString();
    
    @NotNull
    String getAsComponentString();
    
    @Deprecated(since = "1.14")
    @NotNull
    CustomItemTagContainer getCustomTagContainer();
    
    @ApiStatus.Internal
    void setVersion(final int p0);
    
    @NotNull
    ItemMeta clone();
    
    @Deprecated(forRemoval = true, since = "1.14")
    Set<Material> getCanDestroy();
    
    @Deprecated(forRemoval = true, since = "1.14")
    void setCanDestroy(final Set<Material> p0);
    
    @Deprecated(forRemoval = true, since = "1.14")
    Set<Material> getCanPlaceOn();
    
    @Deprecated(forRemoval = true, since = "1.14")
    void setCanPlaceOn(final Set<Material> p0);
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    @NotNull
    Set<Namespaced> getDestroyableKeys();
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    void setDestroyableKeys(@NotNull final Collection<Namespaced> p0);
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    @NotNull
    Set<Namespaced> getPlaceableKeys();
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    void setPlaceableKeys(@NotNull final Collection<Namespaced> p0);
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    boolean hasPlaceableKeys();
    
    @Deprecated(forRemoval = true, since = "1.20.6")
    boolean hasDestroyableKeys();
}
