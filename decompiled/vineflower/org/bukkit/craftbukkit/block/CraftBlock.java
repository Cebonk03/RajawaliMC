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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.TurtleEggBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftFluidCollisionMode;
import org.bukkit.craftbukkit.CraftSoundGroup;
import org.bukkit.craftbukkit.CraftWorld;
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
import org.bukkit.event.block.BlockFertilizeEvent;
import org.bukkit.event.world.StructureGrowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BlockVector;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public class CraftBlock implements Block {
   private final LevelAccessor world;
   private final BlockPos position;

   private CraftBlock(LevelAccessor var1, BlockPos var2) {
      this.world = var1;
      this.position = var2.immutable();
   }

   public static CraftBlock at(LevelAccessor var0, BlockPos var1) {
      return new CraftBlock(var0, var1);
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
   public Location getLocation(Location var1) {
      if (var1 != null) {
         var1.setWorld(this.getWorld());
         var1.setX(this.position.getX());
         var1.setY(this.position.getY());
         var1.setZ(this.position.getZ());
         var1.setYaw(0.0F);
         var1.setPitch(0.0F);
      }

      return var1;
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

   public void setData(byte var1) {
      this.setData(var1, 3);
   }

   public void setData(byte var1, boolean var2) {
      if (var2) {
         this.setData(var1, 3);
      } else {
         this.setData(var1, 2);
      }
   }

   private void setData(byte var1, @net.minecraft.world.level.block.Block.UpdateFlags int var2) {
      if (UniverseConfig.enableParallelWorldTicking && this.world instanceof ServerLevel var3) {
         TickThread.ensureTickThread(var3, this.position, "Cannot modify world asynchronously");
      }

      this.world.setBlock(this.position, CraftMagicNumbers.getBlock(this.getType(), var1), var2);
   }

   @Override
   public byte getData() {
      BlockState var1 = this.world.getBlockState(this.position);
      return CraftMagicNumbers.toLegacyData(var1);
   }

   @Override
   public BlockData getBlockData() {
      return CraftBlockData.fromData(this.getNMS());
   }

   @Override
   public void setType(Material var1) {
      this.setType(var1, true);
   }

   @Override
   public void setType(Material var1, boolean var2) {
      Preconditions.checkArgument(var1 != null, "Material cannot be null");
      this.setBlockData(var1.createBlockData(), var2);
   }

   @Override
   public void setBlockData(BlockData var1) {
      this.setBlockData(var1, true);
   }

   @Override
   public void setBlockData(BlockData var1, boolean var2) {
      Preconditions.checkArgument(var1 != null, "BlockData cannot be null");
      this.setBlockState(((CraftBlockData)var1).getState(), var2);
   }

   boolean setBlockState(BlockState var1, boolean var2) {
      return setBlockState(this.world, this.position, this.getNMS(), var1, var2);
   }

   public static boolean setBlockState(LevelAccessor var0, BlockPos var1, BlockState var2, BlockState var3, boolean var4) {
      if (UniverseConfig.enableParallelWorldTicking && var0 instanceof ServerLevel var5) {
         TickThread.ensureTickThread(var5, var1, "Cannot modify world asynchronously");
      }

      if (var2.hasBlockEntity() && var3.getBlock() != var2.getBlock()) {
         if (var0 instanceof Level) {
            ((Level)var0).removeBlockEntity(var1);
         } else {
            var0.setBlock(var1, Blocks.AIR.defaultBlockState(), 0);
         }
      }

      if (var4) {
         return var0.setBlock(var1, var3, 3);
      }

      boolean var6 = var0.setBlock(var1, var3, 530);
      if (var6 && var0 instanceof Level) {
         var0.getMinecraftWorld().sendBlockUpdated(var1, var2, var3, 3);
      }

      return var6;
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

   public Block getFace(BlockFace var1) {
      return this.getRelative(var1, 1);
   }

   public Block getFace(BlockFace var1, int var2) {
      return this.getRelative(var1, var2);
   }

   @Override
   public Block getRelative(int var1, int var2, int var3) {
      return this.getWorld().getBlockAt(this.getX() + var1, this.getY() + var2, this.getZ() + var3);
   }

   @Override
   public Block getRelative(BlockFace var1) {
      return this.getRelative(var1, 1);
   }

   @Override
   public Block getRelative(BlockFace var1, int var2) {
      return this.getRelative(var1.getModX() * var2, var1.getModY() * var2, var1.getModZ() * var2);
   }

   @Override
   public BlockFace getFace(Block var1) {
      BlockFace[] var2 = BlockFace.values();

      for (BlockFace var6 : var2) {
         if (this.getX() + var6.getModX() == var1.getX() && this.getY() + var6.getModY() == var1.getY() && this.getZ() + var6.getModZ() == var1.getZ()) {
            return var6;
         }
      }

      return null;
   }

   @Override
   public String toString() {
      return "CraftBlock{pos=" + this.position + ",type=" + this.getType() + ",data=" + this.getNMS() + ",fluid=" + this.getNMSFluid() + "}";
   }

   public static BlockFace notchToBlockFace(Direction var0) {
      if (var0 == null) {
         return BlockFace.SELF;
      }

      switch (var0) {
         case DOWN:
            return BlockFace.DOWN;
         case UP:
            return BlockFace.UP;
         case NORTH:
            return BlockFace.NORTH;
         case SOUTH:
            return BlockFace.SOUTH;
         case WEST:
            return BlockFace.WEST;
         case EAST:
            return BlockFace.EAST;
         default:
            return BlockFace.SELF;
      }
   }

   public static Direction blockFaceToNotch(BlockFace var0) {
      if (var0 == null) {
         return null;
      }

      switch (var0) {
         case DOWN:
            return Direction.DOWN;
         case UP:
            return Direction.UP;
         case NORTH:
            return Direction.NORTH;
         case SOUTH:
            return Direction.SOUTH;
         case WEST:
            return Direction.WEST;
         case EAST:
            return Direction.EAST;
         default:
            return null;
      }
   }

   @Override
   public org.bukkit.block.BlockState getState() {
      return CraftBlockStates.getBlockState(this, !UniverseConfig.disableBlockSnapshotCreation);
   }

   @Override
   public org.bukkit.block.BlockState getState(boolean var1) {
      return CraftBlockStates.getBlockState(this, var1);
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
   public void setBiome(Biome var1) {
      if (UniverseConfig.enableParallelWorldTicking && this.world instanceof ServerLevel var2) {
         TickThread.ensureTickThread(var2, this.position, "Cannot modify world asynchronously");
      }

      this.getWorld().setBiome(this.getX(), this.getY(), this.getZ(), var1);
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
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else {
         return var1 instanceof CraftBlock var2 ? this.position.equals(var2.position) && this.getWorld().equals(var2.getWorld()) : false;
      }
   }

   @Override
   public int hashCode() {
      return this.position.hashCode() ^ this.getWorld().hashCode();
   }

   @Override
   public boolean isBlockFacePowered(BlockFace var1) {
      return this.world.getMinecraftWorld().hasSignal(this.position, blockFaceToNotch(var1));
   }

   @Override
   public boolean isBlockFaceIndirectlyPowered(BlockFace var1) {
      int var2 = this.world.getMinecraftWorld().getSignal(this.position, blockFaceToNotch(var1));
      Block var3 = this.getRelative(var1);
      return var3.getType() == Material.REDSTONE_WIRE ? Math.max(var2, var3.getData()) > 0 : var2 > 0;
   }

   @Override
   public int getBlockPower(BlockFace var1) {
      int var2 = 0;
      ServerLevel var3 = this.world.getMinecraftWorld();
      int var4 = this.getX();
      int var5 = this.getY();
      int var6 = this.getZ();
      if ((var1 == BlockFace.DOWN || var1 == BlockFace.SELF) && var3.hasSignal(new BlockPos(var4, var5 - 1, var6), Direction.DOWN)) {
         var2 = getPower(var2, var3.getBlockState(new BlockPos(var4, var5 - 1, var6)));
      }

      if ((var1 == BlockFace.UP || var1 == BlockFace.SELF) && var3.hasSignal(new BlockPos(var4, var5 + 1, var6), Direction.UP)) {
         var2 = getPower(var2, var3.getBlockState(new BlockPos(var4, var5 + 1, var6)));
      }

      if ((var1 == BlockFace.EAST || var1 == BlockFace.SELF) && var3.hasSignal(new BlockPos(var4 + 1, var5, var6), Direction.EAST)) {
         var2 = getPower(var2, var3.getBlockState(new BlockPos(var4 + 1, var5, var6)));
      }

      if ((var1 == BlockFace.WEST || var1 == BlockFace.SELF) && var3.hasSignal(new BlockPos(var4 - 1, var5, var6), Direction.WEST)) {
         var2 = getPower(var2, var3.getBlockState(new BlockPos(var4 - 1, var5, var6)));
      }

      if ((var1 == BlockFace.NORTH || var1 == BlockFace.SELF) && var3.hasSignal(new BlockPos(var4, var5, var6 - 1), Direction.NORTH)) {
         var2 = getPower(var2, var3.getBlockState(new BlockPos(var4, var5, var6 - 1)));
      }

      if ((var1 == BlockFace.SOUTH || var1 == BlockFace.SELF) && var3.hasSignal(new BlockPos(var4, var5, var6 + 1), Direction.SOUTH)) {
         var2 = getPower(var2, var3.getBlockState(new BlockPos(var4, var5, var6 + 1)));
      }

      return var2 > 0 ? var2 : ((var1 == BlockFace.SELF ? this.isBlockIndirectlyPowered() : this.isBlockFaceIndirectlyPowered(var1)) ? 15 : 0);
   }

   private static int getPower(int var0, BlockState var1) {
      return !var1.is(Blocks.REDSTONE_WIRE) ? var0 : Math.max(var1.getValue(RedStoneWireBlock.POWER), var0);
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
   public boolean breakNaturally(ItemStack var1) {
      return this.breakNaturally(var1, false);
   }

   @Override
   public boolean breakNaturally(boolean var1, boolean var2) {
      return this.breakNaturally(null, var1, var2);
   }

   @Override
   public boolean breakNaturally(ItemStack var1, boolean var2, boolean var3) {
      return this.breakNaturally(var1, var2, var3, false);
   }

   @Override
   public boolean breakNaturally(ItemStack var1, boolean var2, boolean var3, boolean var4) {
      if (UniverseConfig.enableParallelWorldTicking && this.world instanceof ServerLevel var5) {
         TickThread.ensureTickThread(var5, this.position, "Cannot modify world asynchronously");
      }

      BlockState var12 = this.getNMS();
      net.minecraft.world.level.block.Block var13 = var12.getBlock();
      net.minecraft.world.item.ItemStack var7 = CraftItemStack.asNMSCopy(var1);
      boolean var8 = false;
      if (var13 != Blocks.AIR && (var1 == null || !var12.requiresCorrectToolForDrops() || var7.isCorrectToolForDrops(var12))) {
         net.minecraft.world.level.block.Block.dropResources(
            var12, this.world.getMinecraftWorld(), this.position, this.world.getBlockEntity(this.position), null, var7, false
         );
         if (var3) {
            var13.popExperience(
               this.world.getMinecraftWorld(), this.position, var13.getExpDrop(var12, this.world.getMinecraftWorld(), this.position, var7, true)
            );
         }

         var8 = true;
      }

      if (var8 && var2 || var4 && var13 != Blocks.AIR) {
         if (var12.getBlock() instanceof BaseFireBlock) {
            this.world.levelEvent(1009, this.position, 0);
         } else {
            this.world.levelEvent(2001, this.position, net.minecraft.world.level.block.Block.getId(var12));
         }
      }

      boolean var9 = this.world.removeBlock(this.position, false);
      if (var9) {
         var13.destroy(this.world, this.position, var12);
      }

      if (var8) {
         if (var13 instanceof IceBlock var10) {
            var10.afterDestroy(this.world.getMinecraftWorld(), this.position, var7);
         } else if (var13 instanceof TurtleEggBlock var11) {
            var11.decreaseEggs(this.world.getMinecraftWorld(), this.position, var12);
         }
      }

      return var9 && var8;
   }

   @Override
   public boolean applyBoneMeal(BlockFace var1) {
      if (UniverseConfig.enableParallelWorldTicking && this.world instanceof ServerLevel var2) {
         TickThread.ensureTickThread(var2, this.position, "Cannot modify world asynchronously");
      }

      Direction var13 = blockFaceToNotch(var1);
      BlockFertilizeEvent var14 = null;
      ServerLevel var4 = this.getCraftWorld().getHandle();
      UseOnContext var5 = new UseOnContext(
         var4, null, InteractionHand.MAIN_HAND, Items.BONE_MEAL.getDefaultInstance(), new BlockHitResult(Vec3.ZERO, var13, this.getPosition(), false)
      );
      var4.captureTreeGeneration = true;
      InteractionResult var6 = BoneMealItem.applyBonemeal(var5);
      var4.captureTreeGeneration = false;
      if (!var4.capturedBlockStates.isEmpty()) {
         TreeType var7 = UniverseConfig.enableParallelWorldTicking ? SaplingBlock.treeTypeLocal.get() : SaplingBlock.treeType;
         if (UniverseConfig.enableParallelWorldTicking) {
            SaplingBlock.treeTypeLocal.set(null);
         } else {
            SaplingBlock.treeType = null;
         }

         ArrayList var8 = new ArrayList<>(var4.capturedBlockStates.values());
         var4.capturedBlockStates.clear();
         StructureGrowEvent var9 = null;
         if (var7 != null) {
            var9 = new StructureGrowEvent(this.getLocation(), var7, true, null, var8);
            Bukkit.getPluginManager().callEvent(var9);
         }

         var14 = new BlockFertilizeEvent(at(var4, this.getPosition()), null, var8);
         var14.setCancelled(var9 != null && var9.isCancelled());
         Bukkit.getPluginManager().callEvent(var14);
         if (!var14.isCancelled()) {
            for (org.bukkit.block.BlockState var11 : var8) {
               CraftBlockState var12 = (CraftBlockState)var11;
               var12.place(var12.getFlags());
               var4.checkCapturedTreeStateForObserverNotify(this.position, var12);
            }
         }
      }

      return var6 == InteractionResult.SUCCESS && (var14 == null || !var14.isCancelled());
   }

   @Override
   public Collection<ItemStack> getDrops() {
      return this.getDrops(null);
   }

   @Override
   public Collection<ItemStack> getDrops(ItemStack var1) {
      return this.getDrops(var1, null);
   }

   @Override
   public Collection<ItemStack> getDrops(ItemStack var1, Entity var2) {
      BlockState var3 = this.getNMS();
      net.minecraft.world.item.ItemStack var4 = CraftItemStack.asNMSCopy(var1);
      return var1 != null && !CraftBlockData.isPreferredTool(var3, var4)
         ? Collections.emptyList()
         : net.minecraft.world.level.block.Block.getDrops(
               var3,
               this.world.getMinecraftWorld(),
               this.position,
               this.world.getBlockEntity(this.position),
               var2 == null ? null : ((CraftEntity)var2).getHandle(),
               var4
            )
            .stream()
            .map(CraftItemStack::asBukkitCopy)
            .collect(Collectors.toList());
   }

   @Override
   public boolean isPreferredTool(ItemStack var1) {
      BlockState var2 = this.getNMS();
      net.minecraft.world.item.ItemStack var3 = CraftItemStack.asNMSCopy(var1);
      return CraftBlockData.isPreferredTool(var2, var3);
   }

   @Override
   public float getBreakSpeed(Player var1) {
      Preconditions.checkArgument(var1 != null, "player cannot be null");
      return this.getNMS().getDestroyProgress(((CraftPlayer)var1).getHandle(), this.world, this.position);
   }

   @Override
   public void setMetadata(String var1, MetadataValue var2) {
      this.getCraftWorld().getBlockMetadata().setMetadata(this, var1, var2);
   }

   @Override
   public List<MetadataValue> getMetadata(String var1) {
      return this.getCraftWorld().getBlockMetadata().getMetadata(this, var1);
   }

   @Override
   public boolean hasMetadata(String var1) {
      return this.getCraftWorld().getBlockMetadata().hasMetadata(this, var1);
   }

   @Override
   public void removeMetadata(String var1, Plugin var2) {
      this.getCraftWorld().getBlockMetadata().removeMetadata(this, var1, var2);
   }

   @Override
   public boolean isPassable() {
      return this.getNMS().getCollisionShape(this.world, this.position).isEmpty();
   }

   @Override
   public RayTraceResult rayTrace(Location var1, Vector var2, double var3, FluidCollisionMode var5) {
      Preconditions.checkArgument(var1 != null, "Location start cannot be null");
      Preconditions.checkArgument(this.getWorld().equals(var1.getWorld()), "Location start cannot be a different world");
      var1.checkFinite();
      Preconditions.checkArgument(var2 != null, "Vector direction cannot be null");
      var2.checkFinite();
      Preconditions.checkArgument(var2.lengthSquared() > 0.0, "Direction's magnitude (%s) must be greater than 0", var2.lengthSquared());
      Preconditions.checkArgument(var5 != null, "FluidCollisionMode cannot be null");
      if (var3 < 0.0) {
         return null;
      }

      Vector var6 = var2.clone().normalize().multiply(var3);
      Vec3 var7 = CraftLocation.toVec3(var1);
      Vec3 var8 = var7.add(var6.getX(), var6.getY(), var6.getZ());
      BlockHitResult var9 = this.world
         .clip(new ClipContext(var7, var8, ClipContext.Block.OUTLINE, CraftFluidCollisionMode.toFluid(var5), CollisionContext.empty()), this.position);
      return CraftRayTraceResult.convertFromInternal(this.world, var9);
   }

   @Override
   public BoundingBox getBoundingBox() {
      VoxelShape var1 = this.getNMS().getShape(this.world, this.position);
      if (var1.isEmpty()) {
         return new BoundingBox();
      }

      AABB var2 = var1.bounds();
      return new BoundingBox(
         this.getX() + var2.minX, this.getY() + var2.minY, this.getZ() + var2.minZ, this.getX() + var2.maxX, this.getY() + var2.maxY, this.getZ() + var2.maxZ
      );
   }

   @Override
   public org.bukkit.util.VoxelShape getCollisionShape() {
      VoxelShape var1 = this.getNMS().getCollisionShape(this.world, this.position);
      return new CraftVoxelShape(var1);
   }

   @Override
   public boolean canPlace(BlockData var1) {
      Preconditions.checkArgument(var1 != null, "BlockData cannot be null");
      BlockState var2 = ((CraftBlockData)var1).getState();
      ServerLevel var3 = this.world.getMinecraftWorld();
      return var2.canSurvive(var3, this.position);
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
   public boolean isValidTool(ItemStack var1) {
      return this.getDrops(var1).size() != 0;
   }

   @Override
   public void tick() {
      if (UniverseConfig.enableParallelWorldTicking && this.world instanceof ServerLevel var1) {
         TickThread.ensureTickThread(var1, this.position, "Cannot modify world asynchronously");
      }

      ServerLevel var3 = this.world.getMinecraftWorld();
      this.getNMS().tick(var3, this.position, var3.random);
   }

   @Override
   public void fluidTick() {
      this.getNMSFluid().tick(this.world.getMinecraftWorld(), this.position, this.getNMS());
   }

   @Override
   public void randomTick() {
      ServerLevel var1 = this.world.getMinecraftWorld();
      this.getNMS().randomTick(var1, this.position, var1.random);
   }
}
