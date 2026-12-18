// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.SoundGroup;
import com.destroystokyo.paper.block.BlockSoundGroup;
import org.bukkit.util.VoxelShape;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.FluidCollisionMode;
import org.bukkit.util.Vector;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import java.util.Collection;
import org.bukkit.Chunk;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.World;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.data.BlockData;
import org.bukkit.Translatable;
import org.bukkit.metadata.Metadatable;

public interface Block extends Metadatable, Translatable, net.kyori.adventure.translation.Translatable
{
    @Deprecated(since = "1.6.2", forRemoval = true)
    byte getData();
    
    @NotNull
    BlockData getBlockData();
    
    @NotNull
    Block getRelative(final int p0, final int p1, final int p2);
    
    @NotNull
    Block getRelative(@NotNull final BlockFace p0);
    
    @NotNull
    Block getRelative(@NotNull final BlockFace p0, final int p1);
    
    @NotNull
    Material getType();
    
    byte getLightLevel();
    
    byte getLightFromSky();
    
    byte getLightFromBlocks();
    
    @NotNull
    World getWorld();
    
    int getX();
    
    int getY();
    
    int getZ();
    
    @Deprecated(since = "1.18.1")
    default long getBlockKey() {
        return getBlockKey(this.getX(), this.getY(), this.getZ());
    }
    
    @Deprecated(since = "1.18.1")
    default long getBlockKey(final int x, final int y, final int z) {
        return ((long)x & 0x7FFFFFFL) | ((long)z & 0x7FFFFFFL) << 27 | (long)y << 54;
    }
    
    @Deprecated(since = "1.18.1")
    default int getBlockKeyX(final long packed) {
        return (int)(packed << 37 >> 37);
    }
    
    @Deprecated(since = "1.18.1")
    default int getBlockKeyY(final long packed) {
        return (int)(packed >> 54);
    }
    
    @Deprecated(since = "1.18.1")
    default int getBlockKeyZ(final long packed) {
        return (int)(packed << 10 >> 37);
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    boolean isValidTool(@NotNull final ItemStack p0);
    
    @NotNull
    Location getLocation();
    
    @Contract("null -> null; !null -> !null")
    @Nullable
    Location getLocation(@Nullable final Location p0);
    
    @NotNull
    Chunk getChunk();
    
    void setBlockData(@NotNull final BlockData p0);
    
    void setBlockData(@NotNull final BlockData p0, final boolean p1);
    
    void setType(@NotNull final Material p0);
    
    void setType(@NotNull final Material p0, final boolean p1);
    
    @Nullable
    BlockFace getFace(@NotNull final Block p0);
    
    @NotNull
    BlockState getState();
    
    @NotNull
    BlockState getState(final boolean p0);
    
    @NotNull
    Biome getBiome();
    
    @NotNull
    Biome getComputedBiome();
    
    void setBiome(@NotNull final Biome p0);
    
    boolean isBlockPowered();
    
    boolean isBlockIndirectlyPowered();
    
    boolean isBlockFacePowered(@NotNull final BlockFace p0);
    
    boolean isBlockFaceIndirectlyPowered(@NotNull final BlockFace p0);
    
    int getBlockPower(@NotNull final BlockFace p0);
    
    int getBlockPower();
    
    boolean isEmpty();
    
    boolean isLiquid();
    
    boolean isBuildable();
    
    boolean isBurnable();
    
    boolean isReplaceable();
    
    boolean isSolid();
    
    boolean isCollidable();
    
    double getTemperature();
    
    double getHumidity();
    
    @NotNull
    PistonMoveReaction getPistonMoveReaction();
    
    boolean breakNaturally();
    
    boolean breakNaturally(@Nullable final ItemStack p0);
    
    default boolean breakNaturally(final boolean triggerEffect) {
        return this.breakNaturally(triggerEffect, false);
    }
    
    boolean breakNaturally(final boolean p0, final boolean p1);
    
    default boolean breakNaturally(@NotNull final ItemStack tool, final boolean triggerEffect) {
        return this.breakNaturally(tool, triggerEffect, false);
    }
    
    boolean breakNaturally(@NotNull final ItemStack p0, final boolean p1, final boolean p2);
    
    boolean breakNaturally(@NotNull final ItemStack p0, final boolean p1, final boolean p2, final boolean p3);
    
    void tick();
    
    void fluidTick();
    
    void randomTick();
    
    boolean applyBoneMeal(@NotNull final BlockFace p0);
    
    @NotNull
    Collection<ItemStack> getDrops();
    
    @NotNull
    Collection<ItemStack> getDrops(@Nullable final ItemStack p0);
    
    @NotNull
    Collection<ItemStack> getDrops(@Nullable final ItemStack p0, @Nullable final Entity p1);
    
    boolean isPreferredTool(@NotNull final ItemStack p0);
    
    float getBreakSpeed(@NotNull final Player p0);
    
    boolean isPassable();
    
    @Nullable
    RayTraceResult rayTrace(@NotNull final Location p0, @NotNull final Vector p1, final double p2, @NotNull final FluidCollisionMode p3);
    
    @NotNull
    BoundingBox getBoundingBox();
    
    @NotNull
    VoxelShape getCollisionShape();
    
    boolean canPlace(@NotNull final BlockData p0);
    
    @Deprecated(forRemoval = true, since = "1.18.2")
    @NotNull
    BlockSoundGroup getSoundGroup();
    
    @NotNull
    SoundGroup getBlockSoundGroup();
    
    @Deprecated(forRemoval = true)
    @NotNull
    String getTranslationKey();
    
    default float getDestroySpeed(@NotNull final ItemStack itemStack) {
        return this.getBlockData().getDestroySpeed(itemStack);
    }
    
    default float getDestroySpeed(@NotNull final ItemStack itemStack, final boolean considerEnchants) {
        return this.getBlockData().getDestroySpeed(itemStack, considerEnchants);
    }
    
    boolean isSuffocating();
}
