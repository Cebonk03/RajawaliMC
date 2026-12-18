// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.world.level.Level;
import com.google.common.collect.Sets;
import net.minecraft.world.timeline.Timelines;
import net.minecraft.world.attribute.modifier.FloatWithAlpha;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.util.ARGB;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.attribute.modifier.ColorModifier;
import java.util.Iterator;
import java.util.Set;

public class WeatherAttributes
{
    public static final EnvironmentAttributeMap RAIN;
    public static final EnvironmentAttributeMap THUNDER;
    private static final Set<EnvironmentAttribute<?>> WEATHER_ATTRIBUTES;
    
    public static void addBuiltinLayers(final EnvironmentAttributeSystem.Builder system, final WeatherAccess weatherAccess) {
        for (final EnvironmentAttribute<?> environmentAttribute : WeatherAttributes.WEATHER_ATTRIBUTES) {
            addLayer(system, weatherAccess, environmentAttribute);
        }
    }
    
    private static <Value> void addLayer(final EnvironmentAttributeSystem.Builder system, final WeatherAccess weatherAccess, final EnvironmentAttribute<Value> attribute) {
        final EnvironmentAttributeMap.Entry<Value, ?> entry = WeatherAttributes.RAIN.get(attribute);
        final EnvironmentAttributeMap.Entry<Value, ?> entry2 = WeatherAttributes.THUNDER.get(attribute);
        system.addTimeBasedLayer(attribute, (baseValue, cacheTickId) -> {
            final float f = weatherAccess.thunderLevel();
            final float f2 = weatherAccess.rainLevel() - f;
            if (entry != null && f2 > 0.0f) {
                final Object object = entry.applyModifier(baseValue);
                baseValue = attribute.type().stateChangeLerp().apply(f2, baseValue, object);
            }
            if (entry1 != null && f > 0.0f) {
                final Object object2 = entry1.applyModifier(baseValue);
                baseValue = attribute.type().stateChangeLerp().apply(f, baseValue, object2);
            }
            return baseValue;
        });
    }
    
    static {
        RAIN = EnvironmentAttributeMap.builder().modify(EnvironmentAttributes.SKY_COLOR, ColorModifier.BLEND_TO_GRAY, new ColorModifier.BlendToGray(0.6f, 0.75f)).modify(EnvironmentAttributes.FOG_COLOR, ColorModifier.MULTIPLY_RGB, ARGB.colorFromFloat(1.0f, 0.5f, 0.5f, 0.6f)).modify(EnvironmentAttributes.CLOUD_COLOR, ColorModifier.BLEND_TO_GRAY, new ColorModifier.BlendToGray(0.24f, 0.5f)).modify(EnvironmentAttributes.SKY_LIGHT_LEVEL, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(4.0f, 0.3125f)).modify(EnvironmentAttributes.SKY_LIGHT_COLOR, ColorModifier.ALPHA_BLEND, ARGB.color(0.3125f, Timelines.NIGHT_SKY_LIGHT_COLOR)).modify(EnvironmentAttributes.SKY_LIGHT_FACTOR, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(0.24f, 0.3125f)).set(EnvironmentAttributes.STAR_BRIGHTNESS, 0.0f).modify(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, ColorModifier.MULTIPLY_ARGB, ARGB.colorFromFloat(1.0f, 0.5f, 0.5f, 0.6f)).set(EnvironmentAttributes.BEES_STAY_IN_HIVE, true).build();
        THUNDER = EnvironmentAttributeMap.builder().modify(EnvironmentAttributes.SKY_COLOR, ColorModifier.BLEND_TO_GRAY, new ColorModifier.BlendToGray(0.24f, 0.94f)).modify(EnvironmentAttributes.FOG_COLOR, ColorModifier.MULTIPLY_RGB, ARGB.colorFromFloat(1.0f, 0.25f, 0.25f, 0.3f)).modify(EnvironmentAttributes.CLOUD_COLOR, ColorModifier.BLEND_TO_GRAY, new ColorModifier.BlendToGray(0.095f, 0.94f)).modify(EnvironmentAttributes.SKY_LIGHT_LEVEL, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(4.0f, 0.52734375f)).modify(EnvironmentAttributes.SKY_LIGHT_COLOR, ColorModifier.ALPHA_BLEND, ARGB.color(0.52734375f, Timelines.NIGHT_SKY_LIGHT_COLOR)).modify(EnvironmentAttributes.SKY_LIGHT_FACTOR, FloatModifier.ALPHA_BLEND, new FloatWithAlpha(0.24f, 0.52734375f)).set(EnvironmentAttributes.STAR_BRIGHTNESS, 0.0f).modify(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, ColorModifier.MULTIPLY_ARGB, ARGB.colorFromFloat(1.0f, 0.25f, 0.25f, 0.3f)).set(EnvironmentAttributes.BEES_STAY_IN_HIVE, true).build();
        WEATHER_ATTRIBUTES = Sets.union((Set<?>)WeatherAttributes.RAIN.keySet(), (Set<?>)WeatherAttributes.THUNDER.keySet());
    }
    
    public interface WeatherAccess
    {
        default WeatherAccess from(final Level level) {
            return new WeatherAccess() {
                @Override
                public float rainLevel() {
                    return level.getRainLevel(1.0f);
                }
                
                @Override
                public float thunderLevel() {
                    return level.getThunderLevel(1.0f);
                }
            };
        }
        
        float rainLevel();
        
        float thunderLevel();
    }
}
