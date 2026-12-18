// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.tags.BlockTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Position;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import java.util.function.Predicate;

public class ValidateNearbyPoi
{
    private static final int MAX_DISTANCE = 16;
    
    public static BehaviorControl<LivingEntity> create(final Predicate<Holder<PoiType>> poiValidator, final MemoryModuleType<GlobalPos> poiPosMemory) {
        return BehaviorBuilder.create(instance -> instance.group(instance.present(poiPosMemory)).apply(instance, poiPos -> (level, entity, gameTime) -> {
            final GlobalPos globalPos = instance.get(poiPos);
            final BlockPos blockPos = globalPos.pos();
            if (level.dimension() == globalPos.dimension() && blockPos.closerToCenterThan(entity.position(), 16.0)) {
                final ServerLevel level2 = level.getServer().getLevel(globalPos.dimension());
                if (level2 == null || !level2.getPoiManager().exists(blockPos, poiValidator)) {
                    poiPos.erase();
                }
                else if (bedIsOccupied(level2, blockPos, entity)) {
                    poiPos.erase();
                    if (!bedIsOccupiedByVillager(level2, blockPos)) {
                        level.getPoiManager().release(blockPos);
                        level.debugSynchronizers().updatePoi(blockPos);
                    }
                }
                return 1;
            }
            else {
                return 0;
            }
        }));
    }
    
    private static boolean bedIsOccupied(final ServerLevel level, final BlockPos pos, final LivingEntity entity) {
        final BlockState blockState;
        return !entity.isSleeping() && (blockState = level.getBlockState(pos)).is(BlockTags.BEDS) && blockState.getValue((Property<Boolean>)BedBlock.OCCUPIED);
    }
    
    private static boolean bedIsOccupiedByVillager(final ServerLevel level, final BlockPos pos) {
        final List<Villager> entitiesOfClass = level.getEntitiesOfClass(Villager.class, new AABB(pos), LivingEntity::isSleeping);
        return !entitiesOfClass.isEmpty();
    }
}
