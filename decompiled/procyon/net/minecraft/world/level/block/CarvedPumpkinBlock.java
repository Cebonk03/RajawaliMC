// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import java.util.Iterator;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.event.entity.CreatureSpawnEvent;
import java.util.Optional;
import net.minecraft.world.item.HoneycombItem;
import com.google.common.collect.BiMap;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class CarvedPumpkinBlock extends HorizontalDirectionalBlock
{
    public static final MapCodec<CarvedPumpkinBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private BlockPattern snowGolemBase;
    private BlockPattern snowGolemFull;
    private BlockPattern ironGolemBase;
    private BlockPattern ironGolemFull;
    private BlockPattern copperGolemBase;
    private BlockPattern copperGolemFull;
    private static final Predicate<BlockState> PUMPKINS_PREDICATE;
    
    public MapCodec<? extends CarvedPumpkinBlock> codec() {
        return CarvedPumpkinBlock.CODEC;
    }
    
    protected CarvedPumpkinBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(CarvedPumpkinBlock.FACING, Direction.NORTH));
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is(state.getBlock())) {
            this.trySpawnGolem(level, pos);
        }
    }
    
    public boolean canSpawnGolem(final LevelReader level, final BlockPos pos) {
        return this.getOrCreateSnowGolemBase().find(level, pos) != null || this.getOrCreateIronGolemBase().find(level, pos) != null || this.getOrCreateCopperGolemBase().find(level, pos) != null;
    }
    
    private void trySpawnGolem(final Level level, final BlockPos pos) {
        final BlockPattern.BlockPatternMatch blockPatternMatch = this.getOrCreateSnowGolemFull().find(level, pos);
        if (blockPatternMatch != null) {
            final SnowGolem snowGolem = EntityType.SNOW_GOLEM.create(level, EntitySpawnReason.TRIGGERED);
            if (snowGolem != null) {
                spawnGolemInWorld(level, blockPatternMatch, snowGolem, blockPatternMatch.getBlock(0, 2, 0).getPos());
                return;
            }
        }
        final BlockPattern.BlockPatternMatch blockPatternMatch2 = this.getOrCreateIronGolemFull().find(level, pos);
        if (blockPatternMatch2 != null) {
            final IronGolem ironGolem = EntityType.IRON_GOLEM.create(level, EntitySpawnReason.TRIGGERED);
            if (ironGolem != null) {
                ironGolem.setPlayerCreated(true);
                spawnGolemInWorld(level, blockPatternMatch2, ironGolem, blockPatternMatch2.getBlock(1, 2, 0).getPos());
                return;
            }
        }
        final BlockPattern.BlockPatternMatch blockPatternMatch3 = this.getOrCreateCopperGolemFull().find(level, pos);
        if (blockPatternMatch3 != null) {
            final CopperGolem copperGolem = EntityType.COPPER_GOLEM.create(level, EntitySpawnReason.TRIGGERED);
            if (copperGolem != null) {
                spawnGolemInWorld(level, blockPatternMatch3, copperGolem, blockPatternMatch3.getBlock(0, 0, 0).getPos());
                if (!copperGolem.valid) {
                    return;
                }
                this.replaceCopperBlockWithChest(level, blockPatternMatch3);
                copperGolem.spawn(this.getWeatherStateFromPattern(blockPatternMatch3));
            }
        }
    }
    
    private WeatheringCopper.WeatherState getWeatherStateFromPattern(final BlockPattern.BlockPatternMatch patternMatch) {
        final BlockState state = patternMatch.getBlock(0, 1, 0).getState();
        final Block block = state.getBlock();
        WeatheringCopper.WeatherState weatherState;
        if (block instanceof final WeatheringCopper weatheringCopper) {
            weatherState = weatheringCopper.getAge();
        }
        else {
            weatherState = Optional.ofNullable(HoneycombItem.WAX_OFF_BY_BLOCK.get().get(state.getBlock())).filter(block1 -> block1 instanceof WeatheringCopper).map(block1 -> (WeatheringCopper)block1).orElse((WeatheringCopper)Blocks.COPPER_BLOCK).getAge();
        }
        return weatherState;
    }
    
    private static void spawnGolemInWorld(final Level level, final BlockPattern.BlockPatternMatch patternMatch, final Entity golem, final BlockPos pos) {
        golem.snapTo(pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, 0.0f, 0.0f);
        CreatureSpawnEvent.SpawnReason spawnReason;
        if (golem.getType() == EntityType.SNOW_GOLEM) {
            spawnReason = CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN;
        }
        else if (golem.getType() == EntityType.COPPER_GOLEM) {
            spawnReason = CreatureSpawnEvent.SpawnReason.BUILD_COPPERGOLEM;
        }
        else {
            spawnReason = CreatureSpawnEvent.SpawnReason.BUILD_IRONGOLEM;
        }
        if (!level.addFreshEntity(golem, spawnReason)) {
            return;
        }
        clearPatternBlocks(level, patternMatch);
        for (final ServerPlayer serverPlayer : level.getEntitiesOfClass(ServerPlayer.class, golem.getBoundingBox().inflate(5.0))) {
            CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, golem);
        }
        updatePatternBlocks(level, patternMatch);
    }
    
    public static void clearPatternBlocks(final Level level, final BlockPattern.BlockPatternMatch patternMatch) {
        for (int i = 0; i < patternMatch.getWidth(); ++i) {
            for (int i2 = 0; i2 < patternMatch.getHeight(); ++i2) {
                final BlockInWorld block = patternMatch.getBlock(i, i2, 0);
                level.setBlock(block.getPos(), Blocks.AIR.defaultBlockState(), 2);
                level.levelEvent(2001, block.getPos(), Block.getId(block.getState()));
            }
        }
    }
    
    public static void updatePatternBlocks(final Level level, final BlockPattern.BlockPatternMatch patternMatch) {
        for (int i = 0; i < patternMatch.getWidth(); ++i) {
            for (int i2 = 0; i2 < patternMatch.getHeight(); ++i2) {
                final BlockInWorld block = patternMatch.getBlock(i, i2, 0);
                level.updateNeighborsAt(block.getPos(), Blocks.AIR);
            }
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CarvedPumpkinBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CarvedPumpkinBlock.FACING);
    }
    
    private BlockPattern getOrCreateSnowGolemBase() {
        if (this.snowGolemBase == null) {
            this.snowGolemBase = BlockPatternBuilder.start().aisle(" ", "#", "#").where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK))).build();
        }
        return this.snowGolemBase;
    }
    
    private BlockPattern getOrCreateSnowGolemFull() {
        if (this.snowGolemFull == null) {
            this.snowGolemFull = BlockPatternBuilder.start().aisle("^", "#", "#").where('^', BlockInWorld.hasState(CarvedPumpkinBlock.PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.SNOW_BLOCK))).build();
        }
        return this.snowGolemFull;
    }
    
    private BlockPattern getOrCreateIronGolemBase() {
        if (this.ironGolemBase == null) {
            this.ironGolemBase = BlockPatternBuilder.start().aisle("~ ~", "###", "~#~").where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK))).where('~', BlockInWorld.hasState(BlockStateBase::isAir)).build();
        }
        return this.ironGolemBase;
    }
    
    private BlockPattern getOrCreateIronGolemFull() {
        if (this.ironGolemFull == null) {
            this.ironGolemFull = BlockPatternBuilder.start().aisle("~^~", "###", "~#~").where('^', BlockInWorld.hasState(CarvedPumpkinBlock.PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.IRON_BLOCK))).where('~', BlockInWorld.hasState(BlockStateBase::isAir)).build();
        }
        return this.ironGolemFull;
    }
    
    private BlockPattern getOrCreateCopperGolemBase() {
        if (this.copperGolemBase == null) {
            this.copperGolemBase = BlockPatternBuilder.start().aisle(" ", "#").where('#', BlockInWorld.hasState(state -> state.is(BlockTags.COPPER))).build();
        }
        return this.copperGolemBase;
    }
    
    private BlockPattern getOrCreateCopperGolemFull() {
        if (this.copperGolemFull == null) {
            this.copperGolemFull = BlockPatternBuilder.start().aisle("^", "#").where('^', BlockInWorld.hasState(CarvedPumpkinBlock.PUMPKINS_PREDICATE)).where('#', BlockInWorld.hasState(state -> state.is(BlockTags.COPPER))).build();
        }
        return this.copperGolemFull;
    }
    
    public void replaceCopperBlockWithChest(final Level level, final BlockPattern.BlockPatternMatch patternMatch) {
        final BlockInWorld block = patternMatch.getBlock(0, 1, 0);
        final BlockInWorld block2 = patternMatch.getBlock(0, 0, 0);
        final Direction direction = block2.getState().getValue(CarvedPumpkinBlock.FACING);
        final BlockState fromCopperBlock = CopperChestBlock.getFromCopperBlock(block.getState().getBlock(), direction, level, block.getPos());
        level.setBlock(block.getPos(), fromCopperBlock, 2);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CarvedPumpkinBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        PUMPKINS_PREDICATE = (state -> state.is(Blocks.CARVED_PUMPKIN) || state.is(Blocks.JACK_O_LANTERN));
    }
}
