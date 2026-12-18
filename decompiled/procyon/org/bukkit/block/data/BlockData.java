// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block.data;

import org.bukkit.block.BlockState;
import org.bukkit.block.structure.Mirror;
import org.bukkit.block.structure.StructureRotation;
import org.bukkit.Color;
import org.bukkit.util.VoxelShape;
import org.bukkit.block.BlockSupport;
import org.bukkit.block.BlockFace;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.inventory.ItemStack;
import org.bukkit.SoundGroup;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Material;

public interface BlockData extends Cloneable
{
    @NotNull
    Material getMaterial();
    
    @NotNull
    String getAsString();
    
    @NotNull
    String getAsString(final boolean p0);
    
    @NotNull
    BlockData merge(@NotNull final BlockData p0);
    
    boolean matches(@Nullable final BlockData p0);
    
    @NotNull
    BlockData clone();
    
    @NotNull
    SoundGroup getSoundGroup();
    
    int getLightEmission();
    
    boolean isOccluding();
    
    boolean requiresCorrectToolForDrops();
    
    boolean isPreferredTool(@NotNull final ItemStack p0);
    
    @NotNull
    PistonMoveReaction getPistonMoveReaction();
    
    boolean isSupported(@NotNull final Block p0);
    
    boolean isSupported(@NotNull final Location p0);
    
    boolean isFaceSturdy(@NotNull final BlockFace p0, @NotNull final BlockSupport p1);
    
    @NotNull
    VoxelShape getCollisionShape(@NotNull final Location p0);
    
    @NotNull
    Color getMapColor();
    
    @NotNull
    Material getPlacementMaterial();
    
    void rotate(@NotNull final StructureRotation p0);
    
    void mirror(@NotNull final Mirror p0);
    
    void copyTo(@NotNull final BlockData p0);
    
    @NotNull
    BlockState createBlockState();
    
    default float getDestroySpeed(@NotNull final ItemStack itemStack) {
        return this.getDestroySpeed(itemStack, false);
    }
    
    float getDestroySpeed(@NotNull final ItemStack p0, final boolean p1);
    
    boolean isRandomlyTicked();
    
    boolean isReplaceable();
}
