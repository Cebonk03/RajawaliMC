// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.dialog.input;

import net.minecraft.util.ExtraCodecs;
import com.mojang.serialization.DataResult;
import net.minecraft.util.Mth;
import java.util.Optional;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.dialog.Dialog;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.chat.Component;

record NumberRangeInput(int width, Component label, String labelFormat, RangeInfo rangeInfo) implements InputControl {
    public static final MapCodec<NumberRangeInput> MAP_CODEC;
    
    @Override
    public MapCodec<NumberRangeInput> mapCodec() {
        return NumberRangeInput.MAP_CODEC;
    }
    
    public Component computeLabel(final String value) {
        return Component.translatable(this.labelFormat, this.label, value);
    }
    
    static {
        MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Dialog.WIDTH_CODEC.optionalFieldOf("width", 200).forGetter(NumberRangeInput::width), ComponentSerialization.CODEC.fieldOf("label").forGetter(NumberRangeInput::label), Codec.STRING.optionalFieldOf("label_format", "options.generic_value").forGetter(NumberRangeInput::labelFormat), RangeInfo.MAP_CODEC.forGetter(NumberRangeInput::rangeInfo)).apply(instance, NumberRangeInput::new));
    }
    
    record RangeInfo(float start, float end, Optional<Float> initial, Optional<Float> step) {
        public static final MapCodec<RangeInfo> MAP_CODEC;
        
        public float computeScaledValue(final float value) {
            final float f = Mth.lerp(value, this.start, this.end);
            if (this.step.isEmpty()) {
                return f;
            }
            final float f2 = this.step.get();
            final float f3 = this.initialScaledValue();
            final float f4 = f - f3;
            final int rounded = Math.round(f4 / f2);
            final float f5 = f3 + rounded * f2;
            if (!this.isOutOfRange(f5)) {
                return f5;
            }
            final int i = rounded - Mth.sign(rounded);
            return f3 + i * f2;
        }
        
        private boolean isOutOfRange(final float value) {
            final float f = this.scaledValueToSlider(value);
            return f < 0.0 || f > 1.0;
        }
        
        private float initialScaledValue() {
            return this.initial.isPresent() ? this.initial.get() : ((this.start + this.end) / 2.0f);
        }
        
        public float initialSliderValue() {
            final float f = this.initialScaledValue();
            return this.scaledValueToSlider(f);
        }
        
        private float scaledValueToSlider(final float value) {
            return (this.start == this.end) ? 0.5f : Mth.inverseLerp(value, this.start, this.end);
        }
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.FLOAT.fieldOf("start").forGetter(RangeInfo::start), Codec.FLOAT.fieldOf("end").forGetter(RangeInfo::end), Codec.FLOAT.optionalFieldOf("initial").forGetter(RangeInfo::initial), ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("step").forGetter(RangeInfo::step)).apply(instance, RangeInfo::new)).validate(rangeInfo -> {
                if (rangeInfo.initial.isPresent()) {
                    final double d = rangeInfo.initial.get();
                    final double d2 = Math.min(rangeInfo.start, rangeInfo.end);
                    final double d3 = Math.max(rangeInfo.start, rangeInfo.end);
                    if (d < d2 || d > d3) {
                        return DataResult.error(() -> "Initial value " + d + " is outside of range [" + d1 + ", " + d2);
                    }
                }
                return (DataResult<Object>)DataResult.success(rangeInfo);
            });
        }
    }
}
