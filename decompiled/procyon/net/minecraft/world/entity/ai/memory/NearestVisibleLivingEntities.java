// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.memory;

import java.util.stream.Stream;
import com.google.common.collect.Iterables;
import java.util.Optional;
import net.minecraft.world.entity.ai.sensing.Sensor;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import net.minecraft.server.level.ServerLevel;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import java.util.List;

public class NearestVisibleLivingEntities
{
    private static final NearestVisibleLivingEntities EMPTY;
    public final List<LivingEntity> nearbyEntities;
    public final Predicate<LivingEntity> lineOfSightTest;
    
    private NearestVisibleLivingEntities() {
        this.nearbyEntities = List.of();
        this.lineOfSightTest = (entity -> false);
    }
    
    public NearestVisibleLivingEntities(final ServerLevel level, final LivingEntity entity, final List<LivingEntity> nearbyEntities) {
        this.nearbyEntities = nearbyEntities;
        final Object2BooleanOpenHashMap<LivingEntity> map = new Object2BooleanOpenHashMap<LivingEntity>(nearbyEntities.size());
        final Predicate<LivingEntity> predicate = target -> Sensor.isEntityTargetable(level, entity, target);
        this.lineOfSightTest = (target -> map.computeIfAbsent(target, predicate));
    }
    
    public static NearestVisibleLivingEntities empty() {
        return NearestVisibleLivingEntities.EMPTY;
    }
    
    public Optional<LivingEntity> findClosest(final Predicate<LivingEntity> predicate) {
        for (int itr = 0, len = this.nearbyEntities.size(); itr < len; ++itr) {
            final LivingEntity livingEntity = this.nearbyEntities.get(itr);
            if (predicate.test(livingEntity) && this.lineOfSightTest.test(livingEntity)) {
                return Optional.of(livingEntity);
            }
        }
        return Optional.empty();
    }
    
    public Iterable<LivingEntity> findAll(final Predicate<LivingEntity> predicate) {
        return Iterables.filter(this.nearbyEntities, target -> predicate.test(target) && this.lineOfSightTest.test(target));
    }
    
    public Stream<LivingEntity> find(final Predicate<LivingEntity> predicate) {
        return this.nearbyEntities.stream().filter(target -> predicate.test(target) && this.lineOfSightTest.test(target));
    }
    
    public boolean contains(final LivingEntity entity) {
        return this.nearbyEntities.contains(entity) && this.lineOfSightTest.test(entity);
    }
    
    public boolean contains(final Predicate<LivingEntity> predicate) {
        for (int itr = 0, len = this.nearbyEntities.size(); itr < len; ++itr) {
            final LivingEntity livingEntity = this.nearbyEntities.get(itr);
            if (predicate.test(livingEntity) && this.lineOfSightTest.test(livingEntity)) {
                return true;
            }
        }
        return false;
    }
    
    static {
        EMPTY = new NearestVisibleLivingEntities();
    }
}
