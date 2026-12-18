// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import java.util.Iterator;
import org.bukkit.event.player.PlayerHarvestBlockEvent;
import java.util.List;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import java.util.ArrayList;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class SweetBerryBushBlock extends VegetationBlock implements BonemealableBlock
{
    public static final MapCodec<SweetBerryBushBlock> CODEC;
    private static final float HURT_SPEED_THRESHOLD = 0.003f;
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE;
    private static final VoxelShape SHAPE_SAPLING;
    private static final VoxelShape SHAPE_GROWING;
    
    public MapCodec<SweetBerryBushBlock> codec() {
        return SweetBerryBushBlock.CODEC;
    }
    
    public SweetBerryBushBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, 0));
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return new ItemStack(Items.SWEET_BERRIES);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return switch (state.getValue((Property<Integer>)SweetBerryBushBlock.AGE)) {
            case 0 -> SweetBerryBushBlock.SHAPE_SAPLING;
            case 3 -> Shapes.block();
            default -> SweetBerryBushBlock.SHAPE_GROWING;
        };
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Integer>)SweetBerryBushBlock.AGE) < 3;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        final int ageValue = state.getValue((Property<Integer>)SweetBerryBushBlock.AGE);
        if (ageValue < 3 && random.nextFloat() < level.spigotConfig.sweetBerryModifier / 500.0f && level.getRawBrightness(pos.above(), 0) >= 9) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, ageValue + 1);
            if (!CraftEventFactory.handleBlockGrowEvent(level, pos, blockState, 2)) {
                return;
            }
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(blockState));
        }
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (entity instanceof LivingEntity && entity.getType() != EntityType.FOX && entity.getType() != EntityType.BEE) {
            entity.makeStuckInBlock(state, new Vec3(0.800000011920929, 0.75, 0.800000011920929));
            if (level instanceof final ServerLevel serverLevel) {
                if (state.getValue((Property<Integer>)SweetBerryBushBlock.AGE) != 0) {
                    final Vec3 vec3 = entity.isClientAuthoritative() ? entity.getKnownMovement() : entity.oldPosition().subtract(entity.position());
                    if (vec3.horizontalDistanceSqr() > 0.0) {
                        final double abs = Math.abs(vec3.x());
                        final double abs2 = Math.abs(vec3.z());
                        if (abs >= 0.003000000026077032 || abs2 >= 0.003000000026077032) {
                            entity.hurtServer(serverLevel, level.damageSources().sweetBerryBush().eventBlockDamager(level, pos), 1.0f);
                        }
                    }
                }
            }
        }
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final int ageValue = state.getValue((Property<Integer>)SweetBerryBushBlock.AGE);
        final boolean flag = ageValue == 3;
        return (!flag && stack.is(Items.BONE_MEAL)) ? InteractionResult.PASS : super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (state.getValue((Property<Integer>)SweetBerryBushBlock.AGE) > 1) {
            if (level instanceof final ServerLevel serverLevel) {
                final List<ItemStack> drops = new ArrayList<ItemStack>();
                org.bukkit.inventory.ItemStack itemStack = null;
                Block.dropFromBlockInteractLootTable(serverLevel, BuiltInLootTables.HARVEST_SWEET_BERRY_BUSH, state, level.getBlockEntity(pos), null, player, (serverLevel1, itemStack) -> drops.add(itemStack));
                final PlayerHarvestBlockEvent event = CraftEventFactory.callPlayerHarvestBlockEvent(level, pos, player, InteractionHand.MAIN_HAND, drops);
                if (event.isCancelled()) {
                    return InteractionResult.SUCCESS;
                }
                final Iterator<org.bukkit.inventory.ItemStack> iterator = event.getItemsHarvested().iterator();
                while (iterator.hasNext()) {
                    itemStack = iterator.next();
                    Block.popResource(level, pos, CraftItemStack.asNMSCopy(itemStack));
                }
                serverLevel.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1.0f, 0.8f + serverLevel.random.nextFloat() * 0.4f);
                final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, 1);
                serverLevel.setBlock(pos, blockState, 2);
                serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, blockState));
            }
            return InteractionResult.SUCCESS;
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SweetBerryBushBlock.AGE);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return state.getValue((Property<Integer>)SweetBerryBushBlock.AGE) < 3;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final int min = Math.min(3, state.getValue((Property<Integer>)SweetBerryBushBlock.AGE) + 1);
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SweetBerryBushBlock.AGE, min), 2);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SweetBerryBushBlock::new);
        AGE = BlockStateProperties.AGE_3;
        SHAPE_SAPLING = Block.column(10.0, 0.0, 8.0);
        SHAPE_GROWING = Block.column(14.0, 0.0, 16.0);
    }
}
