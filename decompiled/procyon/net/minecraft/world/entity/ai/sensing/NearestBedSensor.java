// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.sensing;

import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import net.minecraft.world.level.pathfinder.Path;
import java.util.List;
import java.util.function.Predicate;
import com.universeprojects.util.thread.pathfinder.util.AsyncPathProcessor;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.ai.behavior.AcquirePoi;
import java.util.Collection;
import java.util.HashSet;
import io.papermc.paper.util.PoiAccess;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import com.google.common.collect.ImmutableSet;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import java.util.Set;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import net.minecraft.world.entity.Mob;

public class NearestBedSensor extends Sensor<Mob>
{
    private static final int CACHE_TIMEOUT = 40;
    private static final int BATCH_SIZE = 5;
    private static final int RATE = 20;
    private final Long2LongMap batchCache;
    private int triedCount;
    private long lastUpdate;
    
    public NearestBedSensor() {
        super(20);
        this.batchCache = new Long2LongOpenHashMap();
    }
    
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return (Set<MemoryModuleType<?>>)ImmutableSet.of(MemoryModuleType.NEAREST_BED);
    }
    
    @Override
    protected void doTick(final ServerLevel level, final Mob entity) {
        if (entity.isBaby()) {
            this.triedCount = 0;
            this.lastUpdate = level.getGameTime() + level.getRandom().nextInt(20);
            final PoiManager poiManager = level.getPoiManager();
            final Predicate<BlockPos> predicate = pos -> {
                final long packedBlockPos = pos.asLong();
                if (this.batchCache.containsKey(packedBlockPos)) {
                    return false;
                }
                else if (++this.triedCount >= 5) {
                    return false;
                }
                else {
                    this.batchCache.put(packedBlockPos, this.lastUpdate + 40L);
                    return true;
                }
            };
            final List<Pair<Holder<PoiType>, BlockPos>> poiposes = new ArrayList<Pair<Holder<PoiType>, BlockPos>>();
            Optional<Holder<PoiType>> type = null;
            PoiAccess.findAnyPoiPositions(poiManager, type -> type.is(PoiTypes.HOME), predicate, entity.blockPosition(), level.purpurConfig.villagerNearestBedSensorSearchRadius, PoiManager.Occupancy.ANY, false, Integer.MAX_VALUE, poiposes);
            final Path path = AcquirePoi.findPathToPois(entity, new HashSet<Pair<Holder<PoiType>, BlockPos>>(poiposes));
            if (UniverseConfig.enableAsynchronousPathfinding) {
                AsyncPathProcessor.awaitProcessing(path, calculatedPath -> {
                    if (calculatedPath != null && calculatedPath.canReach()) {
                        final BlockPos target2 = calculatedPath.getTarget();
                        final Optional<Holder<PoiType>> type2 = poiManager.getType(target2);
                        if (type2.isPresent()) {
                            entity.getBrain().setMemory(MemoryModuleType.NEAREST_BED, target2);
                        }
                    }
                    else if (this.triedCount < 5) {
                        this.batchCache.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.lastUpdate);
                    }
                });
            }
            else if (path != null && path.canReach()) {
                final BlockPos target = path.getTarget();
                type = poiManager.getType(target);
                if (type.isPresent()) {
                    entity.getBrain().setMemory(MemoryModuleType.NEAREST_BED, target);
                }
            }
            else if (this.triedCount < 5) {
                this.batchCache.long2LongEntrySet().removeIf(entry -> entry.getLongValue() < this.lastUpdate);
            }
        }
    }
}
