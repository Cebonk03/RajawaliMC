/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.entity.ai.memory;

import com.google.common.collect.Iterables;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.Sensor;

public class NearestVisibleLivingEntities {
    private static final NearestVisibleLivingEntities EMPTY = new NearestVisibleLivingEntities();
    public final List<LivingEntity> nearbyEntities;
    public final Predicate<LivingEntity> lineOfSightTest;
    private static transient /* synthetic */ String TqrJqwnclr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private NearestVisibleLivingEntities() {
        this.nearbyEntities = List.of();
        this.lineOfSightTest = entity -> false;
    }

    public NearestVisibleLivingEntities(ServerLevel level, LivingEntity entity, List<LivingEntity> nearbyEntities) {
        this.nearbyEntities = nearbyEntities;
        Object2BooleanOpenHashMap map = new Object2BooleanOpenHashMap(nearbyEntities.size());
        Predicate<LivingEntity> predicate = target -> Sensor.isEntityTargetable(level, entity, target);
        this.lineOfSightTest = target -> map.computeIfAbsent(target, predicate);
    }

    public static NearestVisibleLivingEntities empty() {
        return EMPTY;
    }

    public Optional<LivingEntity> findClosest(Predicate<LivingEntity> predicate) {
        int len = this.nearbyEntities.size();
        for (int itr = 0; itr < len; ++itr) {
            LivingEntity livingEntity = this.nearbyEntities.get(itr);
            if (!predicate.test(livingEntity) || !this.lineOfSightTest.test(livingEntity)) continue;
            return Optional.of(livingEntity);
        }
        return Optional.empty();
    }

    public Iterable<LivingEntity> findAll(Predicate<LivingEntity> predicate) {
        return Iterables.filter(this.nearbyEntities, target -> predicate.test((LivingEntity)target) && this.lineOfSightTest.test((LivingEntity)target));
    }

    public Stream<LivingEntity> find(Predicate<LivingEntity> predicate) {
        return this.nearbyEntities.stream().filter(target -> predicate.test((LivingEntity)target) && this.lineOfSightTest.test((LivingEntity)target));
    }

    public boolean contains(LivingEntity entity) {
        return this.nearbyEntities.contains(entity) && this.lineOfSightTest.test(entity);
    }

    public boolean contains(Predicate<LivingEntity> predicate) {
        int len = this.nearbyEntities.size();
        for (int itr = 0; itr < len; ++itr) {
            LivingEntity livingEntity = this.nearbyEntities.get(itr);
            if (!predicate.test(livingEntity) || !this.lineOfSightTest.test(livingEntity)) continue;
            return true;
        }
        return false;
    }
}

