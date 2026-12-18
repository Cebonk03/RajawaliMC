// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.behavior;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;
import java.util.function.Predicate;
import com.google.common.collect.Maps;
import java.util.function.Function;
import java.util.Comparator;
import java.util.Map;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.Position;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import com.mojang.datafixers.kinds.IdF;
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;
import com.mojang.datafixers.kinds.App;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.PathfinderMob;

public class PlayTagWithOtherKids
{
    private static final int MAX_FLEE_XZ_DIST = 20;
    private static final int MAX_FLEE_Y_DIST = 8;
    private static final float FLEE_SPEED_MODIFIER = 0.6f;
    private static final float CHASE_SPEED_MODIFIER = 0.6f;
    private static final int MAX_CHASERS_PER_TARGET = 5;
    private static final int AVERAGE_WAIT_TIME_BETWEEN_RUNS = 10;
    
    public static BehaviorControl<PathfinderMob> create() {
        return (BehaviorControl<PathfinderMob>)BehaviorBuilder.create(instance -> instance.group(instance.present(MemoryModuleType.VISIBLE_VILLAGER_BABIES), instance.absent(MemoryModuleType.WALK_TARGET), instance.registered(MemoryModuleType.LOOK_TARGET), instance.registered(MemoryModuleType.INTERACTION_TARGET)).apply(instance, (visibleVillagerBabies, walkTarget, lookTarget, interactionTarget) -> (level, mob, gameTime) -> {
            if (level.getRandom().nextInt(10) != 0) {
                return 0;
            }
            else {
                final List<LivingEntity> list = instance.get(visibleVillagerBabies);
                final Optional<LivingEntity> optional = list.stream().filter(kid -> isFriendChasingMe(mob, kid)).findAny();
                if (!optional.isPresent()) {
                    final Optional<LivingEntity> optional2 = findSomeoneBeingChased(list);
                    if (optional2.isPresent()) {
                        chaseKid(interactionTarget, lookTarget, walkTarget, optional2.get());
                        return 1;
                    }
                    else {
                        list.stream().findAny().ifPresent(kid -> chaseKid(interactionTarget, lookTarget, walkTarget, kid));
                        return 1;
                    }
                }
                else {
                    int i = 0;
                    while (i < 10) {
                        final Vec3 pos = LandRandomPos.getPos(mob, 20, 8);
                        if (pos != null && level.isVillage(BlockPos.containing(pos))) {
                            walkTarget.set(new WalkTarget(pos, 0.6f, 0));
                            break;
                        }
                        else {
                            ++i;
                        }
                    }
                    return 1;
                }
            }
        }));
    }
    
    private static void chaseKid(final MemoryAccessor<?, LivingEntity> interactionTarget, final MemoryAccessor<?, PositionTracker> lookTarget, final MemoryAccessor<?, WalkTarget> walkTarget, final LivingEntity kid) {
        interactionTarget.set(kid);
        lookTarget.set(new EntityTracker(kid, true));
        walkTarget.set(new WalkTarget(new EntityTracker(kid, false), 0.6f, 1));
    }
    
    private static Optional<LivingEntity> findSomeoneBeingChased(final List<LivingEntity> kids) {
        final Map<LivingEntity, Integer> map = checkHowManyChasersEachFriendHas(kids);
        return map.entrySet().stream().sorted(Comparator.comparingInt(Map.Entry::getValue)).filter(entry -> entry.getValue() > 0 && entry.getValue() <= 5).map((Function<? super Object, ? extends LivingEntity>)Map.Entry::getKey).findFirst();
    }
    
    private static Map<LivingEntity, Integer> checkHowManyChasersEachFriendHas(final List<LivingEntity> kids) {
        final Map<LivingEntity, Integer> map = (Map<LivingEntity, Integer>)Maps.newHashMap();
        kids.stream().filter((Predicate<? super Object>)PlayTagWithOtherKids::isChasingSomeone).forEach(kid -> map.compute(whoAreYouChasing(kid), (entity, chasers) -> (chasers == null) ? 1 : (chasers + 1)));
        return map;
    }
    
    private static LivingEntity whoAreYouChasing(final LivingEntity kid) {
        return kid.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
    }
    
    private static boolean isChasingSomeone(final LivingEntity kid) {
        return kid.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).isPresent();
    }
    
    private static boolean isFriendChasingMe(final LivingEntity entity, final LivingEntity kid) {
        return kid.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).filter(target -> target == entity).isPresent();
    }
}
