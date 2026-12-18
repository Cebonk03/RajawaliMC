// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;

record AmbientAdditionsSettings(Holder<SoundEvent> soundEvent, double tickChance) {
    public static final Codec<AmbientAdditionsSettings> CODEC;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(SoundEvent.CODEC.fieldOf("sound").forGetter(settings -> settings.soundEvent), Codec.DOUBLE.fieldOf("tick_chance").forGetter(settings -> settings.tickChance)).apply(instance, AmbientAdditionsSettings::new));
    }
}
