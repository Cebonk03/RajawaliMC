/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.block;

import ca.spottedleaf.moonrise.common.util.TickThread;
import com.destroystokyo.paper.block.BlockSoundGroup;
import com.destroystokyo.paper.block.CraftBlockSoundGroup;
import com.google.common.base.Preconditions;
import com.universeprojects.config.UniverseConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.SoundGroup;
import org.bukkit.TreeType;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftFluidCollisionMode;
import org.bukkit.craftbukkit.CraftSoundGroup;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.craftbukkit.util.CraftRayTraceResult;
import org.bukkit.craftbukkit.util.CraftVoxelShape;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BlockVector;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class CraftBlock
implements org.bukkit.block.Block {
    private final LevelAccessor world;
    private final BlockPos position;
    private static transient /* synthetic */ String ufxRBDhtnv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private CraftBlock(LevelAccessor levelAccessor, BlockPos blockPos) {
        this.world = levelAccessor;
        this.position = blockPos.immutable();
    }

    public static CraftBlock at(LevelAccessor levelAccessor, BlockPos blockPos) {
        return new CraftBlock(levelAccessor, blockPos);
    }

    public net.minecraft.world.level.block.state.BlockState getNMS() {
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
        return CraftLocation.toBukkit((Vec3i)this.position, this.getWorld());
    }

    @Override
    public Location getLocation(Location location) {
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

    public void setData(byte by) {
        this.setData(by, 3);
    }

    public void setData(byte by, boolean bl) {
        if (bl) {
            this.setData(by, 3);
        } else {
            this.setData(by, 2);
        }
    }

    private void setData(byte by, @Block.UpdateFlags int n) {
        LevelAccessor levelAccessor;
        if (UniverseConfig.enableParallelWorldTicking && (levelAccessor = this.world) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)levelAccessor;
            TickThread.ensureTickThread((Level)serverLevel, this.position, "Cannot modify world asynchronously");
        }
        this.world.setBlock(this.position, CraftMagicNumbers.getBlock(this.getType(), by), n);
    }

    @Override
    public byte getData() {
        net.minecraft.world.level.block.state.BlockState blockState = this.world.getBlockState(this.position);
        return CraftMagicNumbers.toLegacyData(blockState);
    }

    @Override
    public BlockData getBlockData() {
        return CraftBlockData.fromData(this.getNMS());
    }

    @Override
    public void setType(Material material) {
        this.setType(material, true);
    }

    @Override
    public void setType(Material material, boolean bl) {
        Preconditions.checkArgument(material != null, "Material cannot be null");
        this.setBlockData(material.createBlockData(), bl);
    }

    @Override
    public void setBlockData(BlockData blockData) {
        this.setBlockData(blockData, true);
    }

    @Override
    public void setBlockData(BlockData blockData, boolean bl) {
        Preconditions.checkArgument(blockData != null, "BlockData cannot be null");
        this.setBlockState(((CraftBlockData)blockData).getState(), bl);
    }

    boolean setBlockState(net.minecraft.world.level.block.state.BlockState blockState, boolean bl) {
        return CraftBlock.setBlockState(this.world, this.position, this.getNMS(), blockState, bl);
    }

    public static boolean setBlockState(LevelAccessor levelAccessor, BlockPos blockPos, net.minecraft.world.level.block.state.BlockState blockState, net.minecraft.world.level.block.state.BlockState blockState2, boolean bl) {
        if (UniverseConfig.enableParallelWorldTicking && levelAccessor instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)levelAccessor;
            TickThread.ensureTickThread((Level)serverLevel, blockPos, "Cannot modify world asynchronously");
        }
        if (blockState.hasBlockEntity() && blockState2.getBlock() != blockState.getBlock()) {
            if (levelAccessor instanceof Level) {
                ((Level)levelAccessor).removeBlockEntity(blockPos);
            } else {
                levelAccessor.setBlock(blockPos, Blocks.AIR.defaultBlockState(), 0);
            }
        }
        if (bl) {
            return levelAccessor.setBlock(blockPos, blockState2, 3);
        }
        boolean bl2 = levelAccessor.setBlock(blockPos, blockState2, 530);
        if (bl2 && levelAccessor instanceof Level) {
            levelAccessor.getMinecraftWorld().sendBlockUpdated(blockPos, blockState, blockState2, 3);
        }
        return bl2;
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

    public org.bukkit.block.Block getFace(BlockFace blockFace) {
        return this.getRelative(blockFace, 1);
    }

    public org.bukkit.block.Block getFace(BlockFace blockFace, int n) {
        return this.getRelative(blockFace, n);
    }

    @Override
    public org.bukkit.block.Block getRelative(int n, int n2, int n3) {
        return this.getWorld().getBlockAt(this.getX() + n, this.getY() + n2, this.getZ() + n3);
    }

    @Override
    public org.bukkit.block.Block getRelative(BlockFace blockFace) {
        return this.getRelative(blockFace, 1);
    }

    @Override
    public org.bukkit.block.Block getRelative(BlockFace blockFace, int n) {
        return this.getRelative(blockFace.getModX() * n, blockFace.getModY() * n, blockFace.getModZ() * n);
    }

    @Override
    public BlockFace getFace(org.bukkit.block.Block block) {
        BlockFace[] blockFaceArray;
        for (BlockFace blockFace : blockFaceArray = BlockFace.values()) {
            if (this.getX() + blockFace.getModX() != block.getX() || this.getY() + blockFace.getModY() != block.getY() || this.getZ() + blockFace.getModZ() != block.getZ()) continue;
            return blockFace;
        }
        return null;
    }

    public String toString() {
        return "CraftBlock{pos=" + String.valueOf(this.position) + ",type=" + String.valueOf(this.getType()) + ",data=" + String.valueOf(this.getNMS()) + ",fluid=" + String.valueOf(this.getNMSFluid()) + "}";
    }

    public static BlockFace notchToBlockFace(Direction direction) {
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
        }
        return BlockFace.SELF;
    }

    public static Direction blockFaceToNotch(BlockFace blockFace) {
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
        }
        return null;
    }

    @Override
    public BlockState getState() {
        return CraftBlockStates.getBlockState(this, !UniverseConfig.disableBlockSnapshotCreation);
    }

    @Override
    public BlockState getState(boolean bl) {
        return CraftBlockStates.getBlockState(this, bl);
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
    public void setBiome(Biome biome) {
        LevelAccessor levelAccessor;
        if (UniverseConfig.enableParallelWorldTicking && (levelAccessor = this.world) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)levelAccessor;
            TickThread.ensureTickThread((Level)serverLevel, this.position, "Cannot modify world asynchronously");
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

    public boolean equals(Object object) {
        boolean bl;
        if (object == this) {
            return true;
        }
        if (!(object instanceof CraftBlock)) {
            bl = false;
        } else {
            CraftBlock craftBlock = (CraftBlock)object;
            bl = this.position.equals(craftBlock.position) && this.getWorld().equals(craftBlock.getWorld());
        }
        return bl;
    }

    public int hashCode() {
        return this.position.hashCode() ^ this.getWorld().hashCode();
    }

    @Override
    public boolean isBlockFacePowered(BlockFace blockFace) {
        return this.world.getMinecraftWorld().hasSignal(this.position, CraftBlock.blockFaceToNotch(blockFace));
    }

    @Override
    public boolean isBlockFaceIndirectlyPowered(BlockFace blockFace) {
        int n = this.world.getMinecraftWorld().getSignal(this.position, CraftBlock.blockFaceToNotch(blockFace));
        org.bukkit.block.Block block = this.getRelative(blockFace);
        return block.getType() == Material.REDSTONE_WIRE ? Math.max(n, block.getData()) > 0 : n > 0;
    }

    @Override
    public int getBlockPower(BlockFace blockFace) {
        int n = 0;
        ServerLevel serverLevel = this.world.getMinecraftWorld();
        int n2 = this.getX();
        int n3 = this.getY();
        int n4 = this.getZ();
        if ((blockFace == BlockFace.DOWN || blockFace == BlockFace.SELF) && serverLevel.hasSignal(new BlockPos(n2, n3 - 1, n4), Direction.DOWN)) {
            n = CraftBlock.getPower(n, serverLevel.getBlockState(new BlockPos(n2, n3 - 1, n4)));
        }
        if ((blockFace == BlockFace.UP || blockFace == BlockFace.SELF) && serverLevel.hasSignal(new BlockPos(n2, n3 + 1, n4), Direction.UP)) {
            n = CraftBlock.getPower(n, serverLevel.getBlockState(new BlockPos(n2, n3 + 1, n4)));
        }
        if ((blockFace == BlockFace.EAST || blockFace == BlockFace.SELF) && serverLevel.hasSignal(new BlockPos(n2 + 1, n3, n4), Direction.EAST)) {
            n = CraftBlock.getPower(n, serverLevel.getBlockState(new BlockPos(n2 + 1, n3, n4)));
        }
        if ((blockFace == BlockFace.WEST || blockFace == BlockFace.SELF) && serverLevel.hasSignal(new BlockPos(n2 - 1, n3, n4), Direction.WEST)) {
            n = CraftBlock.getPower(n, serverLevel.getBlockState(new BlockPos(n2 - 1, n3, n4)));
        }
        if ((blockFace == BlockFace.NORTH || blockFace == BlockFace.SELF) && serverLevel.hasSignal(new BlockPos(n2, n3, n4 - 1), Direction.NORTH)) {
            n = CraftBlock.getPower(n, serverLevel.getBlockState(new BlockPos(n2, n3, n4 - 1)));
        }
        if ((blockFace == BlockFace.SOUTH || blockFace == BlockFace.SELF) && serverLevel.hasSignal(new BlockPos(n2, n3, n4 + 1), Direction.SOUTH)) {
            n = CraftBlock.getPower(n, serverLevel.getBlockState(new BlockPos(n2, n3, n4 + 1)));
        }
        return n > 0 ? n : ((blockFace == BlockFace.SELF ? !this.isBlockIndirectlyPowered() : !this.isBlockFaceIndirectlyPowered(blockFace)) ? 0 : 15);
    }

    private static int getPower(int n, net.minecraft.world.level.block.state.BlockState blockState) {
        return !blockState.is(Blocks.REDSTONE_WIRE) ? n : Math.max(blockState.getValue(RedStoneWireBlock.POWER), n);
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
    public boolean breakNaturally(ItemStack itemStack) {
        return this.breakNaturally(itemStack, false);
    }

    @Override
    public boolean breakNaturally(boolean bl, boolean bl2) {
        return this.breakNaturally(null, bl, bl2);
    }

    @Override
    public boolean breakNaturally(ItemStack itemStack, boolean bl, boolean bl2) {
        return this.breakNaturally(itemStack, bl, bl2, false);
    }

    @Override
    public boolean breakNaturally(ItemStack itemStack, boolean bl, boolean bl2, boolean bl3) {
        boolean bl4;
        Object object;
        Object object2;
        if (UniverseConfig.enableParallelWorldTicking && (object2 = this.world) instanceof ServerLevel) {
            object = (ServerLevel)object2;
            TickThread.ensureTickThread((Level)object, this.position, "Cannot modify world asynchronously");
        }
        object = this.getNMS();
        object2 = ((BlockBehaviour.BlockStateBase)object).getBlock();
        net.minecraft.world.item.ItemStack itemStack2 = CraftItemStack.asNMSCopy(itemStack);
        boolean bl5 = false;
        if (object2 != Blocks.AIR && (itemStack == null || !((BlockBehaviour.BlockStateBase)object).requiresCorrectToolForDrops() || itemStack2.isCorrectToolForDrops((net.minecraft.world.level.block.state.BlockState)object))) {
            Block.dropResources((net.minecraft.world.level.block.state.BlockState)object, this.world.getMinecraftWorld(), this.position, this.world.getBlockEntity(this.position), null, itemStack2, false);
            if (bl2) {
                ((Block)object2).popExperience(this.world.getMinecraftWorld(), this.position, ((Block)object2).getExpDrop((net.minecraft.world.level.block.state.BlockState)object, this.world.getMinecraftWorld(), this.position, itemStack2, true));
            }
            bl5 = true;
        }
        if (bl5 && bl || bl3 && object2 != Blocks.AIR) {
            if (((BlockBehaviour.BlockStateBase)object).getBlock() instanceof BaseFireBlock) {
                this.world.levelEvent(1009, this.position, 0);
            } else {
                this.world.levelEvent(2001, this.position, Block.getId((net.minecraft.world.level.block.state.BlockState)object));
            }
        }
        if (bl4 = this.world.removeBlock(this.position, false)) {
            ((Block)object2).destroy(this.world, this.position, (net.minecraft.world.level.block.state.BlockState)object);
        }
        if (bl5) {
            if (object2 instanceof IceBlock) {
                IceBlock iceBlock = (IceBlock)object2;
                iceBlock.afterDestroy(this.world.getMinecraftWorld(), this.position, itemStack2);
            } else if (object2 instanceof TurtleEggBlock) {
                TurtleEggBlock turtleEggBlock = (TurtleEggBlock)object2;
                turtleEggBlock.decreaseEggs(this.world.getMinecraftWorld(), this.position, (net.minecraft.world.level.block.state.BlockState)object);
            }
        }
        return bl4 && bl5;
    }

    @Override
    public boolean applyBoneMeal(BlockFace blockFace) {
        Object object;
        Object object2;
        if (UniverseConfig.enableParallelWorldTicking && (object2 = this.world) instanceof ServerLevel) {
            object = (ServerLevel)object2;
            TickThread.ensureTickThread((Level)object, this.position, "Cannot modify world asynchronously");
        }
        object = CraftBlock.blockFaceToNotch(blockFace);
        object2 = null;
        ServerLevel serverLevel = this.getCraftWorld().getHandle();
        UseOnContext useOnContext = new UseOnContext(serverLevel, null, InteractionHand.MAIN_HAND, Items.BONE_MEAL.getDefaultInstance(), new BlockHitResult(Vec3.ZERO, (Direction)object, this.getPosition(), false));
        serverLevel.captureTreeGeneration = true;
        InteractionResult interactionResult = BoneMealItem.applyBonemeal(useOnContext);
        serverLevel.captureTreeGeneration = false;
        if (!serverLevel.capturedBlockStates.isEmpty()) {
            TreeType treeType;
            TreeType treeType2 = treeType = UniverseConfig.enableParallelWorldTicking ? SaplingBlock.treeTypeLocal.get() : SaplingBlock.treeType;
            if (UniverseConfig.enableParallelWorldTicking) {
                SaplingBlock.treeTypeLocal.set(null);
            } else {
                SaplingBlock.treeType = null;
            }
            ArrayList<BlockState> arrayList = new ArrayList<BlockState>(serverLevel.capturedBlockStates.values());
            serverLevel.capturedBlockStates.clear();
            StructureGrowEvent structureGrowEvent = null;
            if (treeType != null) {
                structureGrowEvent = new StructureGrowEvent(this.getLocation(), treeType, true, null, arrayList);
                Bukkit.getPluginManager().callEvent(structureGrowEvent);
            }
            object2 = new BlockFertilizeEvent(CraftBlock.at(serverLevel, this.getPosition()), null, arrayList);
            ((BlockFertilizeEvent)object2).setCancelled(structureGrowEvent != null && structureGrowEvent.isCancelled());
            Bukkit.getPluginManager().callEvent((Event)object2);
            if (!((BlockFertilizeEvent)object2).isCancelled()) {
                for (BlockState blockState : arrayList) {
                    CraftBlockState craftBlockState = (CraftBlockState)blockState;
                    craftBlockState.place(craftBlockState.getFlags());
                    serverLevel.checkCapturedTreeStateForObserverNotify(this.position, craftBlockState);
                }
            }
        }
        return interactionResult == InteractionResult.SUCCESS && (object2 == null || !((BlockFertilizeEvent)object2).isCancelled());
    }

    @Override
    public Collection<ItemStack> getDrops() {
        return this.getDrops(null);
    }

    @Override
    public Collection<ItemStack> getDrops(ItemStack itemStack) {
        return this.getDrops(itemStack, null);
    }

    @Override
    public Collection<ItemStack> getDrops(ItemStack itemStack, Entity entity) {
        net.minecraft.world.level.block.state.BlockState blockState = this.getNMS();
        net.minecraft.world.item.ItemStack itemStack2 = CraftItemStack.asNMSCopy(itemStack);
        return itemStack != null && !CraftBlockData.isPreferredTool(blockState, itemStack2) ? Collections.emptyList() : (Collection)Block.getDrops(blockState, this.world.getMinecraftWorld(), this.position, this.world.getBlockEntity(this.position), entity == null ? null : ((CraftEntity)entity).getHandle(), itemStack2).stream().map(CraftItemStack::asBukkitCopy).collect(Collectors.toList());
    }

    @Override
    public boolean isPreferredTool(ItemStack itemStack) {
        net.minecraft.world.level.block.state.BlockState blockState = this.getNMS();
        net.minecraft.world.item.ItemStack itemStack2 = CraftItemStack.asNMSCopy(itemStack);
        return CraftBlockData.isPreferredTool(blockState, itemStack2);
    }

    @Override
    public float getBreakSpeed(Player player) {
        Preconditions.checkArgument(player != null, "player cannot be null");
        return this.getNMS().getDestroyProgress(((CraftPlayer)player).getHandle(), this.world, this.position);
    }

    @Override
    public void setMetadata(String string, MetadataValue metadataValue) {
        this.getCraftWorld().getBlockMetadata().setMetadata(this, string, metadataValue);
    }

    @Override
    public List<MetadataValue> getMetadata(String string) {
        return this.getCraftWorld().getBlockMetadata().getMetadata(this, string);
    }

    @Override
    public boolean hasMetadata(String string) {
        return this.getCraftWorld().getBlockMetadata().hasMetadata(this, string);
    }

    @Override
    public void removeMetadata(String string, Plugin plugin) {
        this.getCraftWorld().getBlockMetadata().removeMetadata(this, string, plugin);
    }

    @Override
    public boolean isPassable() {
        return this.getNMS().getCollisionShape(this.world, this.position).isEmpty();
    }

    @Override
    public RayTraceResult rayTrace(Location location, Vector vector, double d, FluidCollisionMode fluidCollisionMode) {
        Preconditions.checkArgument(location != null, "Location start cannot be null");
        Preconditions.checkArgument(this.getWorld().equals(location.getWorld()), "Location start cannot be a different world");
        location.checkFinite();
        Preconditions.checkArgument(vector != null, "Vector direction cannot be null");
        vector.checkFinite();
        Preconditions.checkArgument(vector.lengthSquared() > 0.0, "Direction's magnitude (%s) must be greater than 0", (Object)vector.lengthSquared());
        Preconditions.checkArgument(fluidCollisionMode != null, "FluidCollisionMode cannot be null");
        if (d < 0.0) {
            return null;
        }
        Vector vector2 = vector.clone().normalize().multiply(d);
        Vec3 vec3 = CraftLocation.toVec3(location);
        Vec3 vec32 = vec3.add(vector2.getX(), vector2.getY(), vector2.getZ());
        BlockHitResult blockHitResult = this.world.clip(new ClipContext(vec3, vec32, ClipContext.Block.OUTLINE, CraftFluidCollisionMode.toFluid(fluidCollisionMode), CollisionContext.empty()), this.position);
        return CraftRayTraceResult.convertFromInternal(this.world, blockHitResult);
    }

    @Override
    public BoundingBox getBoundingBox() {
        VoxelShape voxelShape = this.getNMS().getShape(this.world, this.position);
        if (voxelShape.isEmpty()) {
            return new BoundingBox();
        }
        AABB aABB = voxelShape.bounds();
        return new BoundingBox((double)this.getX() + aABB.minX, (double)this.getY() + aABB.minY, (double)this.getZ() + aABB.minZ, (double)this.getX() + aABB.maxX, (double)this.getY() + aABB.maxY, (double)this.getZ() + aABB.maxZ);
    }

    @Override
    public org.bukkit.util.VoxelShape getCollisionShape() {
        VoxelShape voxelShape = this.getNMS().getCollisionShape(this.world, this.position);
        return new CraftVoxelShape(voxelShape);
    }

    @Override
    public boolean canPlace(BlockData blockData) {
        Preconditions.checkArgument(blockData != null, "BlockData cannot be null");
        net.minecraft.world.level.block.state.BlockState blockState = ((CraftBlockData)blockData).getState();
        ServerLevel serverLevel = this.world.getMinecraftWorld();
        return blockState.canSurvive(serverLevel, this.position);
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
    public boolean isValidTool(ItemStack itemStack) {
        return this.getDrops(itemStack).size() != 0;
    }

    @Override
    public void tick() {
        ServerLevel serverLevel;
        LevelAccessor levelAccessor;
        if (UniverseConfig.enableParallelWorldTicking && (levelAccessor = this.world) instanceof ServerLevel) {
            serverLevel = (ServerLevel)levelAccessor;
            TickThread.ensureTickThread((Level)serverLevel, this.position, "Cannot modify world asynchronously");
        }
        serverLevel = this.world.getMinecraftWorld();
        this.getNMS().tick(serverLevel, this.position, serverLevel.random);
    }

    @Override
    public void fluidTick() {
        this.getNMSFluid().tick(this.world.getMinecraftWorld(), this.position, this.getNMS());
    }

    @Override
    public void randomTick() {
        ServerLevel serverLevel = this.world.getMinecraftWorld();
        this.getNMS().randomTick(serverLevel, this.position, serverLevel.random);
    }
}

