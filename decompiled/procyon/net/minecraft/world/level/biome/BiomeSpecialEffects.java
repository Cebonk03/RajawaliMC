// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.biome;

import net.minecraft.util.StringRepresentable;
import java.util.OptionalInt;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.util.ExtraCodecs;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import java.util.Optional;

record BiomeSpecialEffects(int waterColor, Optional<Integer> foliageColorOverride, Optional<Integer> dryFoliageColorOverride, Optional<Integer> grassColorOverride, GrassColorModifier grassColorModifier) {
    public static final Codec<BiomeSpecialEffects> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(ExtraCodecs.STRING_RGB_COLOR.fieldOf("water_color").forGetter(BiomeSpecialEffects::waterColor), ExtraCodecs.STRING_RGB_COLOR.optionalFieldOf("foliage_color").forGetter(BiomeSpecialEffects::foliageColorOverride), ExtraCodecs.STRING_RGB_COLOR.optionalFieldOf("dry_foliage_color").forGetter(BiomeSpecialEffects::dryFoliageColorOverride), ExtraCodecs.STRING_RGB_COLOR.optionalFieldOf("grass_color").forGetter(BiomeSpecialEffects::grassColorOverride), GrassColorModifier.CODEC.optionalFieldOf("grass_color_modifier", GrassColorModifier.NONE).forGetter(BiomeSpecialEffects::grassColorModifier)).apply(instance, BiomeSpecialEffects::new));
    }
    
    public static class Builder
    {
        private OptionalInt waterColor;
        private Optional<Integer> foliageColorOverride;
        private Optional<Integer> dryFoliageColorOverride;
        private Optional<Integer> grassColorOverride;
        private GrassColorModifier grassColorModifier;
        
        public Builder() {
            this.waterColor = OptionalInt.empty();
            this.foliageColorOverride = Optional.empty();
            this.dryFoliageColorOverride = Optional.empty();
            this.grassColorOverride = Optional.empty();
            this.grassColorModifier = GrassColorModifier.NONE;
        }
        
        public Builder waterColor(final int waterColor) {
            this.waterColor = OptionalInt.of(waterColor);
            return this;
        }
        
        public Builder foliageColorOverride(final int foliageColorOverride) {
            this.foliageColorOverride = Optional.of(foliageColorOverride);
            return this;
        }
        
        public Builder dryFoliageColorOverride(final int dryFoliageColorOverride) {
            this.dryFoliageColorOverride = Optional.of(dryFoliageColorOverride);
            return this;
        }
        
        public Builder grassColorOverride(final int grassColorOverride) {
            this.grassColorOverride = Optional.of(grassColorOverride);
            return this;
        }
        
        public Builder grassColorModifier(final GrassColorModifier grassColorModifier) {
            this.grassColorModifier = grassColorModifier;
            return this;
        }
        
        public BiomeSpecialEffects build() {
            return new BiomeSpecialEffects(this.waterColor.orElseThrow(() -> new IllegalStateException("Missing 'water' color.")), this.foliageColorOverride, this.dryFoliageColorOverride, this.grassColorOverride, this.grassColorModifier);
        }
    }
    
    public enum GrassColorModifier implements StringRepresentable permits BiomeSpecialEffects$GrassColorModifier$1, BiomeSpecialEffects$GrassColorModifier$2, BiomeSpecialEffects$GrassColorModifier$3
    {
        NONE("none") {
            @Override
            public int modifyColor(final double x, final double z, final int grassColor) {
                return grassColor;
            }
        }, 
        DARK_FOREST("dark_forest") {
            @Override
            public int modifyColor(final double x, final double z, final int grassColor) {
                return (grassColor & 0xFEFEFE) + 2634762 >> 1;
            }
        }, 
        SWAMP("swamp") {
            @Override
            public int modifyColor(final double x, final double z, final int grassColor) {
                final double value = Biome.BIOME_INFO_NOISE.getValue(x * 0.0225, z * 0.0225, false);
                return (value < -0.1) ? 5011004 : 6975545;
            }
        };
        
        private final String name;
        public static final Codec<GrassColorModifier> CODEC;
        
        public abstract int modifyColor(final double p0, final double p1, final int p2);
        
        private GrassColorModifier(final String name) {
            this.name = name;
        }
        
        public String getName() {
            return this.name;
        }
        
        @Override
        public String getSerializedName() {
            return this.name;
        }
        
        static {
            CODEC = StringRepresentable.fromEnum(GrassColorModifier::values);
        }
    }
}
