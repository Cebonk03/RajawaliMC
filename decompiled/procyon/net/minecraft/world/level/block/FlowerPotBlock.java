// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import com.google.common.collect.Maps;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.TriState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import org.bukkit.craftbukkit.block.CraftBlockType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.stats.Stats;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import io.papermc.paper.event.player.PlayerFlowerPotManipulateEvent;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import com.mojang.serialization.MapCodec;

public class FlowerPotBlock extends Block
{
    public static final MapCodec<FlowerPotBlock> CODEC;
    private static final Map<Block, Block> POTTED_BY_CONTENT;
    private static final VoxelShape SHAPE;
    private final Block potted;
    
    public MapCodec<FlowerPotBlock> codec() {
        return FlowerPotBlock.CODEC;
    }
    
    public FlowerPotBlock(final Block potted, final Properties properties) {
        super(properties);
        this.potted = potted;
        FlowerPotBlock.POTTED_BY_CONTENT.put(potted, this);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return FlowerPotBlock.SHAPE;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final Item item = stack.getItem();
        Block air;
        if (item instanceof final BlockItem blockItem) {
            air = FlowerPotBlock.POTTED_BY_CONTENT.getOrDefault(blockItem.getBlock(), Blocks.AIR);
        }
        else {
            air = Blocks.AIR;
        }
        final BlockState blockState = air.defaultBlockState();
        if (blockState.isAir()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!this.isEmpty()) {
            return InteractionResult.CONSUME;
        }
        final org.bukkit.block.Block block = CraftBlock.at(level, pos);
        final org.bukkit.inventory.ItemStack placedStack = CraftItemStack.asBukkitCopy(stack);
        final PlayerFlowerPotManipulateEvent event = new PlayerFlowerPotManipulateEvent((org.bukkit.entity.Player)player.getBukkitEntity(), block, placedStack, true);
        if (!event.callEvent()) {
            player.containerMenu.forceHeldSlot(hand);
            return InteractionResult.CONSUME;
        }
        level.setBlock(pos, blockState, 3);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        player.awardStat(Stats.POT_FLOWER);
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (this.isEmpty()) {
            return InteractionResult.CONSUME;
        }
        final ItemStack itemStack = new ItemStack(this.potted);
        final org.bukkit.block.Block block = CraftBlock.at(level, pos);
        final org.bukkit.inventory.ItemStack pottedStack = new org.bukkit.inventory.ItemStack(CraftBlockType.minecraftToBukkit(this.potted));
        final PlayerFlowerPotManipulateEvent event = new PlayerFlowerPotManipulateEvent((org.bukkit.entity.Player)player.getBukkitEntity(), block, pottedStack, false);
        if (!event.callEvent()) {
            player.containerMenu.sendAllDataToRemote();
            return InteractionResult.PASS;
        }
        if (!player.addItem(itemStack)) {
            player.drop(itemStack, false);
        }
        level.setBlock(pos, Blocks.FLOWER_POT.defaultBlockState(), 3);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected ItemStack getCloneItemStack(final LevelReader level, final BlockPos pos, final BlockState state, final boolean includeData) {
        return this.isEmpty() ? super.getCloneItemStack(level, pos, state, includeData) : new ItemStack(this.potted);
    }
    
    private boolean isEmpty() {
        return this.potted == Blocks.AIR;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        return (direction == Direction.DOWN && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    public Block getPotted() {
        return this.potted;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.is(Blocks.POTTED_OPEN_EYEBLOSSOM) || state.is(Blocks.POTTED_CLOSED_EYEBLOSSOM);
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (this.isRandomlyTicking(state)) {
            final boolean flag = this.potted == Blocks.OPEN_EYEBLOSSOM;
            final boolean flag2 = level.environmentAttributes().getValue(EnvironmentAttributes.EYEBLOSSOM_OPEN, pos).toBoolean(flag);
            if (flag != flag2) {
                level.setBlock(pos, this.opposite(state), 3);
                final EyeblossomBlock.Type type = EyeblossomBlock.Type.fromBoolean(flag).transform();
                type.spawnTransformParticle(level, pos, random);
                level.playSound(null, pos, type.longSwitchSound(), SoundSource.BLOCKS, 1.0f, 1.0f);
            }
        }
        super.randomTick(state, level, pos, random);
    }
    
    public BlockState opposite(final BlockState state) {
        if (state.is(Blocks.POTTED_OPEN_EYEBLOSSOM)) {
            return Blocks.POTTED_CLOSED_EYEBLOSSOM.defaultBlockState();
        }
        return state.is(Blocks.POTTED_CLOSED_EYEBLOSSOM) ? Blocks.POTTED_OPEN_EYEBLOSSOM.defaultBlockState() : state;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("potted").forGetter(flowerPotBlock -> flowerPotBlock.potted), BlockBehaviour.propertiesCodec()).apply(instance, FlowerPotBlock::new));
        POTTED_BY_CONTENT = Maps.newHashMap();
        SHAPE = Block.column(6.0, 0.0, 6.0);
    }
}
