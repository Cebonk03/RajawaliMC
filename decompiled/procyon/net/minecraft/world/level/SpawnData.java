// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.function.BiFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.DataResult;
import net.minecraft.util.InclusiveRange;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import com.mojang.serialization.Codec;
import net.minecraft.world.entity.EquipmentTable;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;

record SpawnData(CompoundTag entityToSpawn, Optional<CustomSpawnRules> customSpawnRules, Optional<EquipmentTable> equipment) {
    public static final String ENTITY_TAG = "entity";
    public static final Codec<SpawnData> CODEC;
    public static final Codec<WeightedList<SpawnData>> LIST_CODEC;
    
    public SpawnData {
        this(new CompoundTag(), Optional.empty(), Optional.empty());
    }
    
    public SpawnData {
        final Optional<Identifier> optional = entityToSpawn.read("id", Identifier.CODEC);
        if (optional.isPresent()) {
            entityToSpawn.store("id", Identifier.CODEC, optional.get());
        }
        else {
            entityToSpawn.remove("id");
        }
    }
    
    public CompoundTag getEntityToSpawn() {
        return this.entityToSpawn;
    }
    
    public Optional<CustomSpawnRules> getCustomSpawnRules() {
        return this.customSpawnRules;
    }
    
    public Optional<EquipmentTable> getEquipment() {
        return this.equipment;
    }
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(CompoundTag.CODEC.fieldOf("entity").forGetter(data -> data.entityToSpawn), CustomSpawnRules.CODEC.optionalFieldOf("custom_spawn_rules").forGetter(data -> data.customSpawnRules), EquipmentTable.CODEC.optionalFieldOf("equipment").forGetter(data -> data.equipment)).apply(instance, SpawnData::new));
        LIST_CODEC = WeightedList.codec(SpawnData.CODEC);
    }
    
    record CustomSpawnRules(InclusiveRange<Integer> blockLightLimit, InclusiveRange<Integer> skyLightLimit) {
        private static final InclusiveRange<Integer> LIGHT_RANGE;
        public static final Codec<CustomSpawnRules> CODEC;
        
        private static DataResult<InclusiveRange<Integer>> checkLightBoundaries(final InclusiveRange<Integer> lightValues) {
            return CustomSpawnRules.LIGHT_RANGE.contains(lightValues) ? DataResult.success(lightValues) : DataResult.error(() -> "Light values must be withing range " + String.valueOf(CustomSpawnRules.LIGHT_RANGE));
        }
        
        private static MapCodec<InclusiveRange<Integer>> lightLimit(final String fieldName) {
            return InclusiveRange.INT.lenientOptionalFieldOf(fieldName, CustomSpawnRules.LIGHT_RANGE).validate(CustomSpawnRules::checkLightBoundaries);
        }
        
        public boolean isValidPosition(final BlockPos pos, final ServerLevel level) {
            return this.blockLightLimit.isValueInRange(level.getBrightness(LightLayer.BLOCK, pos)) && this.skyLightLimit.isValueInRange(level.getBrightness(LightLayer.SKY, pos));
        }
        
        static {
            LIGHT_RANGE = new InclusiveRange<Integer>(0, 15);
            CODEC = RecordCodecBuilder.create(instance -> instance.group(lightLimit("block_light_limit").forGetter(rules -> rules.blockLightLimit), lightLimit("sky_light_limit").forGetter(rules -> rules.skyLightLimit)).apply(instance, CustomSpawnRules::new));
        }
    }
}
