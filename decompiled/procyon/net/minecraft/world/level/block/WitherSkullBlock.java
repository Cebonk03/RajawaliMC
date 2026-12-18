// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import java.util.function.Predicate;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.item.Items;
import java.util.Iterator;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import com.mojang.serialization.MapCodec;

public class WitherSkullBlock extends SkullBlock
{
    public static final MapCodec<WitherSkullBlock> CODEC;
    private static BlockPattern witherPatternFull;
    private static BlockPattern witherPatternBase;
    
    @Override
    public MapCodec<WitherSkullBlock> codec() {
        return WitherSkullBlock.CODEC;
    }
    
    protected WitherSkullBlock(final Properties properties) {
        super(Types.WITHER_SKELETON, properties);
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        checkSpawn(level, pos);
    }
    
    public static void checkSpawn(final Level level, final BlockPos pos) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final SkullBlockEntity skullBlockEntity) {
            checkSpawn(level, pos, skullBlockEntity);
        }
    }
    
    public static void checkSpawn(final Level level, final BlockPos pos, final SkullBlockEntity blockEntity) {
        if (level.captureBlockStates) {
            return;
        }
        if (!level.isClientSide()) {
            final BlockState blockState = blockEntity.getBlockState();
            final boolean flag = blockState.is(Blocks.WITHER_SKELETON_SKULL) || blockState.is(Blocks.WITHER_SKELETON_WALL_SKULL);
            if (flag && pos.getY() >= level.getMinY() && level.getDifficulty() != Difficulty.PEACEFUL) {
                final BlockPattern.BlockPatternMatch blockPatternMatch = getOrCreateWitherFull().find(level, pos);
                if (blockPatternMatch != null) {
                    final WitherBoss witherBoss = EntityType.WITHER.create(level, EntitySpawnReason.TRIGGERED);
                    if (witherBoss != null) {
                        final BlockPos pos2 = blockPatternMatch.getBlock(1, 2, 0).getPos();
                        witherBoss.snapTo(pos2.getX() + 0.5, pos2.getY() + 0.55, pos2.getZ() + 0.5, (blockPatternMatch.getForwards().getAxis() == Direction.Axis.X) ? 0.0f : 90.0f, 0.0f);
                        witherBoss.yBodyRot = ((blockPatternMatch.getForwards().getAxis() == Direction.Axis.X) ? 0.0f : 90.0f);
                        witherBoss.makeInvulnerable();
                        if (!level.addFreshEntity(witherBoss, CreatureSpawnEvent.SpawnReason.BUILD_WITHER)) {
                            return;
                        }
                        CarvedPumpkinBlock.clearPatternBlocks(level, blockPatternMatch);
                        for (final ServerPlayer serverPlayer : level.getEntitiesOfClass(ServerPlayer.class, witherBoss.getBoundingBox().inflate(50.0))) {
                            CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, witherBoss);
                        }
                        CarvedPumpkinBlock.updatePatternBlocks(level, blockPatternMatch);
                    }
                }
            }
        }
    }
    
    public static boolean canSpawnMob(final Level level, final BlockPos pos, final ItemStack stack) {
        return stack.is(Items.WITHER_SKELETON_SKULL) && pos.getY() >= level.getMinY() + 2 && level.getDifficulty() != Difficulty.PEACEFUL && !level.isClientSide() && getOrCreateWitherBase().find(level, pos) != null;
    }
    
    private static BlockPattern getOrCreateWitherFull() {
        if (WitherSkullBlock.witherPatternFull == null) {
            WitherSkullBlock.witherPatternFull = BlockPatternBuilder.start().aisle("^^^", "###", "~#~").where('#', block -> block.getState().is(BlockTags.WITHER_SUMMON_BASE_BLOCKS)).where('^', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.WITHER_SKELETON_SKULL).or(BlockStatePredicate.forBlock(Blocks.WITHER_SKELETON_WALL_SKULL)))).where('~', block -> block.getState().isAir()).build();
        }
        return WitherSkullBlock.witherPatternFull;
    }
    
    private static BlockPattern getOrCreateWitherBase() {
        if (WitherSkullBlock.witherPatternBase == null) {
            WitherSkullBlock.witherPatternBase = BlockPatternBuilder.start().aisle("   ", "###", "~#~").where('#', block -> block.getState().is(BlockTags.WITHER_SUMMON_BASE_BLOCKS)).where('~', block -> block.getState().isAir()).build();
        }
        return WitherSkullBlock.witherPatternBase;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(WitherSkullBlock::new);
    }
}
