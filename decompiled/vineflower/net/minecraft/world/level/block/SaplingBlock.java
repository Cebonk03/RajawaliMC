package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.universeprojects.config.UniverseConfig;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.TreeType;
import org.bukkit.block.BlockState;
import org.bukkit.craftbukkit.block.CraftBlockState;
import org.bukkit.craftbukkit.util.CraftLocation;
import org.bukkit.event.world.StructureGrowEvent;

public class SaplingBlock extends VegetationBlock implements BonemealableBlock {
   public static final MapCodec<SaplingBlock> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(TreeGrower.CODEC.fieldOf("tree").forGetter(saplingBlock -> saplingBlock.treeGrower), propertiesCodec())
         .apply(instance, SaplingBlock::new)
   );
   public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
   private static final VoxelShape SHAPE = Block.column(12.0, 0.0, 12.0);
   protected final TreeGrower treeGrower;
   @Nullable
   public static TreeType treeType;
   public static ThreadLocal<TreeType> treeTypeLocal = new ThreadLocal<>();

   @Override
   public MapCodec<? extends SaplingBlock> codec() {
      return CODEC;
   }

   protected SaplingBlock(TreeGrower treeGrower, BlockBehaviour.Properties properties) {
      super(properties);
      this.treeGrower = treeGrower;
      this.registerDefaultState(super.stateDefinition.any().setValue(STAGE, 0));
   }

   @Override
   protected VoxelShape getShape(net.minecraft.world.level.block.state.BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   protected void randomTick(net.minecraft.world.level.block.state.BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextFloat() < level.spigotConfig.saplingModifier / 700.0F) {
         this.advanceTree(level, pos, state, random);
      }
   }

   public void advanceTree(ServerLevel level, BlockPos pos, net.minecraft.world.level.block.state.BlockState state, RandomSource random) {
      if (state.getValue(STAGE) == 0) {
         level.setBlock(pos, state.cycle(STAGE), 260);
      } else if (level.captureTreeGeneration) {
         this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
      } else {
         level.captureTreeGeneration = true;
         this.treeGrower.growTree(level, level.getChunkSource().getGenerator(), pos, state, random);
         level.captureTreeGeneration = false;
         if (!level.capturedBlockStates.isEmpty()) {
            TreeType treeType = UniverseConfig.enableParallelWorldTicking ? treeTypeLocal.get() : SaplingBlock.treeType;
            if (UniverseConfig.enableParallelWorldTicking) {
               treeTypeLocal.set(null);
            } else {
               SaplingBlock.treeType = null;
            }

            Location location = CraftLocation.toBukkit(pos, level);
            List<BlockState> blocks = new ArrayList<>(level.capturedBlockStates.values());
            level.capturedBlockStates.clear();
            StructureGrowEvent event = null;
            if (treeType != null) {
               event = new StructureGrowEvent(location, treeType, false, null, blocks);
               Bukkit.getPluginManager().callEvent(event);
            }

            if (event == null || !event.isCancelled()) {
               for (BlockState blockstate : blocks) {
                  CraftBlockState craftBlockState = (CraftBlockState)blockstate;
                  craftBlockState.place(craftBlockState.getFlags());
                  level.checkCapturedTreeStateForObserverNotify(pos, craftBlockState);
               }
            }
         }
      }
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      return true;
   }

   @Override
   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      return level.random.nextFloat() < 0.45;
   }

   @Override
   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
      this.advanceTree(level, pos, state, random);
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> builder) {
      builder.add(STAGE);
   }
}
