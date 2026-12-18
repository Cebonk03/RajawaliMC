// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.block.CraftBlockState;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import org.bukkit.craftbukkit.block.CraftBlockStates;
import org.bukkit.event.block.CauldronLevelChangeEvent;
import javax.annotation.Nullable;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.InsideBlockEffectType;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class LayeredCauldronBlock extends AbstractCauldronBlock
{
    public static final MapCodec<LayeredCauldronBlock> CODEC;
    public static final int MIN_FILL_LEVEL = 1;
    public static final int MAX_FILL_LEVEL = 3;
    public static final IntegerProperty LEVEL;
    private static final int BASE_CONTENT_HEIGHT = 6;
    private static final double HEIGHT_PER_LEVEL = 3.0;
    private static final VoxelShape[] FILLED_SHAPES;
    private final Biome.Precipitation precipitationType;
    
    public MapCodec<LayeredCauldronBlock> codec() {
        return LayeredCauldronBlock.CODEC;
    }
    
    public LayeredCauldronBlock(final Biome.Precipitation precipitationType, final CauldronInteraction.InteractionMap interactions, final Properties properties) {
        super(properties, interactions);
        this.precipitationType = precipitationType;
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)LayeredCauldronBlock.LEVEL, 1));
    }
    
    @Override
    public boolean isFull(final BlockState state) {
        return state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) == 3;
    }
    
    @Override
    protected boolean canReceiveStalactiteDrip(final Fluid fluid) {
        return fluid == Fluids.WATER && this.precipitationType == Biome.Precipitation.RAIN;
    }
    
    @Override
    protected double getContentHeight(final BlockState state) {
        return getPixelContentHeight(state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL)) / 16.0;
    }
    
    private static double getPixelContentHeight(final int level) {
        return 6.0 + level * 3.0;
    }
    
    @Override
    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        return LayeredCauldronBlock.FILLED_SHAPES[state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) - 1];
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (level instanceof final ServerLevel serverLevel) {
            final BlockPos blockPos = pos.immutable();
            effectApplier.runBefore(InsideBlockEffectType.EXTINGUISH, entity1 -> {
                if (entity1.isOnFire() && (entity instanceof Player || serverLevel.getGameRules().get(GameRules.MOB_GRIEFING)) && entity1.mayInteract(serverLevel, blockPos) && this.handleEntityOnFireInside(state, level, blockPos, entity1)) {
                    InsideBlockEffectType.EXTINGUISH.effect().affect(entity1, blockPos);
                }
            });
        }
    }
    
    private boolean handleEntityOnFireInside(final BlockState state, final Level level, final BlockPos pos, @Nullable final Entity entity) {
        if (this.precipitationType == Biome.Precipitation.SNOW) {
            return lowerFillLevel(((StateHolder<O, BlockState>)Blocks.WATER_CAULDRON.defaultBlockState()).setValue((Property<Comparable>)LayeredCauldronBlock.LEVEL, (Integer)state.getValue((Property<V>)LayeredCauldronBlock.LEVEL)), level, pos, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH);
        }
        return lowerFillLevel(state, level, pos, entity, CauldronLevelChangeEvent.ChangeReason.EXTINGUISH);
    }
    
    public static void lowerFillLevel(final BlockState state, final Level level, final BlockPos pos) {
        lowerFillLevel(state, level, pos, null, CauldronLevelChangeEvent.ChangeReason.UNKNOWN);
    }
    
    public static boolean lowerFillLevel(final BlockState state, final Level level, final BlockPos pos, @Nullable final Entity entity, final CauldronLevelChangeEvent.ChangeReason reason) {
        final int i = state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) - 1;
        final BlockState blockState = (i == 0) ? Blocks.CAULDRON.defaultBlockState() : ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LayeredCauldronBlock.LEVEL, i);
        return changeLevel(level, pos, blockState, entity, reason);
    }
    
    public static boolean changeLevel(final Level level, final BlockPos pos, final BlockState newBlock, @Nullable final Entity entity, final CauldronLevelChangeEvent.ChangeReason reason) {
        return changeLevel(level, pos, newBlock, entity, reason, true);
    }
    
    public static boolean changeLevel(final Level level, final BlockPos pos, final BlockState newBlock, @Nullable final Entity entity, final CauldronLevelChangeEvent.ChangeReason reason, final boolean sendGameEvent) {
        final CraftBlockState newState = CraftBlockStates.getBlockState(level, pos);
        newState.setData(newBlock);
        final CauldronLevelChangeEvent event = new CauldronLevelChangeEvent(CraftBlock.at(level, pos), (entity == null) ? null : entity.getBukkitEntity(), reason, newState);
        if (!event.callEvent()) {
            return false;
        }
        newState.place(3);
        if (sendGameEvent) {
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(newBlock));
        }
        return true;
    }
    
    @Override
    public void handlePrecipitation(final BlockState state, final Level level, final BlockPos pos, final Biome.Precipitation precipitation) {
        if (CauldronBlock.shouldHandlePrecipitation(level, precipitation) && state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) != 3 && precipitation == this.precipitationType) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)LayeredCauldronBlock.LEVEL);
            changeLevel(level, pos, blockState, null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL);
        }
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LayeredCauldronBlock.LEVEL);
    }
    
    @Override
    protected void receiveStalactiteDrip(final BlockState state, final Level level, final BlockPos pos, final Fluid fluid) {
        if (!this.isFull(state)) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LayeredCauldronBlock.LEVEL, state.getValue((Property<Integer>)LayeredCauldronBlock.LEVEL) + 1);
            if (!changeLevel(level, pos, blockState, null, CauldronLevelChangeEvent.ChangeReason.NATURAL_FILL)) {
                return;
            }
            level.levelEvent(1047, pos, 0);
        }
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Biome.Precipitation.CODEC.fieldOf("precipitation").forGetter(layeredCauldronBlock -> layeredCauldronBlock.precipitationType), CauldronInteraction.CODEC.fieldOf("interactions").forGetter(layeredCauldronBlock -> layeredCauldronBlock.interactions), BlockBehaviour.propertiesCodec()).apply(instance, LayeredCauldronBlock::new));
        LEVEL = BlockStateProperties.LEVEL_CAULDRON;
        FILLED_SHAPES = Util.make(() -> Block.boxes(2, i -> Shapes.or(AbstractCauldronBlock.SHAPE, Block.column(12.0, 4.0, getPixelContentHeight(i + 1)))));
    }
}
