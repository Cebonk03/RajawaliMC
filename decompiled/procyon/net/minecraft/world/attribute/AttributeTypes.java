// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ExtraCodecs;
import java.util.Map;
import net.minecraft.world.attribute.modifier.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import com.mojang.serialization.Codec;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.MoonPhase;
import net.minecraft.util.TriState;

public interface AttributeTypes
{
    public static final AttributeType<Boolean> BOOLEAN = register("boolean", (AttributeType<Boolean>)AttributeType.ofNotInterpolated((Codec<Value>)Codec.BOOL, (Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>>)AttributeModifier.BOOLEAN_LIBRARY));
    public static final AttributeType<TriState> TRI_STATE = register("tri_state", (AttributeType<TriState>)AttributeType.ofNotInterpolated((Codec<Value>)TriState.CODEC));
    public static final AttributeType<Float> FLOAT = register("float", (AttributeType<Float>)AttributeType.ofInterpolated((Codec<Value>)Codec.FLOAT, (Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>>)AttributeModifier.FLOAT_LIBRARY, (LerpFunction<Value>)LerpFunction.ofFloat()));
    public static final AttributeType<Float> ANGLE_DEGREES = register("angle_degrees", (AttributeType<Float>)AttributeType.ofInterpolated((Codec<Value>)Codec.FLOAT, (Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>>)AttributeModifier.FLOAT_LIBRARY, (LerpFunction<Value>)LerpFunction.ofFloat(), (LerpFunction<Value>)LerpFunction.ofDegrees(90.0f)));
    public static final AttributeType<Integer> RGB_COLOR = register("rgb_color", (AttributeType<Integer>)AttributeType.ofInterpolated((Codec<Value>)ExtraCodecs.STRING_RGB_COLOR, (Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>>)AttributeModifier.RGB_COLOR_LIBRARY, (LerpFunction<Value>)LerpFunction.ofColor()));
    public static final AttributeType<Integer> ARGB_COLOR = register("argb_color", (AttributeType<Integer>)AttributeType.ofInterpolated((Codec<Value>)ExtraCodecs.STRING_ARGB_COLOR, (Map<AttributeModifier.OperationId, AttributeModifier<Value, ?>>)AttributeModifier.ARGB_COLOR_LIBRARY, (LerpFunction<Value>)LerpFunction.ofColor()));
    public static final AttributeType<MoonPhase> MOON_PHASE = register("moon_phase", (AttributeType<MoonPhase>)AttributeType.ofNotInterpolated((Codec<Value>)MoonPhase.CODEC));
    public static final AttributeType<Activity> ACTIVITY = register("activity", (AttributeType<Activity>)AttributeType.ofNotInterpolated((Codec<Value>)BuiltInRegistries.ACTIVITY.byNameCodec()));
    public static final AttributeType<BedRule> BED_RULE = register("bed_rule", (AttributeType<BedRule>)AttributeType.ofNotInterpolated((Codec<Value>)BedRule.CODEC));
    public static final AttributeType<ParticleOptions> PARTICLE = register("particle", (AttributeType<ParticleOptions>)AttributeType.ofNotInterpolated((Codec<Value>)ParticleTypes.CODEC));
    public static final AttributeType<List<AmbientParticle>> AMBIENT_PARTICLES = register("ambient_particles", (AttributeType<List<AmbientParticle>>)AttributeType.ofNotInterpolated((Codec<Value>)AmbientParticle.CODEC.listOf()));
    public static final AttributeType<BackgroundMusic> BACKGROUND_MUSIC = register("background_music", (AttributeType<BackgroundMusic>)AttributeType.ofNotInterpolated((Codec<Value>)BackgroundMusic.CODEC));
    public static final AttributeType<AmbientSounds> AMBIENT_SOUNDS = register("ambient_sounds", (AttributeType<AmbientSounds>)AttributeType.ofNotInterpolated((Codec<Value>)AmbientSounds.CODEC));
    public static final Codec<AttributeType<?>> CODEC = BuiltInRegistries.ATTRIBUTE_TYPE.byNameCodec();
    
    default AttributeType<?> bootstrap(final Registry<AttributeType<?>> registry) {
        return AttributeTypes.BOOLEAN;
    }
    
    default <Value> AttributeType<Value> register(final String name, final AttributeType<Value> type) {
        Registry.register(BuiltInRegistries.ATTRIBUTE_TYPE, Identifier.withDefaultNamespace(name), type);
        return type;
    }
}
