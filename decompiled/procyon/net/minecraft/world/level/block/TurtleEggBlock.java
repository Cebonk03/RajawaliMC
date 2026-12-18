// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.tags.BlockTags;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.event.Cancellable;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class TurtleEggBlock extends Block
{
    public static final MapCodec<TurtleEggBlock> CODEC;
    public static final IntegerProperty HATCH;
    public static final IntegerProperty EGGS;
    public static final int MAX_HATCH_LEVEL = 2;
    public static final int MIN_EGGS = 1;
    public static final int MAX_EGGS = 4;
    private static final VoxelShape SHAPE_SINGLE;
    private static final VoxelShape SHAPE_MULTIPLE;
    
    public MapCodec<TurtleEggBlock> codec() {
        return TurtleEggBlock.CODEC;
    }
    
    public TurtleEggBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)TurtleEggBlock.HATCH, 0)).setValue((Property<Comparable>)TurtleEggBlock.EGGS, 1));
    }
    
    @Override
    public void stepOn(final Level level, final BlockPos pos, final BlockState state, final Entity entity) {
        if (!entity.isSteppingCarefully()) {
            this.destroyEgg(level, state, pos, entity, 100);
        }
        super.stepOn(level, pos, state, entity);
    }
    
    @Override
    public void fallOn(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final double fallDistance) {
        if (!(entity instanceof Zombie)) {
            this.destroyEgg(level, state, pos, entity, 3);
        }
        super.fallOn(level, state, pos, entity, fallDistance);
    }
    
    private void destroyEgg(final Level level, final BlockState state, final BlockPos pos, final Entity entity, final int chance) {
        if (state.is(Blocks.TURTLE_EGG) && level instanceof ServerLevel) {
            final ServerLevel serverLevel = (ServerLevel)level;
            if (this.canDestroyEgg(serverLevel, entity) && level.random.nextInt(chance) == 0) {
                Cancellable cancellable;
                if (entity instanceof final Player player) {
                    cancellable = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null, InteractSource.BREAK_TURTLE_EGG);
                }
                else {
                    cancellable = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos));
                    level.getCraftServer().getPluginManager().callEvent((Event)cancellable);
                }
                if (cancellable.isCancelled()) {
                    return;
                }
                this.decreaseEggs(serverLevel, pos, state);
            }
        }
    }
    
    public void decreaseEggs(final Level level, final BlockPos pos, final BlockState state) {
        level.playSound(null, pos, SoundEvents.TURTLE_EGG_BREAK, SoundSource.BLOCKS, 0.7f, 0.9f + level.random.nextFloat() * 0.2f);
        final int eggsValue = state.getValue((Property<Integer>)TurtleEggBlock.EGGS);
        if (eggsValue <= 1) {
            level.destroyBlock(pos, false);
        }
        else {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TurtleEggBlock.EGGS, eggsValue - 1), 2);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
            level.levelEvent(2001, pos, Block.getId(state));
        }
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (this.shouldUpdateHatchLevel(level, pos) && onSand(level, pos)) {
            final int hatchValue = state.getValue((Property<Integer>)TurtleEggBlock.HATCH);
            if (hatchValue < 2) {
                if (!CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TurtleEggBlock.HATCH, hatchValue + 1), 2)) {
                    return;
                }
                level.playSound(null, pos, SoundEvents.TURTLE_EGG_CRACK, SoundSource.BLOCKS, 0.7f, 0.9f + random.nextFloat() * 0.2f);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            }
            else {
                if (CraftEventFactory.callBlockFadeEvent(level, pos, Blocks.AIR.defaultBlockState()).isCancelled()) {
                    return;
                }
                level.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.BLOCKS, 0.7f, 0.9f + random.nextFloat() * 0.2f);
                level.removeBlock(pos, false);
                level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
                for (int i = 0; i < state.getValue((Property<Integer>)TurtleEggBlock.EGGS); ++i) {
                    level.levelEvent(2001, pos, Block.getId(state));
                    final Turtle turtle = EntityType.TURTLE.create(level, EntitySpawnReason.BREEDING);
                    if (turtle != null) {
                        turtle.setAge(-24000);
                        turtle.setHomePos(pos);
                        turtle.snapTo(pos.getX() + 0.3 + i * 0.2, pos.getY(), pos.getZ() + 0.3, 0.0f, 0.0f);
                        level.addFreshEntity(turtle, CreatureSpawnEvent.SpawnReason.EGG);
                    }
                }
            }
        }
    }
    
    public static boolean onSand(final BlockGetter level, final BlockPos pos) {
        return isSand(level, pos.below());
    }
    
    public static boolean isSand(final BlockGetter level, final BlockPos pos) {
        return level.getBlockState(pos).is(BlockTags.SAND);
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (onSand(level, pos) && !level.isClientSide()) {
            level.levelEvent(2012, pos, 15);
        }
    }
    
    private boolean shouldUpdateHatchLevel(final Level level, final BlockPos pos) {
        final float value = level.environmentAttributes().getValue(EnvironmentAttributes.TURTLE_EGG_HATCH_CHANCE, pos);
        return value > 0.0f && level.random.nextFloat() < value;
    }
    
    @Override
    public void playerDestroy(final Level level, final Player player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack stack, final boolean includeDrops, final boolean dropExp) {
        super.playerDestroy(level, player, pos, state, blockEntity, stack, includeDrops, dropExp);
        this.decreaseEggs(level, pos, state);
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return (!useContext.isSecondaryUseActive() && useContext.getItemInHand().is(this.asItem()) && state.getValue((Property<Integer>)TurtleEggBlock.EGGS) < 4) || super.canBeReplaced(state, useContext);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        return blockState.is(this) ? ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)TurtleEggBlock.EGGS, Math.min(4, blockState.getValue((Property<Integer>)TurtleEggBlock.EGGS) + 1)) : super.getStateForPlacement(context);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return (state.getValue((Property<Integer>)TurtleEggBlock.EGGS) == 1) ? TurtleEggBlock.SHAPE_SINGLE : TurtleEggBlock.SHAPE_MULTIPLE;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TurtleEggBlock.HATCH, TurtleEggBlock.EGGS);
    }
    
    private boolean canDestroyEgg(final ServerLevel level, final Entity entity) {
        return !(entity instanceof Turtle) && !(entity instanceof Bat) && entity instanceof LivingEntity && (entity instanceof Player || level.getGameRules().get(GameRules.MOB_GRIEFING));
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TurtleEggBlock::new);
        HATCH = BlockStateProperties.HATCH;
        EGGS = BlockStateProperties.EGGS;
        SHAPE_SINGLE = Block.box(3.0, 0.0, 3.0, 12.0, 7.0, 12.0);
        SHAPE_MULTIPLE = Block.column(14.0, 0.0, 7.0);
    }
}
