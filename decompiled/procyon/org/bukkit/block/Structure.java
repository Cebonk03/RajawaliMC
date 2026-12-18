// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.block.structure.UsageMode;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.block.structure.Mirror;
import org.bukkit.util.BlockVector;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public interface Structure extends TileState
{
    @NotNull
    String getStructureName();
    
    void setStructureName(@NotNull final String p0);
    
    @NotNull
    String getAuthor();
    
    void setAuthor(@NotNull final String p0);
    
    void setAuthor(@NotNull final LivingEntity p0);
    
    @NotNull
    BlockVector getRelativePosition();
    
    void setRelativePosition(@NotNull final BlockVector p0);
    
    @NotNull
    BlockVector getStructureSize();
    
    void setStructureSize(@NotNull final BlockVector p0);
    
    void setMirror(@NotNull final Mirror p0);
    
    @NotNull
    Mirror getMirror();
    
    void setRotation(@NotNull final StructureRotation p0);
    
    @NotNull
    StructureRotation getRotation();
    
    void setUsageMode(@NotNull final UsageMode p0);
    
    @NotNull
    UsageMode getUsageMode();
    
    void setIgnoreEntities(final boolean p0);
    
    boolean isIgnoreEntities();
    
    void setShowAir(final boolean p0);
    
    boolean isShowAir();
    
    void setBoundingBoxVisible(final boolean p0);
    
    boolean isBoundingBoxVisible();
    
    void setIntegrity(final float p0);
    
    float getIntegrity();
    
    void setSeed(final long p0);
    
    long getSeed();
    
    void setMetadata(@NotNull final String p0);
    
    @NotNull
    String getMetadata();
}
