/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.Random;
import java.util.function.UnaryOperator;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.hover.content.Content;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.UndefinedNullability;
import org.bukkit.World;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface ItemFactory {
    @UndefinedNullability
    public ItemMeta getItemMeta(@NotNull Material var1);

    public boolean isApplicable(@Nullable ItemMeta var1, @Nullable ItemStack var2) throws IllegalArgumentException;

    public boolean isApplicable(@Nullable ItemMeta var1, @Nullable Material var2) throws IllegalArgumentException;

    public boolean equals(@Nullable ItemMeta var1, @Nullable ItemMeta var2) throws IllegalArgumentException;

    @Nullable
    public ItemMeta asMetaFor(@NotNull ItemMeta var1, @NotNull ItemStack var2) throws IllegalArgumentException;

    @Nullable
    public ItemMeta asMetaFor(@NotNull ItemMeta var1, @NotNull Material var2) throws IllegalArgumentException;

    @NotNull
    public Color getDefaultLeatherColor();

    @NotNull
    public ItemStack createItemStack(@NotNull String var1) throws IllegalArgumentException;

    @Nullable
    public Material getSpawnEgg(@NotNull EntityType var1);

    @Deprecated(since="1.19.3")
    @NotNull
    public ItemStack enchantItem(@NotNull Entity var1, @NotNull ItemStack var2, int var3, boolean var4);

    @Deprecated(since="1.19.3")
    @NotNull
    public ItemStack enchantItem(@NotNull World var1, @NotNull ItemStack var2, int var3, boolean var4);

    @Deprecated(since="1.19.3")
    @NotNull
    public ItemStack enchantItem(@NotNull ItemStack var1, int var2, boolean var3);

    @NotNull
    public HoverEvent<HoverEvent.ShowItem> asHoverEvent(@NotNull ItemStack var1, @NotNull UnaryOperator<HoverEvent.ShowItem> var2);

    @NotNull
    public Component displayName(@NotNull ItemStack var1);

    @Deprecated(since="1.18.1", forRemoval=true)
    @Nullable
    public String getI18NDisplayName(@Nullable ItemStack var1);

    @NotNull
    public ItemStack ensureServerConversions(@NotNull ItemStack var1);

    @Deprecated
    @NotNull
    public Content hoverContentOf(@NotNull ItemStack var1);

    @Deprecated
    @NotNull
    public Content hoverContentOf(@NotNull Entity var1);

    @Deprecated
    @NotNull
    public Content hoverContentOf(@NotNull Entity var1, @Nullable String var2);

    @Deprecated
    @NotNull
    public Content hoverContentOf(@NotNull Entity var1, @Nullable BaseComponent var2);

    @Deprecated
    @NotNull
    public Content hoverContentOf(@NotNull Entity var1, @NotNull BaseComponent[] var2);

    @NotNull
    public ItemStack enchantWithLevels(@NotNull ItemStack var1, int var2, boolean var3, @NotNull Random var4);

    @NotNull
    public ItemStack enchantWithLevels(@NotNull ItemStack var1, int var2, @NotNull @NotNull RegistryKeySet<@NotNull Enchantment> var3, @NotNull Random var4);
}

