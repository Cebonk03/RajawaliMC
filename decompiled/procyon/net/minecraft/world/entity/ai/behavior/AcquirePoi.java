// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.level.pathfinder.Path;
import java.util.Set;
import java.util.List;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.universeprojects.util.thread.pathfinder.util.AsyncPathProcessor;
import net.minecraft.world.entity.Entity;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.Mob;
import java.util.HashSet;
import io.papermc.paper.util.PoiAccess;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import com.mojang.datafixers.kinds.App;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.apache.commons.lang3.mutable.MutableLong;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import java.util.function.BiPredicate;
import java.util.Optional;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import java.util.function.Predicate;

public class AcquirePoi
{
    public static final int SCAN_RANGE = 48;
    
    public static BehaviorControl<PathfinderMob> create(final Predicate<Holder<PoiType>> acquirablePois, final MemoryModuleType<GlobalPos> acquiringMemory, final boolean onlyIfAdult, final Optional<Byte> entityEventId, final BiPredicate<ServerLevel, BlockPos> predicate) {
        return create(acquirablePois, acquiringMemory, acquiringMemory, onlyIfAdult, entityEventId, predicate);
    }
    
    public static BehaviorControl<PathfinderMob> create(final Predicate<Holder<PoiType>> acquirablePois, final MemoryModuleType<GlobalPos> acquiringMemory, final boolean onlyIfAdult, final Optional<Byte> entityEventId) {
        return create(acquirablePois, acquiringMemory, acquiringMemory, onlyIfAdult, entityEventId, (serverLevel, blockPos) -> true);
    }
    
    public static BehaviorControl<PathfinderMob> create(final Predicate<Holder<PoiType>> acquirablePois, final MemoryModuleType<GlobalPos> existingAbsentMemory, final MemoryModuleType<GlobalPos> acquiringMemory, final boolean onlyIfAdult, final Optional<Byte> entityEventId, final BiPredicate<ServerLevel, BlockPos> predicate) {
        final int i = 5;
        final int i2 = 20;
        final MutableLong mutableLong = new MutableLong(0L);
        final Long2ObjectMap<JitteredLinearRetry> map = new Long2ObjectOpenHashMap<JitteredLinearRetry>();
        final OneShot<PathfinderMob> oneShot = BehaviorBuilder.create(instance -> instance.group(instance.absent(acquiringMemory)).apply(instance, memoryAccessor -> (level, mob, time) -> {
            if (onlyIfAdult && mob.isBaby()) {
                return 0;
            }
            else if (mutableLong.longValue() == 0L) {
                mutableLong.setValue(level.getGameTime() + level.random.nextInt(20));
                return 0;
            }
            else if (level.getGameTime() < mutableLong.longValue()) {
                return 0;
            }
            else {
                mutableLong.setValue(time + 20L + level.getRandom().nextInt(20));
                if (level.paperConfig().entities.behavior.stuckEntityPoiRetryDelay.enabled() && mob.getNavigation().isStuck()) {
                    mutableLong.add((long)level.paperConfig().entities.behavior.stuckEntityPoiRetryDelay.intValue());
                }
                final PoiManager poiManager = level.getPoiManager();
                map.long2ObjectEntrySet().removeIf(entry -> !((JitteredLinearRetry)entry.getValue()).isStillValid(time));
                final Predicate<BlockPos> predicate2 = pos -> {
                    final JitteredLinearRetry jitteredLinearRetry = (JitteredLinearRetry)map.get(pos.asLong());
                    if (jitteredLinearRetry == null) {
                        return true;
                    }
                    else if (!jitteredLinearRetry.shouldRetry(time)) {
                        return false;
                    }
                    else {
                        jitteredLinearRetry.markAttempt(time);
                        return true;
                    }
                };
                final List<Pair<Holder<PoiType>, BlockPos>> poiposes = new ArrayList<Pair<Holder<PoiType>, BlockPos>>();
                PoiAccess.findNearestPoiPositions(poiManager, acquirablePois, predicate2, mob.blockPosition(), level.purpurConfig.villagerAcquirePoiSearchRadius, level.purpurConfig.villagerAcquirePoiMaxSearchRadius, PoiManager.Occupancy.HAS_SPACE, false, 5, poiposes);
                final Set<Pair<Holder<PoiType>, BlockPos>> set = new HashSet<Pair<Holder<PoiType>, BlockPos>>(poiposes.size());
                poiposes.iterator();
                final Iterator iterator;
                while (iterator.hasNext()) {
                    final Pair<Holder<PoiType>, BlockPos> poiPose = iterator.next();
                    if (predicate.test(level, poiPose.getSecond())) {
                        set.add(poiPose);
                    }
                }
                final Path path = findPathToPois(mob, set);
                if (UniverseConfig.enableAsynchronousPathfinding) {
                    final BlockPos target;
                    AsyncPathProcessor.awaitProcessing(path, calculatedPath -> {
                        if (calculatedPath != null && calculatedPath.canReach()) {
                            final BlockPos target2 = calculatedPath.getTarget();
                            poiManager.getType(target2).ifPresent(holder -> {
                                poiManager.take(acquirablePois, (holder1, blockPos) -> blockPos.equals(target), target, 1);
                                memoryAccessor.set(GlobalPos.of(level.dimension(), target));
                                entityEventId.ifPresent(id -> level.broadcastEntityEvent(mob, id));
                                map.clear();
                                level.debugSynchronizers().updatePoi(target);
                            });
                        }
                        else {
                            set.iterator();
                            final Iterator iterator3;
                            while (iterator3.hasNext()) {
                                final Pair<Holder<PoiType>, BlockPos> pair2 = iterator3.next();
                                map.computeIfAbsent(pair2.getSecond().asLong(), l -> new JitteredLinearRetry(level.random, time));
                            }
                        }
                        return;
                    });
                }
                else if (path != null && path.canReach()) {
                    final BlockPos target = path.getTarget();
                    poiManager.getType(target).ifPresent(holder -> {
                        poiManager.take(acquirablePois, (holder1, blockPos) -> blockPos.equals(target), target, 1);
                        memoryAccessor.set(GlobalPos.of(level.dimension(), target));
                        entityEventId.ifPresent(id -> level.broadcastEntityEvent(mob, id));
                        map.clear();
                        level.debugSynchronizers().updatePoi(target);
                        return;
                    });
                }
                else {
                    set.iterator();
                    final Iterator iterator2;
                    while (iterator2.hasNext()) {
                        final Pair<Holder<PoiType>, BlockPos> pair = iterator2.next();
                        map.computeIfAbsent(pair.getSecond().asLong(), l -> new JitteredLinearRetry(level.random, time));
                    }
                }
                return 1;
            }
        }));
        return (acquiringMemory == existingAbsentMemory) ? oneShot : BehaviorBuilder.create(instance -> instance.group(instance.absent(existingAbsentMemory)).apply(instance, memoryAccessor -> oneShot));
    }
    
    public static Path findPathToPois(final Mob mob, final Set<Pair<Holder<PoiType>, BlockPos>> poiPositions) {
        if (poiPositions.isEmpty()) {
            return null;
        }
        final Set<BlockPos> set = new HashSet<BlockPos>();
        int i = 1;
        for (final Pair<Holder<PoiType>, BlockPos> pair : poiPositions) {
            i = Math.max(i, pair.getFirst().value().validRange());
            set.add(pair.getSecond());
        }
        return mob.getNavigation().createPath(set, i);
    }
    
    static class JitteredLinearRetry
    {
        private static final int MIN_INTERVAL_INCREASE = 40;
        private static final int MAX_INTERVAL_INCREASE = 80;
        private static final int MAX_RETRY_PATHFINDING_INTERVAL = 400;
        private final RandomSource random;
        private long previousAttemptTimestamp;
        private long nextScheduledAttemptTimestamp;
        private int currentDelay;
        
        JitteredLinearRetry(final RandomSource random, final long timestamp) {
            this.random = random;
            this.markAttempt(timestamp);
        }
        
        public void markAttempt(final long timestamp) {
            this.previousAttemptTimestamp = timestamp;
            final int i = this.currentDelay + this.random.nextInt(40) + 40;
            this.currentDelay = Math.min(i, 400);
            this.nextScheduledAttemptTimestamp = timestamp + this.currentDelay;
        }
        
        public boolean isStillValid(final long timestamp) {
            return timestamp - this.previousAttemptTimestamp < 400L;
        }
        
        public boolean shouldRetry(final long timestamp) {
            return timestamp >= this.nextScheduledAttemptTimestamp;
        }
        
        @Override
        public String toString() {
            return "RetryMarker{, previousAttemptAt=" + this.previousAttemptTimestamp + ", nextScheduledAttemptAt=" + this.nextScheduledAttemptTimestamp + ", currentDelay=" + this.currentDelay;
        }
    }
}
