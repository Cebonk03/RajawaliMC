// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.Mth;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.world.level.ItemLike;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import io.papermc.paper.event.block.PlayerShearBlockEvent;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import java.util.ArrayList;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.entity.Entity;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import org.bukkit.event.entity.EntityTargetEvent;
import net.minecraft.util.Util;
import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.phys.AABB;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class BeehiveBlock extends BaseEntityBlock
{
    public static final MapCodec<BeehiveBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final IntegerProperty HONEY_LEVEL;
    public static final int MAX_HONEY_LEVELS = 5;
    
    public MapCodec<BeehiveBlock> codec() {
        return BeehiveBlock.CODEC;
    }
    
    public BeehiveBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)BeehiveBlock.HONEY_LEVEL, 0)).setValue(BeehiveBlock.FACING, Direction.NORTH));
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return state.getValue((Property<Integer>)BeehiveBlock.HONEY_LEVEL);
    }
    
    @Override
    public void playerDestroy(final Level level, final Player player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack stack, final boolean includeDrops, final boolean dropExp) {
        super.playerDestroy(level, player, pos, state, blockEntity, stack, includeDrops, dropExp);
        if (!level.isClientSide() && blockEntity instanceof BeehiveBlockEntity) {
            final BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity)blockEntity;
            if (!EnchantmentHelper.hasTag(stack, EnchantmentTags.PREVENTS_BEE_SPAWNS_WHEN_MINING)) {
                beehiveBlockEntity.emptyAllLivingFromHive(player, state, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
                Containers.updateNeighboursAfterDestroy(state, level, pos);
                this.angerNearbyBees(level, pos);
            }
        }
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
        this.angerNearbyBees(level, pos);
    }
    
    private void angerNearbyBees(final Level level, final BlockPos pos) {
        final AABB aabb = new AABB(pos).inflate(8.0, 6.0, 8.0);
        final List<Bee> entitiesOfClass = level.getEntitiesOfClass(Bee.class, aabb);
        if (!entitiesOfClass.isEmpty()) {
            final List<Player> entitiesOfClass2 = level.getEntitiesOfClass(Player.class, aabb);
            if (entitiesOfClass2.isEmpty()) {
                return;
            }
            for (final Bee bee : entitiesOfClass) {
                if (bee.getTarget() == null) {
                    final Player player = Util.getRandom(entitiesOfClass2, level.random);
                    bee.setTarget(player, EntityTargetEvent.TargetReason.CLOSEST_PLAYER);
                }
            }
        }
    }
    
    public static void dropHoneycomb(final ServerLevel level, final ItemStack stack, final BlockState state, final BlockEntity blockEntity, final Entity entity, final BlockPos pos) {
        Block.dropFromBlockInteractLootTable(level, BuiltInLootTables.HARVEST_BEEHIVE, state, blockEntity, stack, entity, (serverLevel, itemStack) -> Block.popResource(serverLevel, pos, itemStack));
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final int honeyLevelValue = state.getValue((Property<Integer>)BeehiveBlock.HONEY_LEVEL);
        boolean flag = false;
        if (honeyLevelValue >= 5) {
            final Item item = stack.getItem();
            Label_0363: {
                if (level instanceof final ServerLevel serverLevel) {
                    if (stack.is(Items.SHEARS)) {
                        final List<org.bukkit.inventory.ItemStack> drops = new ArrayList<org.bukkit.inventory.ItemStack>();
                        org.bukkit.inventory.ItemStack itemStack = null;
                        Block.dropFromBlockInteractLootTable(serverLevel, BuiltInLootTables.HARVEST_BEEHIVE, state, level.getBlockEntity(pos), stack, player, (serverLevel1, itemStack) -> drops.add(CraftItemStack.asCraftMirror(itemStack)));
                        final PlayerShearBlockEvent event = new PlayerShearBlockEvent((org.bukkit.entity.Player)player.getBukkitEntity(), CraftBlock.at(level, pos), CraftItemStack.asCraftMirror(stack), CraftEquipmentSlot.getHand(hand), drops);
                        if (!event.callEvent()) {
                            return InteractionResult.PASS;
                        }
                        final Iterator<org.bukkit.inventory.ItemStack> iterator = event.getDrops().iterator();
                        while (iterator.hasNext()) {
                            itemStack = iterator.next();
                            Block.popResource(serverLevel, pos, CraftItemStack.asNMSCopy(itemStack));
                        }
                        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0f, 1.0f);
                        stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
                        flag = true;
                        level.gameEvent(player, GameEvent.SHEAR, pos);
                        break Label_0363;
                    }
                }
                if (stack.is(Items.GLASS_BOTTLE)) {
                    stack.shrink(1);
                    level.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0f, 1.0f);
                    if (stack.isEmpty()) {
                        player.setItemInHand(hand, new ItemStack(Items.HONEY_BOTTLE));
                    }
                    else if (!player.getInventory().add(new ItemStack(Items.HONEY_BOTTLE))) {
                        player.drop(new ItemStack(Items.HONEY_BOTTLE), false);
                    }
                    flag = true;
                    level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                }
            }
            if (!level.isClientSide() && flag) {
                player.awardStat(Stats.ITEM_USED.get(item));
            }
        }
        if (flag) {
            if (!CampfireBlock.isSmokeyPos(level, pos)) {
                if (this.hiveContainsBees(level, pos)) {
                    this.angerNearbyBees(level, pos);
                }
                this.releaseBeesAndResetHoneyLevel(level, state, pos, player, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
            }
            else {
                this.resetHoneyLevel(level, state, pos);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    private boolean hiveContainsBees(final Level level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final BeehiveBlockEntity beehiveBlockEntity) {
            if (!beehiveBlockEntity.isEmpty()) {
                return true;
            }
        }
        return false;
    }
    
    public void releaseBeesAndResetHoneyLevel(final Level level, final BlockState state, final BlockPos pos, final Player player, final BeehiveBlockEntity.BeeReleaseStatus beeReleaseStatus) {
        this.resetHoneyLevel(level, state, pos);
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final BeehiveBlockEntity beehiveBlockEntity) {
            beehiveBlockEntity.emptyAllLivingFromHive(player, state, beeReleaseStatus);
        }
    }
    
    public void resetHoneyLevel(final Level level, final BlockState state, final BlockPos pos) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BeehiveBlock.HONEY_LEVEL, 0), 3);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Integer>)BeehiveBlock.HONEY_LEVEL) >= 5) {
            for (int i = 0; i < random.nextInt(1) + 1; ++i) {
                this.trySpawnDripParticles(level, pos, state);
            }
        }
    }
    
    private void trySpawnDripParticles(final Level level, final BlockPos pos, final BlockState state) {
        if (state.getFluidState().isEmpty() && level.random.nextFloat() >= 0.3f) {
            final VoxelShape collisionShape = state.getCollisionShape(level, pos);
            final double d = collisionShape.max(Direction.Axis.Y);
            if (d >= 1.0 && !state.is(BlockTags.IMPERMEABLE)) {
                final double d2 = collisionShape.min(Direction.Axis.Y);
                if (d2 > 0.0) {
                    this.spawnParticle(level, pos, collisionShape, pos.getY() + d2 - 0.05);
                }
                else {
                    final BlockPos blockPos = pos.below();
                    final BlockState blockState = level.getBlockState(blockPos);
                    final VoxelShape collisionShape2 = blockState.getCollisionShape(level, blockPos);
                    final double d3 = collisionShape2.max(Direction.Axis.Y);
                    if ((d3 < 1.0 || !blockState.isCollisionShapeFullBlock(level, blockPos)) && blockState.getFluidState().isEmpty()) {
                        this.spawnParticle(level, pos, collisionShape, pos.getY() - 0.05);
                    }
                }
            }
        }
    }
    
    private void spawnParticle(final Level level, final BlockPos pos, final VoxelShape shape, final double y) {
        this.spawnFluidParticle(level, pos.getX() + shape.min(Direction.Axis.X), pos.getX() + shape.max(Direction.Axis.X), pos.getZ() + shape.min(Direction.Axis.Z), pos.getZ() + shape.max(Direction.Axis.Z), y);
    }
    
    private void spawnFluidParticle(final Level particleData, final double x1, final double x2, final double z1, final double z2, final double y) {
        particleData.addParticle(ParticleTypes.DRIPPING_HONEY, Mth.lerp(particleData.random.nextDouble(), x1, x2), y, Mth.lerp(particleData.random.nextDouble(), z1, z2), 0.0, 0.0, 0.0);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(BeehiveBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BeehiveBlock.HONEY_LEVEL, BeehiveBlock.FACING);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new BeehiveBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.BEEHIVE, BeehiveBlockEntity::serverTick);
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (level instanceof final ServerLevel serverLevel) {
            if (player.preventsBlockDrops() && serverLevel.getGameRules().get(GameRules.BLOCK_DROPS)) {
                final BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof final BeehiveBlockEntity beehiveBlockEntity) {
                    final int honeyLevelValue = state.getValue((Property<Integer>)BeehiveBlock.HONEY_LEVEL);
                    final boolean flag = !beehiveBlockEntity.isEmpty();
                    if (flag || honeyLevelValue > 0) {
                        final ItemStack itemStack = new ItemStack(this);
                        itemStack.applyComponents(beehiveBlockEntity.collectComponents());
                        itemStack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(BeehiveBlock.HONEY_LEVEL, honeyLevelValue));
                        final ItemEntity itemEntity = new ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), itemStack);
                        itemEntity.setDefaultPickUpDelay();
                        level.addFreshEntity(itemEntity);
                    }
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    protected List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        final Entity entity = params.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (entity instanceof PrimedTnt || entity instanceof Creeper || entity instanceof WitherSkull || entity instanceof WitherBoss || entity instanceof MinecartTNT) {
            final BlockEntity blockEntity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
            if (blockEntity instanceof final BeehiveBlockEntity beehiveBlockEntity) {
                beehiveBlockEntity.emptyAllLivingFromHive(null, state, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
            }
        }
        return super.getDrops(state, params);
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        final ItemStack itemStack = super.getCloneItemStack(level, pos, state, includeData);
        if (includeData) {
            itemStack.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(BeehiveBlock.HONEY_LEVEL, (Integer)state.getValue((Property<T>)BeehiveBlock.HONEY_LEVEL)));
        }
        return itemStack;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (level.getBlockState(neighborPos).getBlock() instanceof FireBlock) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final BeehiveBlockEntity beehiveBlockEntity) {
                beehiveBlockEntity.emptyAllLivingFromHive(null, state, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
            }
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(BeehiveBlock.FACING, rotation.rotate(state.getValue(BeehiveBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(BeehiveBlock.FACING)));
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BeehiveBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        HONEY_LEVEL = BlockStateProperties.LEVEL_HONEY;
    }
}
