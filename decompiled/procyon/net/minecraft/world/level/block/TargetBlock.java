// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.bukkit.block.BlockFace;
import io.papermc.paper.event.block.TargetHitEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.stats.Stats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class TargetBlock extends Block
{
    public static final MapCodec<TargetBlock> CODEC;
    private static final IntegerProperty OUTPUT_POWER;
    private static final int ACTIVATION_TICKS_ARROWS = 20;
    private static final int ACTIVATION_TICKS_OTHER = 8;
    
    public MapCodec<TargetBlock> codec() {
        return TargetBlock.CODEC;
    }
    
    public TargetBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)TargetBlock.OUTPUT_POWER, 0));
    }
    
    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
        final int i = updateRedstoneOutput(level, state, hit, projectile);
    }
    
    private static void awardTargetHitCriteria(final Projectile projectile, final BlockHitResult hit, final int i) {
        final Entity owner = projectile.getOwner();
        if (owner instanceof final ServerPlayer serverPlayer) {
            serverPlayer.awardStat(Stats.TARGET_HIT);
            CriteriaTriggers.TARGET_BLOCK_HIT.trigger(serverPlayer, projectile, hit.getLocation(), i);
        }
    }
    
    private static int updateRedstoneOutput(final LevelAccessor level, final BlockState state, final BlockHitResult hit, final Entity projectile) {
        int redstoneStrength = getRedstoneStrength(hit, hit.getLocation());
        final int i = (projectile instanceof AbstractArrow) ? 20 : 8;
        boolean shouldAward = false;
        if (projectile instanceof Projectile) {
            final CraftBlock craftBlock = CraftBlock.at(level, hit.getBlockPos());
            final BlockFace blockFace = CraftBlock.notchToBlockFace(hit.getDirection());
            final TargetHitEvent targetHitEvent = new TargetHitEvent((org.bukkit.entity.Projectile)projectile.getBukkitEntity(), craftBlock, blockFace, redstoneStrength);
            if (!targetHitEvent.callEvent()) {
                return redstoneStrength;
            }
            redstoneStrength = targetHitEvent.getSignalStrength();
            shouldAward = true;
        }
        if (!level.getBlockTicks().hasScheduledTick(hit.getBlockPos(), state.getBlock())) {
            setOutputPower(level, state, redstoneStrength, hit.getBlockPos(), i);
        }
        if (shouldAward) {
            awardTargetHitCriteria((Projectile)projectile, hit, redstoneStrength);
        }
        return redstoneStrength;
    }
    
    private static int getRedstoneStrength(final BlockHitResult hit, final Vec3 hitLocation) {
        final Direction direction = hit.getDirection();
        final double abs = Math.abs(Mth.frac(hitLocation.x) - 0.5);
        final double abs2 = Math.abs(Mth.frac(hitLocation.y) - 0.5);
        final double abs3 = Math.abs(Mth.frac(hitLocation.z) - 0.5);
        final Direction.Axis axis = direction.getAxis();
        double max;
        if (axis == Direction.Axis.Y) {
            max = Math.max(abs, abs3);
        }
        else if (axis == Direction.Axis.Z) {
            max = Math.max(abs, abs2);
        }
        else {
            max = Math.max(abs2, abs3);
        }
        return Math.max(1, Mth.ceil(15.0 * Mth.clamp((0.5 - max) / 0.5, 0.0, 1.0)));
    }
    
    private static void setOutputPower(final LevelAccessor level, final BlockState state, final int power, final BlockPos pos, final int waitTime) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TargetBlock.OUTPUT_POWER, power), 3);
        level.scheduleTick(pos, state.getBlock(), waitTime);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Integer>)TargetBlock.OUTPUT_POWER) != 0) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TargetBlock.OUTPUT_POWER, 0), 3);
        }
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getValue((Property<Integer>)TargetBlock.OUTPUT_POWER);
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TargetBlock.OUTPUT_POWER);
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!level.isClientSide() && !state.is(oldState.getBlock()) && state.getValue((Property<Integer>)TargetBlock.OUTPUT_POWER) > 0 && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TargetBlock.OUTPUT_POWER, 0), 18);
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TargetBlock::new);
        OUTPUT_POWER = BlockStateProperties.POWER;
    }
}
