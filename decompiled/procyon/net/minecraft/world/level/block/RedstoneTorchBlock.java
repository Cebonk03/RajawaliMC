// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.Iterator;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import org.bukkit.plugin.PluginManager;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class RedstoneTorchBlock extends BaseTorchBlock
{
    public static final MapCodec<RedstoneTorchBlock> CODEC;
    public static final BooleanProperty LIT;
    public static final int RECENT_TOGGLE_TIMER = 60;
    public static final int MAX_RECENT_TOGGLES = 8;
    public static final int RESTART_DELAY = 160;
    private static final int TOGGLE_DELAY = 2;
    
    public MapCodec<? extends RedstoneTorchBlock> codec() {
        return RedstoneTorchBlock.CODEC;
    }
    
    protected RedstoneTorchBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)RedstoneTorchBlock.LIT, true));
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        this.notifyNeighbors(level, pos, state);
    }
    
    private void notifyNeighbors(final Level level, final BlockPos pos, final BlockState state) {
        final Orientation orientation = this.randomOrientation(level, state);
        for (final Direction direction : Direction.VALUES) {
            level.updateNeighborsAt(pos.relative(direction), this, ExperimentalRedstoneUtils.withFront(orientation, direction));
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (!movedByPiston) {
            this.notifyNeighbors(level, pos, state);
        }
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (state.getValue((Property<Boolean>)RedstoneTorchBlock.LIT) && Direction.UP != side) ? 15 : 0;
    }
    
    protected boolean hasNeighborSignal(final Level level, final BlockPos pos, final BlockState state) {
        return level.hasSignal(pos.below(), Direction.DOWN);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final boolean hasNeighborSignal = this.hasNeighborSignal(level, pos, state);
        final Long2ObjectLinkedOpenHashMap<Toggle> redstoneUpdateInfos = level.redstoneUpdateInfos;
        if (redstoneUpdateInfos != null) {
            this.removeExpiredEntries(level);
        }
        final PluginManager manager = level.getCraftServer().getPluginManager();
        final org.bukkit.block.Block block = CraftBlock.at(level, pos);
        final int oldCurrent = state.getValue((Property<Boolean>)RedstoneTorchBlock.LIT) ? 15 : 0;
        final BlockRedstoneEvent event = new BlockRedstoneEvent(block, oldCurrent, oldCurrent);
        if (state.getValue((Property<Boolean>)RedstoneTorchBlock.LIT)) {
            if (hasNeighborSignal) {
                if (oldCurrent != 0) {
                    event.setNewCurrent(0);
                    manager.callEvent(event);
                    if (event.getNewCurrent() != 0) {
                        return;
                    }
                }
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedstoneTorchBlock.LIT, false), 3);
                if (isToggledTooFrequently(level, pos, true)) {
                    level.levelEvent(1502, pos, 0);
                    level.scheduleTick(pos, level.getBlockState(pos).getBlock(), 160);
                }
            }
        }
        else if (!hasNeighborSignal && !isToggledTooFrequently(level, pos, false)) {
            if (oldCurrent != 15) {
                event.setNewCurrent(15);
                manager.callEvent(event);
                if (event.getNewCurrent() != 15) {
                    return;
                }
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedstoneTorchBlock.LIT, true), 3);
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (state.getValue((Property<Boolean>)RedstoneTorchBlock.LIT) == this.hasNeighborSignal(level, pos, state) && !level.getBlockTicks().willTickThisTick(pos, this)) {
            level.scheduleTick(pos, this, 2);
        }
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return (side == Direction.DOWN) ? state.getSignal(level, pos, side) : 0;
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)RedstoneTorchBlock.LIT)) {
            final double d = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            final double d2 = pos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
            final double d3 = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            level.addParticle(DustParticleOptions.REDSTONE, d, d2, d3, 0.0, 0.0, 0.0);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RedstoneTorchBlock.LIT);
    }
    
    private static boolean isToggledTooFrequently(final Level level, final BlockPos pos, final boolean logToggle) {
        Long2ObjectLinkedOpenHashMap<Toggle> list = level.redstoneUpdateInfos;
        if (list == null) {
            final Long2ObjectLinkedOpenHashMap<Toggle> redstoneUpdateInfos = new Long2ObjectLinkedOpenHashMap<Toggle>();
            level.redstoneUpdateInfos = redstoneUpdateInfos;
            list = redstoneUpdateInfos;
        }
        final long packed = pos.asLong();
        Toggle info;
        if (logToggle) {
            final Toggle toggle;
            info = (toggle = list.computeIfAbsent(packed, toggle -> new Toggle(pos.immutable(), level.getGameTime())));
            ++toggle.count;
        }
        else {
            info = list.get(packed);
        }
        final int i = 0;
        return info != null && info.count >= 8;
    }
    
    public void removeExpiredEntries(final Level world) {
        final Iterator<Toggle> it = world.redstoneUpdateInfos.values().iterator();
        while (it.hasNext() && world.getGameTime() - it.next().when > 60L) {
            it.remove();
        }
    }
    
    protected Orientation randomOrientation(final Level level, final BlockState state) {
        return ExperimentalRedstoneUtils.initialOrientation(level, null, Direction.UP);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RedstoneTorchBlock::new);
        LIT = BlockStateProperties.LIT;
    }
    
    public static class Toggle
    {
        final BlockPos pos;
        final long when;
        int count;
        
        public Toggle(final BlockPos pos, final long when) {
            this.pos = pos;
            this.when = when;
        }
    }
}
