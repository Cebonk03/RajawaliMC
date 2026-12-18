// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import net.minecraft.world.level.BlockGetter;
import java.util.Collections;
import java.util.function.Function;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import java.util.Collection;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import java.util.List;
import org.bukkit.metadata.MetadataValue;
import java.util.Objects;
import net.minecraft.core.Vec3i;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.Material;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.Chunk;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import javax.annotation.Nullable;
import org.bukkit.World;
import net.minecraft.world.level.LevelAccessor;
import java.lang.ref.WeakReference;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.block.BlockState;

public class CraftBlockState implements BlockState
{
    protected final CraftWorld world;
    private final BlockPos position;
    protected net.minecraft.world.level.block.state.BlockState data;
    @Block.UpdateFlags
    protected int capturedFlags;
    private WeakReference<LevelAccessor> weakWorld;
    
    protected CraftBlockState(final org.bukkit.block.Block block) {
        this(block.getWorld(), ((CraftBlock)block).getPosition(), ((CraftBlock)block).getNMS());
        this.capturedFlags = 3;
        this.setWorldHandle(((CraftBlock)block).getHandle());
    }
    
    @Deprecated
    protected CraftBlockState(final org.bukkit.block.Block block, @Block.UpdateFlags final int capturedFlags) {
        this(block);
        this.capturedFlags = capturedFlags;
    }
    
    protected CraftBlockState(@Nullable final World world, final BlockPos pos, final net.minecraft.world.level.block.state.BlockState data) {
        this.world = (CraftWorld)world;
        this.position = pos;
        this.data = data;
    }
    
    protected CraftBlockState(final CraftBlockState state, @Nullable final Location location) {
        if (location == null) {
            this.world = null;
            this.position = state.getPosition().immutable();
        }
        else {
            this.world = (CraftWorld)location.getWorld();
            this.position = CraftLocation.toBlockPosition(location);
        }
        this.data = state.data;
        this.capturedFlags = state.capturedFlags;
        this.setWorldHandle(state.getWorldHandle());
    }
    
    public void setWorldHandle(final LevelAccessor generatorAccess) {
        if (generatorAccess instanceof Level) {
            this.weakWorld = null;
        }
        else {
            this.weakWorld = new WeakReference<LevelAccessor>(generatorAccess);
        }
    }
    
    @Nullable
    public LevelAccessor getWorldHandle() {
        if (this.weakWorld == null) {
            return this.isPlaced() ? this.world.getHandle() : null;
        }
        final LevelAccessor access = this.weakWorld.get();
        if (access == null) {
            this.weakWorld = null;
            return this.isPlaced() ? this.world.getHandle() : null;
        }
        return access;
    }
    
    protected final boolean isWorldGeneration() {
        final LevelAccessor generatorAccess = this.getWorldHandle();
        return generatorAccess != null && !(generatorAccess instanceof Level);
    }
    
    protected final void ensureNoWorldGeneration() {
        Preconditions.checkState(!this.isWorldGeneration(), (Object)"This operation is not supported during world generation!");
    }
    
    @Override
    public World getWorld() {
        this.requirePlaced();
        return this.world;
    }
    
    @Override
    public int getX() {
        return this.position.getX();
    }
    
    @Override
    public int getY() {
        return this.position.getY();
    }
    
    @Override
    public int getZ() {
        return this.position.getZ();
    }
    
    @Override
    public Chunk getChunk() {
        this.requirePlaced();
        return this.world.getChunkAt(this.getX() >> 4, this.getZ() >> 4);
    }
    
    public void setData(final net.minecraft.world.level.block.state.BlockState data) {
        this.data = data;
    }
    
    public BlockPos getPosition() {
        return this.position;
    }
    
    public net.minecraft.world.level.block.state.BlockState getHandle() {
        return this.data;
    }
    
    @Override
    public BlockData getBlockData() {
        return CraftBlockData.fromData(this.data);
    }
    
    @Override
    public void setBlockData(final BlockData data) {
        Preconditions.checkArgument(data != null, (Object)"BlockData cannot be null");
        this.data = ((CraftBlockData)data).getState();
    }
    
    @Override
    public void setData(final MaterialData data) {
        final Material mat = CraftMagicNumbers.getMaterial(this.data).getItemType();
        if (mat == null || mat.getData() == null) {
            this.data = CraftMagicNumbers.getBlock(data);
        }
        else {
            Preconditions.checkArgument(data.getClass() == mat.getData() || data.getClass() == MaterialData.class, "Provided data is not of type %s, found %s", mat.getData().getName(), data.getClass().getName());
            this.data = CraftMagicNumbers.getBlock(data);
        }
    }
    
    @Override
    public MaterialData getData() {
        return CraftMagicNumbers.getMaterial(this.data);
    }
    
    @Override
    public void setType(final Material type) {
        Preconditions.checkArgument(type != null, (Object)"Material cannot be null");
        Preconditions.checkArgument(type.isBlock(), (Object)"Material must be a block!");
        if (this.getType() != type) {
            this.data = CraftBlockType.bukkitToMinecraft(type).defaultBlockState();
        }
    }
    
    @Override
    public Material getType() {
        return this.data.getBukkitMaterial();
    }
    
    public void setFlags(@Block.UpdateFlags final int flags) {
        this.capturedFlags = flags;
    }
    
    @Block.UpdateFlags
    public int getFlags() {
        return this.capturedFlags;
    }
    
    @Override
    public byte getLightLevel() {
        return this.getBlock().getLightLevel();
    }
    
    @Override
    public CraftBlock getBlock() {
        this.requirePlaced();
        return CraftBlock.at(this.getWorldHandle(), this.position);
    }
    
    @Override
    public boolean update() {
        return this.update(false);
    }
    
    @Override
    public boolean update(final boolean force) {
        return this.update(force, true);
    }
    
    @Override
    public boolean update(final boolean force, final boolean applyPhysics) {
        if (!this.isPlaced()) {
            return true;
        }
        final LevelAccessor access = this.getWorldHandle();
        final CraftBlock block = this.getBlock();
        if (UniverseConfig.enableParallelWorldTicking && access instanceof ServerLevel) {
            final ServerLevel serverWorld = (ServerLevel)access;
            TickThread.ensureTickThread(serverWorld, this.position, "Cannot modify world asynchronously");
        }
        if (block.getType() != this.getType() && !force) {
            return false;
        }
        final net.minecraft.world.level.block.state.BlockState newBlock = this.data;
        block.setBlockState(newBlock, applyPhysics);
        if (access instanceof Level) {
            this.world.getHandle().sendBlockUpdated(this.position, block.getNMS(), newBlock, 3);
        }
        return true;
    }
    
    public boolean place(@Block.UpdateFlags final int flags) {
        return this.isPlaced() && this.getWorldHandle().setBlock(this.position, this.data, flags);
    }
    
    public boolean revertPlace() {
        return this.place(818);
    }
    
    @Override
    public byte getRawData() {
        return CraftMagicNumbers.toLegacyData(this.data);
    }
    
    @Override
    public Location getLocation() {
        return CraftLocation.toBukkit(this.position, this.world);
    }
    
    @Override
    public Location getLocation(final Location loc) {
        if (loc != null) {
            loc.setWorld(this.world);
            loc.setX(this.getX());
            loc.setY(this.getY());
            loc.setZ(this.getZ());
            loc.setYaw(0.0f);
            loc.setPitch(0.0f);
        }
        return loc;
    }
    
    @Override
    public void setRawData(final byte data) {
        this.data = CraftMagicNumbers.getBlock(this.getType(), data);
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == null) {
            return false;
        }
        if (this.getClass() != obj.getClass()) {
            return false;
        }
        final CraftBlockState other = (CraftBlockState)obj;
        return Objects.equals(this.world, other.world) && Objects.equals(this.position, other.position) && Objects.equals(this.data, other.data);
    }
    
    @Override
    public int hashCode() {
        int hash = 7;
        hash = 73 * hash + ((this.world != null) ? this.world.hashCode() : 0);
        hash = 73 * hash + ((this.position != null) ? this.position.hashCode() : 0);
        hash = 73 * hash + ((this.data != null) ? this.data.hashCode() : 0);
        return hash;
    }
    
    @Override
    public void setMetadata(final String metadataKey, final MetadataValue newMetadataValue) {
        this.requirePlaced();
        this.world.getBlockMetadata().setMetadata(this.getBlock(), metadataKey, newMetadataValue);
    }
    
    @Override
    public List<MetadataValue> getMetadata(final String metadataKey) {
        this.requirePlaced();
        return this.world.getBlockMetadata().getMetadata(this.getBlock(), metadataKey);
    }
    
    @Override
    public boolean hasMetadata(final String metadataKey) {
        this.requirePlaced();
        return this.world.getBlockMetadata().hasMetadata(this.getBlock(), metadataKey);
    }
    
    @Override
    public void removeMetadata(final String metadataKey, final Plugin owningPlugin) {
        this.requirePlaced();
        this.world.getBlockMetadata().removeMetadata(this.getBlock(), metadataKey, owningPlugin);
    }
    
    @Override
    public boolean isPlaced() {
        return this.world != null;
    }
    
    protected void requirePlaced() {
        Preconditions.checkState(this.isPlaced(), (Object)"The blockState must be placed to call this method");
    }
    
    @Override
    public CraftBlockState copy() {
        return new CraftBlockState(this, null);
    }
    
    @Override
    public BlockState copy(final Location location) {
        return new CraftBlockState(this, location);
    }
    
    @Override
    public boolean isCollidable() {
        return this.data.getBlock().hasCollision;
    }
    
    @Override
    public Collection<ItemStack> getDrops(final ItemStack item, final Entity entity) {
        if (UniverseConfig.enableParallelWorldTicking) {
            TickThread.ensureTickThread(this.world.getHandle(), this.position, "Cannot modify world asynchronously");
        }
        this.requirePlaced();
        final net.minecraft.world.item.ItemStack nms = CraftItemStack.asNMSCopy(item);
        if (item == null || !this.data.requiresCorrectToolForDrops() || nms.isCorrectToolForDrops(this.data)) {
            return (Collection<ItemStack>)Block.getDrops(this.data, this.world.getHandle(), this.position, this.world.getHandle().getBlockEntity(this.position), (entity == null) ? null : ((CraftEntity)entity).getHandle(), nms).stream().map((Function<? super Object, ?>)CraftItemStack::asBukkitCopy).toList();
        }
        return (Collection<ItemStack>)Collections.emptyList();
    }
    
    @Override
    public boolean isSuffocating() {
        this.requirePlaced();
        return this.data.isSuffocating(this.getWorldHandle(), this.position);
    }
}
