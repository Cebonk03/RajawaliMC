// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ParticleUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BaseCoralWallFanBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public class BoneMealItem extends Item
{
    public static final int GRASS_SPREAD_WIDTH = 3;
    public static final int GRASS_SPREAD_HEIGHT = 1;
    public static final int GRASS_COUNT_MULTIPLIER = 3;
    
    public BoneMealItem(final Properties properties) {
        super(properties);
    }
    
    @Override
    public InteractionResult useOn(final UseOnContext context) {
        return applyBonemeal(context);
    }
    
    public static InteractionResult applyBonemeal(final UseOnContext context) {
        final Level level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        final BlockPos blockPos = clickedPos.relative(context.getClickedFace());
        final ItemStack itemInHand = context.getItemInHand();
        if (growCrop(itemInHand, level, clickedPos)) {
            if (!level.isClientSide()) {
                if (context.getPlayer() != null) {
                    itemInHand.causeUseVibration(context.getPlayer(), GameEvent.ITEM_INTERACT_FINISH);
                }
                level.levelEvent(1505, clickedPos, 15);
            }
            return InteractionResult.SUCCESS;
        }
        final BlockState blockState = level.getBlockState(clickedPos);
        final boolean isFaceSturdy = blockState.isFaceSturdy(level, clickedPos, context.getClickedFace());
        if (isFaceSturdy && growWaterPlant(itemInHand, level, blockPos, context.getClickedFace())) {
            if (!level.isClientSide()) {
                if (context.getPlayer() != null) {
                    itemInHand.causeUseVibration(context.getPlayer(), GameEvent.ITEM_INTERACT_FINISH);
                }
                level.levelEvent(1505, blockPos, 15);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
    
    public static boolean growCrop(final ItemStack stack, final Level level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        final Block block = blockState.getBlock();
        if (block instanceof final BonemealableBlock bonemealableBlock) {
            if (bonemealableBlock.isValidBonemealTarget(level, pos, blockState)) {
                if (level instanceof final ServerLevel serverLevel) {
                    if (bonemealableBlock.isBonemealSuccess(level, level.random, pos, blockState)) {
                        bonemealableBlock.performBonemeal(serverLevel, level.random, pos, blockState);
                    }
                    stack.shrink(1);
                }
                return true;
            }
        }
        return false;
    }
    
    public static boolean growWaterPlant(final ItemStack stack, final Level level, final BlockPos pos, final Direction clickedSide) {
        if (!level.getBlockState(pos).is(Blocks.WATER) || level.getFluidState(pos).getAmount() != 8) {
            return false;
        }
        if (!(level instanceof ServerLevel)) {
            return true;
        }
        final RandomSource random = level.getRandom();
        int i = 0;
    Label_0045:
        while (i < 128) {
            BlockPos blockPos = pos;
            BlockState blockState = Blocks.SEAGRASS.defaultBlockState();
            while (true) {
                for (int i2 = 0; i2 < i / 16; ++i2) {
                    blockPos = blockPos.offset(random.nextInt(3) - 1, (random.nextInt(3) - 1) * random.nextInt(3) / 2, random.nextInt(3) - 1);
                    if (level.getBlockState(blockPos).isCollisionShapeFullBlock(level, blockPos)) {
                        ++i;
                        continue Label_0045;
                    }
                }
                final Holder<Biome> biome = level.getBiome(blockPos);
                if (biome.is(BiomeTags.PRODUCES_CORALS_FROM_BONEMEAL)) {
                    if (i == 0 && clickedSide != null && clickedSide.getAxis().isHorizontal()) {
                        blockState = BuiltInRegistries.BLOCK.getRandomElementOf(BlockTags.WALL_CORALS, level.random).map(holder -> holder.value().defaultBlockState()).orElse(blockState);
                        if (blockState.hasProperty(BaseCoralWallFanBlock.FACING)) {
                            blockState = ((StateHolder<O, BlockState>)blockState).setValue(BaseCoralWallFanBlock.FACING, clickedSide);
                        }
                    }
                    else if (random.nextInt(4) == 0) {
                        blockState = BuiltInRegistries.BLOCK.getRandomElementOf(BlockTags.UNDERWATER_BONEMEALS, level.random).map(holder -> holder.value().defaultBlockState()).orElse(blockState);
                    }
                }
                if (blockState.is(BlockTags.WALL_CORALS, blockStateBase -> blockStateBase.hasProperty(BaseCoralWallFanBlock.FACING))) {
                    for (int i3 = 0; !blockState.canSurvive(level, blockPos) && i3 < 4; blockState = ((StateHolder<O, BlockState>)blockState).setValue(BaseCoralWallFanBlock.FACING, Direction.Plane.HORIZONTAL.getRandomDirection(random)), ++i3) {}
                }
                if (!blockState.canSurvive(level, blockPos)) {
                    continue;
                }
                final BlockState blockState2 = level.getBlockState(blockPos);
                if (blockState2.is(Blocks.WATER) && level.getFluidState(blockPos).getAmount() == 8) {
                    level.setBlock(blockPos, blockState, 3);
                    continue;
                }
                if (blockState2.is(Blocks.SEAGRASS) && ((BonemealableBlock)Blocks.SEAGRASS).isValidBonemealTarget(level, blockPos, blockState2) && random.nextInt(10) == 0) {
                    ((BonemealableBlock)Blocks.SEAGRASS).performBonemeal((ServerLevel)level, random, blockPos, blockState2);
                }
                continue;
            }
        }
        stack.shrink(1);
        return true;
    }
    
    public static void addGrowthParticles(final LevelAccessor level, final BlockPos pos, final int data) {
        final BlockState blockState = level.getBlockState(pos);
        final Block block = blockState.getBlock();
        if (block instanceof final BonemealableBlock bonemealableBlock) {
            final BlockPos particlePos = bonemealableBlock.getParticlePos(pos);
            switch (bonemealableBlock.getType()) {
                case NEIGHBOR_SPREADER: {
                    ParticleUtils.spawnParticles(level, particlePos, data * 3, 3.0, 1.0, false, ParticleTypes.HAPPY_VILLAGER);
                    break;
                }
                case GROWER: {
                    ParticleUtils.spawnParticleInBlock(level, particlePos, data, ParticleTypes.HAPPY_VILLAGER);
                    break;
                }
            }
        }
        else if (blockState.is(Blocks.WATER)) {
            ParticleUtils.spawnParticles(level, pos, data * 3, 3.0, 1.0, false, ParticleTypes.HAPPY_VILLAGER);
        }
    }
}
