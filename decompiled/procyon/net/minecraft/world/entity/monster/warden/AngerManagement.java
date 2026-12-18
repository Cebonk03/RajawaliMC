// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.monster.warden;

import net.minecraft.world.entity.player.Player;
import java.util.function.BiFunction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import java.util.Comparator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.server.level.ServerLevel;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import com.google.common.collect.Streams;
import java.util.stream.Stream;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import java.util.List;
import com.mojang.datafixers.kinds.App;
import java.util.Collections;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import net.minecraft.world.entity.Entity;
import java.util.function.Predicate;
import java.util.UUID;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.google.common.annotations.VisibleForTesting;

public class AngerManagement
{
    @VisibleForTesting
    protected static final int CONVERSION_DELAY = 2;
    @VisibleForTesting
    protected static final int MAX_ANGER = 150;
    private static final int DEFAULT_ANGER_DECREASE = 1;
    private int conversionDelay;
    int highestAnger;
    private static final Codec<Pair<UUID, Integer>> SUSPECT_ANGER_PAIR;
    private final Predicate<Entity> filter;
    @VisibleForTesting
    protected final ArrayList<Entity> suspects;
    private final Sorter suspectSorter;
    @VisibleForTesting
    protected final Object2IntMap<Entity> angerBySuspect;
    @VisibleForTesting
    protected final Object2IntMap<UUID> angerByUuid;
    
    public static Codec<AngerManagement> codec(final Predicate<Entity> filter) {
        return RecordCodecBuilder.create(instance -> instance.group(AngerManagement.SUSPECT_ANGER_PAIR.listOf().fieldOf("suspects").orElse(Collections.emptyList()).forGetter(AngerManagement::createUuidAngerPairs)).apply(instance, list -> new AngerManagement(filter, list)));
    }
    
    public AngerManagement(final Predicate<Entity> filter, final List<Pair<UUID, Integer>> angerByUuid) {
        this.conversionDelay = Mth.randomBetweenInclusive(RandomSource.create(), 0, 2);
        this.filter = filter;
        this.suspects = new ArrayList<Entity>();
        this.suspectSorter = new Sorter(this);
        this.angerBySuspect = new Object2IntOpenHashMap<Entity>();
        this.angerByUuid = new Object2IntOpenHashMap<UUID>(angerByUuid.size());
        angerByUuid.forEach(pair -> this.angerByUuid.put((UUID)pair.getFirst(), Integer.valueOf(pair.getSecond())));
    }
    
    private List<Pair<UUID, Integer>> createUuidAngerPairs() {
        return Streams.concat(new Stream[] { this.suspects.stream().map(entity -> Pair.of(entity.getUUID(), this.angerBySuspect.getInt(entity))), this.angerByUuid.object2IntEntrySet().stream().map(entry -> Pair.of(entry.getKey(), entry.getIntValue())) }).collect(Collectors.toList());
    }
    
    public void tick(final ServerLevel level, final Predicate<Entity> predicate) {
        --this.conversionDelay;
        if (this.conversionDelay <= 0) {
            this.convertFromUuids(level);
            this.conversionDelay = 2;
        }
        final ObjectIterator<Object2IntMap.Entry<UUID>> objectIterator = this.angerByUuid.object2IntEntrySet().iterator();
        while (objectIterator.hasNext()) {
            final Object2IntMap.Entry<UUID> entry = objectIterator.next();
            final int intValue = entry.getIntValue();
            if (intValue <= 1) {
                objectIterator.remove();
            }
            else {
                entry.setValue(intValue - 1);
            }
        }
        final ObjectIterator<Object2IntMap.Entry<Entity>> objectIterator2 = this.angerBySuspect.object2IntEntrySet().iterator();
        while (objectIterator2.hasNext()) {
            final Object2IntMap.Entry<Entity> entry2 = objectIterator2.next();
            final int intValue2 = entry2.getIntValue();
            final Entity entity = entry2.getKey();
            final Entity.RemovalReason removalReason = entity.getRemovalReason();
            if (intValue2 > 1 && predicate.test(entity) && removalReason == null) {
                entry2.setValue(intValue2 - 1);
            }
            else {
                this.suspects.remove(entity);
                objectIterator2.remove();
                if (intValue2 <= 1 || removalReason == null) {
                    continue;
                }
                switch (removalReason) {
                    case CHANGED_DIMENSION:
                    case UNLOADED_TO_CHUNK:
                    case UNLOADED_WITH_PLAYER: {
                        this.angerByUuid.put(entity.getUUID(), intValue2 - 1);
                        continue;
                    }
                }
            }
        }
        this.sortAndUpdateHighestAnger();
    }
    
    private void sortAndUpdateHighestAnger() {
        this.highestAnger = 0;
        this.suspects.sort(this.suspectSorter);
        if (this.suspects.size() == 1) {
            this.highestAnger = this.angerBySuspect.getInt(this.suspects.get(0));
        }
    }
    
    private void convertFromUuids(final ServerLevel level) {
        final ObjectIterator<Object2IntMap.Entry<UUID>> objectIterator = this.angerByUuid.object2IntEntrySet().iterator();
        while (objectIterator.hasNext()) {
            final Object2IntMap.Entry<UUID> entry = objectIterator.next();
            final int intValue = entry.getIntValue();
            final Entity entity = level.getEntity(entry.getKey());
            if (entity != null) {
                this.angerBySuspect.put(entity, intValue);
                this.suspects.add(entity);
                objectIterator.remove();
            }
        }
    }
    
    public int increaseAnger(final Entity entity, final int offset) {
        final boolean flag = !this.angerBySuspect.containsKey(entity);
        int i = this.angerBySuspect.computeInt(entity, (entity1, integer) -> Math.min(150, ((integer == null) ? 0 : integer) + offset));
        if (flag) {
            final int i2 = this.angerByUuid.removeInt(entity.getUUID());
            i += i2;
            this.angerBySuspect.put(entity, i);
            this.suspects.add(entity);
        }
        this.sortAndUpdateHighestAnger();
        return i;
    }
    
    public void clearAnger(final Entity entity) {
        this.angerBySuspect.removeInt(entity);
        this.suspects.remove(entity);
        this.sortAndUpdateHighestAnger();
    }
    
    private Entity getTopSuspect() {
        return this.suspects.stream().filter(this.filter).findFirst().orElse(null);
    }
    
    public int getActiveAnger(final Entity entity) {
        return (entity == null) ? this.highestAnger : this.angerBySuspect.getInt(entity);
    }
    
    public Optional<LivingEntity> getActiveEntity() {
        return Optional.ofNullable(this.getTopSuspect()).filter(entity -> entity instanceof LivingEntity).map(entity -> entity);
    }
    
    static {
        SUSPECT_ANGER_PAIR = RecordCodecBuilder.create(instance -> instance.group(UUIDUtil.CODEC.fieldOf("uuid").forGetter(Pair::getFirst), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("anger").forGetter(Pair::getSecond)).apply(instance, Pair::of));
    }
    
    @VisibleForTesting
    record Sorter(AngerManagement angerManagement) implements Comparator<Entity> {
        @Override
        public int compare(final Entity first, final Entity second) {
            if (first.equals(second)) {
                return 0;
            }
            final int orDefault = this.angerManagement.angerBySuspect.getOrDefault(first, 0);
            final int orDefault2 = this.angerManagement.angerBySuspect.getOrDefault(second, 0);
            this.angerManagement.highestAnger = Math.max(this.angerManagement.highestAnger, Math.max(orDefault, orDefault2));
            final boolean isAngry = AngerLevel.byAnger(orDefault).isAngry();
            final boolean isAngry2 = AngerLevel.byAnger(orDefault2).isAngry();
            if (isAngry != isAngry2) {
                return isAngry ? -1 : 1;
            }
            final boolean flag = first instanceof Player;
            final boolean flag2 = second instanceof Player;
            if (flag != flag2) {
                return flag ? -1 : 1;
            }
            return Integer.compare(orDefault2, orDefault);
        }
    }
}
