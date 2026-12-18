// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.enchantment.effects;

import net.minecraft.util.RandomSource;
import java.util.Iterator;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.server.level.ServerLevel;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.function.Function;
import com.mojang.serialization.Codec;

public interface AllOf
{
    default <T, A extends T> MapCodec<A> codec(final Codec<T> codec, final Function<List<T>, A> getter, final Function<A, List<T>> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(codec.listOf().fieldOf("effects").forGetter(factory)).apply(instance, getter));
    }
    
    default EntityEffects entityEffects(final EnchantmentEntityEffect... effects) {
        return new EntityEffects(List.of(effects));
    }
    
    default LocationBasedEffects locationBasedEffects(final EnchantmentLocationBasedEffect... effects) {
        return new LocationBasedEffects(List.of(effects));
    }
    
    default ValueEffects valueEffects(final EnchantmentValueEffect... effects) {
        return new ValueEffects(List.of(effects));
    }
    
    record EntityEffects(List<EnchantmentEntityEffect> effects) implements EnchantmentEntityEffect {
        public static final MapCodec<EntityEffects> CODEC;
        
        @Override
        public void apply(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 origin) {
            for (final EnchantmentEntityEffect enchantmentEntityEffect : this.effects) {
                enchantmentEntityEffect.apply(level, enchantmentLevel, item, entity, origin);
            }
        }
        
        @Override
        public MapCodec<EntityEffects> codec() {
            return EntityEffects.CODEC;
        }
        
        static {
            CODEC = AllOf.codec(EnchantmentEntityEffect.CODEC, EntityEffects::new, EntityEffects::effects);
        }
    }
    
    record LocationBasedEffects(List<EnchantmentLocationBasedEffect> effects) implements EnchantmentLocationBasedEffect {
        public static final MapCodec<LocationBasedEffects> CODEC;
        
        @Override
        public void onChangedBlock(final ServerLevel level, final int enchantmentLevel, final EnchantedItemInUse item, final Entity entity, final Vec3 pos, final boolean applyTransientEffects) {
            for (final EnchantmentLocationBasedEffect enchantmentLocationBasedEffect : this.effects) {
                enchantmentLocationBasedEffect.onChangedBlock(level, enchantmentLevel, item, entity, pos, applyTransientEffects);
            }
        }
        
        @Override
        public void onDeactivated(final EnchantedItemInUse item, final Entity entity, final Vec3 pos, final int enchantmentLevel) {
            for (final EnchantmentLocationBasedEffect enchantmentLocationBasedEffect : this.effects) {
                enchantmentLocationBasedEffect.onDeactivated(item, entity, pos, enchantmentLevel);
            }
        }
        
        @Override
        public MapCodec<LocationBasedEffects> codec() {
            return LocationBasedEffects.CODEC;
        }
        
        static {
            CODEC = AllOf.codec(EnchantmentLocationBasedEffect.CODEC, LocationBasedEffects::new, LocationBasedEffects::effects);
        }
    }
    
    record ValueEffects(List<EnchantmentValueEffect> effects) implements EnchantmentValueEffect {
        public static final MapCodec<ValueEffects> CODEC;
        
        @Override
        public float process(final int enchantmentLevel, final RandomSource random, float value) {
            for (final EnchantmentValueEffect enchantmentValueEffect : this.effects) {
                value = enchantmentValueEffect.process(enchantmentLevel, random, value);
            }
            return value;
        }
        
        @Override
        public MapCodec<ValueEffects> codec() {
            return ValueEffects.CODEC;
        }
        
        static {
            CODEC = AllOf.codec(EnchantmentValueEffect.CODEC, ValueEffects::new, ValueEffects::effects);
        }
    }
}
