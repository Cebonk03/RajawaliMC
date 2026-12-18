// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.enchantments.Enchantment;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.Random;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.hover.content.Content;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import java.util.function.UnaryOperator;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.Color;
import org.jetbrains.annotations.Nullable;
import org.bukkit.UndefinedNullability;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;

public interface ItemFactory
{
    @UndefinedNullability
    ItemMeta getItemMeta(@NotNull final Material p0);
    
    boolean isApplicable(@Nullable final ItemMeta p0, @Nullable final ItemStack p1) throws IllegalArgumentException;
    
    boolean isApplicable(@Nullable final ItemMeta p0, @Nullable final Material p1) throws IllegalArgumentException;
    
    boolean equals(@Nullable final ItemMeta p0, @Nullable final ItemMeta p1) throws IllegalArgumentException;
    
    @Nullable
    ItemMeta asMetaFor(@NotNull final ItemMeta p0, @NotNull final ItemStack p1) throws IllegalArgumentException;
    
    @Nullable
    ItemMeta asMetaFor(@NotNull final ItemMeta p0, @NotNull final Material p1) throws IllegalArgumentException;
    
    @NotNull
    Color getDefaultLeatherColor();
    
    @NotNull
    ItemStack createItemStack(@NotNull final String p0) throws IllegalArgumentException;
    
    @Nullable
    Material getSpawnEgg(@NotNull final EntityType p0);
    
    @Deprecated(since = "1.19.3")
    @NotNull
    ItemStack enchantItem(@NotNull final Entity p0, @NotNull final ItemStack p1, final int p2, final boolean p3);
    
    @Deprecated(since = "1.19.3")
    @NotNull
    ItemStack enchantItem(@NotNull final World p0, @NotNull final ItemStack p1, final int p2, final boolean p3);
    
    @Deprecated(since = "1.19.3")
    @NotNull
    ItemStack enchantItem(@NotNull final ItemStack p0, final int p1, final boolean p2);
    
    @NotNull
    HoverEvent<HoverEvent.ShowItem> asHoverEvent(@NotNull final ItemStack p0, @NotNull final UnaryOperator<HoverEvent.ShowItem> p1);
    
    @NotNull
    Component displayName(@NotNull final ItemStack p0);
    
    @Deprecated(since = "1.18.1", forRemoval = true)
    @Nullable
    String getI18NDisplayName(@Nullable final ItemStack p0);
    
    @NotNull
    ItemStack ensureServerConversions(@NotNull final ItemStack p0);
    
    @Deprecated
    @NotNull
    Content hoverContentOf(@NotNull final ItemStack p0);
    
    @Deprecated
    @NotNull
    Content hoverContentOf(@NotNull final Entity p0);
    
    @Deprecated
    @NotNull
    Content hoverContentOf(@NotNull final Entity p0, @Nullable final String p1);
    
    @Deprecated
    @NotNull
    Content hoverContentOf(@NotNull final Entity p0, @Nullable final BaseComponent p1);
    
    @Deprecated
    @NotNull
    Content hoverContentOf(@NotNull final Entity p0, @NotNull final BaseComponent[] p1);
    
    @NotNull
    ItemStack enchantWithLevels(@NotNull final ItemStack p0, final int p1, final boolean p2, @NotNull final Random p3);
    
    @NotNull
    ItemStack enchantWithLevels(@NotNull final ItemStack p0, final int p1, @NotNull final RegistryKeySet<Enchantment> p2, @NotNull final Random p3);
}
