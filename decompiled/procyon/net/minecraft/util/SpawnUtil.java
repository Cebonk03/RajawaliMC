// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import org.bukkit.event.entity.EntityRemoveEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LevelAccessor;
import java.util.function.Consumer;
import com.destroystokyo.paper.event.entity.PreCreatureSpawnEvent;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.util.CraftLocation;
import net.minecraft.core.Vec3i;
import javax.annotation.Nullable;
import org.bukkit.event.entity.CreatureSpawnEvent;
import java.util.Optional;
import net.minecraft.world.entity.Mob;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;

public class SpawnUtil
{
    public static <T extends Mob> Optional<T> trySpawnMob(final EntityType<T> entityType, final EntitySpawnReason spawnReason, final ServerLevel level, final BlockPos pos, final int attempts, final int range, final int yOffset, final Strategy strategy, final boolean checkCollision) {
        return trySpawnMob(entityType, spawnReason, level, pos, attempts, range, yOffset, strategy, checkCollision, CreatureSpawnEvent.SpawnReason.DEFAULT, null);
    }
    
    public static <T extends Mob> Optional<T> trySpawnMob(final EntityType<T> entityType, final EntitySpawnReason spawnReason, final ServerLevel level, final BlockPos pos, final int attempts, final int range, final int yOffset, final Strategy strategy, final boolean checkCollision, final CreatureSpawnEvent.SpawnReason reason, @Nullable final Runnable onAbort) {
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        for (int i = 0; i < attempts; ++i) {
            final int i2 = Mth.randomBetweenInclusive(level.random, -range, range);
            final int i3 = Mth.randomBetweenInclusive(level.random, -range, range);
            mutableBlockPos.setWithOffset(pos, i2, yOffset, i3);
            if (level.getWorldBorder().isWithinBounds(mutableBlockPos) && moveToPossibleSpawnPosition(level, yOffset, mutableBlockPos, strategy) && (!checkCollision || level.noCollision(entityType.getSpawnAABB(mutableBlockPos.getX() + 0.5, mutableBlockPos.getY(), mutableBlockPos.getZ() + 0.5)))) {
                final PreCreatureSpawnEvent event = new PreCreatureSpawnEvent(CraftLocation.toBukkit(pos, level), CraftEntityType.minecraftToBukkit(entityType), reason);
                if (!event.callEvent()) {
                    if (event.shouldAbortSpawn()) {
                        if (onAbort != null) {
                            onAbort.run();
                        }
                        return Optional.empty();
                    }
                    break;
                }
                else {
                    final T mob = entityType.create(level, null, mutableBlockPos, spawnReason, false, false);
                    if (mob != null) {
                        if (mob.checkSpawnRules(level, spawnReason) && mob.checkSpawnObstruction(level)) {
                            level.addFreshEntityWithPassengers(mob, reason);
                            if (mob.isRemoved()) {
                                return Optional.empty();
                            }
                            mob.playAmbientSound();
                            return Optional.of(mob);
                        }
                        else {
                            mob.discard(null);
                        }
                    }
                }
            }
        }
        return Optional.empty();
    }
    
    private static boolean moveToPossibleSpawnPosition(final ServerLevel level, final int yOffset, final BlockPos.MutableBlockPos pos, final Strategy strategy) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos().set(pos);
        BlockState blockState = level.getBlockState(mutableBlockPos);
        for (int i = yOffset; i >= -yOffset; --i) {
            pos.move(Direction.DOWN);
            mutableBlockPos.setWithOffset(pos, Direction.UP);
            final BlockState blockState2 = level.getBlockState(pos);
            if (strategy.canSpawnOn(level, pos, blockState2, mutableBlockPos, blockState)) {
                pos.move(Direction.UP);
                return true;
            }
            blockState = blockState2;
        }
        return false;
    }
    
    public interface Strategy
    {
        @Deprecated
        public static final Strategy LEGACY_IRON_GOLEM = (level, targetPos, targetState, attemptedPos, attemptedState) -> !targetState.is(Blocks.COBWEB) && !targetState.is(Blocks.CACTUS) && !targetState.is(Blocks.GLASS_PANE) && !(targetState.getBlock() instanceof StainedGlassPaneBlock) && !(targetState.getBlock() instanceof StainedGlassBlock) && !(targetState.getBlock() instanceof LeavesBlock) && !targetState.is(Blocks.CONDUIT) && !targetState.is(Blocks.ICE) && !targetState.is(Blocks.TNT) && !targetState.is(Blocks.GLOWSTONE) && !targetState.is(Blocks.BEACON) && !targetState.is(Blocks.SEA_LANTERN) && !targetState.is(Blocks.FROSTED_ICE) && !targetState.is(Blocks.TINTED_GLASS) && !targetState.is(Blocks.GLASS) && (attemptedState.isAir() || attemptedState.liquid()) && (targetState.isSolid() || targetState.is(Blocks.POWDER_SNOW));
        public static final Strategy ON_TOP_OF_COLLIDER = (level, targetPos, targetState, attemptedPos, attemptedState) -> attemptedState.getCollisionShape(level, attemptedPos).isEmpty() && Block.isFaceFull(targetState.getCollisionShape(level, targetPos), Direction.UP);
        public static final Strategy ON_TOP_OF_COLLIDER_NO_LEAVES = (level, targetPos, targetState, attemptedPos, attemptedState) -> attemptedState.getCollisionShape(level, attemptedPos).isEmpty() && !targetState.is(BlockTags.LEAVES) && Block.isFaceFull(targetState.getCollisionShape(level, targetPos), Direction.UP);
        
        boolean canSpawnOn(final ServerLevel p0, final BlockPos p1, final BlockState p2, final BlockPos p3, final BlockState p4);
    }
}
