// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.dimension.LevelStem;
import java.util.Optional;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.item.context.UseOnContext;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityCombustByBlockEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.InsideBlockEffectType;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.context.BlockPlaceContext;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BaseFireBlock extends Block
{
    private static final int SECONDS_ON_FIRE = 8;
    private static final int MIN_FIRE_TICKS_TO_ADD = 1;
    private static final int MAX_FIRE_TICKS_TO_ADD = 3;
    private final float fireDamage;
    protected static final VoxelShape SHAPE;
    
    public BaseFireBlock(final Properties properties, final float fireDamage) {
        super(properties);
        this.fireDamage = fireDamage;
    }
    
    @Override
    protected abstract MapCodec<? extends BaseFireBlock> codec();
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return getState(context.getLevel(), context.getClickedPos());
    }
    
    public static BlockState getState(final BlockGetter level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return SoulFireBlock.canSurviveOnBlock(blockState) ? Blocks.SOUL_FIRE.defaultBlockState() : ((FireBlock)Blocks.FIRE).getStateForPlacement(level, pos);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BaseFireBlock.SHAPE;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (random.nextInt(24) == 0) {
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0f + random.nextFloat(), random.nextFloat() * 0.7f + 0.3f, false);
        }
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        if (!this.canBurn(blockState) && !blockState.isFaceSturdy(level, blockPos, Direction.UP)) {
            if (this.canBurn(level.getBlockState(pos.west()))) {
                for (int i = 0; i < 2; ++i) {
                    final double d = pos.getX() + random.nextDouble() * 0.10000000149011612;
                    final double d2 = pos.getY() + random.nextDouble();
                    final double d3 = pos.getZ() + random.nextDouble();
                    level.addParticle(ParticleTypes.LARGE_SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
                }
            }
            if (this.canBurn(level.getBlockState(pos.east()))) {
                for (int i = 0; i < 2; ++i) {
                    final double d = pos.getX() + 1 - random.nextDouble() * 0.10000000149011612;
                    final double d2 = pos.getY() + random.nextDouble();
                    final double d3 = pos.getZ() + random.nextDouble();
                    level.addParticle(ParticleTypes.LARGE_SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
                }
            }
            if (this.canBurn(level.getBlockState(pos.north()))) {
                for (int i = 0; i < 2; ++i) {
                    final double d = pos.getX() + random.nextDouble();
                    final double d2 = pos.getY() + random.nextDouble();
                    final double d3 = pos.getZ() + random.nextDouble() * 0.10000000149011612;
                    level.addParticle(ParticleTypes.LARGE_SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
                }
            }
            if (this.canBurn(level.getBlockState(pos.south()))) {
                for (int i = 0; i < 2; ++i) {
                    final double d = pos.getX() + random.nextDouble();
                    final double d2 = pos.getY() + random.nextDouble();
                    final double d3 = pos.getZ() + 1 - random.nextDouble() * 0.10000000149011612;
                    level.addParticle(ParticleTypes.LARGE_SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
                }
            }
            if (this.canBurn(level.getBlockState(pos.above()))) {
                for (int i = 0; i < 2; ++i) {
                    final double d = pos.getX() + random.nextDouble();
                    final double d2 = pos.getY() + 1 - random.nextDouble() * 0.10000000149011612;
                    final double d3 = pos.getZ() + random.nextDouble();
                    level.addParticle(ParticleTypes.LARGE_SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
                }
            }
        }
        else {
            for (int i = 0; i < 3; ++i) {
                final double d = pos.getX() + random.nextDouble();
                final double d2 = pos.getY() + random.nextDouble() * 0.5 + 0.5;
                final double d3 = pos.getZ() + random.nextDouble();
                level.addParticle(ParticleTypes.LARGE_SMOKE, d, d2, d3, 0.0, 0.0, 0.0);
            }
        }
    }
    
    protected abstract boolean canBurn(final BlockState p0);
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        effectApplier.apply(InsideBlockEffectType.CLEAR_FREEZE);
        effectApplier.apply(InsideBlockEffectType.FIRE_IGNITE);
        effectApplier.runAfter(InsideBlockEffectType.FIRE_IGNITE, entity1 -> entity1.hurt(entity1.level().damageSources().inFire(), this.fireDamage));
    }
    
    public static void fireIgnite(final Entity entity, final BlockPos pos) {
        if (!entity.fireImmune()) {
            if (entity.getRemainingFireTicks() < 0) {
                entity.setRemainingFireTicks(entity.getRemainingFireTicks() + 1);
            }
            else if (entity instanceof ServerPlayer) {
                final int randomInt = entity.level().getRandom().nextInt(1, 3);
                entity.setRemainingFireTicks(entity.getRemainingFireTicks() + randomInt);
            }
            if (entity.getRemainingFireTicks() >= 0) {
                final EntityCombustEvent event = new EntityCombustByBlockEvent(CraftBlock.at(entity.level(), pos), entity.getBukkitEntity(), 8.0f);
                entity.level().getCraftServer().getPluginManager().callEvent(event);
                if (!event.isCancelled()) {
                    entity.igniteForSeconds(event.getDuration(), false);
                }
                else {
                    entity.setRemainingFireTicks(entity.getRemainingFireTicks() - 1);
                }
            }
        }
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston, final UseOnContext context) {
        if (!oldState.is(state.getBlock())) {
            if (inPortalDimension(level)) {
                final Optional<PortalShape> optional = PortalShape.findEmptyPortalShape(level, pos, Direction.Axis.X);
                if (optional.isPresent()) {
                    optional.get().createPortalBlocks(level, (context == null) ? null : context.getPlayer());
                    return;
                }
            }
            if (!state.canSurvive(level, pos)) {
                this.fireExtinguished(level, pos);
            }
        }
    }
    
    private static boolean inPortalDimension(final Level level) {
        return level.getTypeKey() == LevelStem.OVERWORLD || level.getTypeKey() == LevelStem.NETHER;
    }
    
    @Override
    protected void spawnDestroyParticles(final Level level, final Player player, final BlockPos pos, final BlockState state) {
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!level.isClientSide()) {
            level.levelEvent(null, 1009, pos, 0);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    public static boolean canBePlacedAt(final Level level, final BlockPos pos, final Direction direction) {
        final BlockState blockState = level.getBlockState(pos);
        return blockState.isAir() && (getState(level, pos).canSurvive(level, pos) || isPortal(level, pos, direction));
    }
    
    private static boolean isPortal(final Level level, final BlockPos pos, final Direction direction) {
        if (!inPortalDimension(level)) {
            return false;
        }
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        boolean flag = false;
        for (final Direction direction2 : Direction.VALUES) {
            if (level.getBlockState(mutableBlockPos.set(pos).move(direction2)).is(Blocks.OBSIDIAN)) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            return false;
        }
        final Direction.Axis axis = direction.getAxis().isHorizontal() ? direction.getCounterClockWise().getAxis() : Direction.Plane.HORIZONTAL.getRandomAxis(level.random);
        return PortalShape.findEmptyPortalShape(level, pos, axis).isPresent();
    }
    
    protected void fireExtinguished(final LevelAccessor world, final BlockPos position) {
        if (!CraftEventFactory.callBlockFadeEvent(world, position, Blocks.AIR.defaultBlockState()).isCancelled()) {
            world.removeBlock(position, false);
        }
    }
    
    static {
        SHAPE = Block.column(16.0, 0.0, 1.0);
    }
}
