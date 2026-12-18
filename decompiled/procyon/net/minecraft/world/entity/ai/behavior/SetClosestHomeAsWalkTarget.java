// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.level.pathfinder.Path;
import java.util.function.Predicate;
import java.util.Optional;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.universeprojects.util.thread.pathfinder.util.AsyncPathProcessor;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.universeprojects.config.UniverseConfig;
import java.util.Set;
import net.minecraft.world.entity.Mob;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import io.papermc.paper.util.PoiAccess;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import org.apache.commons.lang3.mutable.MutableInt;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import org.apache.commons.lang3.mutable.MutableLong;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.minecraft.world.entity.PathfinderMob;

public class SetClosestHomeAsWalkTarget
{
    private static final int CACHE_TIMEOUT = 40;
    private static final int BATCH_SIZE = 5;
    private static final int RATE = 20;
    private static final int OK_DISTANCE_SQR = 4;
    
    public static BehaviorControl<PathfinderMob> create(final float speedModifier) {
        final Long2LongMap map = new Long2LongOpenHashMap();
        final MutableLong mutableLong = new MutableLong(0L);
        return (BehaviorControl<PathfinderMob>)BehaviorBuilder.create(instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET), instance.absent(MemoryModuleType.HOME)).apply(instance, (walkTarget, home) -> (level, mob, gameTime) -> {
            if (level.getGameTime() - mutableLong.longValue() < 20L) {
                return 0;
            }
            else {
                final PoiManager poiManager = level.getPoiManager();
                final Optional<BlockPos> optional = poiManager.findClosest(poi -> poi.is(PoiTypes.HOME), mob.blockPosition(), 48, PoiManager.Occupancy.ANY);
                if (!optional.isEmpty() && optional.get().distSqr(mob.blockPosition()) > 4.0) {
                    final MutableInt mutableInt = new MutableInt(0);
                    mutableLong.setValue(level.getGameTime() + level.getRandom().nextInt(20));
                    final Predicate<BlockPos> predicate = pos -> {
                        final long packedBlockPos = pos.asLong();
                        if (map.containsKey(packedBlockPos)) {
                            return false;
                        }
                        else if (mutableInt.incrementAndGet() >= 5) {
                            return false;
                        }
                        else {
                            map.put(packedBlockPos, mutableLong.longValue() + 40L);
                            return true;
                        }
                    };
                    final ArrayList<Pair<Holder<PoiType>, BlockPos>> poiposes = new ArrayList<Pair<Holder<PoiType>, BlockPos>>();
                    PoiAccess.findAnyPoiPositions(poiManager, poi -> poi.is(PoiTypes.HOME), predicate, mob.blockPosition(), 48, PoiManager.Occupancy.ANY, false, Integer.MAX_VALUE, poiposes);
                    final Path path = AcquirePoi.findPathToPois(mob, new HashSet<Pair<Holder<PoiType>, BlockPos>>(poiposes));
                    if (UniverseConfig.enableAsynchronousPathfinding) {
                        AsyncPathProcessor.awaitProcessing(path, calculatedPath -> {
                            if (calculatedPath != null && calculatedPath.canReach()) {
                                final BlockPos target2 = calculatedPath.getTarget();
                                final Optional<Holder<PoiType>> type2 = poiManager.getType(target2);
                                if (type2.isPresent()) {
                                    walkTarget.set(new WalkTarget(target2, speedModifier, 1));
                                    level.debugSynchronizers().updatePoi(target2);
                                }
                            }
                            else if (mutableInt.getValue() < 5) {
                                map.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < mutableLong.getValue());
                            }
                            return;
                        });
                    }
                    else if (path != null && path.canReach()) {
                        final BlockPos target = path.getTarget();
                        final Optional<Holder<PoiType>> type = poiManager.getType(target);
                        if (type.isPresent()) {
                            walkTarget.set(new WalkTarget(target, speedModifier, 1));
                            level.debugSynchronizers().updatePoi(target);
                        }
                    }
                    else if (mutableInt.intValue() < 5) {
                        map.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < mutableLong.longValue());
                    }
                    return 1;
                }
                else {
                    return 0;
                }
            }
        }));
    }
}
