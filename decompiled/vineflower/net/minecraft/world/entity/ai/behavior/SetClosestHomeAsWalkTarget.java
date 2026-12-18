package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.thread.pathfinder.util.AsyncPathProcessor;
import io.papermc.paper.util.PoiAccess;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.pathfinder.Path;
import org.apache.commons.lang3.mutable.MutableInt;
import org.apache.commons.lang3.mutable.MutableLong;

public class SetClosestHomeAsWalkTarget {
   private static final int CACHE_TIMEOUT = 40;
   private static final int BATCH_SIZE = 5;
   private static final int RATE = 20;
   private static final int OK_DISTANCE_SQR = 4;

   public static BehaviorControl<PathfinderMob> create(float speedModifier) {
      Long2LongMap map = new Long2LongOpenHashMap();
      MutableLong mutableLong = new MutableLong(0L);
      return BehaviorBuilder.create(
         instance -> instance.group(instance.absent(MemoryModuleType.WALK_TARGET), instance.absent(MemoryModuleType.HOME))
            .apply(
               instance,
               (walkTarget, home) -> (level, mob, gameTime) -> {
                  if (level.getGameTime() - mutableLong.longValue() < 20L) {
                     return false;
                  }

                  PoiManager poiManager = level.getPoiManager();
                  Optional<BlockPos> optional = poiManager.findClosest(poi -> poi.is(PoiTypes.HOME), mob.blockPosition(), 48, PoiManager.Occupancy.ANY);
                  if (!optional.isEmpty() && !(optional.get().distSqr(mob.blockPosition()) <= 4.0)) {
                     MutableInt mutableInt = new MutableInt(0);
                     mutableLong.setValue(level.getGameTime() + level.getRandom().nextInt(20));
                     Predicate<BlockPos> predicate = pos -> {
                        long packedBlockPos = pos.asLong();
                        if (map.containsKey(packedBlockPos)) {
                           return false;
                        }

                        if (mutableInt.incrementAndGet() >= 5) {
                           return false;
                        }

                        map.put(packedBlockPos, mutableLong.longValue() + 40L);
                        return true;
                     };
                     List<Pair<Holder<PoiType>, BlockPos>> poiposes = new ArrayList<>();
                     PoiAccess.findAnyPoiPositions(
                        poiManager,
                        poi -> poi.is(PoiTypes.HOME),
                        predicate,
                        mob.blockPosition(),
                        48,
                        PoiManager.Occupancy.ANY,
                        false,
                        Integer.MAX_VALUE,
                        poiposes
                     );
                     Path path = AcquirePoi.findPathToPois(mob, new HashSet<>(poiposes));
                     if (UniverseConfig.enableAsynchronousPathfinding) {
                        AsyncPathProcessor.awaitProcessing(path, calculatedPath -> {
                           if (calculatedPath != null && calculatedPath.canReach()) {
                              BlockPos targetx = calculatedPath.getTarget();
                              Optional<Holder<PoiType>> typex = poiManager.getType(targetx);
                              if (typex.isPresent()) {
                                 walkTarget.set(new WalkTarget(targetx, speedModifier, 1));
                                 level.debugSynchronizers().updatePoi(targetx);
                              }
                           } else if (mutableInt.getValue() < 5) {
                              map.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < mutableLong.getValue());
                           }
                        });
                     } else if (path != null && path.canReach()) {
                        BlockPos target = path.getTarget();
                        Optional<Holder<PoiType>> type = poiManager.getType(target);
                        if (type.isPresent()) {
                           walkTarget.set(new WalkTarget(target, speedModifier, 1));
                           level.debugSynchronizers().updatePoi(target);
                        }
                     } else if (mutableInt.intValue() < 5) {
                        map.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < mutableLong.longValue());
                     }

                     return true;
                  } else {
                     return false;
                  }
               }
            )
      );
   }
}
