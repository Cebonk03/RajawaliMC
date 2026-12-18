// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import com.google.common.collect.UnmodifiableIterator;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.phys.Vec3;
import java.util.stream.Stream;
import java.util.Optional;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import java.util.function.Function;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Items;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import com.destroystokyo.paper.event.player.PlayerSetSpawnEvent;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Vec3i;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class RespawnAnchorBlock extends Block
{
    public static final MapCodec<RespawnAnchorBlock> CODEC;
    public static final int MIN_CHARGES = 0;
    public static final int MAX_CHARGES = 4;
    public static final IntegerProperty CHARGE;
    private static final ImmutableList<Vec3i> RESPAWN_HORIZONTAL_OFFSETS;
    private static final ImmutableList<Vec3i> RESPAWN_OFFSETS;
    
    public MapCodec<RespawnAnchorBlock> codec() {
        return RespawnAnchorBlock.CODEC;
    }
    
    public RespawnAnchorBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)RespawnAnchorBlock.CHARGE, 0));
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (isRespawnFuel(stack) && canBeCharged(state)) {
            charge(player, level, pos, state);
            stack.consume(1, player);
            return InteractionResult.SUCCESS;
        }
        return (hand == InteractionHand.MAIN_HAND && isRespawnFuel(player.getItemInHand(InteractionHand.OFF_HAND)) && canBeCharged(state)) ? InteractionResult.PASS : InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (state.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) == 0) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.CONSUME;
        }
        final ServerLevel serverLevel = (ServerLevel)level;
        if (!canSetSpawn(serverLevel, pos)) {
            this.explode(state, serverLevel, pos);
            return InteractionResult.SUCCESS_SERVER;
        }
        if (player instanceof final ServerPlayer serverPlayer) {
            final ServerPlayer.RespawnConfig respawnConfig = serverPlayer.getRespawnConfig();
            final ServerPlayer.RespawnConfig respawnConfig2 = new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(serverLevel.dimension(), pos, 0.0f, 0.0f), false);
            if (respawnConfig == null || !respawnConfig.isSamePosition(respawnConfig2)) {
                if (serverPlayer.setRespawnPosition(respawnConfig2, true, PlayerSetSpawnEvent.Cause.RESPAWN_ANCHOR)) {
                    serverLevel.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.RESPAWN_ANCHOR_SET_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
                    return InteractionResult.SUCCESS_SERVER;
                }
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.CONSUME;
    }
    
    private static boolean isRespawnFuel(final ItemStack stack) {
        return stack.is(Items.GLOWSTONE);
    }
    
    private static boolean canBeCharged(final BlockState state) {
        return state.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) < 4;
    }
    
    private static boolean isWaterThatWouldFlow(final BlockPos pos, final Level level) {
        final FluidState fluidState = level.getFluidState(pos);
        if (!fluidState.is(FluidTags.WATER)) {
            return false;
        }
        if (fluidState.isSource()) {
            return true;
        }
        final float f = (float)fluidState.getAmount();
        if (f < 2.0f) {
            return false;
        }
        final FluidState fluidState2 = level.getFluidState(pos.below());
        return !fluidState2.is(FluidTags.WATER);
    }
    
    private void explode(final BlockState state, final ServerLevel level, final BlockPos pos2) {
        final org.bukkit.block.BlockState blockState = CraftBlock.at(level, pos2).getState();
        level.removeBlock(pos2, false);
        final Stream<Direction> stream = Direction.Plane.HORIZONTAL.stream();
        Objects.requireNonNull(pos2);
        final boolean flag = stream.map((Function<? super Direction, ?>)pos2::relative).anyMatch(blockPos -> isWaterThatWouldFlow(blockPos, level));
        final boolean flag2 = flag || level.getFluidState(pos2.above()).is(FluidTags.WATER);
        final ExplosionDamageCalculator explosionDamageCalculator = new ExplosionDamageCalculator(this) {
            @Override
            public Optional<Float> getBlockExplosionResistance(final Explosion explosion, final BlockGetter level1, final BlockPos pos, final BlockState state1, final FluidState fluid) {
                return (pos.equals(pos2) && flag2) ? Optional.of(Blocks.WATER.getExplosionResistance()) : super.getBlockExplosionResistance(explosion, level1, pos, state1, fluid);
            }
        };
        final Vec3 center = pos2.getCenter();
        level.explode(null, level.damageSources().badRespawnPointExplosion(center).causingBlockSnapshot(blockState), explosionDamageCalculator, center, 5.0f, true, Level.ExplosionInteraction.BLOCK);
    }
    
    public static boolean canSetSpawn(final ServerLevel level, final BlockPos pos) {
        return level.environmentAttributes().getValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS, pos);
    }
    
    public static void charge(final Entity entity, final Level level, final BlockPos pos, final BlockState state) {
        final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RespawnAnchorBlock.CHARGE, state.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) + 1);
        level.setBlock(pos, blockState, 3);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(entity, blockState));
        level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) != 0) {
            if (random.nextInt(100) == 0) {
                level.playLocalSound(pos, SoundEvents.RESPAWN_ANCHOR_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
            final double d = pos.getX() + 0.5 + (0.5 - random.nextDouble());
            final double d2 = pos.getY() + 1.0;
            final double d3 = pos.getZ() + 0.5 + (0.5 - random.nextDouble());
            final double d4 = random.nextFloat() * 0.04;
            level.addParticle(ParticleTypes.REVERSE_PORTAL, d, d2, d3, 0.0, d4, 0.0);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RespawnAnchorBlock.CHARGE);
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    public static int getScaledChargeLevel(final BlockState state, final int scale) {
        return Mth.floor((state.getValue((Property<Integer>)RespawnAnchorBlock.CHARGE) - 0) / 4.0f * scale);
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return getScaledChargeLevel(state, 15);
    }
    
    public static Optional<Vec3> findStandUpPosition(final EntityType<?> entityType, final CollisionGetter level, final BlockPos pos) {
        final Optional<Vec3> optional = findStandUpPosition(entityType, level, pos, true);
        return optional.isPresent() ? optional : findStandUpPosition(entityType, level, pos, false);
    }
    
    private static Optional<Vec3> findStandUpPosition(final EntityType<?> entityType, final CollisionGetter level, final BlockPos pos, final boolean simulate) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Vec3i vec3i : RespawnAnchorBlock.RESPAWN_OFFSETS) {
            mutableBlockPos.set(pos).move(vec3i);
            final Vec3 vec3 = DismountHelper.findSafeDismountLocation(entityType, level, mutableBlockPos, simulate);
            if (vec3 != null) {
                return Optional.of(vec3);
            }
        }
        return Optional.empty();
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RespawnAnchorBlock::new);
        CHARGE = BlockStateProperties.RESPAWN_ANCHOR_CHARGES;
        RESPAWN_HORIZONTAL_OFFSETS = ImmutableList.of(new Vec3i(0, 0, -1), new Vec3i(-1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(1, 0, 0), new Vec3i(-1, 0, -1), new Vec3i(1, 0, -1), new Vec3i(-1, 0, 1), new Vec3i(1, 0, 1));
        RESPAWN_OFFSETS = new ImmutableList.Builder<Vec3i>().addAll(RespawnAnchorBlock.RESPAWN_HORIZONTAL_OFFSETS).addAll(RespawnAnchorBlock.RESPAWN_HORIZONTAL_OFFSETS.stream().map((Function<? super Object, ?>)Vec3i::below).iterator()).addAll(RespawnAnchorBlock.RESPAWN_HORIZONTAL_OFFSETS.stream().map((Function<? super Object, ?>)Vec3i::above).iterator()).add(new Vec3i(0, 1, 0)).build();
    }
}
