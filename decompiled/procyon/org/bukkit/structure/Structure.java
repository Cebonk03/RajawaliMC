// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.structure;

import org.bukkit.RegionAccessor;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.util.EntityTransformer;
import org.bukkit.util.BlockTransformer;
import java.util.Collection;
import java.util.Random;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.util.BlockVector;
import org.bukkit.persistence.PersistentDataHolder;

public interface Structure extends PersistentDataHolder
{
    @NotNull
    BlockVector getSize();
    
    @NotNull
    List<Palette> getPalettes();
    
    int getPaletteCount();
    
    @NotNull
    List<Entity> getEntities();
    
    int getEntityCount();
    
    void place(@NotNull final Location p0, final boolean p1, @NotNull final StructureRotation p2, @NotNull final Mirror p3, final int p4, final float p5, @NotNull final Random p6);
    
    @ApiStatus.Experimental
    void place(@NotNull final Location p0, final boolean p1, @NotNull final StructureRotation p2, @NotNull final Mirror p3, final int p4, final float p5, @NotNull final Random p6, @NotNull final Collection<BlockTransformer> p7, @NotNull final Collection<EntityTransformer> p8);
    
    void place(@NotNull final RegionAccessor p0, @NotNull final BlockVector p1, final boolean p2, @NotNull final StructureRotation p3, @NotNull final Mirror p4, final int p5, final float p6, @NotNull final Random p7);
    
    @ApiStatus.Experimental
    void place(@NotNull final RegionAccessor p0, @NotNull final BlockVector p1, final boolean p2, @NotNull final StructureRotation p3, @NotNull final Mirror p4, final int p5, final float p6, @NotNull final Random p7, @NotNull final Collection<BlockTransformer> p8, @NotNull final Collection<EntityTransformer> p9);
    
    void fill(@NotNull final Location p0, @NotNull final Location p1, final boolean p2);
    
    void fill(@NotNull final Location p0, @NotNull final BlockVector p1, final boolean p2);
}
