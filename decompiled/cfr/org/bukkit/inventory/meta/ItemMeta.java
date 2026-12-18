/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta;

import com.destroystokyo.paper.Namespaced;
import com.google.common.collect.Multimap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemRarity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.inventory.meta.components.EquippableComponent;
import org.bukkit.inventory.meta.components.FoodComponent;
import org.bukkit.inventory.meta.components.JukeboxPlayableComponent;
import org.bukkit.inventory.meta.components.ToolComponent;
import org.bukkit.inventory.meta.components.UseCooldownComponent;
import org.bukkit.inventory.meta.tags.CustomItemTagContainer;
import org.bukkit.persistence.PersistentDataHolder;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ItemMeta
extends Cloneable,
ConfigurationSerializable,
PersistentDataHolder {
    public boolean hasCustomName();

    public @Nullable Component customName();

    public void customName(@Nullable Component var1);

    @ApiStatus.Obsolete(since="1.21.4")
    default public boolean hasDisplayName() {
        return this.hasCustomName();
    }

    @ApiStatus.Obsolete(since="1.21.4")
    default public @Nullable Component displayName() {
        return this.customName();
    }

    @ApiStatus.Obsolete(since="1.21.4")
    default public void displayName(@Nullable Component displayName) {
        this.customName(displayName);
    }

    @Deprecated
    @NotNull
    public String getDisplayName();

    @Deprecated
    @NotNull
    public BaseComponent[] getDisplayNameComponent();

    @Deprecated
    public void setDisplayName(@Nullable String var1);

    @Deprecated
    public void setDisplayNameComponent(@Nullable BaseComponent[] var1);

    public boolean hasItemName();

    @NotNull
    public Component itemName();

    public void itemName(@Nullable Component var1);

    @Deprecated
    @NotNull
    public String getItemName();

    @Deprecated
    public void setItemName(@Nullable String var1);

    @Deprecated(since="1.20.5", forRemoval=true)
    public boolean hasLocalizedName();

    @Deprecated(since="1.20.5", forRemoval=true)
    @NotNull
    public String getLocalizedName();

    @Deprecated(since="1.20.5", forRemoval=true)
    public void setLocalizedName(@Nullable String var1);

    public boolean hasLore();

    @Nullable
    public List<Component> lore();

    public void lore(@Nullable List<? extends Component> var1);

    @Deprecated
    @Nullable
    public List<String> getLore();

    @Deprecated
    @Nullable
    public List<BaseComponent[]> getLoreComponents();

    @Deprecated
    public void setLore(@Nullable List<String> var1);

    @Deprecated
    public void setLoreComponents(@Nullable List<BaseComponent[]> var1);

    @Deprecated(since="1.21.5")
    public boolean hasCustomModelData();

    @Deprecated(since="1.21.5")
    public int getCustomModelData();

    @NotNull
    public CustomModelDataComponent getCustomModelDataComponent();

    @Deprecated(since="1.21.5")
    public void setCustomModelData(@Nullable Integer var1);

    public boolean hasCustomModelDataComponent();

    public void setCustomModelDataComponent(@Nullable CustomModelDataComponent var1);

    public boolean hasEnchantable();

    public int getEnchantable();

    public void setEnchantable(@Nullable Integer var1);

    public boolean hasEnchants();

    public boolean hasEnchant(@NotNull Enchantment var1);

    public int getEnchantLevel(@NotNull Enchantment var1);

    @NotNull
    public Map<Enchantment, Integer> getEnchants();

    public boolean addEnchant(@NotNull Enchantment var1, int var2, boolean var3);

    public boolean removeEnchant(@NotNull Enchantment var1);

    public void removeEnchantments();

    public boolean hasConflictingEnchant(@NotNull Enchantment var1);

    public void addItemFlags(ItemFlag ... var1);

    public void removeItemFlags(ItemFlag ... var1);

    @NotNull
    public Set<ItemFlag> getItemFlags();

    public boolean hasItemFlag(@NotNull ItemFlag var1);

    public boolean isHideTooltip();

    public void setHideTooltip(boolean var1);

    public boolean hasTooltipStyle();

    @Nullable
    public NamespacedKey getTooltipStyle();

    public void setTooltipStyle(@Nullable NamespacedKey var1);

    public boolean hasItemModel();

    @Nullable
    public NamespacedKey getItemModel();

    public void setItemModel(@Nullable NamespacedKey var1);

    public boolean isUnbreakable();

    public void setUnbreakable(boolean var1);

    public boolean hasEnchantmentGlintOverride();

    @NotNull
    public Boolean getEnchantmentGlintOverride();

    public void setEnchantmentGlintOverride(@Nullable Boolean var1);

    public boolean isGlider();

    public void setGlider(boolean var1);

    @Deprecated(since="1.21.2")
    public boolean isFireResistant();

    @Deprecated(since="1.21.2")
    public void setFireResistant(boolean var1);

    public boolean hasDamageResistant();

    @Nullable
    public Tag<DamageType> getDamageResistant();

    public void setDamageResistant(@Nullable Tag<DamageType> var1);

    public boolean hasMaxStackSize();

    public int getMaxStackSize();

    public void setMaxStackSize(@Nullable Integer var1);

    public boolean hasRarity();

    @NotNull
    public ItemRarity getRarity();

    public void setRarity(@Nullable ItemRarity var1);

    public boolean hasUseRemainder();

    @Nullable
    public ItemStack getUseRemainder();

    public void setUseRemainder(@Nullable ItemStack var1);

    public boolean hasUseCooldown();

    @NotNull
    public UseCooldownComponent getUseCooldown();

    public void setUseCooldown(@Nullable UseCooldownComponent var1);

    public boolean hasFood();

    @NotNull
    public FoodComponent getFood();

    public void setFood(@Nullable FoodComponent var1);

    public boolean hasTool();

    @NotNull
    public ToolComponent getTool();

    public void setTool(@Nullable ToolComponent var1);

    public boolean hasEquippable();

    @NotNull
    public EquippableComponent getEquippable();

    public void setEquippable(@Nullable EquippableComponent var1);

    public boolean hasJukeboxPlayable();

    @NotNull
    public JukeboxPlayableComponent getJukeboxPlayable();

    public void setJukeboxPlayable(@Nullable JukeboxPlayableComponent var1);

    public boolean hasAttributeModifiers();

    @Nullable
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers();

    @NotNull
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(@NotNull EquipmentSlot var1);

    @Nullable
    public Collection<AttributeModifier> getAttributeModifiers(@NotNull Attribute var1);

    public boolean addAttributeModifier(@NotNull Attribute var1, @NotNull AttributeModifier var2);

    public void setAttributeModifiers(@Nullable Multimap<Attribute, AttributeModifier> var1);

    public boolean removeAttributeModifier(@NotNull Attribute var1);

    public boolean removeAttributeModifier(@NotNull EquipmentSlot var1);

    public boolean removeAttributeModifier(@NotNull Attribute var1, @NotNull AttributeModifier var2);

    @NotNull
    public String getAsString();

    @NotNull
    public String getAsComponentString();

    @Deprecated(since="1.14")
    @NotNull
    public CustomItemTagContainer getCustomTagContainer();

    @ApiStatus.Internal
    public void setVersion(int var1);

    @NotNull
    public ItemMeta clone();

    @Deprecated(forRemoval=true, since="1.14")
    public Set<Material> getCanDestroy();

    @Deprecated(forRemoval=true, since="1.14")
    public void setCanDestroy(Set<Material> var1);

    @Deprecated(forRemoval=true, since="1.14")
    public Set<Material> getCanPlaceOn();

    @Deprecated(forRemoval=true, since="1.14")
    public void setCanPlaceOn(Set<Material> var1);

    @Deprecated(forRemoval=true, since="1.20.6")
    @NotNull
    public Set<Namespaced> getDestroyableKeys();

    @Deprecated(forRemoval=true, since="1.20.6")
    public void setDestroyableKeys(@NotNull Collection<Namespaced> var1);

    @Deprecated(forRemoval=true, since="1.20.6")
    @NotNull
    public Set<Namespaced> getPlaceableKeys();

    @Deprecated(forRemoval=true, since="1.20.6")
    public void setPlaceableKeys(@NotNull Collection<Namespaced> var1);

    @Deprecated(forRemoval=true, since="1.20.6")
    public boolean hasPlaceableKeys();

    @Deprecated(forRemoval=true, since="1.20.6")
    public boolean hasDestroyableKeys();
}

