// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class RedStoneOreBlock extends Block
{
    public static final MapCodec<RedStoneOreBlock> CODEC;
    public static final BooleanProperty LIT;
    
    public MapCodec<RedStoneOreBlock> codec() {
        return RedStoneOreBlock.CODEC;
    }
    
    public RedStoneOreBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)RedStoneOreBlock.LIT, false));
    }
    
    @Override
    protected void attack(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        interact(state, level, pos, player);
        super.attack(state, level, pos, player);
    }
    
    @Override
    public void stepOn(final Level level, final BlockPos pos, final BlockState state, final Entity entity) {
        if (!entity.isSteppingCarefully()) {
            if (entity instanceof final Player player) {
                final PlayerInteractEvent event = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null, InteractSource.STEP_ON_REDSTONE);
                if (!event.isCancelled()) {
                    interact(level.getBlockState(pos), level, pos, entity);
                }
            }
            else {
                final EntityInteractEvent event2 = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos));
                level.getCraftServer().getPluginManager().callEvent(event2);
                if (!event2.isCancelled()) {
                    interact(level.getBlockState(pos), level, pos, entity);
                }
            }
        }
        super.stepOn(level, pos, state, entity);
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (level.isClientSide()) {
            spawnParticles(level, pos);
        }
        else {
            interact(state, level, pos, player);
        }
        return (stack.getItem() instanceof BlockItem && new BlockPlaceContext(player, hand, stack, hitResult).canPlace()) ? InteractionResult.PASS : InteractionResult.SUCCESS;
    }
    
    private static void interact(final BlockState state, final Level level, final BlockPos pos, final Entity entity) {
        spawnParticles(level, pos);
        if (!state.getValue((Property<Boolean>)RedStoneOreBlock.LIT)) {
            if (!CraftEventFactory.callEntityChangeBlockEvent(entity, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneOreBlock.LIT, true))) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneOreBlock.LIT, true), 3);
        }
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Boolean>)RedStoneOreBlock.LIT);
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)RedStoneOreBlock.LIT)) {
            if (CraftEventFactory.callBlockFadeEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneOreBlock.LIT, false)).isCancelled()) {
                return;
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneOreBlock.LIT, false), 3);
        }
    }
    
    @Override
    protected void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
    }
    
    @Override
    public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        if (dropExperience) {
            return this.tryDropExperience(level, pos, stack, UniformInt.of(1, 5));
        }
        return 0;
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)RedStoneOreBlock.LIT)) {
            spawnParticles(level, pos);
        }
    }
    
    private static void spawnParticles(final Level level, final BlockPos pos) {
        final double d = 0.5625;
        final RandomSource randomSource = level.random;
        for (final Direction direction : Direction.VALUES) {
            final BlockPos blockPos = pos.relative(direction);
            if (!level.getBlockState(blockPos).isSolidRender()) {
                final Direction.Axis axis = direction.getAxis();
                final double d2 = (axis == Direction.Axis.X) ? (0.5 + 0.5625 * direction.getStepX()) : randomSource.nextFloat();
                final double d3 = (axis == Direction.Axis.Y) ? (0.5 + 0.5625 * direction.getStepY()) : randomSource.nextFloat();
                final double d4 = (axis == Direction.Axis.Z) ? (0.5 + 0.5625 * direction.getStepZ()) : randomSource.nextFloat();
                level.addParticle(DustParticleOptions.REDSTONE, pos.getX() + d2, pos.getY() + d3, pos.getZ() + d4, 0.0, 0.0, 0.0);
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RedStoneOreBlock.LIT);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(RedStoneOreBlock::new);
        LIT = RedstoneTorchBlock.LIT;
    }
}
