// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.block;

import org.bukkit.craftbukkit.CraftSoundGroup;
import org.bukkit.SoundGroup;
import com.destroystokyo.paper.block.CraftBlockSoundGroup;
import com.destroystokyo.paper.block.BlockSoundGroup;
import net.minecraft.world.level.LevelReader;
import org.bukkit.craftbukkit.util.CraftVoxelShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.util.BoundingBox;
import net.minecraft.world.phys.HitResult;
import org.bukkit.craftbukkit.util.CraftRayTraceResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.bukkit.craftbukkit.CraftFluidCollisionMode;
import net.minecraft.world.level.ClipContext;
import org.bukkit.util.RayTraceResult;
import org.bukkit.FluidCollisionMode;
import org.bukkit.util.Vector;
import org.bukkit.plugin.Plugin;
import org.bukkit.metadata.MetadataValue;
import net.minecraft.world.level.BlockGetter;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import org.bukkit.craftbukkit.entity.CraftEntity;
import java.util.Collections;
import java.util.Iterator;
import net.minecraft.world.InteractionResult;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.Event;
import org.bukkit.Bukkit;
import java.util.List;
import org.bukkit.event.world.StructureGrowEvent;
import java.util.Collection;
import java.util.ArrayList;
import net.minecraft.world.level.block.SaplingBlock;
import org.bukkit.TreeType;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.PistonMoveReaction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.RedStoneWireBlock;
import org.bukkit.block.Biome;
import net.minecraft.core.Direction;
import org.bukkit.block.BlockFace;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import com.google.common.base.Preconditions;
import org.bukkit.Material;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.TickThread;
import net.minecraft.server.level.ServerLevel;
import com.universeprojects.config.UniverseConfig;
import org.bukkit.Chunk;
import org.bukkit.util.BlockVector;
import net.minecraft.core.Vec3i;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.Location;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.World;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.block.Block;

public class CraftBlock implements Block
{
    private final LevelAccessor world;
    private final BlockPos position;
    
    private CraftBlock(final LevelAccessor world, final BlockPos blockPos) {
        this.world = world;
        this.position = blockPos.immutable();
    }
    
    public static CraftBlock at(final LevelAccessor levelAccessor, final BlockPos blockPos) {
        return new CraftBlock(levelAccessor, blockPos);
    }
    
    public BlockState getNMS() {
        return this.world.getBlockState(this.position);
    }
    
    public FluidState getNMSFluid() {
        return this.world.getFluidState(this.position);
    }
    
    public BlockPos getPosition() {
        return this.position;
    }
    
    public LevelAccessor getHandle() {
        return this.world;
    }
    
    @Override
    public World getWorld() {
        return this.world.getMinecraftWorld().getWorld();
    }
    
    public CraftWorld getCraftWorld() {
        return (CraftWorld)this.getWorld();
    }
    
    @Override
    public Location getLocation() {
        return CraftLocation.toBukkit(this.position, this.getWorld());
    }
    
    @Override
    public Location getLocation(final Location location) {
        if (location != null) {
            location.setWorld(this.getWorld());
            location.setX(this.position.getX());
            location.setY(this.position.getY());
            location.setZ(this.position.getZ());
            location.setYaw(0.0f);
            location.setPitch(0.0f);
        }
        return location;
    }
    
    public BlockVector getVector() {
        return new BlockVector(this.getX(), this.getY(), this.getZ());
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
        return this.getWorld().getChunkAt(this);
    }
    
    public void setData(final byte b) {
        this.setData(b, 3);
    }
    
    public void setData(final byte b, final boolean b2) {
        if (b2) {
            this.setData(b, 3);
        }
        else {
            this.setData(b, 2);
        }
    }
    
    private void setData(final byte data, @net.minecraft.world.level.block.Block.UpdateFlags final int flags) {
        if (UniverseConfig.enableParallelWorldTicking) {
            final LevelAccessor world = this.world;
            if (world instanceof ServerLevel) {
                TickThread.ensureTickThread((Level)world, this.position, "Cannot modify world asynchronously");
            }
        }
        this.world.setBlock(this.position, CraftMagicNumbers.getBlock(this.getType(), data), flags);
    }
    
    @Override
    public byte getData() {
        return CraftMagicNumbers.toLegacyData(this.world.getBlockState(this.position));
    }
    
    @Override
    public BlockData getBlockData() {
        return CraftBlockData.fromData(this.getNMS());
    }
    
    @Override
    public void setType(final Material material) {
        this.setType(material, true);
    }
    
    @Override
    public void setType(final Material material, final boolean b) {
        Preconditions.checkArgument(material != null, (Object)"Material cannot be null");
        this.setBlockData(material.createBlockData(), b);
    }
    
    @Override
    public void setBlockData(final BlockData blockData) {
        this.setBlockData(blockData, true);
    }
    
    @Override
    public void setBlockData(final BlockData blockData, final boolean b) {
        Preconditions.checkArgument(blockData != null, (Object)"BlockData cannot be null");
        this.setBlockState(((CraftBlockData)blockData).getState(), b);
    }
    
    boolean setBlockState(final BlockState blockState, final boolean b) {
        return setBlockState(this.world, this.position, this.getNMS(), blockState, b);
    }
    
    public static boolean setBlockState(final LevelAccessor levelAccessor, final BlockPos blockPos, final BlockState oldState, final BlockState newState, final boolean b) {
        if (UniverseConfig.enableParallelWorldTicking && levelAccessor instanceof ServerLevel) {
            TickThread.ensureTickThread((Level)levelAccessor, blockPos, "Cannot modify world asynchronously");
        }
        if (oldState.hasBlockEntity() && newState.getBlock() != oldState.getBlock()) {
            if (levelAccessor instanceof final Level level) {
                level.removeBlockEntity(blockPos);
            }
            else {
                levelAccessor.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 0);
            }
        }
        if (b) {
            return levelAccessor.setBlock(blockPos, newState, 3);
        }
        final boolean setBlock = levelAccessor.setBlock(blockPos, newState, 530);
        if (setBlock && levelAccessor instanceof Level) {
            levelAccessor.getMinecraftWorld().sendBlockUpdated(blockPos, oldState, newState, 3);
        }
        return setBlock;
    }
    
    @Override
    public Material getType() {
        return this.world.getBlockState(this.position).getBukkitMaterial();
    }
    
    @Override
    public byte getLightLevel() {
        return (byte)this.world.getMinecraftWorld().getMaxLocalRawBrightness(this.position);
    }
    
    @Override
    public byte getLightFromSky() {
        return (byte)this.world.getBrightness(LightLayer.SKY, this.position);
    }
    
    @Override
    public byte getLightFromBlocks() {
        return (byte)this.world.getBrightness(LightLayer.BLOCK, this.position);
    }
    
    public Block getFace(final BlockFace blockFace) {
        return this.getRelative(blockFace, 1);
    }
    
    public Block getFace(final BlockFace blockFace, final int n) {
        return this.getRelative(blockFace, n);
    }
    
    @Override
    public Block getRelative(final int n, final int n2, final int n3) {
        return this.getWorld().getBlockAt(this.getX() + n, this.getY() + n2, this.getZ() + n3);
    }
    
    @Override
    public Block getRelative(final BlockFace blockFace) {
        return this.getRelative(blockFace, 1);
    }
    
    @Override
    public Block getRelative(final BlockFace blockFace, final int n) {
        return this.getRelative(blockFace.getModX() * n, blockFace.getModY() * n, blockFace.getModZ() * n);
    }
    
    @Override
    public BlockFace getFace(final Block block) {
        for (final BlockFace blockFace : BlockFace.values()) {
            if (this.getX() + blockFace.getModX() == block.getX() && this.getY() + blockFace.getModY() == block.getY() && this.getZ() + blockFace.getModZ() == block.getZ()) {
                return blockFace;
            }
        }
        return null;
    }
    
    @Override
    public String toString() {
        return "CraftBlock{pos=" + String.valueOf(this.position) + ",type=" + String.valueOf(this.getType()) + ",data=" + String.valueOf(this.getNMS()) + ",fluid=" + String.valueOf(this.getNMSFluid());
    }
    
    public static BlockFace notchToBlockFace(final Direction direction) {
        if (direction == null) {
            return BlockFace.SELF;
        }
        switch (direction) {
            case DOWN: {
                return BlockFace.DOWN;
            }
            case UP: {
                return BlockFace.UP;
            }
            case NORTH: {
                return BlockFace.NORTH;
            }
            case SOUTH: {
                return BlockFace.SOUTH;
            }
            case WEST: {
                return BlockFace.WEST;
            }
            case EAST: {
                return BlockFace.EAST;
            }
            default: {
                return BlockFace.SELF;
            }
        }
    }
    
    public static Direction blockFaceToNotch(final BlockFace blockFace) {
        if (blockFace == null) {
            return null;
        }
        switch (blockFace) {
            case DOWN: {
                return Direction.DOWN;
            }
            case UP: {
                return Direction.UP;
            }
            case NORTH: {
                return Direction.NORTH;
            }
            case SOUTH: {
                return Direction.SOUTH;
            }
            case WEST: {
                return Direction.WEST;
            }
            case EAST: {
                return Direction.EAST;
            }
            default: {
                return null;
            }
        }
    }
    
    @Override
    public org.bukkit.block.BlockState getState() {
        return CraftBlockStates.getBlockState(this, !UniverseConfig.disableBlockSnapshotCreation);
    }
    
    @Override
    public org.bukkit.block.BlockState getState(final boolean useSnapshot) {
        return CraftBlockStates.getBlockState(this, useSnapshot);
    }
    
    @Override
    public Biome getBiome() {
        return this.getWorld().getBiome(this.getX(), this.getY(), this.getZ());
    }
    
    @Override
    public Biome getComputedBiome() {
        return this.getWorld().getComputedBiome(this.getX(), this.getY(), this.getZ());
    }
    
    @Override
    public void setBiome(final Biome biome) {
        if (UniverseConfig.enableParallelWorldTicking) {
            final LevelAccessor world = this.world;
            if (world instanceof ServerLevel) {
                TickThread.ensureTickThread((Level)world, this.position, "Cannot modify world asynchronously");
            }
        }
        this.getWorld().setBiome(this.getX(), this.getY(), this.getZ(), biome);
    }
    
    @Override
    public double getTemperature() {
        return this.world.getBiome(this.position).value().getTemperature(this.position, this.world.getSeaLevel());
    }
    
    @Override
    public double getHumidity() {
        return this.getWorld().getHumidity(this.getX(), this.getY(), this.getZ());
    }
    
    @Override
    public boolean isBlockPowered() {
        return this.world.getMinecraftWorld().getDirectSignalTo(this.position) > 0;
    }
    
    @Override
    public boolean isBlockIndirectlyPowered() {
        return this.world.getMinecraftWorld().hasNeighborSignal(this.position);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        boolean b;
        if (o instanceof final CraftBlock craftBlock) {
            b = (this.position.equals(craftBlock.position) && this.getWorld().equals(craftBlock.getWorld()));
        }
        else {
            b = false;
        }
        return b;
    }
    
    @Override
    public int hashCode() {
        return this.position.hashCode() ^ this.getWorld().hashCode();
    }
    
    @Override
    public boolean isBlockFacePowered(final BlockFace blockFace) {
        return this.world.getMinecraftWorld().hasSignal(this.position, blockFaceToNotch(blockFace));
    }
    
    @Override
    public boolean isBlockFaceIndirectlyPowered(final BlockFace blockFace) {
        final int signal = this.world.getMinecraftWorld().getSignal(this.position, blockFaceToNotch(blockFace));
        final Block relative = this.getRelative(blockFace);
        return (relative.getType() == Material.REDSTONE_WIRE) ? (Math.max(signal, relative.getData()) > 0) : (signal > 0);
    }
    
    @Override
    public int getBlockPower(final BlockFace blockFace) {
        int n = 0;
        final ServerLevel minecraftWorld = this.world.getMinecraftWorld();
        final int x = this.getX();
        final int y = this.getY();
        final int z = this.getZ();
        if ((blockFace == BlockFace.DOWN || blockFace == BlockFace.SELF) && minecraftWorld.hasSignal(new BlockPos(x, y - 1, z), Direction.DOWN)) {
            n = getPower(n, minecraftWorld.getBlockState(new BlockPos(x, y - 1, z)));
        }
        if ((blockFace == BlockFace.UP || blockFace == BlockFace.SELF) && minecraftWorld.hasSignal(new BlockPos(x, y + 1, z), Direction.UP)) {
            n = getPower(n, minecraftWorld.getBlockState(new BlockPos(x, y + 1, z)));
        }
        if ((blockFace == BlockFace.EAST || blockFace == BlockFace.SELF) && minecraftWorld.hasSignal(new BlockPos(x + 1, y, z), Direction.EAST)) {
            n = getPower(n, minecraftWorld.getBlockState(new BlockPos(x + 1, y, z)));
        }
        if ((blockFace == BlockFace.WEST || blockFace == BlockFace.SELF) && minecraftWorld.hasSignal(new BlockPos(x - 1, y, z), Direction.WEST)) {
            n = getPower(n, minecraftWorld.getBlockState(new BlockPos(x - 1, y, z)));
        }
        if ((blockFace == BlockFace.NORTH || blockFace == BlockFace.SELF) && minecraftWorld.hasSignal(new BlockPos(x, y, z - 1), Direction.NORTH)) {
            n = getPower(n, minecraftWorld.getBlockState(new BlockPos(x, y, z - 1)));
        }
        if ((blockFace == BlockFace.SOUTH || blockFace == BlockFace.SELF) && minecraftWorld.hasSignal(new BlockPos(x, y, z + 1), Direction.SOUTH)) {
            n = getPower(n, minecraftWorld.getBlockState(new BlockPos(x, y, z + 1)));
        }
        return (n > 0) ? n : (((blockFace == BlockFace.SELF) ? (!this.isBlockIndirectlyPowered()) : (!this.isBlockFaceIndirectlyPowered(blockFace))) ? 0 : 15);
    }
    
    private static int getPower(final int b, final BlockState blockState) {
        return blockState.is(Blocks.REDSTONE_WIRE) ? Math.max(blockState.getValue((Property<Integer>)RedStoneWireBlock.POWER), b) : b;
    }
    
    @Override
    public int getBlockPower() {
        return this.getBlockPower(BlockFace.SELF);
    }
    
    @Override
    public boolean isEmpty() {
        return this.getNMS().isAir();
    }
    
    @Override
    public boolean isLiquid() {
        return this.getNMS().liquid();
    }
    
    @Override
    public boolean isBuildable() {
        return this.getNMS().isSolid();
    }
    
    @Override
    public boolean isBurnable() {
        return this.getNMS().ignitedByLava();
    }
    
    @Override
    public boolean isReplaceable() {
        return this.getNMS().canBeReplaced();
    }
    
    @Override
    public boolean isSolid() {
        return this.getNMS().blocksMotion();
    }
    
    @Override
    public boolean isCollidable() {
        return this.getNMS().getBlock().hasCollision;
    }
    
    @Override
    public PistonMoveReaction getPistonMoveReaction() {
        return PistonMoveReaction.getById(this.getNMS().getPistonPushReaction().ordinal());
    }
    
    @Override
    public boolean breakNaturally() {
        return this.breakNaturally(null);
    }
    
    @Override
    public boolean breakNaturally(final ItemStack tool) {
        return this.breakNaturally(tool, false);
    }
    
    @Override
    public boolean breakNaturally(final boolean b, final boolean b2) {
        return this.breakNaturally(null, b, b2);
    }
    
    @Override
    public boolean breakNaturally(final ItemStack itemStack, final boolean b, final boolean b2) {
        return this.breakNaturally(itemStack, b, b2, false);
    }
    
    @Override
    public boolean breakNaturally(final ItemStack original, final boolean b, final boolean b2, final boolean b3) {
        if (UniverseConfig.enableParallelWorldTicking) {
            final LevelAccessor world = this.world;
            if (world instanceof ServerLevel) {
                TickThread.ensureTickThread((Level)world, this.position, "Cannot modify world asynchronously");
            }
        }
        final BlockState nms = this.getNMS();
        final net.minecraft.world.level.block.Block block = nms.getBlock();
        final net.minecraft.world.item.ItemStack nmsCopy = CraftItemStack.asNMSCopy(original);
        boolean b4 = false;
        if (block != Blocks.AIR && (original == null || !nms.requiresCorrectToolForDrops() || nmsCopy.isCorrectToolForDrops(nms))) {
            net.minecraft.world.level.block.Block.dropResources(nms, this.world.getMinecraftWorld(), this.position, this.world.getBlockEntity(this.position), null, nmsCopy, false);
            if (b2) {
                block.popExperience(this.world.getMinecraftWorld(), this.position, block.getExpDrop(nms, this.world.getMinecraftWorld(), this.position, nmsCopy, true));
            }
            b4 = true;
        }
        if ((b4 && b) || (b3 && block != Blocks.AIR)) {
            if (nms.getBlock() instanceof BaseFireBlock) {
                this.world.levelEvent(1009, this.position, 0);
            }
            else {
                this.world.levelEvent(2001, this.position, net.minecraft.world.level.block.Block.getId(nms));
            }
        }
        final boolean removeBlock = this.world.removeBlock(this.position, false);
        if (removeBlock) {
            block.destroy(this.world, this.position, nms);
        }
        if (b4) {
            if (block instanceof final IceBlock iceBlock) {
                iceBlock.afterDestroy(this.world.getMinecraftWorld(), this.position, nmsCopy);
            }
            else if (block instanceof final TurtleEggBlock turtleEggBlock) {
                turtleEggBlock.decreaseEggs(this.world.getMinecraftWorld(), this.position, nms);
            }
        }
        return removeBlock && b4;
    }
    
    @Override
    public boolean applyBoneMeal(final BlockFace blockFace) {
        if (UniverseConfig.enableParallelWorldTicking) {
            final LevelAccessor world = this.world;
            if (world instanceof ServerLevel) {
                TickThread.ensureTickThread((Level)world, this.position, "Cannot modify world asynchronously");
            }
        }
        final Direction blockFaceToNotch = blockFaceToNotch(blockFace);
        BlockFertilizeEvent blockFertilizeEvent = null;
        final ServerLevel handle = this.getCraftWorld().getHandle();
        final UseOnContext context = new UseOnContext(handle, null, InteractionHand.MAIN_HAND, Items.BONE_MEAL.getDefaultInstance(), new BlockHitResult(Vec3.ZERO, blockFaceToNotch, this.getPosition(), false));
        handle.captureTreeGeneration = true;
        final InteractionResult applyBonemeal = BoneMealItem.applyBonemeal(context);
        handle.captureTreeGeneration = false;
        if (!handle.capturedBlockStates.isEmpty()) {
            final TreeType species = UniverseConfig.enableParallelWorldTicking ? SaplingBlock.treeTypeLocal.get() : SaplingBlock.treeType;
            if (UniverseConfig.enableParallelWorldTicking) {
                SaplingBlock.treeTypeLocal.set(null);
            }
            else {
                SaplingBlock.treeType = null;
            }
            final ArrayList list = new ArrayList<Object>(handle.capturedBlockStates.values());
            handle.capturedBlockStates.clear();
            StructureGrowEvent structureGrowEvent = null;
            if (species != null) {
                structureGrowEvent = new StructureGrowEvent(this.getLocation(), species, true, null, (List<org.bukkit.block.BlockState>)list);
                Bukkit.getPluginManager().callEvent(structureGrowEvent);
            }
            blockFertilizeEvent = new BlockFertilizeEvent(at(handle, this.getPosition()), null, (List<org.bukkit.block.BlockState>)list);
            blockFertilizeEvent.setCancelled(structureGrowEvent != null && structureGrowEvent.isCancelled());
            Bukkit.getPluginManager().callEvent(blockFertilizeEvent);
            if (!blockFertilizeEvent.isCancelled()) {
                for (final CraftBlockState craftBlockState : list) {
                    craftBlockState.place(craftBlockState.getFlags());
                    handle.checkCapturedTreeStateForObserverNotify(this.position, craftBlockState);
                }
            }
        }
        return applyBonemeal == InteractionResult.SUCCESS && (blockFertilizeEvent == null || !blockFertilizeEvent.isCancelled());
    }
    
    @Override
    public Collection<ItemStack> getDrops() {
        return this.getDrops(null);
    }
    
    @Override
    public Collection<ItemStack> getDrops(final ItemStack itemStack) {
        return this.getDrops(itemStack, null);
    }
    
    @Override
    public Collection<ItemStack> getDrops(final ItemStack original, final org.bukkit.entity.Entity entity) {
        final BlockState nms = this.getNMS();
        final net.minecraft.world.item.ItemStack nmsCopy = CraftItemStack.asNMSCopy(original);
        return (Collection<ItemStack>)((original != null && !CraftBlockData.isPreferredTool(nms, nmsCopy)) ? Collections.emptyList() : ((Collection)net.minecraft.world.level.block.Block.getDrops(nms, this.world.getMinecraftWorld(), this.position, this.world.getBlockEntity(this.position), (entity == null) ? null : ((CraftEntity)entity).getHandle(), nmsCopy).stream().map((Function<? super Object, ?>)CraftItemStack::asBukkitCopy).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList())));
    }
    
    @Override
    public boolean isPreferredTool(final ItemStack original) {
        return CraftBlockData.isPreferredTool(this.getNMS(), CraftItemStack.asNMSCopy(original));
    }
    
    @Override
    public float getBreakSpeed(final org.bukkit.entity.Player player) {
        Preconditions.checkArgument(player != null, (Object)"player cannot be null");
        return this.getNMS().getDestroyProgress(((CraftPlayer)player).getHandle(), this.world, this.position);
    }
    
    @Override
    public void setMetadata(final String metadataKey, final MetadataValue newMetadataValue) {
        this.getCraftWorld().getBlockMetadata().setMetadata(this, metadataKey, newMetadataValue);
    }
    
    @Override
    public List<MetadataValue> getMetadata(final String metadataKey) {
        return this.getCraftWorld().getBlockMetadata().getMetadata(this, metadataKey);
    }
    
    @Override
    public boolean hasMetadata(final String metadataKey) {
        return this.getCraftWorld().getBlockMetadata().hasMetadata(this, metadataKey);
    }
    
    @Override
    public void removeMetadata(final String metadataKey, final Plugin owningPlugin) {
        this.getCraftWorld().getBlockMetadata().removeMetadata(this, metadataKey, owningPlugin);
    }
    
    @Override
    public boolean isPassable() {
        return this.getNMS().getCollisionShape(this.world, this.position).isEmpty();
    }
    
    @Override
    public RayTraceResult rayTrace(final Location loc, final Vector vector, final double m, final FluidCollisionMode fluidCollisionMode) {
        Preconditions.checkArgument(loc != null, (Object)"Location start cannot be null");
        Preconditions.checkArgument(this.getWorld().equals(loc.getWorld()), (Object)"Location start cannot be a different world");
        loc.checkFinite();
        Preconditions.checkArgument(vector != null, (Object)"Vector direction cannot be null");
        vector.checkFinite();
        Preconditions.checkArgument(vector.lengthSquared() > 0.0, "Direction's magnitude (%s) must be greater than 0", (Object)vector.lengthSquared());
        Preconditions.checkArgument(fluidCollisionMode != null, (Object)"FluidCollisionMode cannot be null");
        if (m < 0.0) {
            return null;
        }
        final Vector multiply = vector.clone().normalize().multiply(m);
        final Vec3 vec3 = CraftLocation.toVec3(loc);
        return CraftRayTraceResult.convertFromInternal(this.world, this.world.clip(new ClipContext(vec3, vec3.add(multiply.getX(), multiply.getY(), multiply.getZ()), ClipContext.Block.OUTLINE, CraftFluidCollisionMode.toFluid(fluidCollisionMode), CollisionContext.empty()), this.position));
    }
    
    @Override
    public BoundingBox getBoundingBox() {
        final VoxelShape shape = this.getNMS().getShape(this.world, this.position);
        if (shape.isEmpty()) {
            return new BoundingBox();
        }
        final AABB bounds = shape.bounds();
        return new BoundingBox(this.getX() + bounds.minX, this.getY() + bounds.minY, this.getZ() + bounds.minZ, this.getX() + bounds.maxX, this.getY() + bounds.maxY, this.getZ() + bounds.maxZ);
    }
    
    @Override
    public org.bukkit.util.VoxelShape getCollisionShape() {
        return new CraftVoxelShape(this.getNMS().getCollisionShape(this.world, this.position));
    }
    
    @Override
    public boolean canPlace(final BlockData blockData) {
        Preconditions.checkArgument(blockData != null, (Object)"BlockData cannot be null");
        return ((CraftBlockData)blockData).getState().canSurvive(this.world.getMinecraftWorld(), this.position);
    }
    
    @Override
    public String getTranslationKey() {
        return this.getNMS().getBlock().getDescriptionId();
    }
    
    @Override
    public boolean isSuffocating() {
        return this.getNMS().isSuffocating(this.world, this.position);
    }
    
    @Override
    public BlockSoundGroup getSoundGroup() {
        return new CraftBlockSoundGroup(this.getNMS().getBlock().defaultBlockState().getSoundType());
    }
    
    @Override
    public SoundGroup getBlockSoundGroup() {
        return CraftSoundGroup.getSoundGroup(this.getNMS().getSoundType());
    }
    
    @Override
    public String translationKey() {
        return this.getNMS().getBlock().getDescriptionId();
    }
    
    @Override
    public boolean isValidTool(final ItemStack itemStack) {
        return this.getDrops(itemStack).size() != 0;
    }
    
    @Override
    public void tick() {
        if (UniverseConfig.enableParallelWorldTicking) {
            final LevelAccessor world = this.world;
            if (world instanceof ServerLevel) {
                TickThread.ensureTickThread((Level)world, this.position, "Cannot modify world asynchronously");
            }
        }
        final ServerLevel minecraftWorld = this.world.getMinecraftWorld();
        this.getNMS().tick(minecraftWorld, this.position, minecraftWorld.random);
    }
    
    @Override
    public void fluidTick() {
        this.getNMSFluid().tick(this.world.getMinecraftWorld(), this.position, this.getNMS());
    }
    
    @Override
    public void randomTick() {
        final ServerLevel minecraftWorld = this.world.getMinecraftWorld();
        this.getNMS().randomTick(minecraftWorld, this.position, minecraftWorld.random);
    }
}
