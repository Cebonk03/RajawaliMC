// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class SnifferEggBlock extends Block
{
    public static final MapCodec<SnifferEggBlock> CODEC;
    public static final int MAX_HATCH_LEVEL = 2;
    public static final IntegerProperty HATCH;
    private static final int REGULAR_HATCH_TIME_TICKS = 24000;
    private static final int BOOSTED_HATCH_TIME_TICKS = 12000;
    private static final int RANDOM_HATCH_OFFSET_TICKS = 300;
    private static final VoxelShape SHAPE;
    
    public MapCodec<SnifferEggBlock> codec() {
        return SnifferEggBlock.CODEC;
    }
    
    public SnifferEggBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SnifferEggBlock.HATCH, 0));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SnifferEggBlock.HATCH);
    }
    
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SnifferEggBlock.SHAPE;
    }
    
    public int getHatchLevel(final BlockState state) {
        return state.getValue((Property<Integer>)SnifferEggBlock.HATCH);
    }
    
    private boolean isReadyToHatch(final BlockState state) {
        return this.getHatchLevel(state) == 2;
    }
    
    private void rescheduleTick(final ServerLevel level, final BlockPos pos) {
        final int baseDelay = hatchBoost(level, pos) ? level.paperConfig().entities.sniffer.boostedHatchTime.or(12000) : level.paperConfig().entities.sniffer.hatchTime.or(24000);
        level.scheduleTick(pos, this, baseDelay / 3 + level.random.nextInt(300));
    }
    
    public void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!this.isReadyToHatch(state)) {
            if (!CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SnifferEggBlock.HATCH, this.getHatchLevel(state) + 1), 2)) {
                this.rescheduleTick(level, pos);
                return;
            }
            level.playSound(null, pos, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 0.7f, 0.9f + random.nextFloat() * 0.2f);
        }
        else {
            if (CraftEventFactory.callBlockFadeEvent(level, pos, state.getFluidState().createLegacyBlock()).isCancelled()) {
                this.rescheduleTick(level, pos);
                return;
            }
            level.playSound(null, pos, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.BLOCKS, 0.7f, 0.9f + random.nextFloat() * 0.2f);
            level.destroyBlock(pos, false);
            final Sniffer sniffer = EntityType.SNIFFER.create(level, EntitySpawnReason.BREEDING);
            if (sniffer != null) {
                final Vec3 center = pos.getCenter();
                sniffer.setBaby(true);
                sniffer.snapTo(center.x(), center.y(), center.z(), Mth.wrapDegrees(level.random.nextFloat() * 360.0f), 0.0f);
                level.addFreshEntity(sniffer, CreatureSpawnEvent.SpawnReason.EGG);
            }
        }
    }
    
    public void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        final boolean flag = hatchBoost(level, pos);
        if (!level.isClientSide() && flag) {
            level.levelEvent(3009, pos, 0);
        }
        final int i = flag ? level.paperConfig().entities.sniffer.boostedHatchTime.or(12000) : level.paperConfig().entities.sniffer.hatchTime.or(24000);
        final int i2 = i / 3;
        level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(state));
        level.scheduleTick(pos, this, i2 + level.random.nextInt(300));
    }
    
    public boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    public static boolean hatchBoost(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos.below()).is(BlockTags.SNIFFER_EGG_HATCH_BOOST);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SnifferEggBlock::new);
        HATCH = BlockStateProperties.HATCH;
        SHAPE = Block.column(14.0, 12.0, 0.0, 16.0);
    }
}
