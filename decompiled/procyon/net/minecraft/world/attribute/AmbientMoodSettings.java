// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.attribute;

import net.minecraft.sounds.SoundEvents;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.Codec;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;

record AmbientMoodSettings(Holder<SoundEvent> soundEvent, int tickDelay, int blockSearchExtent, double soundPositionOffset) {
    public static final Codec<AmbientMoodSettings> CODEC;
    public static final AmbientMoodSettings LEGACY_CAVE_SETTINGS;
    
    static {
        CODEC = RecordCodecBuilder.create(instance -> instance.group(SoundEvent.CODEC.fieldOf("sound").forGetter(settings -> settings.soundEvent), Codec.INT.fieldOf("tick_delay").forGetter(settings -> settings.tickDelay), Codec.INT.fieldOf("block_search_extent").forGetter(settings -> settings.blockSearchExtent), Codec.DOUBLE.fieldOf("offset").forGetter(settings -> settings.soundPositionOffset)).apply(instance, AmbientMoodSettings::new));
        LEGACY_CAVE_SETTINGS = new AmbientMoodSettings(SoundEvents.AMBIENT_CAVE, 6000, 8, 2.0);
    }
}
