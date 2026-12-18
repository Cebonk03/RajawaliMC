// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.timeline;

import net.minecraft.util.ARGB;
import net.minecraft.util.KeyframeTrack;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.util.TriState;
import net.minecraft.world.attribute.modifier.FloatModifier;
import net.minecraft.world.attribute.modifier.ColorModifier;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.world.attribute.modifier.BooleanModifier;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.util.EasingType;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

public interface Timelines
{
    public static final ResourceKey<Timeline> DAY = key("day");
    public static final ResourceKey<Timeline> MOON = key("moon");
    public static final ResourceKey<Timeline> VILLAGER_SCHEDULE = key("villager_schedule");
    public static final ResourceKey<Timeline> EARLY_GAME = key("early_game");
    public static final float DAY_SKY_LIGHT_LEVEL = 15.0f;
    public static final float NIGHT_SKY_LIGHT_LEVEL = 4.0f;
    public static final int NIGHT_SKY_LIGHT_COLOR = ARGB.colorFromFloat(1.0f, 0.48f, 0.48f, 1.0f);
    public static final float NIGHT_SKY_LIGHT_FACTOR = 0.24f;
    public static final int NIGHT_SKY_COLOR_MULTIPLIER = -16777216;
    public static final int NIGHT_FOG_COLOR_MULTIPLIER = ARGB.colorFromFloat(1.0f, 0.06f, 0.06f, 0.09f);
    public static final int NIGHT_CLOUD_COLOR_MULTIPLIER = ARGB.colorFromFloat(1.0f, 0.1f, 0.1f, 0.15f);
    
    default void bootstrap(final BootstrapContext<Timeline> context) {
        final EasingType easingType = EasingType.symmetricCubicBezier(0.362f, 0.241f);
        final int i = 12600;
        final int i2 = 23401;
        final int i3 = 6000;
        context.register(Timelines.DAY, Timeline.builder().setPeriodTicks(24000).addTrack(EnvironmentAttributes.SUN_ANGLE, builder1 -> builder1.setEasing(easingType).addKeyframe(6000, 360.0f).addKeyframe(6000, 0.0f)).addTrack(EnvironmentAttributes.MOON_ANGLE, builder1 -> builder1.setEasing(easingType).addKeyframe(6000, 540.0f).addKeyframe(6000, 180.0f)).addTrack(EnvironmentAttributes.STAR_ANGLE, builder1 -> builder1.setEasing(easingType).addKeyframe(6000, 360.0f).addKeyframe(6000, 0.0f)).addModifierTrack(EnvironmentAttributes.FIREFLY_BUSH_SOUNDS, (AttributeModifier<Boolean, Object>)BooleanModifier.OR, builder1 -> builder1.addKeyframe(12600, true).addKeyframe(23401, false)).addModifierTrack(EnvironmentAttributes.FOG_COLOR, (AttributeModifier<Integer, Object>)ColorModifier.MULTIPLY_RGB, builder1 -> builder1.addKeyframe(133, -1).addKeyframe(11867, -1).addKeyframe(13670, Timelines.NIGHT_FOG_COLOR_MULTIPLIER).addKeyframe(22330, Timelines.NIGHT_FOG_COLOR_MULTIPLIER)).addModifierTrack(EnvironmentAttributes.SKY_COLOR, (AttributeModifier<Integer, Object>)ColorModifier.MULTIPLY_RGB, builder1 -> builder1.addKeyframe(133, -1).addKeyframe(11867, -1).addKeyframe(13670, -16777216).addKeyframe(22330, -16777216)).addModifierTrack(EnvironmentAttributes.SKY_LIGHT_COLOR, (AttributeModifier<Integer, Object>)ColorModifier.MULTIPLY_RGB, builder1 -> builder1.addKeyframe(730, -1).addKeyframe(11270, -1).addKeyframe(13140, Timelines.NIGHT_SKY_LIGHT_COLOR).addKeyframe(22860, Timelines.NIGHT_SKY_LIGHT_COLOR)).addModifierTrack(EnvironmentAttributes.SKY_LIGHT_FACTOR, (AttributeModifier<Float, Object>)FloatModifier.MULTIPLY, builder1 -> builder1.addKeyframe(730, 1.0f).addKeyframe(11270, 1.0f).addKeyframe(13140, 0.24f).addKeyframe(22860, 0.24f)).addModifierTrack(EnvironmentAttributes.SKY_LIGHT_LEVEL, (AttributeModifier<Float, Object>)FloatModifier.MULTIPLY, builder1 -> builder1.addKeyframe(133, 1.0f).addKeyframe(11867, 1.0f).addKeyframe(13670, 0.26666668f).addKeyframe(22330, 0.26666668f)).addTrack(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, builder1 -> builder1.addKeyframe(71, 1609540403).addKeyframe(310, 703969843).addKeyframe(565, 117167155).addKeyframe(730, 16770355).addKeyframe(11270, 16770355).addKeyframe(11397, 83679283).addKeyframe(11522, 268028723).addKeyframe(11690, 703969843).addKeyframe(11929, 1609540403).addKeyframe(12243, -1310226637).addKeyframe(12358, -857440717).addKeyframe(12512, -371166669).addKeyframe(12613, -153261261).addKeyframe(12732, -19242189).addKeyframe(12841, -19440589).addKeyframe(13035, -321760973).addKeyframe(13252, -1043577037).addKeyframe(13775, 918435635).addKeyframe(13888, 532362547).addKeyframe(14039, 163001139).addKeyframe(14192, 11744051).addKeyframe(21807, 11678515).addKeyframe(21961, 163001139).addKeyframe(22112, 532362547).addKeyframe(22225, 918435635).addKeyframe(22748, -1043577037).addKeyframe(22965, -321760973).addKeyframe(23159, -19440589).addKeyframe(23272, -19242189).addKeyframe(23488, -371166669).addKeyframe(23642, -857440717).addKeyframe(23757, -1310226637)).addModifierTrack(EnvironmentAttributes.STAR_BRIGHTNESS, (AttributeModifier<Float, Object>)FloatModifier.MAXIMUM, builder1 -> builder1.addKeyframe(92, 0.037f).addKeyframe(627, 0.0f).addKeyframe(11373, 0.0f).addKeyframe(11732, 0.016f).addKeyframe(11959, 0.044f).addKeyframe(12399, 0.143f).addKeyframe(12729, 0.258f).addKeyframe(13228, 0.5f).addKeyframe(22772, 0.5f).addKeyframe(23032, 0.364f).addKeyframe(23356, 0.225f).addKeyframe(23758, 0.101f)).addModifierTrack(EnvironmentAttributes.CLOUD_COLOR, (AttributeModifier<Integer, Object>)ColorModifier.MULTIPLY_ARGB, builder1 -> builder1.addKeyframe(133, -1).addKeyframe(11867, -1).addKeyframe(13670, Timelines.NIGHT_CLOUD_COLOR_MULTIPLIER).addKeyframe(22330, Timelines.NIGHT_CLOUD_COLOR_MULTIPLIER)).addTrack(EnvironmentAttributes.EYEBLOSSOM_OPEN, builder1 -> builder1.addKeyframe(12600, TriState.TRUE).addKeyframe(23401, TriState.FALSE)).addModifierTrack(EnvironmentAttributes.CREAKING_ACTIVE, (AttributeModifier<Boolean, Object>)BooleanModifier.OR, builder1 -> builder1.addKeyframe(12600, true).addKeyframe(23401, false)).addModifierTrack(EnvironmentAttributes.TURTLE_EGG_HATCH_CHANCE, (AttributeModifier<Float, Object>)FloatModifier.MAXIMUM, builder1 -> builder1.setEasing(EasingType.CONSTANT).addKeyframe(21062, 1.0f).addKeyframe(21905, 0.002f)).addModifierTrack(EnvironmentAttributes.CAT_WAKING_UP_GIFT_CHANCE, (AttributeModifier<Float, Object>)FloatModifier.MAXIMUM, builder1 -> builder1.setEasing(EasingType.CONSTANT).addKeyframe(362, 0.0f).addKeyframe(23667, 0.7f)).addModifierTrack(EnvironmentAttributes.BEES_STAY_IN_HIVE, (AttributeModifier<Boolean, Object>)BooleanModifier.OR, builder1 -> builder1.addKeyframe(12542, true).addKeyframe(23460, false)).addModifierTrack(EnvironmentAttributes.MONSTERS_BURN, (AttributeModifier<Boolean, Object>)BooleanModifier.OR, builder1 -> builder1.addKeyframe(12542, false).addKeyframe(23460, true)).build());
        final Timeline.Builder builder = Timeline.builder().setPeriodTicks(24000 * MoonPhase.COUNT).addTrack(EnvironmentAttributes.MOON_PHASE, builder1 -> {
            MoonPhase.values();
            final MoonPhase[] array;
            int j = 0;
            for (int length = array.length; j < length; ++j) {
                final MoonPhase moonPhase = array[j];
                builder1.addKeyframe(moonPhase.startTick(), moonPhase);
            }
            return;
        }).addModifierTrack(EnvironmentAttributes.SURFACE_SLIME_SPAWN_CHANCE, (AttributeModifier<Float, Object>)FloatModifier.MAXIMUM, builder1 -> {
            builder1.setEasing(EasingType.CONSTANT);
            MoonPhase.values();
            final MoonPhase[] array2;
            int k = 0;
            for (int length2 = array2.length; k < length2; ++k) {
                final MoonPhase moonPhase2 = array2[k];
                builder1.addKeyframe(moonPhase2.startTick(), DimensionType.MOON_BRIGHTNESS_PER_PHASE[moonPhase2.index()] * 0.5f);
            }
            return;
        });
        context.register(Timelines.MOON, builder.build());
        final int i4 = 2000;
        final int i5 = 7000;
        context.register(Timelines.VILLAGER_SCHEDULE, Timeline.builder().setPeriodTicks(24000).addTrack(EnvironmentAttributes.VILLAGER_ACTIVITY, builder1 -> builder1.addKeyframe(10, Activity.IDLE).addKeyframe(2000, Activity.WORK).addKeyframe(9000, Activity.MEET).addKeyframe(11000, Activity.IDLE).addKeyframe(12000, Activity.REST)).addTrack(EnvironmentAttributes.BABY_VILLAGER_ACTIVITY, builder1 -> builder1.addKeyframe(10, Activity.IDLE).addKeyframe(3000, Activity.PLAY).addKeyframe(6000, Activity.IDLE).addKeyframe(10000, Activity.PLAY).addKeyframe(12000, Activity.REST)).build());
        context.register(Timelines.EARLY_GAME, Timeline.builder().addModifierTrack(EnvironmentAttributes.CAN_PILLAGER_PATROL_SPAWN, (AttributeModifier<Boolean, Object>)BooleanModifier.AND, builder1 -> builder1.addKeyframe(0, false).addKeyframe(120000, true)).build());
    }
    
    default ResourceKey<Timeline> key(final String id) {
        return ResourceKey.create((ResourceKey<? extends Registry<Timeline>>)Registries.TIMELINE, Identifier.withDefaultNamespace(id));
    }
}
