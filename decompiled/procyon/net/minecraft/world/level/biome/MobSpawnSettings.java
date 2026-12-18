// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.DataResult;
import java.util.function.BiFunction;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.util.random.Weighted;
import java.util.List;
import java.util.function.Function;
import com.google.common.collect.Maps;
import com.mojang.logging.LogUtils;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Keyable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.Util;
import java.util.Objects;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import java.util.Map;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.random.WeightedList;
import org.slf4j.Logger;

public class MobSpawnSettings
{
    private static final Logger LOGGER;
    private static final float DEFAULT_CREATURE_SPAWN_PROBABILITY = 0.1f;
    public static final WeightedList<SpawnerData> EMPTY_MOB_LIST;
    public static final MobSpawnSettings EMPTY;
    public static final MapCodec<MobSpawnSettings> CODEC;
    private final float creatureGenerationProbability;
    private final Map<MobCategory, WeightedList<SpawnerData>> spawners;
    private final Map<EntityType<?>, MobSpawnCost> mobSpawnCosts;
    
    MobSpawnSettings(final float creatureGenerationProbability, final Map<MobCategory, WeightedList<SpawnerData>> spawners, final Map<EntityType<?>, MobSpawnCost> mobSpawnCosts) {
        this.creatureGenerationProbability = creatureGenerationProbability;
        this.spawners = (Map<MobCategory, WeightedList<SpawnerData>>)ImmutableMap.copyOf((Map<?, ?>)spawners);
        this.mobSpawnCosts = (Map<EntityType<?>, MobSpawnCost>)ImmutableMap.copyOf((Map<?, ?>)mobSpawnCosts);
    }
    
    public WeightedList<SpawnerData> getMobs(final MobCategory category) {
        return this.spawners.getOrDefault(category, MobSpawnSettings.EMPTY_MOB_LIST);
    }
    
    public MobSpawnCost getMobSpawnCost(final EntityType<?> entityType) {
        return this.mobSpawnCosts.get(entityType);
    }
    
    public float getCreatureProbability() {
        return this.creatureGenerationProbability;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EMPTY_MOB_LIST = WeightedList.of();
        EMPTY = new Builder().build();
        CODEC = RecordCodecBuilder.mapCodec(instance -> {
            Codec.floatRange(0.0f, 0.9999999f).optionalFieldOf("creature_spawn_probability", 0.1f).forGetter(settings -> settings.creatureGenerationProbability);
            final Codec<MobCategory> codec = MobCategory.CODEC;
            WeightedList.codec(SpawnerData.CODEC);
            final Logger logger = MobSpawnSettings.LOGGER;
            Objects.requireNonNull(logger);
            final App t1;
            final Codec<WeightedList<SpawnerData>> codec2;
            final String prefix;
            return instance.group(t1, Codec.simpleMap((Codec<Object>)codec, codec2.promotePartial(Util.prefix(prefix, logger::error)), StringRepresentable.keys(MobCategory.values())).fieldOf("spawners").forGetter(settings -> settings.spawners), Codec.simpleMap(BuiltInRegistries.ENTITY_TYPE.byNameCodec(), MobSpawnCost.CODEC, BuiltInRegistries.ENTITY_TYPE).fieldOf("spawn_costs").forGetter(settings -> settings.mobSpawnCosts)).apply(instance, MobSpawnSettings::new);
        });
    }
    
    public static class Builder
    {
        private final Map<MobCategory, WeightedList.Builder<SpawnerData>> spawners;
        private final Map<EntityType<?>, MobSpawnCost> mobSpawnCosts;
        private float creatureGenerationProbability;
        
        public Builder() {
            this.spawners = Util.makeEnumMap(MobCategory.class, mobCategory -> new MobListBuilder());
            this.mobSpawnCosts = (Map<EntityType<?>, MobSpawnCost>)Maps.newLinkedHashMap();
            this.creatureGenerationProbability = 0.1f;
        }
        
        public Builder addSpawn(final MobCategory category, final int weight, final SpawnerData spawnerData) {
            this.spawners.get(category).add(spawnerData, weight);
            return this;
        }
        
        public Builder addMobCharge(final EntityType<?> entityType, final double charge, final double energyBudget) {
            this.mobSpawnCosts.put(entityType, new MobSpawnCost(energyBudget, charge));
            return this;
        }
        
        public Builder creatureGenerationProbability(final float probability) {
            this.creatureGenerationProbability = probability;
            return this;
        }
        
        public MobSpawnSettings build() {
            return new MobSpawnSettings(this.creatureGenerationProbability, (Map<MobCategory, WeightedList<SpawnerData>>)this.spawners.entrySet().stream().collect(ImmutableMap.toImmutableMap((Function<? super Object, ?>)Map.Entry::getKey, entry -> entry.getValue().build())), (Map<EntityType<?>, MobSpawnCost>)ImmutableMap.copyOf((Map<?, ?>)this.mobSpawnCosts));
        }
        
        public static class MobListBuilder<E> extends WeightedList.Builder<E>
        {
            @Override
            public WeightedList<E> build() {
                return new WeightedSpawnerDataList<E>(super.result.build());
            }
        }
        
        public static class WeightedSpawnerDataList<E> extends WeightedList<E>
        {
            private final Set<E> spawnerDataSet;
            
            public WeightedSpawnerDataList(final List<? extends Weighted<E>> items) {
                super(items);
                this.spawnerDataSet = new HashSet<E>();
                for (final Weighted<E> item : items) {
                    this.spawnerDataSet.add(item.value());
                }
            }
            
            @Override
            public boolean contains(final E element) {
                return this.spawnerDataSet.contains(element);
            }
        }
    }
    
    record MobSpawnCost(double energyBudget, double charge) {
        public static final Codec<MobSpawnCost> CODEC;
        
        static {
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.DOUBLE.fieldOf("energy_budget").forGetter(cost -> cost.energyBudget), Codec.DOUBLE.fieldOf("charge").forGetter(cost -> cost.charge)).apply(instance, MobSpawnCost::new));
        }
    }
    
    record SpawnerData(EntityType<?> type, int minCount, int maxCount) {
        public static final MapCodec<SpawnerData> CODEC;
        
        public SpawnerData {
            type = ((type.getCategory() == MobCategory.MISC) ? EntityType.PIG : type);
        }
        
        @Override
        public String toString() {
            return String.valueOf(EntityType.getKey(this.type)) + "*(" + this.minCount + "-" + this.maxCount;
        }
        
        static {
            CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(data -> data.type), ExtraCodecs.POSITIVE_INT.fieldOf("minCount").forGetter(data -> data.minCount), ExtraCodecs.POSITIVE_INT.fieldOf("maxCount").forGetter(data -> data.maxCount)).apply(instance, SpawnerData::new)).validate(spawnerData -> (spawnerData.minCount > spawnerData.maxCount) ? DataResult.error(() -> "minCount needs to be smaller or equal to maxCount") : DataResult.success(spawnerData));
        }
    }
}
