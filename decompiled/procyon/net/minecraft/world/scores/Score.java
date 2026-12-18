// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.scores;

import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.network.chat.numbers.NumberFormatTypes;
import net.minecraft.network.chat.ComponentSerialization;
import com.mojang.serialization.Codec;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.Component;

public class Score implements ReadOnlyScoreInfo
{
    private int value;
    private boolean locked;
    private Component display;
    private NumberFormat numberFormat;
    
    public Score() {
        this.locked = true;
    }
    
    public Score(final Packed packed) {
        this.locked = true;
        this.value = packed.value;
        this.locked = packed.locked;
        this.display = packed.display.orElse(null);
        this.numberFormat = packed.numberFormat.orElse(null);
    }
    
    public Packed pack() {
        return new Packed(this.value, this.locked, Optional.ofNullable(this.display), Optional.ofNullable(this.numberFormat));
    }
    
    @Override
    public int value() {
        return this.value;
    }
    
    public void value(final int value) {
        this.value = value;
    }
    
    @Override
    public boolean isLocked() {
        return this.locked;
    }
    
    public void setLocked(final boolean locked) {
        this.locked = locked;
    }
    
    public Component display() {
        return this.display;
    }
    
    public void display(final Component display) {
        this.display = display;
    }
    
    @Override
    public NumberFormat numberFormat() {
        return this.numberFormat;
    }
    
    public void numberFormat(final NumberFormat numberFormat) {
        this.numberFormat = numberFormat;
    }
    
    record Packed(int value, boolean locked, Optional<Component> display, Optional<NumberFormat> numberFormat) {
        public static final MapCodec<Packed> MAP_CODEC;
        
        static {
            MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(Codec.INT.optionalFieldOf("Score", 0).forGetter(Packed::value), Codec.BOOL.optionalFieldOf("Locked", false).forGetter(Packed::locked), ComponentSerialization.CODEC.optionalFieldOf("display").forGetter(Packed::display), NumberFormatTypes.CODEC.optionalFieldOf("format").forGetter(Packed::numberFormat)).apply(instance, Packed::new));
        }
    }
}
