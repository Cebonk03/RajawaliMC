/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper;

import com.google.common.collect.Lists;
import io.papermc.paper.tag.BaseTag;
import java.util.Collection;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MaterialSetTag
extends BaseTag<Material, MaterialSetTag> {
    private static transient /* synthetic */ String wVsaqkMTmU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated
    public MaterialSetTag(@NotNull Predicate<Material> filter) {
        this(null, Stream.of(Material.values()).filter(filter).collect(Collectors.toList()));
    }

    @Deprecated
    public MaterialSetTag(@NotNull Collection<Material> materials) {
        this(null, materials);
    }

    @Deprecated
    public MaterialSetTag(Material ... materials) {
        this((NamespacedKey)null, materials);
    }

    public MaterialSetTag(@Nullable NamespacedKey key, @NotNull Predicate<Material> filter) {
        this(key, Stream.of(Material.values()).filter(filter).collect(Collectors.toList()));
    }

    public MaterialSetTag(@Nullable NamespacedKey key, Material ... materials) {
        this(key, Lists.newArrayList(materials));
    }

    public MaterialSetTag(@Nullable NamespacedKey key, @NotNull Collection<Material> materials) {
        this(key != null ? key : NamespacedKey.randomKey(), materials, ((Predicate<Material>)Material::isLegacy).negate());
    }

    public MaterialSetTag(@Nullable NamespacedKey key, @NotNull Collection<Material> materials, Predicate<Material> ... globalPredicates) {
        super(Material.class, key != null ? key : NamespacedKey.randomKey(), materials, globalPredicates);
    }

    @Override
    @NotNull
    @ApiStatus.Internal
    protected Set<Material> getAllPossibleValues() {
        return Stream.of(Material.values()).collect(Collectors.toSet());
    }

    @Override
    @NotNull
    @ApiStatus.Internal
    protected String getName(@NotNull Material value) {
        return value.name();
    }

    @Override
    public boolean isTagged(@NotNull BlockData block) {
        return this.isTagged(block.getMaterial());
    }

    @Override
    public boolean isTagged(@NotNull BlockState block) {
        return this.isTagged(block.getType());
    }

    @Override
    public boolean isTagged(@NotNull Block block) {
        return this.isTagged(block.getType());
    }

    @Override
    public boolean isTagged(@NotNull ItemStack item) {
        return this.isTagged(item.getType());
    }

    @Override
    public boolean isTagged(@NotNull Material material) {
        return super.isTagged(material);
    }
}

