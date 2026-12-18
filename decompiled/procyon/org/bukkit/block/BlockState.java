// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import java.util.Collection;
import org.bukkit.Chunk;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.bukkit.World;
import org.bukkit.Material;
import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.material.MaterialData;
import org.jetbrains.annotations.NotNull;
import org.bukkit.metadata.Metadatable;

public interface BlockState extends Metadatable
{
    @NotNull
    Block getBlock();
    
    @Deprecated(forRemoval = true, since = "1.13")
    @NotNull
    MaterialData getData();
    
    @NotNull
    BlockData getBlockData();
    
    @NotNull
    BlockState copy();
    
    @NotNull
    BlockState copy(@NotNull final Location p0);
    
    @NotNull
    Material getType();
    
    byte getLightLevel();
    
    @NotNull
    World getWorld();
    
    int getX();
    
    int getY();
    
    int getZ();
    
    @NotNull
    Location getLocation();
    
    @Contract("null -> null; !null -> !null")
    @Nullable
    Location getLocation(@Nullable final Location p0);
    
    @NotNull
    Chunk getChunk();
    
    @Deprecated(forRemoval = true, since = "1.13")
    void setData(@NotNull final MaterialData p0);
    
    void setBlockData(@NotNull final BlockData p0);
    
    void setType(@NotNull final Material p0);
    
    boolean update();
    
    boolean update(final boolean p0);
    
    boolean update(final boolean p0, final boolean p1);
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    byte getRawData();
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    void setRawData(final byte p0);
    
    boolean isPlaced();
    
    boolean isCollidable();
    
    @NotNull
    default Collection<ItemStack> getDrops() {
        return this.getDrops(null);
    }
    
    @NotNull
    default Collection<ItemStack> getDrops(@Nullable final ItemStack tool) {
        return this.getDrops(tool, null);
    }
    
    @NotNull
    Collection<ItemStack> getDrops(@Nullable final ItemStack p0, @Nullable final Entity p1);
    
    boolean isSuffocating();
}
