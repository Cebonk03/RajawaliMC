/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.GateBehavior;
import net.minecraft.world.entity.ai.behavior.OneShot;
import net.minecraft.world.entity.ai.behavior.ShufflingList;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.behavior.declarative.Trigger;

public class TriggerGate {
    private static transient /* synthetic */ String MpKUjJBNiq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static <E extends LivingEntity> OneShot<E> triggerOneShuffled(List<Pair<? extends Trigger<? super E>, Integer>> triggers) {
        return TriggerGate.triggerGate(triggers, GateBehavior.OrderPolicy.SHUFFLED, GateBehavior.RunningPolicy.RUN_ONE);
    }

    public static <E extends LivingEntity> OneShot<E> triggerGate(List<Pair<? extends Trigger<? super E>, Integer>> triggers, GateBehavior.OrderPolicy orderPolicy, GateBehavior.RunningPolicy runningPolicy) {
        ShufflingList shufflingList = new ShufflingList();
        triggers.forEach(pair -> shufflingList.add((Trigger)pair.getFirst(), (Integer)pair.getSecond()));
        return BehaviorBuilder.create(instance -> instance.point((level, entity, gameTime) -> {
            Trigger trigger;
            if (orderPolicy == GateBehavior.OrderPolicy.SHUFFLED) {
                shufflingList.shuffle();
            }
            Iterator iterator = shufflingList.iterator();
            while (iterator.hasNext() && (!(trigger = (Trigger)iterator.next()).trigger(level, entity, gameTime) || runningPolicy != GateBehavior.RunningPolicy.RUN_ONE)) {
            }
            return true;
        }));
    }
}

