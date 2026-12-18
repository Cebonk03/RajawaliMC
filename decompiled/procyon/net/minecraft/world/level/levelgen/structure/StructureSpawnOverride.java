// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.structure;

import net.minecraft.util.StringRepresentable;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.util.random.WeightedList;

record StructureSpawnOverride(BoundingBoxType boundingBox, WeightedList<MobSpawnSettings.SpawnerData> spawns) {
    public static final Codec<StructureSpawnOverride> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(BoundingBoxType.CODEC.fieldOf("bounding_box").forGetter(StructureSpawnOverride::boundingBox), WeightedList.codec(MobSpawnSettings.SpawnerData.CODEC).fieldOf("spawns").forGetter(StructureSpawnOverride::spawns)).apply(instance, StructureSpawnOverride::new));
    }
    
    public enum BoundingBoxType implements StringRepresentable
    {
        PIECE("piece"), 
        STRUCTURE("full");
        
        public static final Codec<BoundingBoxType> CODEC;
        private final String id;
        
        private BoundingBoxType(final String id) {
            this.id = id;
        }
        
        @Override
        public String getSerializedName() {
            return this.id;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(BoundingBoxType::values);
        }
    }
}
