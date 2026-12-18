// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.Predicate;
import net.minecraft.world.entity.EntitySelector;
import java.util.List;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import org.bukkit.event.block.BlockRedstoneEvent;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BasePressurePlateBlock extends Block
{
    private static final VoxelShape SHAPE_PRESSED;
    private static final VoxelShape SHAPE;
    protected static final AABB TOUCH_AABB;
    protected final BlockSetType type;
    
    protected BasePressurePlateBlock(final Properties properties, final BlockSetType type) {
        super(properties.sound(type.soundType()));
        this.type = type;
    }
    
    @Override
    protected abstract MapCodec<? extends BasePressurePlateBlock> codec();
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return (this.getSignalForState(state) > 0) ? BasePressurePlateBlock.SHAPE_PRESSED : BasePressurePlateBlock.SHAPE;
    }
    
    protected int getPressedTime() {
        return 20;
    }
    
    @Override
    public boolean isPossibleToRespawnInThis(final BlockState state) {
        return true;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.DOWN && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        return Block.canSupportRigidBlock(level, blockPos) || Block.canSupportCenter(level, blockPos, Direction.UP);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final int signalForState = this.getSignalForState(state);
        if (signalForState > 0) {
            this.checkPressed(null, level, pos, state, signalForState);
        }
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (!level.isClientSide()) {
            final int signalForState = this.getSignalForState(state);
            if (signalForState == 0) {
                this.checkPressed(entity, level, pos, state, signalForState);
            }
        }
    }
    
    private void checkPressed(final Entity entity, final Level level, final BlockPos pos, final BlockState state, final int currentSignal) {
        int signalStrength = this.getSignalStrength(level, pos);
        final boolean flag = currentSignal > 0;
        boolean flag2 = signalStrength > 0;
        if (flag != flag2) {
            final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(CraftBlock.at(level, pos), currentSignal, signalStrength);
            eventRedstone.callEvent();
            flag2 = (eventRedstone.getNewCurrent() > 0);
            signalStrength = eventRedstone.getNewCurrent();
        }
        if (currentSignal != signalStrength) {
            final BlockState blockState = this.setSignalForState(state, signalStrength);
            level.setBlock(pos, blockState, 2);
            this.updateNeighbours(level, pos);
            level.setBlocksDirty(pos, state, blockState);
        }
        if (!flag2 && flag) {
            level.playSound(null, pos, this.type.pressurePlateClickOff(), SoundSource.BLOCKS);
            level.gameEvent(entity, GameEvent.BLOCK_DEACTIVATE, pos);
        }
        else if (flag2 && !flag) {
            level.playSound(null, pos, this.type.pressurePlateClickOn(), SoundSource.BLOCKS);
            level.gameEvent(entity, GameEvent.BLOCK_ACTIVATE, pos);
        }
        if (flag2) {
            level.scheduleTick(new BlockPos(pos), this, this.getPressedTime());
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston && this.getSignalForState(state) > 0) {
            this.updateNeighbours(level, pos);
        }
    }
    
    protected void updateNeighbours(final Level level, final BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.below(), this);
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return this.getSignalForState(state);
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (side == Direction.UP) ? this.getSignalForState(state) : 0;
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    protected static int getEntityCount(final Level level, final AABB box, final Class<? extends Entity> entityClass) {
        return getEntities(level, box, entityClass).size();
    }
    
    protected static <T extends Entity> List<T> getEntities(final Level level, final AABB box, final Class<T> entityClass) {
        return level.getEntitiesOfClass(entityClass, box, (Predicate<? super T>)EntitySelector.NO_SPECTATORS.and(entity -> !entity.isIgnoringBlockTriggers()));
    }
    
    protected abstract int getSignalStrength(final Level p0, final BlockPos p1);
    
    protected abstract int getSignalForState(final BlockState p0);
    
    protected abstract BlockState setSignalForState(final BlockState p0, final int p1);
    
    static {
        SHAPE_PRESSED = Block.column(14.0, 0.0, 0.5);
        SHAPE = Block.column(14.0, 0.0, 1.0);
        TOUCH_AABB = Block.column(14.0, 0.0, 4.0).toAabbs().getFirst();
    }
}
