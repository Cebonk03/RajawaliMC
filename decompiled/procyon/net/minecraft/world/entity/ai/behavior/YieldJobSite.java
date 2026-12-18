// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.entity.PathfinderMob;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;

public class YieldJobSite
{
    public static BehaviorControl<Villager> create(final float speedModifier) {
        return (BehaviorControl<Villager>)BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.POTENTIAL_JOB_SITE), instance.absent(MemoryModuleType.JOB_SITE), instance.present(MemoryModuleType.NEAREST_LIVING_ENTITIES), instance.registered(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET)).apply(instance, (potentialJobSite, jobSite, nearestLivingEntities, walkTarget, lookTarget) -> (level, villager, gameTime) -> {
            if (villager.isBaby()) {
                return 0;
            }
            else if (!villager.getVillagerData().profession().is(VillagerProfession.NONE)) {
                return 0;
            }
            else {
                final BlockPos blockPos = instance.get(potentialJobSite).pos();
                final Optional<Holder<PoiType>> type = level.getPoiManager().getType(blockPos);
                if (type.isEmpty()) {
                    return 1;
                }
                else {
                    final List<LivingEntity> entities = instance.get(nearestLivingEntities);
                    for (int itr = 0, len = entities.size(); itr < len; ++itr) {
                        final LivingEntity nearEntity = (LivingEntity)entities.get(itr);
                        if (nearEntity instanceof final Villager nearVillager) {
                            if (nearEntity != villager && nearVillager.isAlive() && nearbyWantsJobsite(type.get(), nearVillager, blockPos)) {
                                walkTarget.erase();
                                lookTarget.erase();
                                potentialJobSite.erase();
                                if (nearVillager.getBrain().getMemory(MemoryModuleType.JOB_SITE).isEmpty()) {
                                    BehaviorUtils.setWalkAndLookTargetMemories(nearVillager, blockPos, speedModifier, 1);
                                    nearVillager.getBrain().setMemory(MemoryModuleType.POTENTIAL_JOB_SITE, GlobalPos.of(level.dimension(), blockPos));
                                    level.debugSynchronizers().updatePoi(blockPos);
                                    break;
                                }
                                else {
                                    break;
                                }
                            }
                        }
                    }
                    return 1;
                }
            }
        }));
    }
    
    private static boolean nearbyWantsJobsite(final Holder<PoiType> poi, final Villager villager, final BlockPos pos) {
        final boolean isPresent = villager.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).isPresent();
        if (isPresent) {
            return false;
        }
        final Holder<VillagerProfession> holder = villager.getVillagerData().profession();
        if (holder.value().heldJobSite().test(poi)) {
            final Optional<GlobalPos> memory = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE);
            return memory.isEmpty() ? canReachPos(villager, pos, poi.value()) : memory.get().pos().equals(pos);
        }
        return false;
    }
    
    private static boolean canReachPos(final PathfinderMob mob, final BlockPos pos, final PoiType poiType) {
        final Path path = mob.getNavigation().createPath(pos, poiType.validRange());
        return path != null && path.canReach();
    }
}
