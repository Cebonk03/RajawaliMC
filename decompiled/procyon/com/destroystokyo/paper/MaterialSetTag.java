// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper;

import org.bukkit.Keyed;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.ApiStatus;
import java.util.Set;
import com.google.common.collect.Lists;
import org.jetbrains.annotations.Nullable;
import org.bukkit.NamespacedKey;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import java.util.function.Predicate;
import org.bukkit.Material;
import io.papermc.paper.tag.BaseTag;

public class MaterialSetTag extends BaseTag<Material, MaterialSetTag>
{
    @Deprecated
    public MaterialSetTag(@NotNull final Predicate<Material> filter) {
        this(null, (Collection<Material>)Stream.of(Material.values()).filter(filter).collect((Collector<? super Material, ?, List<? super Material>>)Collectors.toList()));
    }
    
    @Deprecated
    public MaterialSetTag(@NotNull final Collection<Material> materials) {
        this(null, materials);
    }
    
    @Deprecated
    public MaterialSetTag(@NotNull final Material... materials) {
        this((NamespacedKey)null, materials);
    }
    
    public MaterialSetTag(@Nullable final NamespacedKey key, @NotNull final Predicate<Material> filter) {
        this(key, (Collection<Material>)Stream.of(Material.values()).filter(filter).collect((Collector<? super Material, ?, List<? super Material>>)Collectors.toList()));
    }
    
    public MaterialSetTag(@Nullable final NamespacedKey key, @NotNull final Material... materials) {
        this(key, Lists.newArrayList(materials));
    }
    
    public MaterialSetTag(@Nullable final NamespacedKey key, @NotNull final Collection<Material> materials) {
        this((key != null) ? key : NamespacedKey.randomKey(), materials, (Predicate<Material>[])new Predicate[] { ((Predicate<Object>)Material::isLegacy).negate() });
    }
    
    public MaterialSetTag(@Nullable final NamespacedKey key, @NotNull final Collection<Material> materials, @NotNull final Predicate<Material>... globalPredicates) {
        super(Material.class, (key != null) ? key : NamespacedKey.randomKey(), materials, globalPredicates);
    }
    
    @NotNull
    @ApiStatus.Internal
    @Override
    protected Set<Material> getAllPossibleValues() {
        return Stream.of(Material.values()).collect((Collector<? super Material, ?, Set<Material>>)Collectors.toSet());
    }
    
    @NotNull
    @ApiStatus.Internal
    @Override
    protected String getName(@NotNull final Material value) {
        return value.name();
    }
    
    public boolean isTagged(@NotNull final BlockData block) {
        return this.isTagged(block.getMaterial());
    }
    
    public boolean isTagged(@NotNull final BlockState block) {
        return this.isTagged(block.getType());
    }
    
    public boolean isTagged(@NotNull final Block block) {
        return this.isTagged(block.getType());
    }
    
    public boolean isTagged(@NotNull final ItemStack item) {
        return this.isTagged(item.getType());
    }
    
    @Override
    public boolean isTagged(@NotNull final Material material) {
        return super.isTagged(material);
    }
}
