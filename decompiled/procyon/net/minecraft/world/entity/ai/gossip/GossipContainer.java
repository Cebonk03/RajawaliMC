// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.gossip;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.core.UUIDUtil;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.EnumMap;
import com.destroystokyo.paper.entity.villager.ReputationType;
import com.destroystokyo.paper.entity.villager.Reputation;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.function.Function;
import java.util.function.DoublePredicate;
import java.util.function.Predicate;
import java.util.Set;
import java.util.Arrays;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.Collection;
import net.minecraft.util.RandomSource;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.stream.Stream;
import java.util.Iterator;
import net.minecraft.util.VisibleForDebug;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.List;
import java.util.HashMap;
import java.util.UUID;
import java.util.Map;
import com.mojang.serialization.Codec;

public class GossipContainer
{
    public static final Codec<GossipContainer> CODEC;
    public static final int DISCARD_THRESHOLD = 2;
    public final Map<UUID, EntityGossips> gossips;
    
    public GossipContainer() {
        this.gossips = new HashMap<UUID, EntityGossips>();
    }
    
    private GossipContainer(final List<GossipEntry> entries) {
        this.gossips = new HashMap<UUID, EntityGossips>();
        entries.forEach(entry -> this.getOrCreate(entry.target).entries.put(entry.type, entry.value));
    }
    
    @VisibleForDebug
    public Map<UUID, Object2IntMap<GossipType>> getGossipEntries() {
        final Map<UUID, Object2IntMap<GossipType>> map = (Map<UUID, Object2IntMap<GossipType>>)Maps.newHashMap();
        this.gossips.keySet().forEach(uuid -> {
            final EntityGossips entityGossips = this.gossips.get(uuid);
            map.put(uuid, entityGossips.entries);
            return;
        });
        return map;
    }
    
    public void decay() {
        final Iterator<EntityGossips> iterator = this.gossips.values().iterator();
        while (iterator.hasNext()) {
            final EntityGossips entityGossips = iterator.next();
            entityGossips.decay();
            if (entityGossips.isEmpty()) {
                iterator.remove();
            }
        }
    }
    
    private Stream<GossipEntry> unpack() {
        return this.gossips.entrySet().stream().flatMap(entry -> entry.getValue().unpack(entry.getKey()));
    }
    
    private List<GossipEntry> decompress() {
        final List<GossipEntry> list = new ObjectArrayList<GossipEntry>();
        for (final Map.Entry<UUID, EntityGossips> entry : this.gossips.entrySet()) {
            for (final GossipEntry cur : entry.getValue().decompress(entry.getKey())) {
                if (cur.weightedValue() != 0) {
                    list.add(cur);
                }
            }
        }
        return list;
    }
    
    private Collection<GossipEntry> selectGossipsForTransfer(final RandomSource random, final int amount) {
        final List<GossipEntry> list = this.decompress();
        if (list.isEmpty()) {
            return (Collection<GossipEntry>)Collections.emptyList();
        }
        final int[] ints = new int[list.size()];
        int i = 0;
        for (int i2 = 0; i2 < list.size(); ++i2) {
            final GossipEntry gossipEntry = list.get(i2);
            i += Math.abs(gossipEntry.weightedValue());
            ints[i2] = i - 1;
        }
        final Set<GossipEntry> set = Sets.newIdentityHashSet();
        for (int i3 = 0; i3 < amount; ++i3) {
            final int randomInt = random.nextInt(i);
            final int i4 = Arrays.binarySearch(ints, randomInt);
            set.add(list.get((i4 < 0) ? (-i4 - 1) : i4));
        }
        return set;
    }
    
    private EntityGossips getOrCreate(final UUID identifier) {
        return this.gossips.computeIfAbsent(identifier, uuid -> new EntityGossips());
    }
    
    public void transferFrom(final GossipContainer container, final RandomSource randomSource, final int amount) {
        final Collection<GossipEntry> collection = container.selectGossipsForTransfer(randomSource, amount);
        collection.forEach(entry -> {
            final int i = entry.value - entry.type.decayPerTransfer;
            if (i >= 2) {
                this.getOrCreate(entry.target).entries.mergeInt(entry.type, i, GossipContainer::mergeValuesForTransfer);
            }
        });
    }
    
    public int getReputation(final UUID identifier, final Predicate<GossipType> gossip) {
        final EntityGossips entityGossips = this.gossips.get(identifier);
        return (entityGossips != null) ? entityGossips.weightedValue(gossip) : 0;
    }
    
    public long getCountForType(final GossipType gossipType, final DoublePredicate gossipPredicate) {
        return this.gossips.values().stream().filter(gossips -> gossipPredicate.test(gossips.entries.getOrDefault(gossipType, 0) * gossipType.weight)).count();
    }
    
    public void add(final UUID identifier, final GossipType gossipType, final int gossipValue) {
        final EntityGossips entityGossips = this.getOrCreate(identifier);
        entityGossips.entries.mergeInt(gossipType, gossipValue, (i, i1) -> this.mergeValuesForAddition(gossipType, i, i1));
        entityGossips.makeSureValueIsntTooLowOrTooHigh(gossipType);
        if (entityGossips.isEmpty()) {
            this.gossips.remove(identifier);
        }
    }
    
    public void remove(final UUID identifier, final GossipType gossipType, final int gossipValue) {
        this.add(identifier, gossipType, -gossipValue);
    }
    
    public void remove(final UUID identifier, final GossipType gossipType) {
        final EntityGossips entityGossips = this.gossips.get(identifier);
        if (entityGossips != null) {
            entityGossips.remove(gossipType);
            if (entityGossips.isEmpty()) {
                this.gossips.remove(identifier);
            }
        }
    }
    
    public void remove(final GossipType gossipType) {
        final Iterator<EntityGossips> iterator = this.gossips.values().iterator();
        while (iterator.hasNext()) {
            final EntityGossips entityGossips = iterator.next();
            entityGossips.remove(gossipType);
            if (entityGossips.isEmpty()) {
                iterator.remove();
            }
        }
    }
    
    public void clear() {
        this.gossips.clear();
    }
    
    public void putAll(final GossipContainer other) {
        other.gossips.forEach((uuid, gossips) -> this.getOrCreate(uuid).entries.putAll((Map<?, ?>)gossips.entries));
    }
    
    private static int mergeValuesForTransfer(final int value1, final int value2) {
        return Math.max(value1, value2);
    }
    
    private int mergeValuesForAddition(final GossipType gossipType, final int existing, final int additive) {
        final int i = existing + additive;
        return (i > gossipType.max) ? Math.max(gossipType.max, existing) : i;
    }
    
    public GossipContainer copy() {
        final GossipContainer gossipContainer = new GossipContainer();
        gossipContainer.putAll(this);
        return gossipContainer;
    }
    
    static {
        CODEC = GossipEntry.CODEC.listOf().xmap((Function<? super List<GossipEntry>, ? extends GossipContainer>)GossipContainer::new, gossipContainer -> gossipContainer.decompress());
    }
    
    public static class EntityGossips
    {
        final Object2IntMap<GossipType> entries;
        private static final GossipType[] TYPES;
        
        public EntityGossips() {
            this.entries = new Object2IntOpenHashMap<GossipType>();
        }
        
        public int weightedValue(final Predicate<GossipType> gossipType) {
            int weight = 0;
            for (final Object2IntMap.Entry<GossipType> entry : this.entries.object2IntEntrySet()) {
                if (gossipType.test(entry.getKey())) {
                    weight += entry.getIntValue() * entry.getKey().weight;
                }
            }
            return weight;
        }
        
        public List<GossipEntry> decompress(final UUID uuid) {
            final List<GossipEntry> list = new ObjectArrayList<GossipEntry>();
            for (final Object2IntMap.Entry<GossipType> entry : this.entries.object2IntEntrySet()) {
                list.add(new GossipEntry(uuid, entry.getKey(), entry.getIntValue()));
            }
            return list;
        }
        
        public Stream<GossipEntry> unpack(final UUID identifier) {
            return this.entries.object2IntEntrySet().stream().map(gossip -> new GossipEntry(identifier, (GossipType)gossip.getKey(), gossip.getIntValue()));
        }
        
        public void decay() {
            final ObjectIterator<Object2IntMap.Entry<GossipType>> objectIterator = this.entries.object2IntEntrySet().iterator();
            while (objectIterator.hasNext()) {
                final Object2IntMap.Entry<GossipType> entry = objectIterator.next();
                final int i = entry.getIntValue() - entry.getKey().decayPerDay;
                if (i < 2) {
                    objectIterator.remove();
                }
                else {
                    entry.setValue(i);
                }
            }
        }
        
        public boolean isEmpty() {
            return this.entries.isEmpty();
        }
        
        public void makeSureValueIsntTooLowOrTooHigh(final GossipType gossipType) {
            final int _int = this.entries.getInt(gossipType);
            if (_int > gossipType.max) {
                this.entries.put(gossipType, gossipType.max);
            }
            if (_int < 2) {
                this.remove(gossipType);
            }
        }
        
        public void remove(final GossipType gossipType) {
            this.entries.removeInt(gossipType);
        }
        
        public Reputation getPaperReputation() {
            final Map<ReputationType, Integer> map = new EnumMap<ReputationType, Integer>(ReputationType.class);
            for (final Object2IntMap.Entry<GossipType> type : this.entries.object2IntEntrySet()) {
                map.put(toApi(type.getKey()), type.getIntValue());
            }
            return new Reputation(map);
        }
        
        public void assignFromPaperReputation(final Reputation rep) {
            for (final GossipType type : EntityGossips.TYPES) {
                final ReputationType api = toApi(type);
                if (rep.hasReputationSet(api)) {
                    final int reputation = rep.getReputation(api);
                    if (reputation == 0) {
                        this.entries.removeInt(type);
                    }
                    else {
                        this.entries.put(type, reputation);
                    }
                }
            }
        }
        
        private static ReputationType toApi(final GossipType type) {
            return switch (type) {
                default -> throw new MatchException(null, null);
                case MAJOR_NEGATIVE -> ReputationType.MAJOR_NEGATIVE;
                case MINOR_NEGATIVE -> ReputationType.MINOR_NEGATIVE;
                case MINOR_POSITIVE -> ReputationType.MINOR_POSITIVE;
                case MAJOR_POSITIVE -> ReputationType.MAJOR_POSITIVE;
                case TRADING -> ReputationType.TRADING;
            };
        }
        
        static {
            TYPES = GossipType.values();
        }
    }
    
    record GossipEntry(UUID target, GossipType type, int value) {
        public static final Codec<GossipEntry> CODEC;
        
        public int weightedValue() {
            return this.value * this.type.weight;
        }
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(UUIDUtil.CODEC.fieldOf("Target").forGetter(GossipEntry::target), GossipType.CODEC.fieldOf("Type").forGetter(GossipEntry::type), ExtraCodecs.POSITIVE_INT.fieldOf("Value").forGetter(GossipEntry::value)).apply(instance, GossipEntry::new));
        }
    }
}
